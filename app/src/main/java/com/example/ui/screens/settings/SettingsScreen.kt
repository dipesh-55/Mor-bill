package com.example.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    currentUserEmail: String?,
    isSyncing: Boolean,
    onOpenAuthDialog: () -> Unit,
    onManualSync: () -> Unit,
    onRestoreVehicles: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenReports: () -> Unit
) {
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
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkNavy
            )
            Text(
                text = "क्लाउड सिंक, बिलिंग दरें एवं डेटा प्रबंधन",
                fontSize = 11.5.sp,
                color = Slate500
            )
        }

        // Firebase Cloud Account Section
        item {
            SettingsCard(title = "क्लाउड अकाउंट व सिंक्रोनाइज़ेशन") {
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

                Spacer(modifier = Modifier.height(12.dp))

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
            }
        }

        // Default Billing Rates Overview
        item {
            SettingsCard(title = "मानक बिलिंग दरें (CSPDCL Norms)") {
                RateItemRow("दैनिक मजदूरी दर (Daily Wages):", "₹11,810.00")
                RateItemRow("EPF दर (13.00%):", "₹1,535.30")
                RateItemRow("E.S.I.C. (3.25%):", "₹383.83")
                RateItemRow("बोनस दर (8.33%):", "₹983.77")
                RateItemRow("कुल ड्राइवर दर (Total B):", "₹14,712.90")
                RateItemRow("CGST + SGST (GST लागू होने पर):", "9% + 9% (18%)")
            }
        }

        // Data Management Card
        item {
            SettingsCard(title = "डेटा बैकअप एवं रिस्टोर") {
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
private fun RateItemRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = Slate600)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkNavy)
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
