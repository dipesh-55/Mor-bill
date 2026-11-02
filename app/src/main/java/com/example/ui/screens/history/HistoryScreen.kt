package com.example.ui.screens.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Bill
import com.example.data.model.Vehicle
import com.example.ui.theme.*

@Composable
fun HistoryScreen(
    bills: List<Bill>,
    vehicles: List<Vehicle>,
    activeFilterVehicleId: String,
    searchQuery: String,
    selectedBillIds: Set<String>,
    onSelectFilter: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleSelectBill: (String) -> Unit,
    onSelectAllBills: (Boolean) -> Unit,
    onEditBill: (Bill) -> Unit,
    onDeleteBill: (String) -> Unit,
    onDeleteSelectedBills: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenPdfOptions: (Bill) -> Unit,
    onPrintBill: (Bill) -> Unit,
    onShareBill: (Bill) -> Unit,
    onBulkPrint: () -> Unit
) {
    var billToDeleteId by remember { mutableStateOf<String?>(null) }
    var showBulkDeleteConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header with CSV export
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "सहेजे गए बिल",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkNavy
                    )
                    Text(
                        text = "गाड़ी-वार अलग-अलग सूची (${bills.size} रिकॉर्ड्स)",
                        fontSize = 11.5.sp,
                        color = Slate500
                    )
                }

                Button(
                    onClick = onExportCsv,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccessDark),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("export_csv_btn")
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Excel/CSV", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Bulk Actions Toolbar (Animated)
        item {
            AnimatedVisibility(visible = selectedBillIds.isNotEmpty()) {
                Surface(
                    color = PrimaryLight,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC7D2FE)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${selectedBillIds.size} बिल चुने गए",
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark,
                            fontSize = 12.5.sp
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = onBulkPrint,
                                colors = ButtonDefaults.buttonColors(containerColor = SkyInfo),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("बल्क प्रिंट", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { showBulkDeleteConfirm = true },
                                colors = ButtonDefaults.buttonColors(containerColor = RoseDanger),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("डिलीट", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Vehicle Filter Pills Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // "ALL" Pill
                FilterPill(
                    label = "सभी गाड़ियाँ (${bills.size})",
                    isSelected = activeFilterVehicleId == "ALL",
                    onClick = { onSelectFilter("ALL") }
                )

                // Vehicles Pills
                vehicles.forEach { v ->
                    val count = bills.count { it.vehicleId == v.id }
                    val shortNo = v.vehicleNo.split(",").firstOrNull()?.trim() ?: v.vehicleNo
                    val ownerShort = v.ownerName.split(" ").firstOrNull() ?: v.ownerName
                    FilterPill(
                        label = "$shortNo ($ownerShort) [$count]",
                        isSelected = activeFilterVehicleId == v.id,
                        onClick = { onSelectFilter(v.id) }
                    )
                }
            }
        }

        // Search Bar & Select All Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("खोजें (गाड़ी नं., महीना, Ref No...)", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).testTag("history_search_input")
                )

                if (bills.isNotEmpty()) {
                    val allSelected = selectedBillIds.size == bills.size
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectAllBills(!allSelected) }
                            .padding(4.dp)
                    ) {
                        Checkbox(
                            checked = allSelected,
                            onCheckedChange = { onSelectAllBills(it) },
                            modifier = Modifier.size(28.dp)
                        )
                        Text("सभी", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Slate700)
                    }
                }
            }
        }

        // History Bill Items
        if (bills.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "इस फिल्टर के तहत कोई बिल नहीं मिला",
                            color = Slate400,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(bills, key = { it.id }) { bill ->
                HistoryBillCard(
                    bill = bill,
                    isSelected = selectedBillIds.contains(bill.id),
                    onToggleSelect = { onToggleSelectBill(bill.id) },
                    onEdit = { onEditBill(bill) },
                    onDelete = { billToDeleteId = bill.id },
                    onOpenPdfOptions = { onOpenPdfOptions(bill) },
                    onPrint = { onPrintBill(bill) },
                    onShare = { onShareBill(bill) }
                )
            }
        }
    }

    // Single Delete Confirmation Dialog
    if (billToDeleteId != null) {
        AlertDialog(
            onDismissRequest = { billToDeleteId = null },
            title = { Text("बिल हटाएं", fontWeight = FontWeight.Bold) },
            text = { Text("क्या आप वाकई इस बिल को हमेशा के लिए हटाना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        billToDeleteId?.let { onDeleteBill(it) }
                        billToDeleteId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseDanger)
                ) {
                    Text("हटाएं")
                }
            },
            dismissButton = {
                TextButton(onClick = { billToDeleteId = null }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    // Bulk Delete Confirmation Dialog
    if (showBulkDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showBulkDeleteConfirm = false },
            title = { Text("चयनित बिल हटाएं", fontWeight = FontWeight.Bold) },
            text = { Text("क्या आप चयनित ${selectedBillIds.size} बिलों को हटाना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSelectedBills()
                        showBulkDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseDanger)
                ) {
                    Text("सभी हटाएं")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBulkDeleteConfirm = false }) {
                    Text("रद्द करें")
                }
            }
        )
    }
}

