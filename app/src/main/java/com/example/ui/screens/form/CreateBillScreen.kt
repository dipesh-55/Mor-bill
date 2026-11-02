package com.example.ui.screens.form

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Bill
import com.example.ui.components.MetricCard
import com.example.ui.theme.*

@Composable
fun CreateBillScreen(
    bill: Bill,
    editingBillId: String?,
    onUpdateBill: ((Bill) -> Bill) -> Unit,
    onCloneToNextMonth: () -> Unit,
    onSaveBill: () -> Unit,
    onCancelEdit: () -> Unit
) {
    val months = listOf(
        "JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE",
        "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER"
    )
    val currentCalYear = remember { java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) }
    // Generate dynamic year list up to 2050 (or current year + 25), with any custom year included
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
    val payModes = listOf("CASH", "BANK TRANSFER", "CHEQUE")

    var monthMenuOpen by remember { mutableStateOf(false) }
    var yearMenuOpen by remember { mutableStateOf(false) }
    var payModeMenuOpen by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Smart Clone Banner
        item {
            Surface(
                color = PrimaryLight,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC7D2FE)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.Bolt,
                            contentDescription = null,
                            tint = PrimaryDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "स्मार्ट एक्शन: अगले महीने का नया बिल (तारीख + KM ऑटो-अपडेट)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark,
                            lineHeight = 15.sp
                        )
                    }
                    Button(
                        onClick = onCloneToNextMonth,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("clone_next_month_button")
                    ) {
                        Icon(Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Quick Clone", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Edit Mode Warning Banner
        if (editingBillId != null) {
            item {
                Surface(
                    color = AmberWarningLight,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AmberWarning),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "संशोधन मोड (Edit Mode Active)",
                                color = Color(0xFFB45309),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        TextButton(onClick = onCancelEdit) {
                            Text("रद्द करें", color = RoseDanger, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                        }
                    }
                }
            }
        }

        // Live Calculation KPI Summary Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricCard(
                        label = "कुल रन (Total KM)",
                        value = "${bill.totalRun.toInt()} KM",
                        icon = Icons.Default.Route,
                        iconBgColor = PrimaryLight,
                        iconColor = PrimaryIndigo,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "एक्स्ट्रा रन (Extra KM)",
                        value = "${bill.extraRun.toInt()} KM",
                        icon = Icons.Default.Speed,
                        iconBgColor = SkyInfoLight,
                        iconColor = SkyInfo,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricCard(
                        label = "एक्स्ट्रा चार्ज",
                        value = "₹${String.format("%.2f", bill.extraAmount)}",
                        icon = Icons.Default.CurrencyRupee,
                        iconBgColor = AmberWarningLight,
                        iconColor = AmberWarning,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "ग्रैंड टोटल",
                        value = "₹${String.format("%.2f", bill.grandTotal)}",
                        icon = Icons.Default.AccountBalanceWallet,
                        iconBgColor = EmeraldSuccessLight,
                        iconColor = EmeraldSuccessDark,
                        valueColor = EmeraldSuccessDark,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // In Words Banner
        item {
            Surface(
                color = EmeraldSuccessLight,
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBBF7D0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "शब्दों में: ",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF166534),
                        fontSize = 11.5.sp
                    )
                    Text(
                        text = bill.inWords,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldSuccessDark,
                        fontSize = 11.5.sp
                    )
                }
            }
        }

        // SECTION 1: बिल व अवधि विवरण
        item {
            FormSectionCard(
                title = "1. बिल व अवधि विवरण",
                badgeText = bill.vehicle.displayShortName
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Month Dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = bill.billMonth,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("महीना") },
                            trailingIcon = {
                                IconButton(onClick = { monthMenuOpen = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().clickable { monthMenuOpen = true }
                        )
                        DropdownMenu(expanded = monthMenuOpen, onDismissRequest = { monthMenuOpen = false }) {
                            months.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m) },
                                    onClick = {
                                        onUpdateBill { it.copy(billMonth = m) }
                                        monthMenuOpen = false
                                    }
                                )
                            }
                        }
                    }

                    // Year Selector (Both direct number typing for any year AND dropdown menu up to 2050+)
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = bill.billYear,
                            onValueChange = { str ->
                                val digitsOnly = str.filter { it.isDigit() }
                                if (digitsOnly.length <= 4) {
                                    onUpdateBill { it.copy(billYear = digitsOnly) }
                                }
                            },
                            label = { Text("साल (Year)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            trailingIcon = {
                                IconButton(onClick = { yearMenuOpen = !yearMenuOpen }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = "साल चुनें")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("year_input_field")
                        )
                        DropdownMenu(
                            expanded = yearMenuOpen,
                            onDismissRequest = { yearMenuOpen = false },
                            modifier = Modifier.heightIn(max = 280.dp)
                        ) {
                            years.forEach { y ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = y,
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

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = bill.refNo,
                        onValueChange = { str -> onUpdateBill { it.copy(refNo = str) } },
                        label = { Text("रेफरेंस नं. (Ref No)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bill.billDate,
                        onValueChange = { str -> onUpdateBill { it.copy(billDate = str) } },
                        label = { Text("बिल की तारीख (DD/MM/YYYY)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                var showFullPrefixEditor by remember { mutableStateOf(false) }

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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1.5f)) {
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
                            label = { Text("आर्डर नं. (केवल नंबर लिखें)") },
                            prefix = {
                                Text(
                                    text = "...ORD/",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PrimaryIndigo,
                                    fontSize = 12.5.sp
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { showFullPrefixEditor = !showFullPrefixEditor }) {
                                    Icon(
                                        imageVector = if (showFullPrefixEditor) Icons.Default.Check else Icons.Default.Edit,
                                        contentDescription = "Edit Full Prefix",
                                        tint = Slate600,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("order_number_numeric_input")
                        )

                        Text(
                            text = "पूर्ण: ${bill.orderNo}",
                            fontSize = 10.sp,
                            color = Slate500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                        )
                    }

                    OutlinedTextField(
                        value = bill.orderDate,
                        onValueChange = { str -> onUpdateBill { it.copy(orderDate = str) } },
                        label = { Text("आर्डर तारीख") },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (showFullPrefixEditor) {
                    OutlinedTextField(
                        value = bill.orderNo,
                        onValueChange = { str -> onUpdateBill { it.copy(orderNo = str) } },
                        label = { Text("पूर्ण आर्डर प्रिफिक्स व नंबर (Full String)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = bill.uoNo,
                        onValueChange = { str -> onUpdateBill { it.copy(uoNo = str) } },
                        label = { Text("U.O. नंबर") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bill.uoDate,
                        onValueChange = { str -> onUpdateBill { it.copy(uoDate = str) } },
                        label = { Text("U.O. तारीख") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = bill.receiverName,
                    onValueChange = { str -> onUpdateBill { it.copy(receiverName = str) } },
                    label = { Text("रिसीवर का नाम (Billed To Name)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = bill.subDivisionName,
                    onValueChange = { str -> onUpdateBill { it.copy(subDivisionName = str) } },
                    label = { Text("उपसंभाग / स्थान (Covering Sub-Division)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // SECTION 2: किलोमीटर रीडिंग व लॉगबुक जानकारी
        item {
            FormSectionCard(title = "2. किलोमीटर रीडिंग व लॉगबुक जानकारी") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = bill.openingDate,
                        onValueChange = { str -> onUpdateBill { it.copy(openingDate = str) } },
                        label = { Text("ओपनिंग तारीख") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = if (bill.openingKm == 0.0) "" else bill.openingKm.toLong().toString(),
                        onValueChange = { str ->
                            val km = str.toDoubleOrNull() ?: 0.0
                            onUpdateBill { it.copy(openingKm = km) }
                        },
                        label = { Text("ओपनिंग KM") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = bill.closingDate,
                        onValueChange = { str -> onUpdateBill { it.copy(closingDate = str) } },
                        label = { Text("क्लोजिंग तारीख") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = if (bill.closingKm == 0.0) "" else bill.closingKm.toLong().toString(),
                        onValueChange = { str ->
                            val km = str.toDoubleOrNull() ?: 0.0
                            onUpdateBill { it.copy(closingKm = km) }
                        },
                        label = { Text("क्लोजिंग KM") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = bill.logbookVol,
                        onValueChange = { str -> onUpdateBill { it.copy(logbookVol = str) } },
                        label = { Text("लॉगबुक Vol") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bill.logbookPageFrom,
                        onValueChange = { str -> onUpdateBill { it.copy(logbookPageFrom = str) } },
                        label = { Text("पेज From") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bill.logbookPageTo,
                        onValueChange = { str -> onUpdateBill { it.copy(logbookPageTo = str) } },
                        label = { Text("पेज To") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // SECTION 3: ड्राइवर सैलरी स्लिप विवरण (if driverCount > 0)
        if (bill.vehicle.driverCount > 0) {
            item {
                val count = bill.vehicle.driverCount
                val additional = maxOf(0, count - 1)
                FormSectionCard(
                    title = "3. ड्राइवर सैलरी स्लिप विवरण",
                    badgeText = "$count ड्राइवर ($additional अतिरिक्त B*$additional)"
                ) {
                    if (count >= 1) {
                        OutlinedTextField(
                            value = bill.driver1Name,
                            onValueChange = { str -> onUpdateBill { it.copy(driver1Name = str) } },
                            label = { Text("ड्राइवर 1 का नाम") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    if (count >= 2) {
                        OutlinedTextField(
                            value = bill.driver2Name,
                            onValueChange = { str -> onUpdateBill { it.copy(driver2Name = str) } },
                            label = { Text("ड्राइवर 2 का नाम") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    if (count >= 3) {
                        OutlinedTextField(
                            value = bill.driver3Name,
                            onValueChange = { str -> onUpdateBill { it.copy(driver3Name = str) } },
                            label = { Text("ड्राइवर 3 का नाम") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = bill.salaryPayDate,
                            onValueChange = { str -> onUpdateBill { it.copy(salaryPayDate = str) } },
                            label = { Text("सैलरी भुगतान तारीख") },
                            modifier = Modifier.weight(1.2f)
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = bill.salaryPayMode,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("भुगतान तरीका") },
                                trailingIcon = {
                                    IconButton(onClick = { payModeMenuOpen = true }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().clickable { payModeMenuOpen = true }
                            )
                            DropdownMenu(expanded = payModeMenuOpen, onDismissRequest = { payModeMenuOpen = false }) {
                                payModes.forEach { mode ->
                                    DropdownMenuItem(
                                        text = { Text(mode) },
                                        onClick = {
                                            onUpdateBill { it.copy(salaryPayMode = mode) }
                                            payModeMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // SECTION 4: हिंदी कवरिंग पत्र विवरण
        item {
            FormSectionCard(title = "4. हिंदी कवरिंग पत्र विवरण") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = bill.includeCovering,
                        onCheckedChange = { checked -> onUpdateBill { it.copy(includeCovering = checked) } }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "शामिल करें: हिंदी कवरिंग पत्र (Covering Letter)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Slate800
                        )
                        Text(
                            text = "अनचेक करने पर बिल सेट में कवरिंग पत्र नहीं जुड़ेगा",
                            fontSize = 11.sp,
                            color = Slate500
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = bill.coveringPeriodText,
                    onValueChange = { str -> onUpdateBill { it.copy(coveringPeriodText = str) } },
                    label = { Text("कवरिंग पत्र अवधि पाठ (Manual Covering Period)") },
                    placeholder = { Text("जैसे: 22/01/2026 से 21/04/2026") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // SECTION 5: टैक्स इनवॉइस विवरण
        item {
            FormSectionCard(title = "5. टैक्स इनवॉइस विवरण") {
                OutlinedTextField(
                    value = bill.itemDescription,
                    onValueChange = { str -> onUpdateBill { it.copy(itemDescription = str) } },
                    label = { Text("टैक्स इनवॉइस विवरण (Item Description on Tax Invoice)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Save Bill Main Button
        item {
            Button(
                onClick = onSaveBill,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_bill_button")
            ) {
                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (editingBillId != null) "बिल अपडेट करें (Update Bill)" else "यह बिल सहेजें (Save Bill)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun FormSectionCard(
    title: String,
    badgeText: String? = null,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = DarkNavy
                )
                if (badgeText != null) {
                    Surface(
                        color = PrimaryLight,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}
