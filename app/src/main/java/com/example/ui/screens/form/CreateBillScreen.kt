package com.example.ui.screens.form

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Bill
import com.example.data.model.Vehicle
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun CreateBillScreen(
    bill: Bill,
    vehicles: List<Vehicle> = emptyList(),
    bills: List<Bill> = emptyList(),
    editingBillId: String?,
    onSelectVehicle: (String) -> Unit = {},
    onUpdateBill: ((Bill) -> Bill) -> Unit,
    onCloneToNextMonth: () -> Unit,
    onSaveBill: () -> Unit,
    onCancelEdit: () -> Unit,
    onPreviewPdf: (Bill) -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    val months = listOf(
        "JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE",
        "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER"
    )
    val currentCalYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    val years = remember(currentCalYear, bill.billYear) {
        val minYear = 2020
        val maxYear = maxOf(2050, currentCalYear + 25)
        val list = (minYear..maxYear).map { it.toString() }.toMutableList()
        val custom = bill.billYear.trim()
        if (custom.isNotBlank() && !list.contains(custom) && custom.toIntOrNull() != null) {
            list.add(custom)
            list.sortBy { it.toIntOrNull() ?: 0 }
        }
        list
    }

    var monthMenuOpen by remember { mutableStateOf(false) }
    var yearMenuOpen by remember { mutableStateOf(false) }
    var showFullPrefixEditor by remember { mutableStateOf(false) }

    // Find the latest bill for this vehicle to easily auto-fill opening KM
    val previousBillForVehicle = remember(bills, bill.vehicleId, bill.id) {
        bills.filter { it.vehicleId == bill.vehicleId && it.id != bill.id }
            .maxByOrNull { it.createdAt }
    }

    // Extract ORD/ prefix and number
    val (orderPrefix, orderNumberOnly) = remember(bill.orderNo) {
        val ordIdx = bill.orderNo.indexOf("ORD/", ignoreCase = true)
        if (ordIdx != -1) {
            Pair(bill.orderNo.substring(0, ordIdx + 4), bill.orderNo.substring(ordIdx + 4))
        } else {
            val lastSlash = bill.orderNo.lastIndexOf('/')
            if (lastSlash != -1 && lastSlash < bill.orderNo.length - 1) {
                Pair(bill.orderNo.substring(0, lastSlash + 1), bill.orderNo.substring(lastSlash + 1))
            } else {
                Pair("EE/O&M/SKT/PUR/VEHICLE/HIRE/ORD/", bill.orderNo)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 12.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. VEHICLE SELECTOR CHIP ROW (Compact, no giant containers)
            if (vehicles.isNotEmpty() && editingBillId == null) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "गाड़ी:",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate600
                        )
                        vehicles.forEach { v ->
                            val isSelected = v.id == bill.vehicleId
                            Surface(
                                color = if (isSelected) PrimaryIndigo else Slate100,
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) PrimaryDark else Slate300
                                ),
                                modifier = Modifier
                                    .clickable { onSelectVehicle(v.id) }
                                    .testTag("vehicle_chip_${v.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = v.vehicleNo,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = if (isSelected) PureWhite else DarkNavy
                                    )
                                    val shortOwner = if (v.id == "v4") "M. Rathore" else v.ownerName.split(" ").firstOrNull() ?: ""
                                    if (shortOwner.isNotBlank()) {
                                        Text(
                                            text = " ($shortOwner)",
                                            fontSize = 10.sp,
                                            color = if (isSelected) Color(0xFFE0E7FF) else Slate500
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Edit Mode Alert Banner (if editing)
            if (editingBillId != null) {
                item {
                    Surface(
                        color = AmberWarningLight,
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AmberWarning),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "संशोधन मोड (Editing Bill #${bill.refNo})",
                                color = Color(0xFFB45309),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            )
                            TextButton(
                                onClick = onCancelEdit,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("रद्द करें", color = RoseDanger, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // 2. SLIM LIVE SUMMARY STRIP (Replaces the 4 giant MetricCards & giant icons!)
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "कुल रन: ${bill.totalRun.toInt()} KM",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryIndigo
                        )
                        if (bill.extraRun > 0) {
                            Text(
                                text = "अतिरिक्त: ${bill.extraRun.toInt()} KM (₹${String.format(Locale.ENGLISH, "%.0f", bill.extraAmount)})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AmberWarning
                            )
                        }
                        Text(
                            text = "देय: ₹${String.format(Locale.ENGLISH, "%.2f", bill.grandTotal)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldSuccessDark
                        )
                    }
                }
            }

            // 3. CARD 1: बिल, महीना व आर्डर विवरण (Month, Dates & Order)
            item {
                FormCompactCard(
                    title = "1. बिल व आर्डर विवरण",
                    badgeText = bill.vehicle.displayShortName
                ) {
                    // Month & Year Selector + Inline Presets
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Month Dropdown
                        Box(modifier = Modifier.weight(1.1f)) {
                            OutlinedTextField(
                                value = bill.billMonth,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("माह", fontSize = 11.sp) },
                                trailingIcon = {
                                    IconButton(onClick = { monthMenuOpen = true }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(20.dp))
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().clickable { monthMenuOpen = true }
                            )
                            DropdownMenu(expanded = monthMenuOpen, onDismissRequest = { monthMenuOpen = false }) {
                                months.forEach { m ->
                                    DropdownMenuItem(
                                        text = { Text(m, fontSize = 12.sp) },
                                        onClick = {
                                            onUpdateBill { it.copy(billMonth = m) }
                                            monthMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }

                        // Year Selector
                        Box(modifier = Modifier.weight(0.9f)) {
                            OutlinedTextField(
                                value = bill.billYear,
                                onValueChange = { str ->
                                    val digitsOnly = str.filter { it.isDigit() }
                                    if (digitsOnly.length <= 4) {
                                        onUpdateBill { it.copy(billYear = digitsOnly) }
                                    }
                                },
                                label = { Text("साल", fontSize = 11.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next
                                ),
                                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                                trailingIcon = {
                                    IconButton(onClick = { yearMenuOpen = !yearMenuOpen }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = "साल चुनें", modifier = Modifier.size(20.dp))
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("year_input_field")
                            )
                            DropdownMenu(
                                expanded = yearMenuOpen,
                                onDismissRequest = { yearMenuOpen = false },
                                modifier = Modifier.heightIn(max = 260.dp)
                            ) {
                                years.forEach { y ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = y,
                                                fontSize = 12.sp,
                                                fontWeight = if (y == bill.billYear) FontWeight.Bold else FontWeight.Normal,
                                                color = if (y == bill.billYear) MaterialTheme.colorScheme.primary else Color.Unspecified
                                            )
                                        },
                                        onClick = {
                                            onUpdateBill { it.copy(billYear = y) }
                                            yearMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Quick Month Preset Pills in a single compact row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = PrimaryLight,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    val (m, y, oD, cD) = calculateMonthDates(0)
                                    onUpdateBill {
                                        it.copy(
                                            billMonth = m,
                                            billYear = y,
                                            openingDate = oD,
                                            closingDate = cD,
                                            billDate = cD,
                                            salaryPayDate = cD
                                        )
                                    }
                                }
                        ) {
                            Text(
                                text = "चालू माह",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDark,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }

                        Surface(
                            color = SkyInfoLight,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    val (m, y, oD, cD) = calculateMonthDates(-1)
                                    val billDt = calculateNextDay(cD)
                                    onUpdateBill {
                                        it.copy(
                                            billMonth = m,
                                            billYear = y,
                                            openingDate = oD,
                                            closingDate = cD,
                                            billDate = billDt,
                                            salaryPayDate = billDt
                                        )
                                    }
                                }
                        ) {
                            Text(
                                text = "पिछला माह",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkNavy,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }

                        Surface(
                            color = EmeraldSuccessLight,
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .clickable { onCloneToNextMonth() }
                                .testTag("clone_next_month_button")
                        ) {
                            Text(
                                text = "अगला माह क्लोन",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldSuccessDark,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Row: Ref No | Bill Date
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = bill.refNo,
                            onValueChange = { str -> onUpdateBill { it.copy(refNo = str) } },
                            label = { Text("रेफरेंस नं. (Ref)", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Right) }),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bill.billDate,
                            onValueChange = { str -> onUpdateBill { it.copy(billDate = str) } },
                            label = { Text("बिल तारीख", fontSize = 11.sp) },
                            trailingIcon = {
                                IconButton(onClick = {
                                    val today = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                                    onUpdateBill { it.copy(billDate = today) }
                                }) {
                                    Icon(Icons.Default.Today, contentDescription = "आज", tint = PrimaryIndigo, modifier = Modifier.size(16.dp))
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Row: Order No (only enter number) | Order Date
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = orderNumberOnly,
                            onValueChange = { input ->
                                val cleanNumber = if (input.contains("ORD/", ignoreCase = true)) {
                                    input.substringAfterLast("ORD/", "").trim()
                                } else if (input.contains('/')) {
                                    input.substringAfterLast('/').trim()
                                } else {
                                    input.trim()
                                }
                                onUpdateBill { it.copy(orderNo = orderPrefix + cleanNumber) }
                            },
                            label = { Text("आर्डर नं.", fontSize = 11.sp) },
                            prefix = {
                                Text(
                                    text = "...ORD/",
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryIndigo,
                                    fontSize = 11.sp
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { showFullPrefixEditor = !showFullPrefixEditor }) {
                                    Icon(
                                        imageVector = if (showFullPrefixEditor) Icons.Default.Check else Icons.Default.Edit,
                                        contentDescription = "Edit Full Prefix",
                                        tint = Slate600,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("order_number_numeric_input")
                        )

                        OutlinedTextField(
                            value = bill.orderDate,
                            onValueChange = { str -> onUpdateBill { it.copy(orderDate = str) } },
                            label = { Text("आर्डर तारीख", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (showFullPrefixEditor) {
                        OutlinedTextField(
                            value = bill.orderNo,
                            onValueChange = { str -> onUpdateBill { it.copy(orderNo = str) } },
                            label = { Text("पूर्ण आर्डर प्रिफिक्स व नंबर", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Row: U.O. No | U.O. Date
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = bill.uoNo,
                            onValueChange = { str -> onUpdateBill { it.copy(uoNo = str) } },
                            label = { Text("U.O. नंबर", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bill.uoDate,
                            onValueChange = { str -> onUpdateBill { it.copy(uoDate = str) } },
                            label = { Text("U.O. तारीख", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Row: Receiver (Billed To) | Sub-Division
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = bill.receiverName,
                            onValueChange = { str -> onUpdateBill { it.copy(receiverName = str) } },
                            label = { Text("रिसीवर का नाम (Billed To)", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bill.subDivisionName,
                            onValueChange = { str -> onUpdateBill { it.copy(subDivisionName = str) } },
                            label = { Text("उपसंभाग / स्थान", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 4. CARD 2: किलोमीटर रीडिंग व आसान कैलकुलेटर (KM Reading & Logbook)
            item {
                FormCompactCard(title = "2. किलोमीटर रीडिंग व लॉगबुक") {
                    // Previous KM quick auto-fill chip
                    if (previousBillForVehicle != null && previousBillForVehicle.closingKm > 0) {
                        Surface(
                            color = SkyInfoLight,
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBAE6FD)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val lastKm = previousBillForVehicle.closingKm
                                    onUpdateBill { it.copy(openingKm = lastKm) }
                                }
                                .padding(bottom = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "पिछला क्लोजिंग KM: ${previousBillForVehicle.closingKm.toInt()} KM (${previousBillForVehicle.billMonth})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkNavy
                                )
                                Text(
                                    text = "ओपनिंग में लें ➔",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SkyInfo
                                )
                            }
                        }
                    }

                    // Opening Date & Opening KM
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = bill.openingDate,
                            onValueChange = { str -> onUpdateBill { it.copy(openingDate = str) } },
                            label = { Text("ओपनिंग तारीख", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = if (bill.openingKm == 0.0) "" else bill.openingKm.toLong().toString(),
                            onValueChange = { str ->
                                val km = str.toDoubleOrNull() ?: 0.0
                                onUpdateBill { it.copy(openingKm = km) }
                            },
                            label = { Text("ओपनिंग KM", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Closing Date & Closing KM
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = bill.closingDate,
                            onValueChange = { str -> onUpdateBill { it.copy(closingDate = str) } },
                            label = { Text("क्लोजिंग तारीख", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = if (bill.closingKm == 0.0) "" else bill.closingKm.toLong().toString(),
                            onValueChange = { str ->
                                val km = str.toDoubleOrNull() ?: 0.0
                                onUpdateBill { it.copy(closingKm = km) }
                            },
                            label = { Text("क्लोजिंग KM", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Quick KM Add Presets in a single line
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "रन जोड़ें:",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate600
                        )
                        listOf(2000, 2200, 2500, 3000).forEach { kmAdd ->
                            Surface(
                                color = Slate100,
                                shape = RoundedCornerShape(6.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Slate300),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        val newClosing = bill.openingKm + kmAdd
                                        onUpdateBill { it.copy(closingKm = newClosing) }
                                    }
                            ) {
                                Text(
                                    text = "+$kmAdd",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryIndigo,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Logbook details (Vol, Page From, Page To in 1 single 3-column row)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = bill.logbookVol,
                            onValueChange = { str -> onUpdateBill { it.copy(logbookVol = str) } },
                            label = { Text("लॉगबुक Vol", fontSize = 10.5.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bill.logbookPageFrom,
                            onValueChange = { str -> onUpdateBill { it.copy(logbookPageFrom = str) } },
                            label = { Text("पेज From", fontSize = 10.5.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bill.logbookPageTo,
                            onValueChange = { str -> onUpdateBill { it.copy(logbookPageTo = str) } },
                            label = { Text("पेज To", fontSize = 10.5.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 5. CARD 3: ड्राइवर, कवरिंग पत्र व टैक्स इनवॉइस विवरण (Compact combined)
            item {
                FormCompactCard(
                    title = "3. ड्राइवर व बिल विवरण",
                    badgeText = if (bill.vehicle.driverCount > 0) "${bill.vehicle.driverCount} ड्राइवर" else null
                ) {
                    val count = bill.vehicle.driverCount
                    if (count > 0) {
                        if (count == 1) {
                            OutlinedTextField(
                                value = bill.driver1Name,
                                onValueChange = { str -> onUpdateBill { it.copy(driver1Name = str) } },
                                label = { Text("ड्राइवर का नाम", fontSize = 11.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = bill.driver1Name,
                                    onValueChange = { str -> onUpdateBill { it.copy(driver1Name = str) } },
                                    label = { Text("ड्राइवर 1", fontSize = 11.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = bill.driver2Name,
                                    onValueChange = { str -> onUpdateBill { it.copy(driver2Name = str) } },
                                    label = { Text("ड्राइवर 2", fontSize = 11.sp) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Pay Date & Pay Mode Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = bill.salaryPayDate,
                                onValueChange = { str -> onUpdateBill { it.copy(salaryPayDate = str) } },
                                label = { Text("भुगतान तारीख", fontSize = 11.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                modifier = Modifier.weight(1.1f)
                            )

                            // Pay Mode Chips
                            Row(
                                modifier = Modifier.weight(1.3f),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("CASH", "BANK", "CHEQUE").forEach { mode ->
                                    val fullMode = if (mode == "BANK") "BANK TRANSFER" else mode
                                    val isSel = bill.salaryPayMode.contains(mode, ignoreCase = true)
                                    Surface(
                                        color = if (isSel) PrimaryIndigo else Slate100,
                                        shape = RoundedCornerShape(6.dp),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            if (isSel) PrimaryDark else Slate300
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onUpdateBill { it.copy(salaryPayMode = fullMode) } }
                                    ) {
                                        Text(
                                            text = mode,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSel) PureWhite else Slate800,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Covering Letter Toggle & Period in a single row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { onUpdateBill { it.copy(includeCovering = !it.includeCovering) } }
                        ) {
                            Checkbox(
                                checked = bill.includeCovering,
                                onCheckedChange = { checked -> onUpdateBill { it.copy(includeCovering = checked) } },
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "कवरिंग पत्र",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                color = Slate800
                            )
                        }

                        OutlinedTextField(
                            value = bill.coveringPeriodText,
                            onValueChange = { str -> onUpdateBill { it.copy(coveringPeriodText = str) } },
                            label = { Text("कवरिंग अवधि (Covering Period)", fontSize = 10.5.sp) },
                            placeholder = { Text("जैसे: 22/01/2026 से 21/04/2026", fontSize = 10.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Item Description
                    OutlinedTextField(
                        value = bill.itemDescription,
                        onValueChange = { str -> onUpdateBill { it.copy(itemDescription = str) } },
                        label = { Text("टैक्स इनवॉइस विवरण (Item Description)", fontSize = 11.sp) },
                        minLines = 1,
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // FLOATING STICKY BOTTOM ACTION BAR (Total + In Words + Preview & Save)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate200)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "देय: ",
                            fontSize = 11.sp,
                            color = Slate600,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "₹${String.format(Locale.ENGLISH, "%.2f", bill.grandTotal)}",
                            fontSize = 16.sp,
                            color = EmeraldSuccessDark,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    if (bill.inWords.isNotBlank()) {
                        Text(
                            text = bill.inWords,
                            fontSize = 10.sp,
                            color = Slate500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Preview PDF Button
                    OutlinedButton(
                        onClick = { onPreviewPdf(bill) },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryIndigo),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, tint = PrimaryIndigo, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("प्रिव्यू", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = PrimaryIndigo)
                    }

                    // Save Bill Button
                    Button(
                        onClick = onSaveBill,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(38.dp).testTag("save_bill_button")
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (editingBillId != null) "अपडेट करें" else "सहेजें",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// Helper to calculate start & end dates of relative month
private fun calculateMonthDates(monthOffset: Int): Array<String> {
    val cal = Calendar.getInstance()
    cal.add(Calendar.MONTH, monthOffset)
    val monthName = SimpleDateFormat("MMMM", Locale.ENGLISH).format(cal.time).uppercase()
    val yearStr = cal.get(Calendar.YEAR).toString()

    cal.set(Calendar.DAY_OF_MONTH, 1)
    val openingDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.time)

    val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    cal.set(Calendar.DAY_OF_MONTH, maxDay)
    val closingDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.time)

    return arrayOf(monthName, yearStr, openingDate, closingDate)
}

// Helper to calculate the next day
private fun calculateNextDay(dateStr: String): String {
    return try {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val date = sdf.parse(dateStr) ?: return dateStr
        val cal = Calendar.getInstance()
        cal.time = date
        cal.add(Calendar.DAY_OF_MONTH, 1)
        sdf.format(cal.time)
    } catch (_: Exception) {
        dateStr
    }
}

@Composable
private fun FormCompactCard(
    title: String,
    badgeText: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
        shadowElevation = 0.5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = DarkNavy
                )
                if (badgeText != null) {
                    Surface(
                        color = PrimaryLight,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            content()
        }
    }
}