@Composable
private fun FilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (isSelected) DarkNavy else PureWhite,
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) DarkNavy else Slate300),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            color = if (isSelected) PureWhite else Slate600,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun HistoryBillCard(
    bill: Bill,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenPdfOptions: () -> Unit,
    onPrint: () -> Unit,
    onShare: () -> Unit
) {
    val vehicleNoText = bill.vehicle.vehicleNo
    val plateNumber = vehicleNoText.split(",").firstOrNull()?.trim() ?: vehicleNoText
    val vehicleType = vehicleNoText.substringAfter(",", "").trim()

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(
            if (isSelected) 1.5.dp else 1.dp,
            if (isSelected) PrimaryIndigo else Slate200
        ),
        shadowElevation = if (isSelected) 2.dp else 0.5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Line 1: Checkbox + Vehicle Registration + Month Badge (Left) AND Grand Total (Right, guaranteed full width!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggleSelect() },
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))

                // Left Section: Badges (flexibly occupies remaining space, never crushes the total)
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Registration Plate Badge
                    Surface(
                        color = Slate100,
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate300)
                    ) {
                        Text(
                            text = plateNumber,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = DarkNavy,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }

                    // Month & Year Badge
                    Surface(
                        color = PrimaryLight,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${bill.billMonth} ${bill.billYear}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = PrimaryDark,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Right Section: Grand Total Badge (Always full width, crystal clear, never wraps vertically)
                Surface(
                    color = Color(0xFFDCFCE7),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC)),
                    modifier = Modifier.wrapContentWidth(Alignment.End)
                ) {
                    Text(
                        text = "₹${String.format(java.util.Locale.ENGLISH, "%,.2f", bill.grandTotal)}",
                        color = Color(0xFF15803D),
                        fontWeight = FontWeight.Black,
                        fontSize = 13.5.sp,
                        softWrap = false,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(7.dp))

            // Line 2: Owner name + Vehicle Model / Subtitle + Ref #
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildString {
                        append(bill.vehicle.ownerName)
                        if (vehicleType.isNotBlank()) {
                            append(" • ")
                            append(vehicleType)
                        }
                    },
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = Slate700,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                Surface(
                    color = Slate100,
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(0.8.dp, Slate200)
                ) {
                    Text(
                        text = "Ref #${bill.refNo}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        color = Slate600,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Line 3: Running KM details + Date/Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "रन: ${bill.totalRun.toInt()} KM (${bill.openingKm.toInt()} → ${bill.closingKm.toInt()})${if (bill.extraRun > 0) " • +${bill.extraRun.toInt()} KM अतिरिक्त" else ""}",
                    fontSize = 11.sp,
                    color = Slate500,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                if (bill.savedAt.isNotBlank()) {
                    Text(
                        text = bill.savedAt,
                        fontSize = 10.sp,
                        color = Slate400,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(9.dp))
            HorizontalDivider(color = Slate200, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Line 4: Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // PDF / Print Action Button
                FilledTonalButton(
                    onClick = onOpenPdfOptions,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = PrimaryLight,
                        contentColor = PrimaryDark
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1.1f).height(36.dp)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF / प्रिंट", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }

                // Edit Button
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AmberWarning),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB45309)),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.weight(0.9f).height(36.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("संशोधन", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }

                // WhatsApp Share Button
                Surface(
                    color = Color(0xFFDCFCE7),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC)),
                    modifier = Modifier
                        .height(36.dp)
                        .clickable { onShare() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color(0xFF16A34A), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("शेयर", color = Color(0xFF16A34A), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Delete Button
                Surface(
                    color = Color(0xFFFFE4E6),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECDD3)),
                    modifier = Modifier
                        .size(36.dp)
                        .clickable { onDelete() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseDanger, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
    }
}
