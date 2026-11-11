package com.example.ui.screens.preview

import android.annotation.SuppressLint
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.Bill
import com.example.data.model.PrintDocumentType
import com.example.pdf.HtmlTemplateEngine
import com.example.ui.components.PdfOptionsDialog
import com.example.ui.theme.*

data class PreviewTabItem(
    val id: String,
    val title: String,
    val htmlContent: String
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PdfPreviewScreen(
    bill: Bill,
    onBack: () -> Unit,
    onPrintDocument: (PrintDocumentType) -> Unit,
    onShareWhatsApp: (PrintDocumentType) -> Unit,
    onShareFile: (PrintDocumentType) -> Unit
) {
    var showPdfOptionsDialog by remember { mutableStateOf(false) }
    var selectedActionType by remember { mutableStateOf<((PrintDocumentType) -> Unit)?>(null) }

    val pages = remember(bill) { HtmlTemplateEngine.generatePages(bill) }

    val tabList = remember(pages, bill) {
        val list = mutableListOf<PreviewTabItem>()
        if (bill.includeCovering) {
            list.add(PreviewTabItem("covering", "1. कवरिंग पत्र", pages.coveringLetterHtml))
        }
        val mainIndex = list.size + 1
        list.add(PreviewTabItem("main_bill", "$mainIndex. मुख्य बिल", pages.mainBillHtml))
        val certIndex = list.size + 1
        list.add(PreviewTabItem("certificate", "$certIndex. प्रमाणपत्र", pages.certificateHtml))

        if (pages.taxInvoiceHtml != null) {
            val taxIndex = list.size + 1
            list.add(PreviewTabItem("tax_invoice", "$taxIndex. टैक्स इनवॉइस", pages.taxInvoiceHtml))
        }

        list
    }

    var activeTabId by remember { mutableStateOf(tabList.firstOrNull()?.id ?: "main_bill") }
    val currentTab = tabList.find { it.id == activeTabId } ?: tabList.firstOrNull()

    Scaffold(
        topBar = {
            Surface(color = DarkNavy, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PureWhite)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "A4 डॉक्यूमेंट प्रीव्यू",
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "${bill.vehicle.vehicleNo.split(",").firstOrNull()} • ${bill.billMonth} ${bill.billYear}",
                                color = Slate400,
                                fontSize = 11.5.sp
                            )
                        }
                    }

                    // Action buttons bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                selectedActionType = { type -> onShareFile(type) }
                                showPdfOptionsDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryIndigo),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("preview_pdf_options_btn")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDF ऑप्शन्स", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onPrintDocument(PrintDocumentType.ALL) },
                            colors = ButtonDefaults.buttonColors(containerColor = SkyInfo),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("preview_print_btn")
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("डायरेक्ट प्रिंट", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onShareWhatsApp(PrintDocumentType.ALL) },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreenDark),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.2f).testTag("preview_whatsapp_btn")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WhatsApp शेयर", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Slate900)
                .padding(paddingValues)
        ) {
            // Document sub tabs strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkNavy)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tabList.forEach { tab ->
                    val isSelected = tab.id == activeTabId
                    Surface(
                        color = if (isSelected) PrimaryIndigo else Slate800,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { activeTabId = tab.id }
                    ) {
                        Text(
                            text = tab.title,
                            color = if (isSelected) PureWhite else Slate400,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // A4 Document Canvas Preview
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    color = PureWhite,
                    shape = RoundedCornerShape(6.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                ) {
                    val htmlWrapper = """
                        <!DOCTYPE html>
                        <html lang="hi">
                        <head>
                            <meta charset="UTF-8">
                            <meta name="viewport" content="width=device-width, initial-scale=1.0">
                            <style>
                                * { box-sizing: border-box; margin: 0; padding: 0; }
                                body {
                                    background: #ffffff;
                                    color: #000000;
                                    font-family: 'Arial', 'Noto Sans Devanagari', sans-serif;
                                    font-size: 11pt;
                                    line-height: 1.5;
                                    padding: 12mm 10mm;
                                }
                                table { width: 100%; border-collapse: collapse; }
                                th, td { border: 1px solid #333; padding: 4px; }
                            </style>
                        </head>
                        <body>
                            ${currentTab?.htmlContent ?: ""}
                        </body>
                        </html>
                    """.trimIndent()

                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                // Software rendering prevents emulator SwiftShader/GPU renderer crashes (code -1)
                                setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    settings.safeBrowsingEnabled = false
                                }
                                settings.javaScriptEnabled = false
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.builtInZoomControls = true
                                settings.displayZoomControls = false

                                // CRITICAL: onRenderProcessGone returning true prevents app crash if chromium renderer exits!
                                webViewClient = object : WebViewClient() {
                                    override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                                        android.util.Log.e("PdfPreviewScreen", "WebView renderer process gone (crash/termination handled safely).")
                                        view?.let { wv ->
                                            (wv.parent as? ViewGroup)?.removeView(wv)
                                            wv.destroy()
                                        }
                                        return true // Prevents killing the entire host application process!
                                    }
                                }
                            }
                        },
                        update = { webView ->
                            // Only reload if the HTML content has actually changed to prevent continuous renderer thrashing
                            if (webView.tag != htmlWrapper) {
                                webView.tag = htmlWrapper
                                webView.loadDataWithBaseURL(
                                    "file:///android_asset/",
                                    htmlWrapper,
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                            }
                        },
                        onRelease = { webView ->
                            try {
                                (webView.parent as? ViewGroup)?.removeView(webView)
                                webView.stopLoading()
                                webView.destroy()
                            } catch (_: Exception) {}
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }

    // PDF Options Dialog
    if (showPdfOptionsDialog) {
        PdfOptionsDialog(
            onDismiss = {
                showPdfOptionsDialog = false
                selectedActionType = null
            },
            onSelectOption = { docType ->
                showPdfOptionsDialog = false
                selectedActionType?.invoke(docType)
                selectedActionType = null
            }
        )
    }
}
