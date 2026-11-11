package com.example.pdf

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.print.PrintAttributes
import android.print.PrintManager
import android.view.View
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.Bill
import com.example.data.model.PrintDocumentType
import java.io.File
import java.net.URLEncoder

object AndroidPrintUtils {

    /**
     * Native Android Printing: opens the standard Android print dialog
     * allowing user to print to physical printer or "Save as PDF" via system PDF service.
     */
    fun printDocument(activity: Activity, bill: Bill, type: PrintDocumentType) {
        val htmlContent = HtmlTemplateEngine.generateFullDocumentHtml(bill, type)
        val webView = WebView(activity).apply {
            setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                settings.safeBrowsingEnabled = false
            }
        }
        webView.webViewClient = object : WebViewClient() {
            override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                view?.destroy()
                return true
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                val printManager = activity.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                val cleanOwner = bill.vehicle.ownerName.replace(Regex("[^a-zA-Z0-9]"), "_")
                val jobName = "Bill_${cleanOwner}_${bill.billMonth}_Ref${bill.refNo}"
                val printAdapter = webView.createPrintDocumentAdapter(jobName)
                val printAttributes = PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                    .build()

                printManager?.print(jobName, printAdapter, printAttributes)
            }
        }
        webView.loadDataWithBaseURL("file:///android_asset/", htmlContent, "text/html", "UTF-8", null)
    }

    /**
     * Prepares and shares an authentic .pdf file via Android FileProvider.
     */
    fun sharePdfFile(activity: Activity, bill: Bill, type: PrintDocumentType) {
        Toast.makeText(activity, "PDF तैयार हो रहा है...", Toast.LENGTH_SHORT).show()
        PdfGenerator.generatePdfFile(
            context = activity,
            bill = bill,
            documentType = type,
            onComplete = { pdfFile ->
                try {
                    val uri: Uri = FileProvider.getUriForFile(
                        activity,
                        "${activity.packageName}.fileprovider",
                        pdfFile
                    )

                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        this.type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_SUBJECT, "CSPDCL Vehicle Bill - ${bill.vehicle.vehicleNo} (${bill.billMonth})")
                        putExtra(Intent.EXTRA_TEXT, getSummaryText(bill))
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    activity.startActivity(Intent.createChooser(shareIntent, "Share Bill PDF"))
                } catch (e: Exception) {
                    Toast.makeText(activity, "PDF शेयर करने में त्रुटि: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            onError = { err ->
                Toast.makeText(activity, "PDF जनरेशन त्रुटि: ${err.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    /**
     * WhatsApp direct share with pre-formatted bill summary message and authentic PDF attachment.
     */
    fun shareViaWhatsApp(activity: Activity, bill: Bill, type: PrintDocumentType) {
        val summary = getSummaryText(bill)
        Toast.makeText(activity, "WhatsApp PDF तैयार हो रहा है...", Toast.LENGTH_SHORT).show()
        PdfGenerator.generatePdfFile(
            context = activity,
            bill = bill,
            documentType = type,
            onComplete = { pdfFile ->
                try {
                    val uri: Uri = FileProvider.getUriForFile(
                        activity,
                        "${activity.packageName}.fileprovider",
                        pdfFile
                    )

                    val waIntent = Intent(Intent.ACTION_SEND).apply {
                        this.type = "application/pdf"
                        setPackage("com.whatsapp")
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_TEXT, summary)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    activity.startActivity(waIntent)
                } catch (_: Exception) {
                    // WhatsApp app fallback: open chooser or browser
                    try {
                        val uri: Uri = FileProvider.getUriForFile(
                            activity,
                            "${activity.packageName}.fileprovider",
                            pdfFile
                        )
                        val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                            this.type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            putExtra(Intent.EXTRA_TEXT, summary)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        activity.startActivity(Intent.createChooser(fallbackIntent, "Share PDF Document"))
                    } catch (e: Exception) {
                        Toast.makeText(activity, "WhatsApp खोलने में त्रुटि: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onError = { err ->
                Toast.makeText(activity, "PDF जनरेशन त्रुटि: ${err.message}", Toast.LENGTH_LONG).show()
            }
        )
    }

    fun getSummaryText(bill: Bill): String {
        return """
            *CSPDCL VEHICLE BILL SUMMARY*
            -----------------------------
            *गाड़ी नंबर:* ${bill.vehicle.vehicleNo}
            *मालिक:* ${bill.vehicle.ownerName}
            *महीना:* ${bill.billMonth} (${bill.billYear})
            *रेफरेंस:* ${bill.refNo} | *तारीख:* ${bill.billDate}
            *कुल रन:* ${bill.totalRun.toLong()} KM | *एक्स्ट्रा:* ${bill.extraRun.toLong()} KM
            *ग्रैंड टोटल:* ₹${String.format("%.2f", bill.grandTotal)}
            -----------------------------
            SMART BILL PRO - Chhattisgarh State Power Distribution Company Limited
        """.trimIndent()
    }
}
