package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.data.firebase.FirebaseSyncManager
import com.example.data.model.Bill
import com.example.data.model.PrintDocumentType
import com.example.pdf.AndroidPrintUtils
import com.example.ui.components.AppTopBar
import com.example.ui.components.AuthDialog
import com.example.ui.components.FastVehicleSaveOverlay
import com.example.ui.components.FirebaseRulesHelpDialog
import com.example.ui.components.PdfOptionsDialog
import com.example.ui.navigation.Screen
import com.example.ui.screens.form.CreateBillScreen
import com.example.ui.screens.history.HistoryScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.preview.PdfPreviewScreen
import com.example.ui.screens.reports.ReportsScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.splash.CspdclSplashScreen
import com.example.ui.screens.vehicles.VehicleManagementScreen
import com.example.ui.theme.SmartBillProTheme
import com.example.ui.viewmodel.BillingViewModel
import com.example.util.AppLanguage
import com.example.util.AppStrings
import com.example.util.LanguageManager
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable

class MainActivity : ComponentActivity() {

    private val viewModel: BillingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LanguageManager.initialize(applicationContext)
        FirebaseSyncManager.ensureFirebaseConfigured(applicationContext)
        enableEdgeToEdge()

        setContent {
            SmartBillProTheme {
                val currentLanguage by LanguageManager.currentLanguage.collectAsStateWithLifecycle()
                var showSplashScreen by rememberSaveable { mutableStateOf(true) }

                if (showSplashScreen) {
                    CspdclSplashScreen(
                        onFinished = { showSplashScreen = false }
                    )
                } else {
                    val vehicles by viewModel.vehicles.collectAsStateWithLifecycle()
                    val bills by viewModel.bills.collectAsStateWithLifecycle()
                    val filteredBills by viewModel.filteredBills.collectAsStateWithLifecycle()
                    val activeVehicleId by viewModel.activeVehicleId.collectAsStateWithLifecycle()
                    val currentFormBill by viewModel.currentFormBill.collectAsStateWithLifecycle()
                    val editingBillId by viewModel.editingBillId.collectAsStateWithLifecycle()
                    val historyFilterVehicleId by viewModel.historyVehicleFilter.collectAsStateWithLifecycle()
                    val searchQuery by viewModel.historySearchQuery.collectAsStateWithLifecycle()
                    val selectedBillIds by viewModel.selectedBillIds.collectAsStateWithLifecycle()
                    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
                    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
                    val billingRates by viewModel.billingRates.collectAsStateWithLifecycle()

                    val initialRoute = remember { viewModel.getLastRoute() }
                    val initialShowReports = remember { viewModel.getShowReports() }

                    var currentTab by rememberSaveable(
                        stateSaver = Saver(
                            save = { it.route },
                            restore = { Screen.fromRoute(it) }
                        )
                    ) { mutableStateOf(Screen.fromRoute(initialRoute)) }

                    var showReportsScreen by rememberSaveable { mutableStateOf(initialShowReports) }
                    var previewTargetBill by remember { mutableStateOf<Bill?>(null) }
                    var showAuthDialog by remember { mutableStateOf(false) }
                    var showFirebaseRulesGuide by remember { mutableStateOf(false) }
                    var targetPdfOptionsBill by remember { mutableStateOf<Bill?>(null) }
                    var savingVehicleAnimInfo by remember { mutableStateOf<String?>(null) }

                    LaunchedEffect(currentTab, showReportsScreen) {
                        viewModel.saveNavigationState(currentTab.route, showReportsScreen)
                    }

                    // Back handling
                    BackHandler(enabled = previewTargetBill != null || showReportsScreen || currentTab != Screen.Home) {
                        if (previewTargetBill != null) {
                            previewTargetBill = null
                        } else if (showReportsScreen) {
                            showReportsScreen = false
                            viewModel.saveNavigationState(currentTab.route, false)
                        } else if (currentTab != Screen.Home) {
                            currentTab = Screen.Home
                            viewModel.saveNavigationState(Screen.Home.route, false)
                        }
                    }

                    if (previewTargetBill != null) {
                        PdfPreviewScreen(
                            bill = previewTargetBill!!,
                            onBack = { previewTargetBill = null },
                            onPrintDocument = { type ->
                                AndroidPrintUtils.printDocument(this@MainActivity, previewTargetBill!!, type)
                            },
                            onShareWhatsApp = { type ->
                                AndroidPrintUtils.shareViaWhatsApp(this@MainActivity, previewTargetBill!!, type)
                            },
                            onShareFile = { type ->
                                AndroidPrintUtils.sharePdfFile(this@MainActivity, previewTargetBill!!, type)
                            }
                        )
                    } else if (showReportsScreen) {
                        ReportsScreen(
                            bills = bills,
                            onBack = { showReportsScreen = false }
                        )
                    } else {
                        Scaffold(
                            topBar = {
                                AppTopBar(
                                    vehicles = vehicles,
                                    activeVehicleId = activeVehicleId,
                                    onVehicleSelected = { viewModel.switchActiveVehicle(it) },
                                    onRestoreDefaultVehicles = {
                                        viewModel.restoreDefaultVehicles {
                                            Toast.makeText(this@MainActivity, "4 गाड़ियाँ (5970, 7858, 7967, 7408) रिस्टोर हो गई हैं!", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    userEmail = currentUser?.email,
                                    onOpenAuthDialog = { showAuthDialog = true },
                                    onOpenReports = { showReportsScreen = true },
                                    isSyncing = isSyncing,
                                    currentLanguage = currentLanguage,
                                    onToggleLanguage = { LanguageManager.toggleLanguage() },
                                    onManualSync = {
                                        viewModel.syncAllWithCloud { res ->
                                            if (res.isSuccess) {
                                                val (cloudCount, _) = res.getOrNull() ?: Pair(0, 0)
                                                Toast.makeText(this@MainActivity, "क्लाउड से $cloudCount बिल सिंक हुए!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                val err = res.exceptionOrNull()?.message ?: ""
                                                if (err.contains("PERMISSION_DENIED") || err.contains("insufficient permissions")) {
                                                    showFirebaseRulesGuide = true
                                                } else {
                                                    Toast.makeText(this@MainActivity, "सिंक त्रुटि: $err", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        }
                                    }
                                )
                            },
                            bottomBar = {
                                NavigationBar(
                                    modifier = Modifier
                                        .windowInsetsPadding(WindowInsets.navigationBars)
                                        .testTag("main_bottom_nav_bar")
                                ) {
                                    Screen.bottomNavItems.forEach { screen ->
                                        val isSelected = currentTab == screen
                                        val navTitle = when (screen) {
                                            Screen.Home -> AppStrings.tr("nav_home", currentLanguage)
                                            Screen.CreateBill -> AppStrings.tr("nav_form", currentLanguage)
                                            Screen.History -> AppStrings.tr("nav_history", currentLanguage)
                                            Screen.Vehicles -> AppStrings.tr("nav_vehicles", currentLanguage)
                                            Screen.Settings -> AppStrings.tr("nav_settings", currentLanguage)
                                            else -> screen.title
                                        }
                                        NavigationBarItem(
                                            selected = isSelected,
                                            onClick = { currentTab = screen },
                                            icon = {
                                                Icon(
                                                    imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                                    contentDescription = navTitle
                                                )
                                            },
                                            label = { Text(navTitle) },
                                            modifier = Modifier.testTag("nav_tab_${screen.route}")
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentTab) {
                                Screen.Home -> {
                                    HomeScreen(
                                        vehicles = vehicles,
                                        bills = bills,
                                        activeVehicleId = activeVehicleId,
                                        onNavigateToCreateBill = { currentTab = Screen.CreateBill },
                                        onNavigateToHistory = { currentTab = Screen.History },
                                        onNavigateToVehicles = { currentTab = Screen.Vehicles },
                                        onOpenReports = { showReportsScreen = true },
                                        onPreviewBill = { previewTargetBill = it },
                                        onShareBill = { bill ->
                                            AndroidPrintUtils.shareViaWhatsApp(this@MainActivity, bill, PrintDocumentType.ALL)
                                        },
                                        onPrintBill = { bill ->
                                            AndroidPrintUtils.printDocument(this@MainActivity, bill, PrintDocumentType.ALL)
                                        }
                                    )
                                }
                                Screen.CreateBill -> {
                                    CreateBillScreen(
                                        bill = currentFormBill,
                                        vehicles = vehicles,
                                        bills = bills,
                                        editingBillId = editingBillId,
                                        onSelectVehicle = { vId -> viewModel.switchActiveVehicle(vId) },
                                        onUpdateBill = { transform -> viewModel.updateFormBill(transform) },
                                        onCloneToNextMonth = {
                                            viewModel.cloneToNextMonth()
                                            Toast.makeText(this@MainActivity, "अगले महीने का नया बिल (तारीख + KM) तैयार है!", Toast.LENGTH_SHORT).show()
                                        },
                                        onSaveBill = {
                                            val shortVehicle = currentFormBill.vehicle.vehicleNo.split(",").firstOrNull() ?: currentFormBill.vehicle.vehicleNo
                                            val info = "$shortVehicle • ${currentFormBill.billMonth} ${currentFormBill.billYear}"
                                            viewModel.saveCurrentBill { _ ->
                                                savingVehicleAnimInfo = info
                                            }
                                        },
                                        onCancelEdit = {
                                            viewModel.cancelEdit()
                                            Toast.makeText(this@MainActivity, "संशोधन रद्द किया गया", Toast.LENGTH_SHORT).show()
                                        },
                                        onPreviewPdf = { billToPreview ->
                                            previewTargetBill = billToPreview
                                        }
                                    )
                                }
                                Screen.History -> {
                                    HistoryScreen(
                                        bills = filteredBills,
                                        vehicles = vehicles,
                                        activeFilterVehicleId = historyFilterVehicleId,
                                        searchQuery = searchQuery,
                                        selectedBillIds = selectedBillIds,
                                        onSelectFilter = { viewModel.setHistoryFilter(it) },
                                        onSearchQueryChange = { viewModel.setHistorySearchQuery(it) },
                                        onToggleSelectBill = { viewModel.toggleBillSelection(it) },
                                        onSelectAllBills = { viewModel.selectAllBills(it) },
                                        onEditBill = { bill ->
                                            viewModel.editBill(bill)
                                            currentTab = Screen.CreateBill
                                        },
                                        onDeleteBill = { id ->
                                            viewModel.deleteBill(id)
                                            Toast.makeText(this@MainActivity, "बिल हटा दिया गया", Toast.LENGTH_SHORT).show()
                                        },
                                        onDeleteSelectedBills = {
                                            viewModel.deleteSelectedBills()
                                            Toast.makeText(this@MainActivity, "चयनित बिल हटा दिए गए", Toast.LENGTH_SHORT).show()
                                        },
                                        onExportCsv = { exportCsvFile(filteredBills) },
                                        onOpenPdfOptions = { bill -> targetPdfOptionsBill = bill },
                                        onPrintBill = { bill ->
                                            AndroidPrintUtils.printDocument(this@MainActivity, bill, PrintDocumentType.ALL)
                                        },
                                        onShareBill = { bill ->
                                            AndroidPrintUtils.shareViaWhatsApp(this@MainActivity, bill, PrintDocumentType.ALL)
                                        },
                                        onBulkPrint = {
                                            val selected = bills.filter { selectedBillIds.contains(it.id) }
                                            if (selected.isNotEmpty()) {
                                                selected.firstOrNull()?.let {
                                                    AndroidPrintUtils.printDocument(this@MainActivity, it, PrintDocumentType.ALL)
                                                }
                                            }
                                        }
                                    )
                                }
                                Screen.Vehicles -> {
                                    VehicleManagementScreen(
                                        vehicles = vehicles,
                                        activeVehicleId = activeVehicleId,
                                        onSelectActiveVehicle = { viewModel.switchActiveVehicle(it) },
                                        onSaveVehicle = { vehicle ->
                                            viewModel.saveVehicle(vehicle) {
                                                Toast.makeText(this@MainActivity, "गाड़ी कॉन्फ़िगरेशन सहेजा गया!", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        onDeleteVehicle = { id ->
                                            viewModel.deleteVehicle(id)
                                            Toast.makeText(this@MainActivity, "गाड़ी हटा दी गई", Toast.LENGTH_SHORT).show()
                                        },
                                        onRestoreDefaults = {
                                            viewModel.restoreDefaultVehicles {
                                                Toast.makeText(this@MainActivity, "मूल 4 गाड़ियाँ रिस्टोर हो गई हैं!", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    )
                                }
                                Screen.Settings -> {
                                    SettingsScreen(
                                        currentUserEmail = currentUser?.email,
                                        isSyncing = isSyncing,
                                        vehicles = vehicles,
                                        billingRates = billingRates,
                                        onUpdateVehicleRates = { vId, mRate, extraRate, gst, drivers ->
                                            viewModel.updateVehicleRates(vId, mRate, extraRate, gst, drivers) {
                                                Toast.makeText(this@MainActivity, "गाड़ी की दरें (मासिक चार्ज ₹$mRate) सहेजी गईं!", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        onSaveBillingRates = { rates ->
                                            viewModel.saveBillingRates(rates) {
                                                Toast.makeText(this@MainActivity, "बिलिंग दरें (Wages / EPF / ESIC / GST) सहेजी गईं!", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        onResetBillingRates = {
                                            viewModel.resetBillingRates {
                                                Toast.makeText(this@MainActivity, "बिलिंग दरें डिफ़ॉल्ट पर रीसेट कर दी गईं!", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        onOpenAuthDialog = { showAuthDialog = true },
                                        onManualSync = {
                                            viewModel.syncAllWithCloud { res ->
                                                if (res.isSuccess) {
                                                    val (cloudCount, _) = res.getOrNull() ?: Pair(0, 0)
                                                    Toast.makeText(this@MainActivity, "क्लाउड से $cloudCount बिल सफलतापूर्वक सिंक हुए!", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    Toast.makeText(this@MainActivity, "सिंक त्रुटि: ${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        },
                                        onRestoreVehicles = {
                                            viewModel.restoreDefaultVehicles {
                                                Toast.makeText(this@MainActivity, "मूल 4 गाड़ियाँ रिस्टोर हो गई हैं!", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        onExportCsv = { exportCsvFile(bills) },
                                        onOpenReports = { showReportsScreen = true }
                                    )
                                }
                            }
                        }
                    }
                }

                // Global Auth Dialog
                if (showAuthDialog) {
                    AuthDialog(
                        currentUserEmail = currentUser?.email,
                        onDismiss = { showAuthDialog = false },
                        onLogin = { email, pass ->
                            viewModel.signInFirebase(email, pass) { result ->
                                if (result.isSuccess) {
                                    val (cloudCount, _) = result.getOrNull() ?: Pair(0, 0)
                                    Toast.makeText(this@MainActivity, "सफलतापूर्वक लॉगिन हो गया! क्लाउड से $cloudCount बिल सिंक हुए।", Toast.LENGTH_SHORT).show()
                                    showAuthDialog = false
                                } else {
                                    Toast.makeText(this@MainActivity, "लॉगिन त्रुटि: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        onRegister = { email, pass ->
                            viewModel.registerFirebase(email, pass) { result ->
                                if (result.isSuccess) {
                                    val (cloudCount, _) = result.getOrNull() ?: Pair(0, 0)
                                    Toast.makeText(this@MainActivity, "नया खाता तैयार! क्लाउड सिंक सक्रिय ($cloudCount बिल मिले)।", Toast.LENGTH_SHORT).show()
                                    showAuthDialog = false
                                } else {
                                    Toast.makeText(this@MainActivity, "पंजीकरण त्रुटि: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        onLogout = {
                            viewModel.signOutFirebase()
                            Toast.makeText(this@MainActivity, "लॉगआउट हो गया!", Toast.LENGTH_SHORT).show()
                        },
                        onManualSync = {
                            viewModel.syncAllWithCloud { res ->
                                if (res.isSuccess) {
                                    val (cloudCount, _) = res.getOrNull() ?: Pair(0, 0)
                                    Toast.makeText(this@MainActivity, "क्लाउड से $cloudCount बिल सफलतापूर्वक सिंक हुए!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(this@MainActivity, "सिंक त्रुटि: ${res.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    )
                }

                // Global PDF Options Dialog
                if (targetPdfOptionsBill != null) {
                    PdfOptionsDialog(
                        onDismiss = { targetPdfOptionsBill = null },
                        onSelectOption = { docType ->
                            val bill = targetPdfOptionsBill
                            targetPdfOptionsBill = null
                            if (bill != null) {
                                AndroidPrintUtils.sharePdfFile(this@MainActivity, bill, docType)
                            }
                        }
                    )
                }

                // Global Firebase Rules Help Dialog
                if (showFirebaseRulesGuide) {
                    FirebaseRulesHelpDialog(
                        onDismiss = { showFirebaseRulesGuide = false }
                    )
                }

                // Global Speed Vehicle Animation on Bill Save
                if (savingVehicleAnimInfo != null) {
                    FastVehicleSaveOverlay(
                        vehicleInfoText = savingVehicleAnimInfo!!,
                        onFinished = {
                            savingVehicleAnimInfo = null
                            currentTab = Screen.History
                        }
                    )
                }
            }
        }
    }
}

    private fun exportCsvFile(billsToExport: List<Bill>) {
        if (billsToExport.isEmpty()) {
            Toast.makeText(this, "एक्सपोर्ट करने के लिए कोई बिल नहीं है", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch {
            val csv = viewModel.exportCsv(billsToExport)
            try {
                val file = File(cacheDir, "smart_bill_export.csv")
                FileOutputStream(file).use { it.write(csv.toByteArray()) }
                val uri = FileProvider.getUriForFile(this@MainActivity, "${packageName}.fileprovider", file)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/csv"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Smart Bill Pro - CSV Export")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(intent, "Export CSV"))
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "CSV एक्सपोर्ट त्रुटि: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
