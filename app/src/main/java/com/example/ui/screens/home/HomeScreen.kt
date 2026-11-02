package com.example.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Bill
import com.example.data.model.Vehicle
import com.example.ui.components.MetricCard
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    vehicles: List<Vehicle>,
    bills: List<Bill>,
    activeVehicleId: String,
    onNavigateToCreateBill: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToVehicles: () -> Unit,
    onOpenReports: () -> Unit,
    onPreviewBill: (Bill) -> Unit,
    onShareBill: (Bill) -> Unit,
    onPrintBill: (Bill) -> Unit
) {
    val totalBilledAmount = bills.sumOf { it.grandTotal }
    val latestBill = bills.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Card
        item {
            Surface(
                color = DarkNavy,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "डैशबोर्ड अवलोकन",
                                color = Slate400,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "स्मार्ट बिलिंग कंट्रोल",
                                color = PureWhite,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PrimaryIndigo),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Assessment,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "छत्तीसगढ़ स्टेट पावर डिस्ट्रीब्यूशन कंपनी लिमिटेड (CSPDCL) अधिकृत वाहन देयक गणना एवं अभिलेख प्रणाली।",
                        color = Slate300,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // Summary Metric Cards Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        label = "कुल गाड़ियाँ",
                        value = "${vehicles.size} एक्टिव",
                        icon = Icons.Default.DirectionsCar,
                        iconBgColor = PrimaryLight,
                        iconColor = PrimaryIndigo,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "सहेजे गए बिल",
                        value = "${bills.size} बिल",
                        icon = Icons.Default.Folder,
                        iconBgColor = SkyInfoLight,
                        iconColor = SkyInfo,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricCard(
                        label = "कुल बिल राशि",
                        value = "₹${String.format("%.0f", totalBilledAmount)}",
                        icon = Icons.Default.AccountBalanceWallet,
                        iconBgColor = EmeraldSuccessLight,
                        iconColor = EmeraldSuccessDark,
                        valueColor = EmeraldSuccessDark,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "अंतिम बिल",
                        value = latestBill?.refNo?.let { "Ref #$it" } ?: "N/A",
                        icon = Icons.Default.ReceiptLong,
                        iconBgColor = AmberWarningLight,
                        iconColor = AmberWarning,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Action Buttons
        item {
            Text(
                text = "त्वरित क्रियाएँ (Quick Actions)",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Slate800,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionButton(
                    title = "नया बिल",
                    subtitle = "फॉर्म भरें",
                    icon = Icons.Default.AddCircle,
                    color = PrimaryIndigo,
                    modifier = Modifier.weight(1f).testTag("quick_action_create_bill"),
                    onClick = onNavigateToCreateBill
                )
                QuickActionButton(
                    title = "बिल इतिहास",
                    subtitle = "सहेजे गए बिल",
                    icon = Icons.Default.History,
                    color = SkyInfo,
                    modifier = Modifier.weight(1f).testTag("quick_action_history"),
                    onClick = onNavigateToHistory
                )
                QuickActionButton(
                    title = "रिपोर्ट्स",
                    subtitle = "वित्तीय विश्लेषण",
                    icon = Icons.Default.Analytics,
                    color = EmeraldSuccessDark,
                    modifier = Modifier.weight(1f).testTag("quick_action_reports"),
                    onClick = onOpenReports
                )
            }
        }

        // Recent Activity Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "हाल के बिल (Recent Activity)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Slate800
                )
                if (bills.isNotEmpty()) {
                    Text(
                        text = "सभी देखें (${bills.size})",
                        color = PrimaryIndigo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigateToHistory() }
                    )
                }
            }
        }

        if (bills.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.ReceiptLong,
                            contentDescription = null,
                            tint = Slate400,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "अभी तक कोई बिल सहेजा नहीं गया है",
                            color = Slate600,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onNavigateToCreateBill,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("पहला बिल तैयार करें")
                        }
                    }
                }
            }
        } else {
            items(bills.take(4)) { bill ->
                RecentBillCard(
                    bill = bill,
                    onPreview = { onPreviewBill(bill) },
                    onShare = { onShareBill(bill) },
                    onPrint = { onPrintBill(bill) }
                )
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
        shadowElevation = 1.dp,
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Slate800)
            Text(text = subtitle, fontSize = 10.5.sp, color = Slate500)
        }
    }
}

@Composable
private fun RecentBillCard(
    bill: Bill,
    onPreview: () -> Unit,
    onShare: () -> Unit,
    onPrint: () -> Unit
) {
    val vehicleNoText = bill.vehicle.vehicleNo
    val plateNumber = vehicleNoText.split(",").firstOrNull()?.trim() ?: vehicleNoText
    val vehicleType = vehicleNoText.substringAfter(",", "").trim()

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
        shadowElevation = 0.5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header Row: Vehicle Registration + Month Badge (Left) AND Grand Total (Right, guaranteed full width!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Section: Badges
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

                // Grand Total Highlight Badge (Never squashed or vertically wrapped!)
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

            // Details: Owner name + Vehicle Model + Ref #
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

            // Details: Running KM
            Text(
                text = "रन: ${bill.totalRun.toInt()} KM (${bill.openingKm.toInt()} → ${bill.closingKm.toInt()})${if (bill.extraRun > 0) " • +${bill.extraRun.toInt()} KM अतिरिक्त" else ""}",
                fontSize = 11.sp,
                color = Slate500,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(9.dp))
            HorizontalDivider(color = Slate200, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onPreview,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = PrimaryLight,
                        contentColor = PrimaryDark
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f).height(36.dp)
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF प्रिव्यू", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onPrint,
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SkyInfo),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SkyInfo),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f).height(36.dp)
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("प्रिंट", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }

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
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Color(0xFF16A34A), modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("शेयर", color = Color(0xFF16A34A), fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
