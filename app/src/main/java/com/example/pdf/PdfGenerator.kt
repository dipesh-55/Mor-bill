package com.example.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.model.Bill
import com.example.data.model.PrintDocumentType
import java.io.File
import java.io.FileOutputStream

object PdfGenerator {

    private const val TAG = "PdfGenerator"
    private const val PAGE_WIDTH = 595 // ISO A4 at 72 dpi (width)
    private const val PAGE_HEIGHT = 842 // ISO A4 at 72 dpi (height)

    /**
     * Generates a 100% genuine .pdf file on disk for the given bill and document type
     * using the native Android PdfDocument vector engine.
     */
    fun generatePdfFile(
        context: Context,
        bill: Bill,
        documentType: PrintDocumentType,
        onComplete: (File) -> Unit,
        onError: (Exception) -> Unit = {}
    ) {
        val cleanOwner = bill.vehicle.ownerName.replace(Regex("[^a-zA-Z0-9]"), "_")
        val cleanMonth = bill.billMonth.replace(Regex("[^a-zA-Z0-9]"), "_")
        val fileName = "Bill_${cleanOwner}_${cleanMonth}_Ref${bill.refNo}.pdf"
        val exportDir = File(context.cacheDir, "bills_export")
        if (!exportDir.exists()) exportDir.mkdirs()
        val targetPdf = File(exportDir, fileName)

        // Native PDF rendering executes immediately and reliably
        Handler(Looper.getMainLooper()).post {
            renderNativePdf(context, bill, documentType, targetPdf, onComplete, onError)
        }
    }

    /**
     * Native Android PdfDocument builder. Draws crisp vector A4 pages with zero WebView reliance.
     */
    private fun renderNativePdf(
        context: Context,
        bill: Bill,
        documentType: PrintDocumentType,
        targetPdf: File,
        onComplete: (File) -> Unit,
        onError: (Exception) -> Unit
    ) {
        try {
            val pdfDocument = PdfDocument()
            var pageIndex = 1

            val isMongraBai = bill.vehicle.id == "v4" ||
                    bill.vehicle.vehicleNo.contains("7408") ||
                    bill.vehicle.ownerName.contains("MONGRA", ignoreCase = true)
            val ownerSignatureName = if (isMongraBai) "MISS M. RATHORE" else bill.vehicle.ownerName

            // 1. Covering Letter (if selected)
            if ((documentType == PrintDocumentType.ALL && bill.includeCovering) || documentType == PrintDocumentType.COVERING_ONLY) {
                renderNativeCoveringPage(pdfDocument, bill, pageIndex++)
            }

            // 2. Main Bill
            if (documentType == PrintDocumentType.ALL || documentType == PrintDocumentType.BILL_SET) {
                renderNativeMainBillPage(pdfDocument, bill, ownerSignatureName, pageIndex++)
                renderNativeCertificatePage(pdfDocument, bill, pageIndex++)
                if (bill.vehicle.gstEnabled) {
                    renderNativeTaxInvoicePage(pdfDocument, bill, ownerSignatureName, pageIndex++)
                }
            }

            // 3. Driver Salary Slips
            if (documentType == PrintDocumentType.ALL || documentType == PrintDocumentType.SALARY_ONLY) {
                val driverCount = bill.vehicle.driverCount
                val driverNames = listOf(
                    bill.driver1Name.ifBlank { "SANJAY KUMAR YADAV" },
                    bill.driver2Name.ifBlank { "DIPESH KUMAR RATHORE" },
                    bill.driver3Name.ifBlank { "SHANTA KUMAR RATHORE" }
                )
                for (i in 0 until minOf(driverCount, driverNames.size)) {
                    renderNativeSalarySlipPage(pdfDocument, bill, driverNames[i], ownerSignatureName, pageIndex++)
                }
            }

            FileOutputStream(targetPdf).use { fos ->
                pdfDocument.writeTo(fos)
            }
            pdfDocument.close()
            Log.i(TAG, "Native PDF engine created file successfully: ${targetPdf.length()} bytes")
            onComplete(targetPdf)
        } catch (e: Exception) {
            Log.e(TAG, "Native PDF generation failed", e)
            onError(e)
        }
    }

