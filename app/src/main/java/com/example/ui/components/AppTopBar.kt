package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Vehicle
import com.example.ui.theme.*

@Composable
fun AppTopBar(
    vehicles: List<Vehicle>,
    activeVehicleId: String,
    onVehicleSelected: (String) -> Unit,
    onRestoreDefaultVehicles: () -> Unit,
    userEmail: String?,
    onOpenAuthDialog: () -> Unit,
    onOpenReports: () -> Unit,
    isSyncing: Boolean = false,
    onManualSync: () -> Unit = {},
    currentLanguage: com.example.util.AppLanguage = com.example.util.AppLanguage.HINDI,
    onToggleLanguage: () -> Unit = {}
) {
    var vehicleMenuExpanded by remember { mutableStateOf(false) }
    val activeVehicle = vehicles.find { it.id == activeVehicleId } ?: vehicles.firstOrNull()

    Surface(
        color = DarkNavy,
        tonalElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Branding
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onOpenReports() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(PrimaryIndigo),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = "App Logo",
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "SMART BILL PRO",
                            color = PureWhite,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "CSPDCL Billing System",
                            color = PrimaryLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Actions strip: Language switcher + Auth status / profile button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Language Switcher Chip (हिन्दी / English)
                    Surface(
                        color = Color(0xFF334155),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onToggleLanguage() }
                            .testTag("language_toggle_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (currentLanguage == com.example.util.AppLanguage.HINDI) "हिन्दी" else "EN",
                                color = PureWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (currentLanguage == com.example.util.AppLanguage.HINDI) "| EN" else "| हिं",
                                color = Slate400,
                                fontSize = 10.sp
                            )
                        }
                    }

                    if (userEmail != null) {
                        Surface(
                            color = Slate800,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable { onManualSync() }
                                .testTag("top_bar_sync_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(13.dp),
                                        color = EmeraldSuccessLight,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Sync",
                                        tint = PureWhite,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        color = if (userEmail != null) EmeraldSuccessDark else Slate800,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onOpenAuthDialog() }
                            .testTag("auth_status_badge")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = if (userEmail != null) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                contentDescription = "Sync",
                                tint = if (userEmail != null) PureWhite else AmberWarning,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = userEmail?.split("@")?.firstOrNull() ?: (if (currentLanguage == com.example.util.AppLanguage.HINDI) "गेस्ट मोड" else "Guest"),
                                color = PureWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Vehicle quick selector strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box {
                    Surface(
                        color = Slate800,
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate700),
                        modifier = Modifier
                            .clickable { vehicleMenuExpanded = true }
                            .testTag("vehicle_selector_dropdown")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "गाड़ी: ",
                                color = Slate400,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = activeVehicle?.displayShortName ?: "गाड़ी चुनें",
                                color = PureWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = vehicleMenuExpanded,
                        onDismissRequest = { vehicleMenuExpanded = false }
                    ) {
                        vehicles.forEach { v ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = v.vehicleNo,
                                            fontWeight = if (v.id == activeVehicleId) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp
                                        )
                                        Text(
                                            text = "${v.ownerName} • ₹${v.monthlyCharges.toInt()}/माह",
                                            fontSize = 11.sp,
                                            color = Slate500
                                        )
                                    }
                                },
                                onClick = {
                                    onVehicleSelected(v.id)
                                    vehicleMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                // 4 Vehicles Restore Button
                Button(
                    onClick = onRestoreDefaultVehicles,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberWarningLight,
                        contentColor = Color(0xFFB45309)
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("restore_vehicles_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Restore",
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "4 गाड़ियाँ रिस्टोर",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
