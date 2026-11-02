package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PrintDocumentType
import com.example.ui.theme.*

@Composable
fun PdfOptionsDialog(
    onDismiss: () -> Unit,
    onSelectOption: (PrintDocumentType) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "PDF डाउनलोड / प्रिंट विकल्प",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = DarkNavy
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "कृपया दस्तावेज़ का प्रकार चुनें:",
                    fontSize = 12.5.sp,
                    color = Slate600
                )

                // 1. ALL
                Button(
                    onClick = { onSelectOption(PrintDocumentType.ALL) },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("pdf_opt_all")
                ) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("1. संपूर्ण पैकेज (सभी पन्ने)", fontWeight = FontWeight.Bold)
                }

                // 2. BILL_SET
                Button(
                    onClick = { onSelectOption(PrintDocumentType.BILL_SET) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("pdf_opt_bill_set")
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("2. केवल बिल सेट (Bill+Cert+TaxInv)", fontWeight = FontWeight.Bold)
                }

                // 3. COVERING_ONLY
                Button(
                    onClick = { onSelectOption(PrintDocumentType.COVERING_ONLY) },
                    colors = ButtonDefaults.buttonColors(containerColor = SkyInfo),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("pdf_opt_covering")
                ) {
                    Icon(Icons.Default.Mail, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("3. केवल हिंदी कवरिंग पत्र", fontWeight = FontWeight.Bold)
                }

                // 4. SALARY_ONLY
                Button(
                    onClick = { onSelectOption(PrintDocumentType.SALARY_ONLY) },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberWarning),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("pdf_opt_salary")
                ) {
                    Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("4. केवल ड्राइवर सैलरी स्लिप्स", fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("रद्द करें", color = Slate500, fontWeight = FontWeight.Bold)
            }
        }
    )
}
