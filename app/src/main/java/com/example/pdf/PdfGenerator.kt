package com.example.pdf

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.data.model.Bill
import com.example.data.model.PrintDocumentType
import java.io.File
import java.io.FileOutputStream

object PdfGenerator {

    private const val TAG = "PdfGenerator"
    private const val PAGE_WIDTH = 595 // Standard ISO A4 width in points at 72 dpi
    private const val PAGE_HEIGHT = 842 // Standard ISO A4 height in points at 72 dpi

    private val monthNames = listOf(
        "JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE",
        "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER"
    )

    /**
     * Generates a 100% authentic, pixel-perfect A4 .pdf file on disk matching
     * the in-app preview layout, tables, fonts, borders, and backgrounds.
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

        Handler(Looper.getMainLooper()).post {
            renderNativePdf(context, bill, documentType, targetPdf, onComplete, onError)
        }
    }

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

            // 1. Covering Letter (if enabled/requested)
            if ((documentType == PrintDocumentType.ALL && bill.includeCovering) || documentType == PrintDocumentType.COVERING_ONLY) {
                renderCoveringPage(pdfDocument, bill, pageIndex++)
            }

            // 2. Main Bill, Certificate, Tax Invoice
            if (documentType == PrintDocumentType.ALL || documentType == PrintDocumentType.BILL_SET) {
                renderMainBillPage(pdfDocument, bill, ownerSignatureName, pageIndex++)
                renderCertificatePage(pdfDocument, bill, pageIndex++)
                if (bill.vehicle.gstEnabled) {
                    renderTaxInvoicePage(pdfDocument, bill, ownerSignatureName, pageIndex++)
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
                    renderSalarySlipPage(pdfDocument, bill, driverNames[i], ownerSignatureName, pageIndex++)
                }
            }

            FileOutputStream(targetPdf).use { fos ->
                pdfDocument.writeTo(fos)
            }
            pdfDocument.close()
            Log.i(TAG, "A4 PDF successfully rendered: ${targetPdf.length()} bytes")
            onComplete(targetPdf)
        } catch (e: Exception) {
            Log.e(TAG, "Native PDF generation failed", e)
            onError(e)
        }
    }

    // =========================================================================
    // PAGE 1: COVERING LETTER (कवरिंग पत्र)
    // =========================================================================
    private fun renderCoveringPage(pdfDocument: PdfDocument, bill: Bill, pageNum: Int) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val regularPaint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 11f
        }
        val boldPaint = Paint(regularPaint).apply { isFakeBoldText = true }

        val leftMargin = 45f
        val rightMargin = PAGE_WIDTH - 45f
        var y = 60f

        // Top dispatch line and Date
        canvas.drawText("क्र/स.य.(वि)/सक्ती/................", leftMargin, y, boldPaint)
        val dateText = "दिनांक:- ...................."
        val dateWidth = boldPaint.measureText(dateText)
        canvas.drawText(dateText, rightMargin - dateWidth, y, boldPaint)

        y += 45f
        canvas.drawText("प्रति,", leftMargin, y, boldPaint)
        y += 18f
        canvas.drawText("कार्यपालन यंत्री (सं./स.) संभाग सक्ती,", leftMargin, y, boldPaint)
        y += 18f
        canvas.drawText("छ.ग.राज्य वि.वि.कंपनी लिमिटेड सक्ती,", leftMargin, y, boldPaint)

        y += 35f
        val shortVehicleNo = bill.vehicle.vehicleNo.split(",").firstOrNull()?.trim() ?: bill.vehicle.vehicleNo
        canvas.drawText("विषय :- वाहन क्रमांक $shortVehicleNo देयक भुगतान बाबत।", leftMargin, y, boldPaint)

        y += 22f
        canvas.drawText("संदर्भ :- आपका आदेश क्रमांक ${bill.orderNo} Dt. ${bill.orderDate}", leftMargin, y, boldPaint)

        y += 45f
        val periodText = if (bill.coveringPeriodText.isNotBlank()) bill.coveringPeriodText else "${bill.openingDate} से ${bill.closingDate}"
        val subDiv = bill.subDivisionName.ifBlank { "उपसंभाग सक्ती (Dn.)" }

        val p1Lines = listOf(
            "उपरोक्त विषयांतर्गत लेख है की ${bill.vehicle.ownerName} के द्वारा $subDiv",
            "मे ${bill.vehicle.vehicleNo} बिजली सुधार एवम् मरम्मत हेतु लगाया है। जिसका माह",
            "$periodText तक का बिल प्रस्तुत कर रहे है।"
        )
        for (line in p1Lines) {
            canvas.drawText(line, leftMargin + 25f, y, regularPaint)
            y += 20f
        }

        y += 15f
        canvas.drawText("अतः आपसे निवेदन है की हमारे बिल की आगे की प्रक्रिया और भुगतान करने की कृपा करे।", leftMargin + 25f, y, regularPaint)

        // Signature of Assistant Engineer at bottom right
        y = 660f
        val sigX = rightMargin - 190f
        canvas.drawText("....................................................", sigX, y, boldPaint)
        y += 45f
        canvas.drawText("सहायकयंत्री", sigX + 50f, y, Paint(boldPaint).apply { textSize = 12f })
        y += 18f
        canvas.drawText("छ.ग.रा.वि.वि.क.लिमि. सक्ती", sigX + 20f, y, regularPaint)

        pdfDocument.finishPage(page)
    }

    // =========================================================================
    // PAGE 2: MAIN BILL (मुख्य बिल)
    // =========================================================================
    private fun renderMainBillPage(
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
        val titlePaint = Paint(paint).apply {
            isFakeBoldText = true
            textSize = 15f
        }

        val leftMargin = 38f
        val rightMargin = PAGE_WIDTH - 38f
        val tableWidth = rightMargin - leftMargin
        var y = 48f

        // Top Main Bill Header Title (MISS M. RATHORE for vehicle 4, else ownerName)
        val headerTitle = bill.vehicle.getMainBillHeaderTitle()
        canvas.drawText(headerTitle, leftMargin, y, titlePaint)

        y += 18f
        canvas.drawText("ADD. - ${bill.vehicle.ownerAddress}", leftMargin, y, paint)
        y += 14f
        canvas.drawText("PAN NO. – ${bill.vehicle.panNo}", leftMargin, y, paint)
        y += 14f
        canvas.drawText("GSTIN – ${bill.vehicle.gstin}", leftMargin, y, paint)

        // Horizontal divider line
        y += 10f
        val rulePaint = Paint().apply { color = Color.BLACK; strokeWidth = 1.5f }
        canvas.drawLine(leftMargin, y, rightMargin, y, rulePaint)

        y += 16f
        canvas.drawText("BILL-MONTH – ${bill.billMonth} (${bill.billYear}) / REF. NO. – ${bill.refNo}", leftMargin, y, boldPaint)
        val dateStr = "DATE – ${bill.billDate}"
        canvas.drawText(dateStr, rightMargin - boldPaint.measureText(dateStr), y, boldPaint)

        // To address
        y += 18f
        canvas.drawText("To,", leftMargin, y, boldPaint)
        val toLines = bill.vehicle.toAddress.split("\n")
        for (line in toLines) {
            y += 13f
            canvas.drawText(line.trim(), leftMargin, y, paint)
        }

        // Sub & Ref
        y += 16f
        canvas.drawText("Sub :- Submission Bill of Vehicle no. ${bill.vehicle.vehicleNo}", leftMargin, y, boldPaint)
        y += 14f
        canvas.drawText("Ref :- 1. Your Order No. ${bill.orderNo}", leftMargin, y, paint)
        val orderDateStr = "Date – ${bill.orderDate}"
        canvas.drawText(orderDateStr, rightMargin - paint.measureText(orderDateStr), y, boldPaint)

        y += 13f
        canvas.drawText("       2. The SE (O&M)Circle janjgir's U.O. ${bill.uoNo}", leftMargin, y, paint)
        val uoDateStr = "Date. - ${bill.uoDate}"
        canvas.drawText(uoDateStr, rightMargin - paint.measureText(uoDateStr), y, boldPaint)

        // Centered PARTICULARS underline title
        y += 20f
        val partTitle = "PARTICULARS"
        val partPaint = Paint(boldPaint).apply { textSize = 11f; isUnderlineText = true }
        canvas.drawText(partTitle, (PAGE_WIDTH - partPaint.measureText(partTitle)) / 2f, y, partPaint)

        // MAIN PARTICULARS TABLE
        y += 10f
        val tableTop = y
        val descColWidth = 380f
        val amountColWidth = tableWidth - descColWidth
        val splitX = leftMargin + descColWidth

        data class TableRowData(val desc: String, val amount: String, val isBold: Boolean = false, val bg: Int = Color.WHITE)

        val rows = mutableListOf<TableRowData>()
        rows.add(TableRowData("Opening reading as on ${bill.openingDate}", "${bill.openingKm.toLong()} KM", false))
        rows.add(TableRowData("Closing reading as on ${bill.closingDate}", "${bill.closingKm.toLong()} KM", false))
        rows.add(TableRowData("Total Run covered during period", "${bill.totalRun.toLong()} KM", false))
        rows.add(TableRowData("Monthly charges for 1250 k.m. (Monthly)", String.format("%.2f", bill.monthlyCharges), false))
        rows.add(TableRowData("Extra Run ${bill.extraRun.toLong()} k.m. * Rs. ${String.format("%.2f", bill.extraRate)} Per k.m.", String.format("%.2f", bill.extraAmount), false))
        rows.add(TableRowData("Total (A)", String.format("%.2f", bill.totalA), true, Color.parseColor("#F2F2F2")))

        if (bill.vehicle.driverCount > 0) {
            rows.add(TableRowData("Daily wages including variable D.A.", String.format("%.2f", bill.dailyWages), false))
            rows.add(TableRowData("EPF @ 13.00%", String.format("%.2f", bill.epfAmount), false))
            rows.add(TableRowData("E.S.I.C. @ 3.25%", String.format("%.2f", bill.esicAmount), false))
            rows.add(TableRowData("Bonus @ 8.33%", String.format("%.2f", bill.bonusAmount), false))
            rows.add(TableRowData("Total(B)", String.format("%.2f", bill.totalB), true, Color.parseColor("#F2F2F2")))
            rows.add(TableRowData("Rs. ${String.format("%.2f", bill.totalB)}*${bill.additionalDriverCount} Nos. Additional Driver Wages(B*${bill.additionalDriverCount})", String.format("%.2f", bill.totalC), false))
            rows.add(TableRowData("Total Amount(A+C)", String.format("%.2f", bill.totalAC), true, Color.parseColor("#F2F2F2")))
        }

        if (bill.vehicle.gstEnabled) {
            rows.add(TableRowData("CGST 9%", String.format("%.2f", bill.cgst), false))
            rows.add(TableRowData("SGST 9%", String.format("%.2f", bill.sgst), false))
        }

        rows.add(TableRowData("GRAND TOTAL", String.format("%.2f", bill.grandTotal), true, Color.parseColor("#E0E0E0")))

        val borderPaint = Paint().apply {
            color = Color.parseColor("#333333")
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val bgPaint = Paint().apply { style = Paint.Style.FILL }

        val rowHeight = 16f
        var curY = tableTop

        for (row in rows) {
            // Background fill
            if (row.bg != Color.WHITE) {
                bgPaint.color = row.bg
                canvas.drawRect(leftMargin, curY, rightMargin, curY + rowHeight, bgPaint)
            }
            // Cell borders
            canvas.drawRect(leftMargin, curY, rightMargin, curY + rowHeight, borderPaint)
            canvas.drawLine(splitX, curY, splitX, curY + rowHeight, borderPaint)

            // Text
            val textPaint = if (row.isBold) boldPaint else paint
            canvas.drawText(row.desc, leftMargin + 6f, curY + 11.5f, textPaint)

            val amtText = row.amount
            val amtW = textPaint.measureText(amtText)
            canvas.drawText(amtText, rightMargin - amtW - 6f, curY + 11.5f, textPaint)

            curY += rowHeight
        }

        // SIGNATURE OF OWNER (with ample 65pt space for rubber stamp / seal)
        val sigTopY = curY + 65f
        val sigBoxWidth = 190f
        val sigBoxX = rightMargin - sigBoxWidth

        // Dashed line
        val dashPaint = Paint().apply {
            color = Color.parseColor("#333333")
            style = Paint.Style.STROKE
            strokeWidth = 1f
            pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f)
        }
        canvas.drawLine(sigBoxX, sigTopY, rightMargin, sigTopY, dashPaint)

        val sigText = "Signature Of Owner"
        val sigTextW = boldPaint.measureText(sigText)
        canvas.drawText(sigText, sigBoxX + (sigBoxWidth - sigTextW) / 2f, sigTopY + 14f, boldPaint)

        val ownerSigPaint = Paint(boldPaint).apply { textSize = 10.5f }
        val nameW = ownerSigPaint.measureText(ownerSigName)
        canvas.drawText(ownerSigName, sigBoxX + (sigBoxWidth - nameW) / 2f, sigTopY + 28f, ownerSigPaint)

        pdfDocument.finishPage(page)
    }

    // =========================================================================
    // PAGE 3: CERTIFICATE (प्रमाणपत्र)
    // =========================================================================
    private fun renderCertificatePage(pdfDocument: PdfDocument, bill: Bill, pageNum: Int) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val paint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 11f
        }
        val boldPaint = Paint(paint).apply { isFakeBoldText = true }

        val titlePaint = Paint(boldPaint).apply {
            textSize = 16f
            isUnderlineText = true
        }

        val leftMargin = 45f
        val rightMargin = PAGE_WIDTH - 45f
        var y = 100f

        // Title
        val titleText = "CERTIFICATE"
        val titleW = titlePaint.measureText(titleText)
        canvas.drawText(titleText, (PAGE_WIDTH - titleW) / 2f, y, titlePaint)

        y += 55f
        val p1Lines = listOf(
            "Certificate that the vehicle has been covered under minimum guarantee run 1250 Km (monthly)",
            "and actual run covered ${bill.totalRun.toLong()} Km During the period from ${bill.openingDate} to ${bill.closingDate}.",
            "In the interest of company work."
        )
        for (line in p1Lines) {
            canvas.drawText(line, leftMargin, y, paint)
            y += 24f
        }

        y += 25f
        canvas.drawText("• No any break down during the period .", leftMargin, y, paint)
        y += 25f
        canvas.drawText("• No any amount paid to vehicle owner .", leftMargin, y, paint)
        y += 25f
        canvas.drawText("• The payment of this bill has not been made previously.", leftMargin, y, paint)
        y += 25f
        canvas.drawText("• This bill entered in the log book vol. no. ${bill.logbookVol} . Page No. ${bill.logbookPageFrom} To ${bill.logbookPageTo}", leftMargin, y, paint)

        // Dual Bottom Signatures: JUNIOR ENGINEER (Left) & ASSISTANT ENGINEER (Right)
        y = 660f
        val linePaint = Paint().apply { color = Color.BLACK; strokeWidth = 1f }
        canvas.drawLine(leftMargin + 10f, y, leftMargin + 180f, y, linePaint)
        canvas.drawLine(rightMargin - 180f, y, rightMargin - 10f, y, linePaint)

        y += 18f
        canvas.drawText("JUNIOR ENGINEER", leftMargin + 35f, y, boldPaint)
        canvas.drawText("ASSISTANT ENGINEER", rightMargin - 165f, y, boldPaint)

        y += 16f
        canvas.drawText("C.S.P.D.C.L. SAKTI", leftMargin + 40f, y, boldPaint)
        canvas.drawText("C.S.P.D.C.L. SAKTI", rightMargin - 160f, y, boldPaint)

        pdfDocument.finishPage(page)
    }

    // =========================================================================
    // PAGE 4: TAX INVOICE (टैक्स इनवॉइस)
    // =========================================================================
    private fun renderTaxInvoicePage(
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
            textSize = 8.5f
        }
        val boldPaint = Paint(paint).apply { isFakeBoldText = true }

        val borderPaint = Paint().apply {
            color = Color.parseColor("#333333")
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val bgPaint = Paint().apply { style = Paint.Style.FILL }

        val leftMargin = 36f
        val rightMargin = PAGE_WIDTH - 36f
        val tableW = rightMargin - leftMargin
        var y = 45f

        // Top TAX INVOICE Header Bar
        bgPaint.color = Color.parseColor("#E0E0E0")
        canvas.drawRect(leftMargin, y, rightMargin, y + 20f, bgPaint)
        canvas.drawRect(leftMargin, y, rightMargin, y + 20f, borderPaint)

        val headerText = "TAX INVOICE"
        val headerPaint = Paint(boldPaint).apply { textSize = 11f; isUnderlineText = true }
        canvas.drawText(headerText, (PAGE_WIDTH - headerPaint.measureText(headerText)) / 2f, y + 14.5f, headerPaint)

        // Top 2-Column Info Box: M/S & Invoice Info
        y += 24f
        val box1Height = 55f
        val halfW = tableW / 2f
        val midX = leftMargin + halfW

        canvas.drawRect(leftMargin, y, rightMargin, y + box1Height, borderPaint)
        canvas.drawLine(midX, y, midX, y + box1Height, borderPaint)

        // Left: M/S
        var by = y + 12f
        canvas.drawText("M/S ${bill.vehicle.ownerName}", leftMargin + 6f, by, boldPaint)
        by += 11f
        canvas.drawText("ADD. – ${bill.vehicle.ownerAddress}", leftMargin + 6f, by, paint)
        by += 11f
        canvas.drawText("GSTN - ${bill.vehicle.gstin}", leftMargin + 6f, by, paint)
        by += 11f
        val vendorNo = bill.vehicle.vendorNo.ifBlank { "318806" }
        canvas.drawText("Vendor No. - $vendorNo | Mobile No. - 9630565781", leftMargin + 6f, by, paint)

        // Right: Invoice & Order
        by = y + 12f
        canvas.drawText("Invoice No. : ${bill.refNo}", midX + 6f, by, boldPaint)
        by += 11f
        canvas.drawText("Date : ${bill.billDate}", midX + 6f, by, paint)
        by += 11f
        canvas.drawText("Order No. : ${bill.orderNo}", midX + 6f, by, paint)
        by += 11f
        canvas.drawText("Date : ${bill.orderDate}", midX + 6f, by, paint)

        // Receiver & Consignee Box
        y += box1Height
        val box2Height = 65f
        canvas.drawRect(leftMargin, y, rightMargin, y + box2Height, borderPaint)
        canvas.drawLine(midX, y, midX, y + box2Height, borderPaint)

        // Left: Receiver
        by = y + 12f
        canvas.drawText("Invoice to : R.A.O. CSPDCL RAIGARH", leftMargin + 6f, by, boldPaint)
        by += 11f
        canvas.drawText("Detail of Receiver : (Billed To)", leftMargin + 6f, by, Paint(boldPaint).apply { isUnderlineText = true })
        by += 10f
        val receiverName = bill.receiverName.ifBlank { "Assistant Engineer (Dn.)" }
        canvas.drawText("Name : $receiverName", leftMargin + 6f, by, paint)
        by += 10f
        canvas.drawText("Address : CSPDCL SAKTI", leftMargin + 6f, by, paint)
        by += 10f
        canvas.drawText("GSTN : 22AADCC6047K1ZR | State : Chhattisgarh (22)", leftMargin + 6f, by, paint)

        // Right: Consignee
        by = y + 12f
        canvas.drawText("Detail of Consignee : (Shipped To)", midX + 6f, by, Paint(boldPaint).apply { isUnderlineText = true })
        by += 11f
        canvas.drawText("Name : Executive Engineer (O&M) Dn.", midX + 6f, by, paint)
        by += 10f
        canvas.drawText("Address : CSPDCL SAKTI", midX + 6f, by, paint)
        by += 10f
        canvas.drawText("GSTN Of Buyer : 22AADCC6047K1ZR", midX + 6f, by, paint)
        by += 10f
        canvas.drawText("State : Chhattisgarh, Code : 22", midX + 6f, by, paint)

        // 9-Column Items Table
        y += box2Height + 6f
        val colWidths = floatArrayOf(24f, 150f, 44f, 75f, 42f, 42f, 32f, 48f, 66f) // sum = 523f (exact tableW)
        val colHeaders = listOf("SN.", "Description", "HSN/SAC", "Total Basic", "SGST (9%)", "CGST (9%)", "IGST", "Total GST", "Grand Total")

        // Draw Table Header
        val headerH = 22f
        bgPaint.color = Color.parseColor("#F2F2F2")
        canvas.drawRect(leftMargin, y, rightMargin, y + headerH, bgPaint)
        canvas.drawRect(leftMargin, y, rightMargin, y + headerH, borderPaint)

        var cx = leftMargin
        for (i in colWidths.indices) {
            if (i > 0) canvas.drawLine(cx, y, cx, y + headerH, borderPaint)
            val hText = colHeaders[i]
            canvas.drawText(hText, cx + 3f, y + 14f, boldPaint)
            cx += colWidths[i]
        }

        // Draw Table Data Row
        y += headerH
        val rowH = 40f
        canvas.drawRect(leftMargin, y, rightMargin, y + rowH, borderPaint)

        cx = leftMargin
        for (i in colWidths.indices) {
            if (i > 0) canvas.drawLine(cx, y, cx, y + rowH, borderPaint)
            val w = colWidths[i]
            when (i) {
                0 -> canvas.drawText("01.", cx + 6f, y + 16f, paint)
                1 -> {
                    // Description
                    canvas.drawText("Order for Hiring of Vehicle", cx + 4f, y + 12f, paint)
                    canvas.drawText("(${bill.vehicle.vehicleNo}) SAKTI TOWN", cx + 4f, y + 23f, boldPaint)
                    canvas.drawText("UNDER E.E (O&M) CSPDCL SAKTI", cx + 4f, y + 34f, paint)
                }
                2 -> canvas.drawText("9985", cx + 8f, y + 16f, paint)
                3 -> {
                    val t = String.format("%.2f", bill.totalAC)
                    canvas.drawText(t, cx + w - paint.measureText(t) - 4f, y + 16f, paint)
                }
                4 -> {
                    val t = String.format("%.2f", bill.sgst)
                    canvas.drawText(t, cx + w - paint.measureText(t) - 4f, y + 16f, paint)
                }
                5 -> {
                    val t = String.format("%.2f", bill.cgst)
                    canvas.drawText(t, cx + w - paint.measureText(t) - 4f, y + 16f, paint)
                }
                6 -> {
                    val t = "0.00"
                    canvas.drawText(t, cx + w - paint.measureText(t) - 4f, y + 16f, paint)
                }
                7 -> {
                    val t = String.format("%.2f", bill.cgst + bill.sgst)
                    canvas.drawText(t, cx + w - paint.measureText(t) - 4f, y + 16f, paint)
                }
                8 -> {
                    val t = String.format("%.2f", bill.grandTotal)
                    canvas.drawText(t, cx + w - boldPaint.measureText(t) - 4f, y + 16f, boldPaint)
                }
            }
            cx += w
        }

        y += rowH + 8f
        canvas.drawText("Bill Period :- ${bill.openingDate} to ${bill.closingDate}", leftMargin, y, boldPaint)

        // Bank Details & Summary Table (3 Columns)
        y += 8f
        val bCol1W = 285f
        val bCol2W = 135f
        val bCol3W = tableW - bCol1W - bCol2W // 103f
        val bRowH = 15f

        val bankRows = listOf(
            Triple("Name of Firm: M/S ${bill.vehicle.ownerName}", "Total Basic Amount :-", String.format("%.2f", bill.totalAC)),
            Triple("Name of Bank: ${bill.vehicle.bankName}", "SGST Amount :-", String.format("%.2f", bill.sgst)),
            Triple("Bank Account No.: ${bill.vehicle.bankAccount}", "CGST Amount :-", String.format("%.2f", bill.cgst)),
            Triple("Ifsc code: ${bill.vehicle.ifscCode}", "IGST Amount :-", "0.00"),
            Triple("Branch Name: ${bill.vehicle.branchName}", "Total GST Amount :-", String.format("%.2f", bill.cgst + bill.sgst)),
            Triple("Remark:", "Grand Total :-", String.format("%.2f", bill.grandTotal))
        )

        for ((c1, c2, c3) in bankRows) {
            val isTotalRow = c2.startsWith("Grand Total")
            if (isTotalRow) {
                bgPaint.color = Color.parseColor("#E0E0E0")
                canvas.drawRect(leftMargin, y, rightMargin, y + bRowH, bgPaint)
            }
            canvas.drawRect(leftMargin, y, rightMargin, y + bRowH, borderPaint)
            canvas.drawLine(leftMargin + bCol1W, y, leftMargin + bCol1W, y + bRowH, borderPaint)
            canvas.drawLine(leftMargin + bCol1W + bCol2W, y, leftMargin + bCol1W + bCol2W, y + bRowH, borderPaint)

            canvas.drawText(c1, leftMargin + 4f, y + 11f, boldPaint)
            canvas.drawText(c2, leftMargin + bCol1W + 4f, y + 11f, boldPaint)

            val amtW = boldPaint.measureText(c3)
            canvas.drawText(c3, rightMargin - amtW - 4f, y + 11f, boldPaint)

            y += bRowH
        }

        // Authorised Signatory block at bottom right
        y += 45f
        val sigX = rightMargin - 190f
        val linePaint = Paint().apply { color = Color.BLACK; strokeWidth = 1f }
        canvas.drawLine(sigX, y, rightMargin, y, linePaint)
        y += 14f
        canvas.drawText("For M/s. ${bill.vehicle.ownerName}", sigX + 15f, y, boldPaint)
        y += 13f
        canvas.drawText("Authorised Signatory ($ownerSigName)", sigX + 10f, y, paint)

        pdfDocument.finishPage(page)
    }

    // =========================================================================
    // PAGE 5+: DRIVER SALARY SLIP (सैलरी स्लिप)
    // =========================================================================
    private fun renderSalarySlipPage(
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
            textSize = 9.5f
        }
        val boldPaint = Paint(paint).apply { isFakeBoldText = true }

        val borderPaint = Paint().apply {
            color = Color.parseColor("#000000")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val bgPaint = Paint().apply { style = Paint.Style.FILL }

        val leftMargin = 40f
        val rightMargin = PAGE_WIDTH - 40f
        val tableW = rightMargin - leftMargin
        var y = 50f

        // Bordered Header: SALARY SLIP
        val slipBoxW = 160f
        val slipBoxH = 28f
        val slipBoxX = (PAGE_WIDTH - slipBoxW) / 2f
        val thickBorder = Paint(borderPaint).apply { strokeWidth = 1.8f }
        canvas.drawRect(slipBoxX, y, slipBoxX + slipBoxW, y + slipBoxH, thickBorder)

        val slipTitle = "SALARY SLIP"
        val slipTitlePaint = Paint(boldPaint).apply { textSize = 14f }
        val stW = slipTitlePaint.measureText(slipTitle)
        canvas.drawText(slipTitle, slipBoxX + (slipBoxW - stW) / 2f, y + 19f, slipTitlePaint)

        // Contractor & Driver Meta Information
        y += 45f
        canvas.drawText("Contractor Name :", leftMargin, y, boldPaint)
        canvas.drawText(bill.vehicle.ownerName, leftMargin + 110f, y, boldPaint)

        y += 18f
        canvas.drawText("Employee Name   :", leftMargin, y, boldPaint)
        canvas.drawText(driverName, leftMargin + 110f, y, boldPaint)

        y += 18f
        canvas.drawText("Designation     :", leftMargin, y, boldPaint)
        canvas.drawText("DRIVER", leftMargin + 110f, y, boldPaint)

        y += 18f
        canvas.drawText("BILL PERIOD     :", leftMargin, y, boldPaint)
        canvas.drawText("${bill.openingDate} TO ${bill.closingDate}", leftMargin + 110f, y, boldPaint)

        // Header: SALARY PAYMENT DETAIL
        y += 26f
        val secPaint = Paint(boldPaint).apply { textSize = 10.5f }
        val secTitle1 = "SALARY PAYMENT DETAIL"
        val st1W = secPaint.measureText(secTitle1)
        canvas.drawText(secTitle1, (PAGE_WIDTH - st1W) / 2f, y, secPaint)
        canvas.drawLine(leftMargin, y + 5f, rightMargin, y + 5f, borderPaint)

        // 6-Column Monthly Salary Breakdown Table
        y += 12f
        val colWidths = floatArrayOf(80f, 95f, 65f, 85f, 95f, 95f) // sum = 515f (matches tableW)
        val headers = listOf("MONTH", "DAILY WAGES\nINC. DA", "BONUS", "GROSS\nSALARY", "DEDUCTION\n(EPF+ESIC)", "NET SALARY\nPAID")

        val thHeight = 24f
        bgPaint.color = Color.parseColor("#F2F2F2")
        canvas.drawRect(leftMargin, y, rightMargin, y + thHeight, bgPaint)
        canvas.drawRect(leftMargin, y, rightMargin, y + thHeight, borderPaint)

        var cx = leftMargin
        for (i in colWidths.indices) {
            if (i > 0) canvas.drawLine(cx, y, cx, y + thHeight, borderPaint)
            val hLines = headers[i].split("\n")
            if (hLines.size == 1) {
                canvas.drawText(hLines[0], cx + 6f, y + 15f, boldPaint)
            } else {
                canvas.drawText(hLines[0], cx + 4f, y + 10f, boldPaint)
                canvas.drawText(hLines[1], cx + 4f, y + 20f, boldPaint)
            }
            cx += colWidths[i]
        }

        // 3 Month Rows
        val idx = monthNames.indexOf(bill.billMonth.uppercase())
        val prevM1 = if (idx >= 1) monthNames[idx - 1] else monthNames[11]
        val prevM2 = if (idx >= 2) monthNames[idx - 2] else (if (idx == 1) monthNames[11] else monthNames[10])

        val salaryRows = listOf(
            listOf(prevM2, "11,810", "983", "12,793", "1,506", "11,287"),
            listOf(prevM1, "11,810", "983", "12,793", "1,506", "11,287"),
            listOf(bill.billMonth, "11,810", "983", "12,793", "1,506", "11,287")
        )

        y += thHeight
        val rowH = 18f
        for ((rIdx, rData) in salaryRows.withIndex()) {
            val isCurrent = rIdx == 2
            canvas.drawRect(leftMargin, y, rightMargin, y + rowH, borderPaint)
            cx = leftMargin
            for (cIdx in colWidths.indices) {
                if (cIdx > 0) canvas.drawLine(cx, y, cx, y + rowH, borderPaint)
                val text = rData[cIdx]
                val tPaint = if (isCurrent) boldPaint else paint
                val textW = tPaint.measureText(text)
                // Center or right align numbers
                val tx = if (cIdx == 0) cx + 6f else cx + (colWidths[cIdx] - textW) / 2f
                canvas.drawText(text, tx, y + 12.5f, tPaint)
                cx += colWidths[cIdx]
            }
            y += rowH
        }

        // Total Net Salary Footer
        val fH = 20f
        canvas.drawRect(leftMargin, y, rightMargin, y + fH, borderPaint)
        val col1to5W = colWidths[0] + colWidths[1] + colWidths[2] + colWidths[3] + colWidths[4]
        canvas.drawLine(leftMargin + col1to5W, y, leftMargin + col1to5W, y + fH, borderPaint)

        val totalNetLabel = "TOTAL NET SALARY"
        val tnlW = boldPaint.measureText(totalNetLabel)
        canvas.drawText(totalNetLabel, leftMargin + col1to5W - tnlW - 10f, y + 14f, boldPaint)

        val totalNetAmt = "33,861"
        val tnaW = boldPaint.measureText(totalNetAmt)
        canvas.drawText(totalNetAmt, leftMargin + col1to5W + (colWidths[5] - tnaW) / 2f, y + 14f, boldPaint)

        // Section: PAYMENT INFORMATION (MONTH WISE)
        y += fH + 24f
        val secTitle2 = "PAYMENT INFORMATION (MONTH WISE)"
        val st2W = secPaint.measureText(secTitle2)
        canvas.drawText(secTitle2, (PAGE_WIDTH - st2W) / 2f, y, secPaint)
        canvas.drawLine(leftMargin, y + 5f, rightMargin, y + 5f, borderPaint)

        // 3-Column Payment Info Table
        y += 12f
        val pColW = floatArrayOf(150f, 180f, 185f)
        val pHeaders = listOf("MONTH", "PAYMENT MODE", "PAYMENT DATE")

        bgPaint.color = Color.parseColor("#F2F2F2")
        canvas.drawRect(leftMargin, y, rightMargin, y + thHeight, bgPaint)
        canvas.drawRect(leftMargin, y, rightMargin, y + thHeight, borderPaint)

        cx = leftMargin
        for (i in pColW.indices) {
            if (i > 0) canvas.drawLine(cx, y, cx, y + thHeight, borderPaint)
            val hText = pHeaders[i]
            val hw = boldPaint.measureText(hText)
            canvas.drawText(hText, cx + (pColW[i] - hw) / 2f, y + 15f, boldPaint)
            cx += pColW[i]
        }

        val payRows = listOf(
            listOf(prevM2, bill.salaryPayMode, bill.salaryPayDate),
            listOf(prevM1, bill.salaryPayMode, bill.salaryPayDate),
            listOf(bill.billMonth, bill.salaryPayMode, bill.salaryPayDate)
        )

        y += thHeight
        for ((rIdx, rData) in payRows.withIndex()) {
            val isCurrent = rIdx == 2
            canvas.drawRect(leftMargin, y, rightMargin, y + rowH, borderPaint)
            cx = leftMargin
            for (cIdx in pColW.indices) {
                if (cIdx > 0) canvas.drawLine(cx, y, cx, y + rowH, borderPaint)
                val text = rData[cIdx]
                val tPaint = if (isCurrent) boldPaint else paint
                val textW = tPaint.measureText(text)
                val tx = cx + (pColW[cIdx] - textW) / 2f
                canvas.drawText(text, tx, y + 12.5f, tPaint)
                cx += pColW[cIdx]
            }
            y += rowH
        }

        // Total Net Paid in Words Footer
        val pfH = 32f
        canvas.drawRect(leftMargin, y, rightMargin, y + pfH, borderPaint)
        canvas.drawLine(leftMargin + pColW[0], y, leftMargin + pColW[0], y + pfH, borderPaint)

        canvas.drawText("TOTAL NET PAID", leftMargin + 8f, y + 18f, boldPaint)

        canvas.drawText("33,861 /-", leftMargin + pColW[0] + 8f, y + 13f, boldPaint)
        val wordsPaint = Paint(paint).apply { textSize = 8.5f }
        canvas.drawText("( IN WORDS: THIRTY THREE THOUSAND EIGHT HUNDRED AND SIXTY ONE RUPEES ONLY )", leftMargin + pColW[0] + 8f, y + 25f, wordsPaint)

        // Dual Bottom Signatures: Employee (Left) & Owner (Right)
        y = 690f
        val sigLinePaint = Paint().apply { color = Color.BLACK; strokeWidth = 1f }
        canvas.drawLine(leftMargin + 10f, y, leftMargin + 180f, y, sigLinePaint)
        canvas.drawLine(rightMargin - 190f, y, rightMargin - 10f, y, sigLinePaint)

        y += 14f
        canvas.drawText("Signature Of The Employee", leftMargin + 25f, y, boldPaint)
        canvas.drawText("Signature Of The Owner", rightMargin - 170f, y, boldPaint)

        y += 13f
        canvas.drawText("( Received in Cash )", leftMargin + 45f, y, paint)
        canvas.drawText(ownerSigName, rightMargin - 160f, y, boldPaint)

        pdfDocument.finishPage(page)
    }
}