    private fun renderNativeCoveringPage(pdfDocument: PdfDocument, bill: Bill, pageNum: Int) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 11f
        }
        val boldPaint = Paint(paint).apply { isFakeBoldText = true }

        var y = 50f
        canvas.drawText("क्र/स.य.(वि)/सक्ती/................", 40f, y, boldPaint)
        canvas.drawText("दिनांक:- ${bill.billDate}", 420f, y, boldPaint)

        y += 45f
        canvas.drawText("प्रति,", 40f, y, boldPaint)
        y += 18f
        canvas.drawText("कार्यपालन यंत्री (सं./स.) संभाग सक्ती,", 40f, y, boldPaint)
        y += 18f
        canvas.drawText("छ.ग.राज्य वि.वि.कंपनी लिमिटेड सक्ती,", 40f, y, boldPaint)

        y += 35f
        canvas.drawText("विषय :- वाहन क्रमांक ${bill.vehicle.vehicleNo.split(",").firstOrNull() ?: bill.vehicle.vehicleNo} देयक भुगतान बाबत।", 40f, y, boldPaint)

        y += 22f
        canvas.drawText("संदर्भ :- आपका आदेश क्रमांक ${bill.orderNo} Dt. ${bill.orderDate}", 40f, y, boldPaint)

        y += 45f
        val period = if (bill.coveringPeriodText.isNotBlank()) bill.coveringPeriodText else "${bill.openingDate} से ${bill.closingDate}"
        canvas.drawText("उपरोक्त विषयांतर्गत लेख है की ${bill.vehicle.ownerName} के द्वारा ${bill.subDivisionName}", 40f, y, paint)
        y += 20f
        canvas.drawText("मे ${bill.vehicle.vehicleNo} बिजली सुधार एवम् मरम्मत हेतु लगाया है।", 40f, y, paint)
        y += 20f
        canvas.drawText("जिसका माह $period तक का बिल प्रस्तुत कर रहे है।", 40f, y, paint)

        y += 35f
        canvas.drawText("अतः आपसे निवेदन है की हमारे बिल की आगे की प्रक्रिया और भुगतान करने की कृपा करे।", 40f, y, paint)

        y += 150f
        canvas.drawText("....................................................", 380f, y, boldPaint)
        y += 18f
        canvas.drawText("सहायकयंत्री", 420f, y, boldPaint)
        y += 16f
        canvas.drawText("छ.ग.रा.वि.वि.क.लिमि. सक्ती", 390f, y, boldPaint)

        pdfDocument.finishPage(page)
    }

    private fun renderNativeMainBillPage(
        pdfDocument: PdfDocument,
        bill: Bill,
        ownerSigName: String,
        pageNum: Int
    ) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 10f
        }
        val boldPaint = Paint(paint).apply { isFakeBoldText = true }
        val titlePaint = Paint(paint).apply {
            isFakeBoldText = true
            textSize = 15f
        }

        var y = 45f
        val headerTitle = bill.vehicle.getMainBillHeaderTitle()
        canvas.drawText(headerTitle, 40f, y, titlePaint)

        y += 18f
        canvas.drawText("ADD. - ${bill.vehicle.ownerAddress}", 40f, y, paint)
        y += 15f
        canvas.drawText("PAN NO. – ${bill.vehicle.panNo} | GSTIN – ${bill.vehicle.gstin}", 40f, y, paint)

        y += 10f
        paint.strokeWidth = 1.5f
        canvas.drawLine(40f, y, 555f, y, paint)

        y += 16f
        canvas.drawText("BILL-MONTH – ${bill.billMonth} (${bill.billYear}) / REF. NO. – ${bill.refNo}", 40f, y, boldPaint)
        canvas.drawText("DATE – ${bill.billDate}", 440f, y, boldPaint)

        y += 20f
        canvas.drawText("To,", 40f, y, boldPaint)
        val toLines = bill.vehicle.toAddress.split("\n")
        for (line in toLines) {
            y += 14f
            canvas.drawText(line.trim(), 40f, y, paint)
        }

        y += 20f
        canvas.drawText("Sub :- Submission Bill of Vehicle no. ${bill.vehicle.vehicleNo}", 40f, y, boldPaint)
        y += 15f
        canvas.drawText("Ref :- 1. Order No. ${bill.orderNo} Dt. ${bill.orderDate}", 40f, y, paint)
        y += 14f
        canvas.drawText("       2. U.O. No. ${bill.uoNo} Dt. ${bill.uoDate}", 40f, y, paint)

        y += 25f
        boldPaint.textSize = 11f
        canvas.drawText("PARTICULARS", 250f, y, boldPaint)

        // Draw Table
        y += 12f
        val tableLeft = 40f
        val tableRight = 555f
        var rowY = y

        val rows = mutableListOf(
            "Opening reading as on ${bill.openingDate}" to "${bill.openingKm.toLong()} KM",
            "Closing reading as on ${bill.closingDate}" to "${bill.closingKm.toLong()} KM",
            "Total Run covered during period" to "${bill.totalRun.toLong()} KM",
            "Monthly charges for 1250 k.m. (Monthly)" to String.format("Rs. %.2f", bill.monthlyCharges),
            "Extra Run ${bill.extraRun.toLong()} k.m. * Rs. ${String.format("%.2f", bill.extraRate)}" to String.format("Rs. %.2f", bill.extraAmount),
            "Total (A)" to String.format("Rs. %.2f", bill.totalA)
        )

        if (bill.vehicle.driverCount > 0) {
            rows.add("Daily wages including variable D.A." to String.format("Rs. %.2f", bill.dailyWages))
            rows.add("EPF @ 13.00%" to String.format("Rs. %.2f", bill.epfAmount))
            rows.add("E.S.I.C. @ 3.25%" to String.format("Rs. %.2f", bill.esicAmount))
            rows.add("Bonus @ 8.33%" to String.format("Rs. %.2f", bill.bonusAmount))
            rows.add("Total(B)" to String.format("Rs. %.2f", bill.totalB))
            rows.add("Additional Driver Wages (B*${bill.additionalDriverCount})" to String.format("Rs. %.2f", bill.totalC))
            rows.add("Total Amount (A+C)" to String.format("Rs. %.2f", bill.totalAC))
        }

        if (bill.vehicle.gstEnabled) {
            rows.add("CGST 9%" to String.format("Rs. %.2f", bill.cgst))
            rows.add("SGST 9%" to String.format("Rs. %.2f", bill.sgst))
        }

        rows.add("GRAND TOTAL" to String.format("Rs. %.2f", bill.grandTotal))

        val linePaint = Paint().apply {
            color = Color.DKGRAY
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }

        for ((desc, amount) in rows) {
            val isTotal = desc.startsWith("Total") || desc == "GRAND TOTAL"
            val textP = if (isTotal) boldPaint else paint
            canvas.drawRect(tableLeft, rowY, tableRight, rowY + 18f, linePaint)
            canvas.drawLine(410f, rowY, 410f, rowY + 18f, linePaint)
            canvas.drawText(desc, tableLeft + 8f, rowY + 13f, textP)
            canvas.drawText(amount, 420f, rowY + 13f, textP)
            rowY += 18f
        }

        // Space for Official Seal / Rubber Stamp and Signature of Owner
        rowY += 65f // Ample space (65pt) so seal and pen signature fit comfortably without overlapping borders
        val sigLinePaint = Paint().apply {
            color = Color.BLACK
            strokeWidth = 1f
        }
        canvas.drawLine(380f, rowY, 540f, rowY, sigLinePaint)
        canvas.drawText("Signature Of Owner", 410f, rowY + 14f, boldPaint)
        canvas.drawText(ownerSigName, 410f, rowY + 28f, boldPaint)

        pdfDocument.finishPage(page)
    }

    private fun renderNativeCertificatePage(pdfDocument: PdfDocument, bill: Bill, pageNum: Int) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 11f
        }
        val boldPaint = Paint(paint).apply {
            isFakeBoldText = true
            textSize = 14f
        }

        var y = 80f
        canvas.drawText("CERTIFICATE", 240f, y, boldPaint)

        boldPaint.textSize = 11f
        y += 50f
        canvas.drawText("Certificate that the vehicle has been covered under minimum guarantee run 1250 Km (monthly)", 40f, y, paint)
        y += 22f
        canvas.drawText("and actual run covered ${bill.totalRun.toLong()} Km During the period from ${bill.openingDate} to ${bill.closingDate}.", 40f, y, paint)
        y += 22f
        canvas.drawText("In the interest of company work.", 40f, y, paint)

        y += 35f
        canvas.drawText("• No any break down during the period.", 40f, y, paint)
        y += 25f
        canvas.drawText("• No any amount paid to vehicle owner.", 40f, y, paint)
        y += 25f
        canvas.drawText("• The payment of this bill has not been made previously.", 40f, y, paint)
        y += 25f
        canvas.drawText("• This bill entered in the log book vol. no. ${bill.logbookVol} . Page No. ${bill.logbookPageFrom} To ${bill.logbookPageTo}", 40f, y, paint)

        y += 180f
        val lineP = Paint().apply { color = Color.BLACK; strokeWidth = 1f }
        canvas.drawLine(60f, y, 200f, y, lineP)
        canvas.drawLine(380f, y, 520f, y, lineP)
        y += 16f
        canvas.drawText("JUNIOR ENGINEER", 80f, y, boldPaint)
        canvas.drawText("ASSISTANT ENGINEER", 390f, y, boldPaint)
        y += 15f
        canvas.drawText("C.S.P.D.C.L. SAKTI", 85f, y, boldPaint)
        canvas.drawText("C.S.P.D.C.L. SAKTI", 405f, y, boldPaint)

        pdfDocument.finishPage(page)
    }

    private fun renderNativeTaxInvoicePage(
        pdfDocument: PdfDocument,
        bill: Bill,
        ownerSigName: String,
        pageNum: Int
    ) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 9.5f
        }
        val boldPaint = Paint(paint).apply { isFakeBoldText = true }

        var y = 45f
        canvas.drawText("TAX INVOICE", 260f, y, Paint(boldPaint).apply { textSize = 13f })

        y += 25f
        canvas.drawText("M/S ${bill.vehicle.ownerName}", 40f, y, boldPaint)
        canvas.drawText("Invoice No. : ${bill.refNo}", 360f, y, boldPaint)
        y += 14f
        canvas.drawText("ADD. – ${bill.vehicle.ownerAddress}", 40f, y, paint)
        canvas.drawText("Date : ${bill.billDate}", 360f, y, paint)
        y += 14f
        canvas.drawText("GSTN – ${bill.vehicle.gstin} | PAN – ${bill.vehicle.panNo}", 40f, y, paint)
        canvas.drawText("Order No. : ${bill.orderNo}", 360f, y, paint)

        y += 35f
        canvas.drawText("Total Basic Amount : Rs. ${String.format("%.2f", bill.totalAC)}", 40f, y, boldPaint)
        y += 16f
        canvas.drawText("CGST 9% : Rs. ${String.format("%.2f", bill.cgst)} | SGST 9% : Rs. ${String.format("%.2f", bill.sgst)}", 40f, y, boldPaint)
        y += 18f
        canvas.drawText("GRAND TOTAL : Rs. ${String.format("%.2f", bill.grandTotal)}", 40f, y, Paint(boldPaint).apply { textSize = 11f })

        y += 80f
        val lineP = Paint().apply { color = Color.BLACK; strokeWidth = 1f }
        canvas.drawLine(360f, y, 520f, y, lineP)
        y += 14f
        canvas.drawText("For M/s. ${bill.vehicle.ownerName}", 370f, y, boldPaint)
        y += 14f
        canvas.drawText("Authorised Signatory ($ownerSigName)", 370f, y, paint)

        pdfDocument.finishPage(page)
    }

    private fun renderNativeSalarySlipPage(
        pdfDocument: PdfDocument,
        bill: Bill,
        driverName: String,
        ownerSigName: String,
        pageNum: Int
    ) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 10f
        }
        val boldPaint = Paint(paint).apply { isFakeBoldText = true }

        var y = 50f
        val titleP = Paint(boldPaint).apply { textSize = 14f }
        canvas.drawText("SALARY SLIP", 250f, y, titleP)

        y += 35f
        canvas.drawText("Contractor Name : ${bill.vehicle.ownerName}", 40f, y, boldPaint)
        y += 18f
        canvas.drawText("Employee Name   : $driverName", 40f, y, boldPaint)
        y += 18f
        canvas.drawText("Designation     : DRIVER", 40f, y, paint)
        y += 18f
        canvas.drawText("BILL PERIOD     : ${bill.openingDate} TO ${bill.closingDate}", 40f, y, paint)

        y += 35f
        canvas.drawText("SALARY PAYMENT DETAIL", 230f, y, boldPaint)
        y += 20f
        canvas.drawText("Month: ${bill.billMonth} | Net Salary Paid: Rs. 11,287 /-", 40f, y, paint)
        y += 18f
        canvas.drawText("Total Net Paid: 33,861 /- (THREE MONTHS AGGREGATE)", 40f, y, boldPaint)

        y += 120f
        val lineP = Paint().apply { color = Color.BLACK; strokeWidth = 1f }
        canvas.drawLine(50f, y, 200f, y, lineP)
        canvas.drawLine(380f, y, 530f, y, lineP)
        y += 14f
        canvas.drawText("Signature Of The Employee", 60f, y, boldPaint)
        canvas.drawText("Signature Of The Owner", 395f, y, boldPaint)
        y += 14f
        canvas.drawText("( Received in Cash )", 75f, y, paint)
        canvas.drawText(ownerSigName, 410f, y, boldPaint)

        pdfDocument.finishPage(page)
    }
}
