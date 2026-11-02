package com.example.ui.screens.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Bill
import com.example.ui.theme.*

@Composable
fun ReportsScreen(
    bills: List<Bill>,
    onBack: () -> Unit
) {
    val totalAmount = bills.sumOf { it.grandTotal }
    val totalRunKm = bills.sumOf { it.totalRun }
    val totalExtraAmount = bills.sumOf { it.extraAmount }
    val totalDriverWages = bills.sumOf { it.totalC }

    val gstBills = bills.filter { it.vehicle.gstEnabled }
    val nonGstBills = bills.filter { !it.vehicle.gstEnabled }
    val gstAmount = gstBills.sumOf { it.grandTotal }
    val nonGstAmount = nonGstBills.sumOf { it.grandTotal }

    // Grouping by Vehicle
    val vehicleTotals = bills.groupBy { it.vehicle.vehicleNo }
        .mapValues { entry -> entry.value.sumOf { it.grandTotal } }

    // Grouping by Month
    val monthlyTotals = bills.groupBy { "${it.billMonth} ${it.billYear}" }
        .mapValues { entry -> entry.value.sumOf { it.grandTotal } }

    Scaffold(
        topBar = {
            Surface(color = DarkNavy, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PureWhite)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "बिजनेस रिपोर्ट्स एवं विश्लेषण",
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    )
                }
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Overall Revenue Card
            item {
                Surface(
                    color = DarkNavy,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(text = "कुल संचित बिल राशि", color = Slate400, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "₹${String.format("%.2f", totalAmount)}",
                            color = PureWhite,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "कुल रन: ${totalRunKm.toLong()} KM", color = PrimaryLight, fontSize = 11.5.sp)
                            Text(text = "सहेजे गए बिल: ${bills.size}", color = PrimaryLight, fontSize = 11.5.sp)
                        }
                    }
                }
            }

            // Summary Breakdown
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "प्रमुख वित्तीय घटक", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkNavy)
                        Spacer(modifier = Modifier.height(10.dp))
                        ReportRow("एक्स्ट्रा KM शुल्क:", "₹${String.format("%.2f", totalExtraAmount)}")
                        ReportRow("अतिरिक्त ड्राइवर मजदूरी (Total C):", "₹${String.format("%.2f", totalDriverWages)}")
                        ReportRow("GST इनवॉइस राशि (${gstBills.size} बिल):", "₹${String.format("%.2f", gstAmount)}")
                        ReportRow("Non-GST राशि (${nonGstBills.size} बिल):", "₹${String.format("%.2f", nonGstAmount)}")
                    }
                }
            }

            // Vehicle Wise Breakdown
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "गाड़ी-वार बिलिंग योग", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkNavy)
                        Spacer(modifier = Modifier.height(10.dp))
                        if (vehicleTotals.isEmpty()) {
                            Text(text = "कोई बिल उपलब्ध नहीं", fontSize = 12.sp, color = Slate400)
                        } else {
                            vehicleTotals.forEach { (vNo, amt) ->
                                val pct = if (totalAmount > 0) (amt / totalAmount).toFloat() else 0f
                                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = vNo.split(",").firstOrNull() ?: vNo, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                        Text(text = "₹${String.format("%.2f", amt)}", fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldSuccessDark)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { pct },
                                        color = PrimaryIndigo,
                                        trackColor = Slate200,
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Monthly Breakdown
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "माह-वार बिलिंग योग", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = DarkNavy)
                        Spacer(modifier = Modifier.height(10.dp))
                        if (monthlyTotals.isEmpty()) {
                            Text(text = "कोई बिल उपलब्ध नहीं", fontSize = 12.sp, color = Slate400)
                        } else {
                            monthlyTotals.forEach { (month, amt) ->
                                ReportRow(month, "₹${String.format("%.2f", amt)}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.5.sp, color = Slate600)
        Text(text = value, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = DarkNavy)
    }
}
