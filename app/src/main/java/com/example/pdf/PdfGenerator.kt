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

    /**
     * Generates a genuine, beautifully formatted A4 .pdf file on disk matching
     * the in-app preview with large, balanced typography, crisp borders, and properly placed signature blocks.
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

            // 1. Covering Letter (if selected / ALL)
            if ((documentType == PrintDocumentType.ALL && bill.includeCovering) || documentType == PrintDocumentType.COVERING_ONLY) {
                renderCoveringPage(pdfDocument, bill, pageIndex++)
            }

            // 2. Main Bill & Certificate
            if (documentType == PrintDocumentType.ALL || documentType == PrintDocumentType.BILL_SET || documentType == PrintDocumentType.SALARY_ONLY) {
                renderMainBillPage(pdfDocument, bill, ownerSignatureName, pageIndex++)
                renderCertificatePage(pdfDocument, bill, pageIndex++)
                if (bill.vehicle.gstEnabled) {
                    renderTaxInvoicePage(pdfDocument, bill, ownerSignatureName, pageIndex++)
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
    // PAGE 1: COVERING LETTER (कवरिंग पत्र) - Natural, Well-Balanced Spacing
    // =========================================================================
    private fun renderCoveringPage(pdfDocument: PdfDocument, bill: Bill, pageNum: Int) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val regularPaint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 13f
        }
        val boldPaint = Paint(regularPaint).apply { isFakeBoldText = true }

        val leftMargin = 45f
        val rightMargin = PAGE_WIDTH - 45f
        var y = 70f

        // Top dispatch number and date
        canvas.drawText("क्र/स.य.(वि)/सक्ती/................", leftMargin, y, boldPaint)
        val dateText = "दिनांक:- ...................."
        val dateWidth = boldPaint.measureText(dateText)
        canvas.drawText(dateText, rightMargin - dateWidth, y, boldPaint)

        y += 50f
        canvas.drawText("प्रति,", leftMargin, y, boldPaint)
        y += 24f
        canvas.drawText("कार्यपालन यंत्री (सं./स.) संभाग सक्ती,", leftMargin, y, boldPaint)
        y += 24f
        canvas.drawText("छ.ग.राज्य वि.वि.कंपनी लिमिटेड सक्ती,", leftMargin, y, boldPaint)

        y += 42f
        val shortVehicleNo = bill.vehicle.vehicleNo.split(",").firstOrNull()?.trim() ?: bill.vehicle.vehicleNo
        val subPaint = Paint(boldPaint).apply { textSize = 13.5f }
        canvas.drawText("विषय :- वाहन क्रमांक $shortVehicleNo देयक भुगतान बाबत।", leftMargin, y, subPaint)

        y += 28f
        canvas.drawText("संदर्भ :- आपका आदेश क्रमांक ${bill.orderNo} Dt. ${bill.orderDate}", leftMargin, y, boldPaint)

        y += 50f
        val periodText = if (bill.coveringPeriodText.isNotBlank()) bill.coveringPeriodText else "${bill.openingDate} से ${bill.closingDate}"
        val subDiv = bill.subDivisionName.ifBlank { "उपसंभाग सक्ती (Dn.)" }

        val p1Lines = listOf(
            "उपरोक्त विषयांतर्गत लेख है की ${bill.vehicle.ownerName} के द्वारा $subDiv",
            "मे ${bill.vehicle.vehicleNo} बिजली सुधार एवम् मरम्मत हेतु लगाया है। जिसका माह",
            "$periodText तक का बिल प्रस्तुत कर रहे है।"
        )
        for (line in p1Lines) {
            canvas.drawText(line, leftMargin + 30f, y, regularPaint)
            y += 26f
        }

        y += 22f
        canvas.drawText("अतः आपसे निवेदन है की हमारे बिल की आगे की प्रक्रिया और भुगतान करने की कृपा करे।", leftMargin + 30f, y, regularPaint)

        // Assistant Engineer Signature Block: moved 3 lines down for ample seal and signature space
        y += 115f
        val sigX = rightMargin - 210f
        canvas.drawText("....................................................", sigX, y, boldPaint)
        y += 42f
        canvas.drawText("सहायकयंत्री", sigX + 60f, y, Paint(boldPaint).apply { textSize = 14f })
        y += 22f
        canvas.drawText("छ.ग.रा.वि.वि.क.लिमि. सक्ती", sigX + 25f, y, regularPaint)

        pdfDocument.finishPage(page)
    }

    // =========================================================================
    // PAGE 2: MAIN BILL (मुख्य बिल) - Clear, Large Font, Signature Right Below Table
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
            textSize = 11.5f
        }
        val boldPaint = Paint(paint).apply { isFakeBoldText = true }
        val titlePaint = Paint(paint).apply {
            isFakeBoldText = true
            textSize = 18f
            letterSpacing = 0.04f
        }

        val leftMargin = 38f
        val rightMargin = PAGE_WIDTH - 38f
        val tableWidth = rightMargin - leftMargin // 519 points
        var y = 52f

        // Top Main Bill Header Title (MISS M. RATHORE for vehicle 4, else ownerName)
        val headerTitle = bill.vehicle.getMainBillHeaderTitle()
        canvas.drawText(headerTitle, leftMargin, y, titlePaint)

        y += 22f
        canvas.drawText("ADD. - ${bill.vehicle.ownerAddress}", leftMargin, y, paint)
        y += 16f
        canvas.drawText("PAN NO. – ${bill.vehicle.panNo} | GSTIN – ${bill.vehicle.gstin}", leftMargin, y, paint)

        // 2pt black horizontal dividing line
        y += 12f
        val rulePaint = Paint().apply { color = Color.BLACK; strokeWidth = 2f }
        canvas.drawLine(leftMargin, y, rightMargin, y, rulePaint)

        y += 18f
        val billMonthDatePaint = Paint(boldPaint).apply { textSize = 12.5f }
        canvas.drawText("BILL-MONTH – ${bill.billMonth} (${bill.billYear}) / REF. NO. – ${bill.refNo}", leftMargin, y, billMonthDatePaint)
        val dateStr = "DATE – ${bill.billDate}"
        canvas.drawText(dateStr, rightMargin - billMonthDatePaint.measureText(dateStr), y, billMonthDatePaint)

        // To Address block
        y += 20f
        canvas.drawText("To,", leftMargin, y, boldPaint)
        val toLines = bill.vehicle.toAddress.split("\n")
        for (line in toLines) {
            y += 15f
            canvas.drawText(line.trim(), leftMargin, y, paint)
        }

        // Sub & Ref lines
        y += 18f
        val subPaint = Paint(boldPaint).apply { textSize = 12f }
        canvas.drawText("Sub :- Submission Bill of Vehicle no. ${bill.vehicle.vehicleNo}", leftMargin, y, subPaint)
        y += 16f
        canvas.drawText("Ref :- 1. Your Order No. ${bill.orderNo}", leftMargin, y, paint)
        val orderDateStr = "Date – ${bill.orderDate}"
        canvas.drawText(orderDateStr, rightMargin - boldPaint.measureText(orderDateStr), y, boldPaint)

        y += 15f
        canvas.drawText("       2. The SE (O&M)Circle janjgir's U.O. ${bill.uoNo}", leftMargin, y, paint)
        val uoDateStr = "Date. - ${bill.uoDate}"
        canvas.drawText(uoDateStr, rightMargin - boldPaint.measureText(uoDateStr), y, boldPaint)

        // Centered underlined PARTICULARS heading
        y += 22f
        val partTitle = "PARTICULARS"
        val partPaint = Paint(boldPaint).apply { textSize = 13.5f; isUnderlineText = true }
        canvas.drawText(partTitle, (PAGE_WIDTH - partPaint.measureText(partTitle)) / 2f, y, partPaint)

        // ==================== PARTICULARS TABLE ====================
        y += 12f
        val tableTop = y
        val descColWidth = 370f
        val amountColWidth = tableWidth - descColWidth // 149f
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
            color = Color.parseColor("#222222")
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        val bgPaint = Paint().apply { style = Paint.Style.FILL }

        val regularRowHeight = 24f
        val grandTotalRowHeight = 29f
        var curY = tableTop

        for (row in rows) {
            val isGrandTotal = row.desc == "GRAND TOTAL"
            val rowH = if (isGrandTotal) grandTotalRowHeight else regularRowHeight

            // Fill background
            if (row.bg != Color.WHITE) {
                bgPaint.color = row.bg
                canvas.drawRect(leftMargin, curY, rightMargin, curY + rowH, bgPaint)
            }

            // Cell borders
            canvas.drawRect(leftMargin, curY, rightMargin, curY + rowH, borderPaint)
            canvas.drawLine(splitX, curY, splitX, curY + rowH, borderPaint)

            // Cell text
            val textPaint = when {
                isGrandTotal -> Paint(boldPaint).apply { textSize = 13.5f }
                row.isBold -> Paint(boldPaint).apply { textSize = 12f }
                else -> paint
            }

            val textBaseline = if (isGrandTotal) curY + 20f else curY + 16.5f
            canvas.drawText(row.desc, leftMargin + 8f, textBaseline, textPaint)

            val amtText = row.amount
            val amtPaint = if (row.isBold || isGrandTotal) textPaint else Paint(boldPaint).apply { textSize = 11.5f }
            val amtW = amtPaint.measureText(amtText)
            canvas.drawText(amtText, rightMargin - amtW - 8f, textBaseline, amtPaint)

            curY += rowH
        }

        // ==================== OWNER SIGNATURE BLOCK ====================
        // Moved 3 lines down (80pt gap) for generous seal/rubber stamp and physical signature space
        val sigTopY = curY + 80f
        val sigBoxWidth = 220f
        val sigBoxX = rightMargin - sigBoxWidth

        val dashPaint = Paint().apply {
            color = Color.parseColor("#222222")
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
            pathEffect = DashPathEffect(floatArrayOf(5f, 5f), 0f)
        }
        canvas.drawLine(sigBoxX, sigTopY, rightMargin, sigTopY, dashPaint)

        val sigText = "Signature Of Owner"
        val sigLabelPaint = Paint(boldPaint).apply { textSize = 12f }
        val sigTextW = sigLabelPaint.measureText(sigText)
        canvas.drawText(sigText, sigBoxX + (sigBoxWidth - sigTextW) / 2f, sigTopY + 16f, sigLabelPaint)

        val ownerSigPaint = Paint(boldPaint).apply { textSize = 13f }
        val nameW = ownerSigPaint.measureText(ownerSigName)
        canvas.drawText(ownerSigName, sigBoxX + (sigBoxWidth - nameW) / 2f, sigTopY + 34f, ownerSigPaint)

        pdfDocument.finishPage(page)
    }

    // =========================================================================
    // PAGE 3: CERTIFICATE (प्रमाणपत्र) - Natural Spacing Below Text
    // =========================================================================
    private fun renderCertificatePage(pdfDocument: PdfDocument, bill: Bill, pageNum: Int) {
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val paint = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 13.5f
        }
        val boldPaint = Paint(paint).apply { isFakeBoldText = true }

        val titlePaint = Paint(boldPaint).apply {
            textSize = 19f
            isUnderlineText = true
            letterSpacing = 0.05f
        }

        val leftMargin = 45f
        val rightMargin = PAGE_WIDTH - 45f
        var y = 110f

        // Centered CERTIFICATE title
        val titleText = "CERTIFICATE"
        val titleW = titlePaint.measureText(titleText)
        canvas.drawText(titleText, (PAGE_WIDTH - titleW) / 2f, y, titlePaint)

        y += 65f
        val p1Lines = listOf(
            "Certificate that the vehicle has been covered under minimum guarantee run 1250 Km (monthly)",
            "and actual run covered ${bill.totalRun.toLong()} Km During the period from ${bill.openingDate} to ${bill.closingDate}.",
            "In the interest of company work."
        )
        for (line in p1Lines) {
            canvas.drawText(line, leftMargin, y, paint)
            y += 30f
        }

        y += 24f
        canvas.drawText("• No any break down during the period .", leftMargin, y, paint)
        y += 30f
        canvas.drawText("• No any amount paid to vehicle owner .", leftMargin, y, paint)
        y += 30f
        canvas.drawText("• The payment of this bill has not been made previously.", leftMargin, y, paint)
        y += 30f
        canvas.drawText("• This bill entered in the log book vol. no. ${bill.logbookVol} . Page No. ${bill.logbookPageFrom} To ${bill.logbookPageTo}", leftMargin, y, paint)

        // Dual Bottom Signatures: Positioned comfortably below text (not pushed to an extreme distant abyss)
        y += 75f
        val linePaint = Paint().apply { color = Color.BLACK; strokeWidth = 1.5f }
        canvas.drawLine(leftMargin + 10f, y, leftMargin + 200f, y, linePaint)
        canvas.drawLine(rightMargin - 200f, y, rightMargin - 10f, y, linePaint)

        y += 22f
        canvas.drawText("JUNIOR ENGINEER", leftMargin + 40f, y, boldPaint)
        canvas.drawText("ASSISTANT ENGINEER", rightMargin - 180f, y, boldPaint)

        y += 18f
        canvas.drawText("C.S.P.D.C.L. SAKTI", leftMargin + 45f, y, boldPaint)
        canvas.drawText("C.S.P.D.C.L. SAKTI", rightMargin - 175f, y, boldPaint)

        pdfDocument.finishPage(page)
    }

    // =========================================================================
    // PAGE 4: TAX INVOICE (टैक्स इनवॉइस) - Clear, Professional GST Layout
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
            textSize = 10f
        }
        val boldPaint = Paint(paint).apply { isFakeBoldText = true }

        val borderPaint = Paint().apply {
            color = Color.parseColor("#222222")
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        val bgPaint = Paint().apply { style = Paint.Style.FILL }

        val leftMargin = 36f
        val rightMargin = PAGE_WIDTH - 36f
        val tableW = rightMargin - leftMargin // 523f
        var y = 48f

        // Top TAX INVOICE Header Bar
        bgPaint.color = Color.parseColor("#E0E0E0")
        canvas.drawRect(leftMargin, y, rightMargin, y + 26f, bgPaint)
        canvas.drawRect(leftMargin, y, rightMargin, y + 26f, borderPaint)

        val headerText = "TAX INVOICE"
        val headerPaint = Paint(boldPaint).apply { textSize = 13.5f; isUnderlineText = true }
        canvas.drawText(headerText, (PAGE_WIDTH - headerPaint.measureText(headerText)) / 2f, y + 18f, headerPaint)

        // Top 2-Column Info Box: M/S & Invoice Info
        y += 30f
        val box1Height = 68f
        val halfW = tableW / 2f
        val midX = leftMargin + halfW

        canvas.drawRect(leftMargin, y, rightMargin, y + box1Height, borderPaint)
        canvas.drawLine(midX, y, midX, y + box1Height, borderPaint)

        // Left: M/S
        var by = y + 15f
        val firmTitle = Paint(boldPaint).apply { textSize = 11f }
        canvas.drawText("M/S ${bill.vehicle.ownerName}", leftMargin + 8f, by, firmTitle)
        by += 13.5f
        canvas.drawText("ADD. – ${bill.vehicle.ownerAddress}", leftMargin + 8f, by, paint)
        by += 13.5f
        canvas.drawText("GSTN - ${bill.vehicle.gstin}", leftMargin + 8f, by, paint)
        by += 13.5f
        val vendorNo = bill.vehicle.vendorNo.ifBlank { "318806" }
        canvas.drawText("Vendor No. - $vendorNo | Mobile No. - 9630565781", leftMargin + 8f, by, paint)

        // Right: Invoice & Order
        by = y + 15f
        canvas.drawText("Invoice No. : ${bill.refNo}", midX + 8f, by, firmTitle)
        by += 13.5f
        canvas.drawText("Date : ${bill.billDate}", midX + 8f, by, paint)
        by += 13.5f
        canvas.drawText("Order No. : ${bill.orderNo}", midX + 8f, by, paint)
        by += 13.5f
        canvas.drawText("Date : ${bill.orderDate}", midX + 8f, by, paint)

        // Receiver & Consignee Box
        y += box1Height
        val box2Height = 78f
        canvas.drawRect(leftMargin, y, rightMargin, y + box2Height, borderPaint)
        canvas.drawLine(midX, y, midX, y + box2Height, borderPaint)

        // Left: Receiver
        by = y + 15f
        canvas.drawText("Invoice to : R.A.O. CSPDCL RAIGARH", leftMargin + 8f, by, boldPaint)
        by += 13.5f
        canvas.drawText("Detail of Receiver : (Billed To)", leftMargin + 8f, by, Paint(boldPaint).apply { isUnderlineText = true })
        by += 12.5f
        val receiverName = bill.receiverName.ifBlank { "Assistant Engineer (Dn.)" }
        canvas.drawText("Name : $receiverName", leftMargin + 8f, by, paint)
        by += 12.5f
        canvas.drawText("Address : CSPDCL SAKTI", leftMargin + 8f, by, paint)
        by += 12.5f
        canvas.drawText("GSTN : 22AADCC6047K1ZR | State : Chhattisgarh (22)", leftMargin + 8f, by, paint)

        // Right: Consignee
        by = y + 15f
        canvas.drawText("Detail of Consignee : (Shipped To)", midX + 8f, by, Paint(boldPaint).apply { isUnderlineText = true })
        by += 13.5f
        canvas.drawText("Name : Executive Engineer (O&M) Dn.", midX + 8f, by, paint)
        by += 12.5f
        canvas.drawText("Address : CSPDCL SAKTI", midX + 8f, by, paint)
        by += 12.5f
        canvas.drawText("GSTN Of Buyer : 22AADCC6047K1ZR", midX + 8f, by, paint)
        by += 12.5f
        canvas.drawText("State : Chhattisgarh, Code : 22", midX + 8f, by, paint)

        // 9-Column Items Table
        y += box2Height + 8f
        val colWidths = floatArrayOf(24f, 150f, 44f, 75f, 42f, 42f, 32f, 48f, 66f) // sum = 523f
        val colHeaders = listOf("SN.", "Description", "HSN/SAC", "Total Basic", "SGST (9%)", "CGST (9%)", "IGST", "Total GST", "Grand Total")

        // Draw Table Header
        val headerH = 26f
        bgPaint.color = Color.parseColor("#F2F2F2")
        canvas.drawRect(leftMargin, y, rightMargin, y + headerH, bgPaint)
        canvas.drawRect(leftMargin, y, rightMargin, y + headerH, borderPaint)

        var cx = leftMargin
        for (i in colWidths.indices) {
            if (i > 0) canvas.drawLine(cx, y, cx, y + headerH, borderPaint)
            val hText = colHeaders[i]
            canvas.drawText(hText, cx + 3f, y + 17f, boldPaint)
            cx += colWidths[i]
        }

        // Draw Table Data Row
        y += headerH
        val rowH = 46f
        canvas.drawRect(leftMargin, y, rightMargin, y + rowH, borderPaint)

        cx = leftMargin
        for (i in colWidths.indices) {
            if (i > 0) canvas.drawLine(cx, y, cx, y + rowH, borderPaint)
            val w = colWidths[i]
            when (i) {
                0 -> canvas.drawText("01.", cx + 6f, y + 18f, paint)
                1 -> {
                    // Description
                    canvas.drawText("Order for Hiring of Vehicle", cx + 4f, y + 13f, paint)
                    canvas.drawText("(${bill.vehicle.vehicleNo}) SAKTI TOWN", cx + 4f, y + 26f, boldPaint)
                    canvas.drawText("UNDER E.E (O&M) CSPDCL SAKTI", cx + 4f, y + 39f, paint)
                }
                2 -> canvas.drawText("9985", cx + 8f, y + 18f, paint)
                3 -> {
                    val t = String.format("%.2f", bill.totalAC)
                    canvas.drawText(t, cx + w - paint.measureText(t) - 4f, y + 18f, paint)
                }
                4 -> {
                    val t = String.format("%.2f", bill.sgst)
                    canvas.drawText(t, cx + w - paint.measureText(t) - 4f, y + 18f, paint)
                }
                5 -> {
                    val t = String.format("%.2f", bill.cgst)
                    canvas.drawText(t, cx + w - paint.measureText(t) - 4f, y + 18f, paint)
                }
                6 -> {
                    val t = "0.00"
                    canvas.drawText(t, cx + w - paint.measureText(t) - 4f, y + 18f, paint)
                }
                7 -> {
                    val t = String.format("%.2f", bill.cgst + bill.sgst)
                    canvas.drawText(t, cx + w - paint.measureText(t) - 4f, y + 18f, paint)
                }
                8 -> {
                    val t = String.format("%.2f", bill.grandTotal)
                    canvas.drawText(t, cx + w - boldPaint.measureText(t) - 4f, y + 18f, boldPaint)
                }
            }
            cx += w
        }

        y += rowH + 10f
        val periodPaint = Paint(boldPaint).apply { textSize = 11f }
        canvas.drawText("Bill Period :- ${bill.openingDate} to ${bill.closingDate}", leftMargin, y, periodPaint)

        // Bank Details & Summary Table (3 Columns)
        y += 10f
        val bCol1W = 285f
        val bCol2W = 135f
        val bCol3W = tableW - bCol1W - bCol2W // 103f
        val bRowH = 19f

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

            canvas.drawText(c1, leftMargin + 6f, y + 13.5f, boldPaint)
            canvas.drawText(c2, leftMargin + bCol1W + 6f, y + 13.5f, boldPaint)

            val amtW = boldPaint.measureText(c3)
            canvas.drawText(c3, rightMargin - amtW - 6f, y + 13.5f, boldPaint)

            y += bRowH
        }

        // Authorised Signatory block moved 3 lines down (85pt gap) for stamp and signature space
        y += 85f
        val sigX = rightMargin - 210f
        val linePaint = Paint().apply { color = Color.BLACK; strokeWidth = 1.2f }
        canvas.drawLine(sigX, y, rightMargin, y, linePaint)
        y += 16f
        canvas.drawText("For M/s. ${bill.vehicle.ownerName}", sigX + 15f, y, boldPaint)
        y += 14f
        canvas.drawText("Authorised Signatory ($ownerSigName)", sigX + 10f, y, paint)

        pdfDocument.finishPage(page)
    }
}
