package com.example.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BillingRates
import com.example.data.model.Vehicle
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    currentUserEmail: String?,
    isSyncing: Boolean,
    vehicles: List<Vehicle>,
    billingRates: BillingRates,
    onUpdateVehicleRates: (vehicleId: String, monthlyCharges: Double, extraRate: Double, gstEnabled: Boolean, driverCount: Int) -> Unit,
    onSaveBillingRates: (BillingRates) -> Unit,
    onResetBillingRates: () -> Unit,
    onOpenAuthDialog: () -> Unit,
    onManualSync: () -> Unit,
    onRestoreVehicles: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenReports: () -> Unit
) {
    // State for Global Labor & GST Rates
    var dailyWagesInput by remember(billingRates) { mutableStateOf(billingRates.dailyWages.toString()) }
    var epfPercentInput by remember(billingRates) { mutableStateOf(billingRates.epfRatePercent.toString()) }
    var esicAmountInput by remember(billingRates) { mutableStateOf(billingRates.esicAmount.toString()) }
    var bonusPercentInput by remember(billingRates) { mutableStateOf(billingRates.bonusRatePercent.toString()) }
    var cgstPercentInput by remember(billingRates) { mutableStateOf(billingRates.cgstRatePercent.toString()) }
    var sgstPercentInput by remember(billingRates) { mutableStateOf(billingRates.sgstRatePercent.toString()) }

    // State for Vehicle-Wise Rates
    var selectedVehicleIdForRates by remember(vehicles) {
        mutableStateOf(vehicles.firstOrNull()?.id ?: "v1")
    }
    val currentSelectedVehicle = vehicles.find { it.id == selectedVehicleIdForRates } ?: vehicles.firstOrNull()

    var vMonthlyInput by remember(currentSelectedVehicle) {
        mutableStateOf((currentSelectedVehicle?.monthlyCharges?.toInt() ?: 43800).toString())
    }
    var vExtraRateInput by remember(currentSelectedVehicle) {
        mutableStateOf((currentSelectedVehicle?.extraRate ?: 11.40).toString())
    }
    var vGstEnabledInput by remember(currentSelectedVehicle) {
        mutableStateOf(currentSelectedVehicle?.gstEnabled ?: true)
    }
    var vDriverCountInput by remember(currentSelectedVehicle) {
        mutableStateOf((currentSelectedVehicle?.driverCount ?: 3).toString())
    }

    var showRulesGuideModal by remember { mutableStateOf(false) }

    if (showRulesGuideModal) {
        com.example.ui.components.FirebaseRulesHelpDialog(
            onDismiss = { showRulesGuideModal = false }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Settings Header
        item {
            Text(
                text = "एप्लिकेशन सेटिंग्स",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkNavy
            )
            Text(
                text = "मासिक चार्ज, GST, एक्स्ट्रा KM दर एवं मानक मजदूरी नियंत्रण",
                fontSize = 11.5.sp,
                color = Slate500
            )
        }

        // SECTION 1: VEHICLE-WISE RATES (गाड़ी-वार दरें एवं मासिक चार्ज)
        item {
            SettingsCard(title = "🚗 गाड़ी-वार दरें व मासिक चार्ज (Vehicle-wise Rates)") {
                Text(
                    text = "यहाँ से आप प्रत्येक गाड़ी का मासिक चार्ज, अतिरिक्त KM रेट और GST अलग-अलग सेट कर सकते हैं:",
                    fontSize = 11.5.sp,
                    color = Slate600
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Vehicle Selector Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    vehicles.forEach { v ->
                        val isSelected = v.id == selectedVehicleIdForRates
                        val shortNo = v.vehicleNo.split(",").firstOrNull()?.trim() ?: v.vehicleNo
                        Surface(
                            color = if (isSelected) PrimaryIndigo else Slate100,
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) PrimaryDark else Slate300
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedVehicleIdForRates = v.id }
                        ) {
                            Text(
                                text = shortNo,
                                color = if (isSelected) PureWhite else Slate700,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (currentSelectedVehicle != null) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "गाड़ी: ${currentSelectedVehicle.vehicleNo} (${currentSelectedVehicle.ownerName})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = PrimaryIndigo
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = vMonthlyInput,
                            onValueChange = { vMonthlyInput = it },
                            label = { Text("मासिक चार्ज (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = vExtraRateInput,
                            onValueChange = { vExtraRateInput = it },
                            label = { Text("एक्स्ट्रा KM रेट (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = vDriverCountInput,
                            onValueChange = { vDriverCountInput = it },
                            label = { Text("ड्राइवर संख्या (0-3)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )

                        Row(
                            modifier = Modifier.weight(1.2f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("GST इनवॉइस", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (vGstEnabledInput) "लागू है (9%+9%)" else "लागू नहीं है",
                                    fontSize = 10.5.sp,
                                    color = if (vGstEnabledInput) EmeraldSuccessDark else AmberWarning
                                )
                            }
                            Switch(
                                checked = vGstEnabledInput,
                                onCheckedChange = { vGstEnabledInput = it }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val monthly = vMonthlyInput.toDoubleOrNull() ?: currentSelectedVehicle.monthlyCharges
                            val extra = vExtraRateInput.toDoubleOrNull() ?: currentSelectedVehicle.extraRate
                            val drivers = vDriverCountInput.toIntOrNull() ?: currentSelectedVehicle.driverCount
                            onUpdateVehicleRates(
                                currentSelectedVehicle.id,
                                monthly,
                                extra,
                                vGstEnabledInput,
                                drivers
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("save_vehicle_rates_btn")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "इस गाड़ी की दरें सहेजें (Update Vehicle Rates)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // SECTION 2: GLOBAL WAGES, ALLOWANCES & TAX RATES
        item {
            SettingsCard(title = "⚖️ मानक श्रम, टैक्स व भत्ता दरें (Govt / CSPDCL Rates)") {
                Text(
                    text = "भविष्य में दैनिक मजदूरी, EPF, ESIC, बोनस या GST दरों में परिवर्तन होने पर यहाँ से अपडेट करें:",
                    fontSize = 11.5.sp,
                    color = Slate600
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = dailyWagesInput,
                        onValueChange = { dailyWagesInput = it },
                        label = { Text("दैनिक मजदूरी दर (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = epfPercentInput,
                        onValueChange = { epfPercentInput = it },
                        label = { Text("EPF दर (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = esicAmountInput,
                        onValueChange = { esicAmountInput = it },
                        label = { Text("E.S.I.C. राशि (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bonusPercentInput,
                        onValueChange = { bonusPercentInput = it },
                        label = { Text("बोनस दर (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = cgstPercentInput,
                        onValueChange = { cgstPercentInput = it },
                        label = { Text("CGST दर (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = sgstPercentInput,
                        onValueChange = { sgstPercentInput = it },
                        label = { Text("SGST दर (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val newRates = BillingRates(
                                dailyWages = dailyWagesInput.toDoubleOrNull() ?: billingRates.dailyWages,
                                epfRatePercent = epfPercentInput.toDoubleOrNull() ?: billingRates.epfRatePercent,
                                esicAmount = esicAmountInput.toDoubleOrNull() ?: billingRates.esicAmount,
                                bonusRatePercent = bonusPercentInput.toDoubleOrNull() ?: billingRates.bonusRatePercent,
                                cgstRatePercent = cgstPercentInput.toDoubleOrNull() ?: billingRates.cgstRatePercent,
                                sgstRatePercent = sgstPercentInput.toDoubleOrNull() ?: billingRates.sgstRatePercent
                            )
                            onSaveBillingRates(newRates)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccessDark),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1.3f).testTag("save_billing_rates_btn")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("मानक दरें सहेजें", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { onResetBillingRates() },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("reset_billing_rates_btn")
                    ) {
                        Text("डिफ़ॉल्ट रीसेट", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // SECTION 3: CLOUD SYNC & ACCOUNT
        item {
            SettingsCard(title = "☁️ क्लाउड अकाउंट व सिंक्रोनाइज़ेशन") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (currentUserEmail != null) "लॉगिन खाता" else "गेस्ट मोड (लोकल स्टोरेज)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = if (currentUserEmail != null) EmeraldSuccessDark else AmberWarning
                        )
                        Text(
                            text = currentUserEmail ?: "डेटा इस डिवाइस के Room डेटाबेस में सुरक्षित है",
                            fontSize = 11.5.sp,
                            color = Slate600
                        )
                    }

                    Button(
                        onClick = onOpenAuthDialog,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (currentUserEmail != null) Slate800 else PrimaryIndigo
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("settings_auth_btn")
                    ) {
                        Text(
                            text = if (currentUserEmail != null) "खाता देखें" else "Login / खाता",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onManualSync,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryLight, contentColor = PrimaryDark),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("manual_sync_btn")
                ) {
                    Icon(
                        imageVector = if (isSyncing) Icons.Default.Sync else Icons.Default.CloudSync,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSyncing) "सिंक हो रहा है..." else "क्लाउड सिंक अभी करें (Sync Now)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { showRulesGuideModal = true },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = RoseDanger, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Firebase Rules गाइड (PERMISSION_DENIED ठीक करें)", color = RoseDanger, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                }
            }
        }

        // SECTION: LANGUAGE SETTINGS (भाषा चयन)
        item {
            SettingsCard(title = "🌐 भाषा चयन (Language Settings)") {
                Text(
                    text = "एप्लिकेशन की भाषा चुनें / Select interface language:",
                    fontSize = 11.5.sp,
                    color = Slate600
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val isHindi = com.example.util.LanguageManager.currentLanguage.collectAsState().value == com.example.util.AppLanguage.HINDI
                    Surface(
                        color = if (isHindi) PrimaryIndigo else Slate100,
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isHindi) PrimaryDark else Slate300),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { com.example.util.LanguageManager.setLanguage(com.example.util.AppLanguage.HINDI) }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(
                                text = "🇮🇳 हिन्दी (Hindi)",
                                color = if (isHindi) PureWhite else Slate800,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Surface(
                        color = if (!isHindi) PrimaryIndigo else Slate100,
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (!isHindi) PrimaryDark else Slate300),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { com.example.util.LanguageManager.setLanguage(com.example.util.AppLanguage.ENGLISH) }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(
                                text = "🇬🇧 English",
                                color = if (!isHindi) PureWhite else Slate800,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // SECTION 4: DATA BACKUP & RESTORE
        item {
            SettingsCard(title = "💾 डेटा बैकअप एवं रिस्टोर") {
                Button(
                    onClick = onExportCsv,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccessDark),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("settings_csv_export")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("बिल डेटा CSV / Excel में डाउनलोड करें", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onRestoreVehicles,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("settings_restore_vehicles")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFFB45309))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("4 मूल गाड़ियाँ रिस्टोर करें (Default Vehicles)", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFFB45309))
                }
            }
        }

        // App Information & Developer Attribution
        item {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "SMART BILL PRO",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = DarkNavy
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "विकसित: D-pesh Rathore (Version 1.0)",
                        color = PrimaryIndigo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "यह एप्लिकेशन CSPDCL के ठेकेदारों हेतु वाहन किराया, अतिरिक्त किलोमीटर, ड्राइवर सैलरी स्लिप, टैक्स इनवॉइस व आधिकारिक हिंदी कवरिंग पत्र के त्वरित व सटीक निर्माण हेतु निर्मित किया गया है।",
                        color = Slate600,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = DarkNavy
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}
