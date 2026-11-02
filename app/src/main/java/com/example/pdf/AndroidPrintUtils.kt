package com.example.pdf

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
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
        val webView = WebView(activity)
        webView.webViewClient = object : WebViewClient() {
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
     * Prepares and shares document file (HTML or print package) via Android FileProvider.
     */
    fun sharePdfFile(activity: Activity, bill: Bill, type: PrintDocumentType) {
        try {
            val htmlContent = HtmlTemplateEngine.generateFullDocumentHtml(bill, type)
            val cleanOwner = bill.vehicle.ownerName.replace(Regex("[^a-zA-Z0-9]"), "_")
            val fileName = "Bill_${cleanOwner}_${bill.billMonth}_Ref${bill.refNo}.html"
            val fileDir = File(activity.cacheDir, "bills_export")
            if (!fileDir.exists()) fileDir.mkdirs()
            val file = File(fileDir, fileName)
            file.writeText(htmlContent, Charsets.UTF_8)

            val uri: Uri = FileProvider.getUriForFile(
                activity,
                "${activity.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                this.type = "text/html"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "CSPDCL Vehicle Bill - ${bill.vehicle.vehicleNo}")
                putExtra(Intent.EXTRA_TEXT, getSummaryText(bill))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            activity.startActivity(Intent.createChooser(shareIntent, "Share Bill Document"))
        } catch (e: Exception) {
            Toast.makeText(activity, "शेयर करने में त्रुटि: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * WhatsApp direct share with pre-formatted bill summary message and document.
     */
    fun shareViaWhatsApp(activity: Activity, bill: Bill, type: PrintDocumentType) {
        val summary = getSummaryText(bill)
        try {
            val htmlContent = HtmlTemplateEngine.generateFullDocumentHtml(bill, type)
            val cleanOwner = bill.vehicle.ownerName.replace(Regex("[^a-zA-Z0-9]"), "_")
            val fileName = "Bill_${cleanOwner}_${bill.billMonth}_Ref${bill.refNo}.html"
            val fileDir = File(activity.cacheDir, "bills_export")
            if (!fileDir.exists()) fileDir.mkdirs()
            val file = File(fileDir, fileName)
            file.writeText(htmlContent, Charsets.UTF_8)

            val uri: Uri = FileProvider.getUriForFile(
                activity,
                "${activity.packageName}.fileprovider",
                file
            )

            val waIntent = Intent(Intent.ACTION_SEND).apply {
                this.type = "text/html"
                setPackage("com.whatsapp")
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, summary)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            activity.startActivity(waIntent)
        } catch (_: Exception) {
            // WhatsApp app fallback to browser / standard share
            try {
                val encoded = URLEncoder.encode(summary, "UTF-8")
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?text=$encoded"))
                activity.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(activity, "WhatsApp खोलने में त्रुटि", Toast.LENGTH_SHORT).show()
            }
        }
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
