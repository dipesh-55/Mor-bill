package com.example.ui.screens.vehicles

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.model.Vehicle
import com.example.ui.theme.*

@Composable
fun VehicleManagementScreen(
    vehicles: List<Vehicle>,
    activeVehicleId: String,
    onSelectActiveVehicle: (String) -> Unit,
    onSaveVehicle: (Vehicle) -> Unit,
    onDeleteVehicle: (String) -> Unit,
    onRestoreDefaults: () -> Unit
) {
    var editingVehicle by remember { mutableStateOf<Vehicle?>(null) }
    var isAddingNew by remember { mutableStateOf(false) }
    var showRestoreConfirm by remember { mutableStateOf(false) }
    var vehicleToDeleteId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Actions Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "गाड़ी प्रबंधन",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkNavy
                    )
                    Text(
                        text = "कुल ${vehicles.size} पंजीकृत गाड़ियाँ",
                        fontSize = 11.5.sp,
                        color = Slate500
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showRestoreConfirm = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberWarningLight,
                            contentColor = Color(0xFFB45309)
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("restore_4_vehicles_tab_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("4 रिस्टोर", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { isAddingNew = true },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("add_vehicle_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("नई गाड़ी", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Vehicle Cards
        items(vehicles) { vehicle ->
            VehicleCard(
                vehicle = vehicle,
                isActive = vehicle.id == activeVehicleId,
                onSelectActive = { onSelectActiveVehicle(vehicle.id) },
                onEdit = { editingVehicle = vehicle },
                onDelete = { vehicleToDeleteId = vehicle.id }
            )
        }
    }

    // Add or Edit Vehicle Dialog
    if (isAddingNew || editingVehicle != null) {
        val target = editingVehicle ?: createEmptyVehicle()
        VehicleEditDialog(
            initialVehicle = target,
            isNew = isAddingNew,
            onDismiss = {
                isAddingNew = false
                editingVehicle = null
            },
            onSave = { updated ->
                onSaveVehicle(updated)
                isAddingNew = false
                editingVehicle = null
            }
        )
    }

    // Restore Confirm Dialog
    if (showRestoreConfirm) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirm = false },
            title = { Text("4 गाड़ियाँ रिस्टोर करें", fontWeight = FontWeight.Bold) },
            text = { Text("क्या आप मूल 4 गाड़ियों (5970, 7858, 7967, 7408) के आधिकारिक कॉन्फ़िगरेशन को पुनः स्थापित करना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        onRestoreDefaults()
                        showRestoreConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo)
                ) {
                    Text("हाँ, रिस्टोर करें")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirm = false }) {
                    Text("रद्द करें")
                }
            }
        )
    }

    // Delete Confirm Dialog
    if (vehicleToDeleteId != null) {
        AlertDialog(
            onDismissRequest = { vehicleToDeleteId = null },
            title = { Text("गाड़ी हटाएं", fontWeight = FontWeight.Bold) },
            text = { Text("क्या आप वाकई इस गाड़ी के कॉन्फ़िगरेशन को हटाना चाहते हैं?") },
            confirmButton = {
                Button(
                    onClick = {
                        vehicleToDeleteId?.let { onDeleteVehicle(it) }
                        vehicleToDeleteId = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseDanger)
                ) {
                    Text("हटाएं")
                }
            },
            dismissButton = {
                TextButton(onClick = { vehicleToDeleteId = null }) {
                    Text("रद्द करें")
                }
            }
        )
    }
}

@Composable
private fun VehicleCard(
    vehicle: Vehicle,
    isActive: Boolean,
    onSelectActive: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.5.dp,
            if (isActive) PrimaryIndigo else Slate200
        ),
        shadowElevation = if (isActive) 3.dp else 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isActive) PrimaryLight else Slate100),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.DirectionsCar,
                            contentDescription = null,
                            tint = if (isActive) PrimaryIndigo else Slate600,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = vehicle.vehicleNo,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = DarkNavy
                        )
                        Text(
                            text = "मालिक: ${vehicle.ownerName}" + (if (vehicle.billHeaderName != null) " (हेडर: ${vehicle.billHeaderName})" else ""),
                            fontSize = 11.5.sp,
                            color = Slate600
                        )
                    }
                }

                Surface(
                    color = if (vehicle.gstEnabled) EmeraldSuccessLight else AmberWarningLight,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (vehicle.gstEnabled) "GST Bill" else "Non-GST",
                        color = if (vehicle.gstEnabled) EmeraldSuccessDark else Color(0xFFB45309),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Pricing & Config details row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "मासिक चार्ज", fontSize = 10.5.sp, color = Slate500)
                    Text(text = "₹${vehicle.monthlyCharges.toInt()}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkNavy)
                }
                Column {
                    Text(text = "एक्स्ट्रा रेट", fontSize = 10.5.sp, color = Slate500)
                    Text(text = "₹${vehicle.extraRate}/KM", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkNavy)
                }
                Column {
                    Text(text = "ड्राइवर संख्या", fontSize = 10.5.sp, color = Slate500)
                    Text(text = "${vehicle.driverCount} ड्राइवर", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DarkNavy)
                }
                Column {
                    Text(text = "PAN / GSTIN", fontSize = 10.5.sp, color = Slate500)
                    Text(text = vehicle.panNo, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Slate700)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isActive) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryIndigo, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("सक्रिय फ़ॉर्म गाड़ी", color = PrimaryIndigo, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }
                } else {
                    OutlinedButton(
                        onClick = onSelectActive,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("सक्रिय करें", fontSize = 11.sp)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryIndigo, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RoseDanger, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun VehicleEditDialog(
    initialVehicle: Vehicle,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (Vehicle) -> Unit
) {
    var ownerName by remember { mutableStateOf(initialVehicle.ownerName) }
    var billHeaderName by remember { mutableStateOf(initialVehicle.billHeaderName ?: "") }
    var vehicleNo by remember { mutableStateOf(initialVehicle.vehicleNo) }
    var panNo by remember { mutableStateOf(initialVehicle.panNo) }
    var gstin by remember { mutableStateOf(initialVehicle.gstin) }
    var vendorNo by remember { mutableStateOf(initialVehicle.vendorNo) }
    var extraRate by remember { mutableStateOf(initialVehicle.extraRate.toString()) }
    var monthlyCharges by remember { mutableStateOf(initialVehicle.monthlyCharges.toInt().toString()) }
    var gstEnabled by remember { mutableStateOf(initialVehicle.gstEnabled) }
    var driverCount by remember { mutableStateOf(initialVehicle.driverCount.toString()) }
    var ownerAddress by remember { mutableStateOf(initialVehicle.ownerAddress) }
    var toAddress by remember { mutableStateOf(initialVehicle.toAddress) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isNew) "नई गाड़ी जोड़ें" else "गाड़ी कॉन्फ़िगरेशन संपादित करें",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = { ownerName = it },
                        label = { Text("मालिक / फर्म का नाम") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = billHeaderName,
                        onValueChange = { billHeaderName = it },
                        label = { Text("बिल हेडर नाम (Special: e.g. MISS M. RATHORE)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = vehicleNo,
                        onValueChange = { vehicleNo = it },
                        label = { Text("गाड़ी का नंबर व प्रकार") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = panNo,
                            onValueChange = { panNo = it },
                            label = { Text("PAN") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = gstin,
                            onValueChange = { gstin = it },
                            label = { Text("GSTIN") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = extraRate,
                            onValueChange = { extraRate = it },
                            label = { Text("प्रति KM रेट") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = monthlyCharges,
                            onValueChange = { monthlyCharges = it },
                            label = { Text("मासिक चार्ज") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("GST इनवॉइस लागू है?", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Switch(checked = gstEnabled, onCheckedChange = { gstEnabled = it })
                    }
                }
                item {
                    OutlinedTextField(
                        value = driverCount,
                        onValueChange = { driverCount = it },
                        label = { Text("ड्राइवर संख्या (0, 1, 2, 3)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = ownerAddress,
                        onValueChange = { ownerAddress = it },
                        label = { Text("मालिक का पता") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = toAddress,
                        onValueChange = { toAddress = it },
                        label = { Text("किसको भेजें (To Address)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val updated = initialVehicle.copy(
                        id = if (isNew) "v_${System.currentTimeMillis()}" else initialVehicle.id,
                        ownerName = ownerName.trim().uppercase(),
                        billHeaderName = billHeaderName.trim().takeIf { it.isNotBlank() },
                        vehicleNo = vehicleNo.trim().uppercase(),
                        panNo = panNo.trim().uppercase(),
                        gstin = gstin.trim().uppercase(),
                        vendorNo = vendorNo.trim(),
                        extraRate = extraRate.toDoubleOrNull() ?: 11.40,
                        monthlyCharges = monthlyCharges.toDoubleOrNull() ?: 43800.0,
                        gstEnabled = gstEnabled,
                        driverCount = driverCount.toIntOrNull() ?: 3,
                        ownerAddress = ownerAddress.trim(),
                        toAddress = toAddress.trim()
                    )
                    onSave(updated)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
            ) {
                Text("सहेजें")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("रद्द करें")
            }
        }
    )
}

private fun createEmptyVehicle(): Vehicle = Vehicle(
    id = "v_" + System.currentTimeMillis(),
    ownerName = "NEW OWNER",
    billHeaderName = null,
    vehicleNo = "CG-11 XX 0000, 207 (PICK-UP)",
    panNo = "",
    gstin = "",
    vendorNo = "",
    gstEnabled = true,
    driverCount = 3,
    extraRate = 11.40,
    monthlyCharges = 43800.0,
    ownerAddress = "SAKTI (C.G.)",
    toAddress = "The Junior Engineer .\nChhattisgarh State Power Distribution Company Limited\nSAKTI (C.G.)",
    orderNo = "",
    orderDate = "",
    uoNo = "",
    uoDate = "",
    receiverName = "Junior Engineer (T)",
    subDivisionName = "उपसंभाग सक्ती",
    itemDescription = "",
    billMonth = "MARCH",
    billYear = "2026",
    refNo = "01",
    billDate = "",
    openingDate = "",
    closingDate = "",
    openingKm = 0.0,
    closingKm = 0.0,
    logbookVol = "01",
    logbookPageFrom = "01",
    logbookPageTo = "10",
    coveringPeriodText = ""
)
