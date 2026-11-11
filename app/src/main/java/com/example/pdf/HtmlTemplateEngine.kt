package com.example.pdf

import com.example.data.model.Bill
import com.example.data.model.PrintDocumentType

object HtmlTemplateEngine {

    data class BillPagesHtml(
        val coveringLetterHtml: String,
        val mainBillHtml: String,
        val certificateHtml: String,
        val taxInvoiceHtml: String?
    )

    fun generatePages(bill: Bill): BillPagesHtml {
        val covering = generateCoveringLetter(bill)
        val mainBill = generateMainBill(bill)
        val certificate = generateCertificate(bill)
        val taxInvoice = if (bill.vehicle.gstEnabled) generateTaxInvoice(bill) else null

        return BillPagesHtml(
            coveringLetterHtml = covering,
            mainBillHtml = mainBill,
            certificateHtml = certificate,
            taxInvoiceHtml = taxInvoice
        )
    }

    /**
     * Generates a single complete standalone HTML document containing all or selected pages
     * formatted precisely for A4 printing and in-app WebView PDF preview.
     */
    fun generateFullDocumentHtml(bill: Bill, documentType: PrintDocumentType): String {
        val pages = generatePages(bill)
        val pageList = mutableListOf<String>()

        when (documentType) {
            PrintDocumentType.ALL -> {
                if (bill.includeCovering) {
                    pageList.add(pages.coveringLetterHtml)
                }
                pageList.add(pages.mainBillHtml)
                pageList.add(pages.certificateHtml)
                if (pages.taxInvoiceHtml != null) {
                    pageList.add(pages.taxInvoiceHtml)
                }
            }
            PrintDocumentType.BILL_SET -> {
                pageList.add(pages.mainBillHtml)
                pageList.add(pages.certificateHtml)
                if (pages.taxInvoiceHtml != null) {
                    pageList.add(pages.taxInvoiceHtml)
                }
            }
            PrintDocumentType.COVERING_ONLY -> {
                pageList.add(pages.coveringLetterHtml)
            }
            PrintDocumentType.SALARY_ONLY -> {
                // Salary slips removed per user requirement; fallback to bill set
                pageList.add(pages.mainBillHtml)
                pageList.add(pages.certificateHtml)
            }
        }

        val pagesJoined = pageList.joinToString(separator = "\n") { pageContent ->
            "<div class=\"page-sheet\">$pageContent</div>"
        }

        return """
            <!DOCTYPE html>
            <html lang="hi">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Bill_${bill.vehicle.ownerName}_${bill.billMonth}</title>
                <style>
                    * { box-sizing: border-box; margin: 0; padding: 0; }
                    body {
                        background: #f1f5f9;
                        font-family: 'Arial', 'Noto Sans Devanagari', sans-serif;
                        color: #000;
                        -webkit-print-color-adjust: exact;
                        print-color-adjust: exact;
                    }
                    .page-sheet {
                        width: 210mm;
                        min-height: 297mm;
                        padding: 18mm 16mm;
                        margin: 12px auto;
                        background: #ffffff;
                        box-shadow: 0 4px 16px rgba(0,0,0,0.18);
                        page-break-after: always;
                        position: relative;
                        box-sizing: border-box;
                    }
                    .page-sheet:last-child {
                        page-break-after: auto;
                    }
                    @media print {
                        body { background: transparent; }
                        .page-sheet {
                            margin: 0;
                            box-shadow: none;
                            width: 100%;
                            height: 100%;
                            padding: 16mm 14mm;
                            page-break-after: always;
                        }
                    }
                    table { border-collapse: collapse; width: 100%; }
                    th, td { border: 1.2px solid #222; padding: 6px 8px; font-size: 11pt; }
                    .center { text-align: center; }
                    .right { text-align: right; }
                    .left { text-align: left; }
                    .bold { font-weight: bold; }
                    .gray-bg { background: #f2f2f2 !important; font-weight: bold; }
                    .dark-bg { background: #e0e0e0 !important; font-weight: bold; }
                </style>
            </head>
            <body>
                $pagesJoined
            </body>
            </html>
        """.trimIndent()
    }

    private fun generateCoveringLetter(d: Bill): String {
        val shortVehicleNo = d.vehicle.vehicleNo.split(",").firstOrNull()?.trim() ?: d.vehicle.vehicleNo
        val periodText = if (d.coveringPeriodText.isNotBlank()) d.coveringPeriodText else "${d.openingDate} से ${d.closingDate}"
        val subDiv = d.subDivisionName.ifBlank { "उपसंभाग सक्ती (Dn.)" }

        return """
            <div style="font-size:12.5pt; line-height:2.0; padding: 8mm 4mm;">
                <div style="display:flex; justify-content:space-between; align-items:center; font-weight:bold; font-size:13pt;">
                    <span>क्र/स.य.(वि)/सक्ती/................</span>
                    <span>दिनांक:- ....................</span>
                </div>

                <div style="margin-top:40px; line-height:1.9; font-weight:bold; font-size:13pt;">
                    प्रति,<br>
                    कार्यपालन यंत्री (सं./स.) संभाग सक्ती,<br>
                    छ.ग.राज्य वि.वि.कंपनी लिमिटेड सक्ती,
                </div>
                
                <div style="margin-top:35px; line-height:1.7; font-size:13pt;">
                    <b>विषय :-</b> वाहन क्रमांक <b>$shortVehicleNo</b> देयक भुगतान बाबत।
                </div>
                
                <div style="margin-top:18px; line-height:1.7; font-size:12.5pt;">
                    <b>संदर्भ :-</b> आपका आदेश क्रमांक <b>${d.orderNo}</b> Dt. <b>${d.orderDate}</b>
                </div>

                <div style="margin-top:40px; text-align:justify; line-height:2.3; text-indent:45px; font-size:13pt;">
                    उपरोक्त विषयांतर्गत लेख है की <b>${d.vehicle.ownerName}</b> के द्वारा <b>$subDiv</b> मे <b>${d.vehicle.vehicleNo}</b> बिजली सुधार एवम् मरम्मत हेतु लगाया है। जिसका माह <b>$periodText</b> तक का बिल प्रस्तुत कर रहे है।
                </div>

                <div style="margin-top:30px; text-align:justify; line-height:2.1; text-indent:45px; font-size:13pt;">
                    अतः आपसे निवेदन है की हमारे बिल की आगे की प्रक्रिया और भुगतान करने की कृपा करे।
                </div>

                <!-- Signature block moved 3 lines down for ample seal and signature room -->
                <div style="margin-top:105px; display:flex; justify-content:flex-end;">
                    <div style="text-align:center; font-weight:bold; line-height:1.6; min-width:240px;">
                        <div style="margin-bottom:45px;">....................................................</div>
                        <div style="font-size:14pt;">सहायकयंत्री</div>
                        <div style="font-size:12.5pt; margin-top:4px;">छ.ग.रा.वि.वि.क.लिमि. सक्ती</div>
                    </div>
                </div>
            </div>
        """.trimIndent()
    }

    private fun generateMainBill(d: Bill): String {
        val mainBillHeaderTitle = d.vehicle.getMainBillHeaderTitle()
        val driverCount = d.vehicle.driverCount
        val additionalDriverCount = d.additionalDriverCount

        val driverRowsHtml = if (driverCount > 0) {
            """
            <tr><td style="border:1.2px solid #222; padding:6px 8px;">Daily wages including variable D.A.</td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;">${String.format("%.2f", d.dailyWages)}</td></tr>
            <tr><td style="border:1.2px solid #222; padding:6px 8px;">EPF @ 13.00%</td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;">${String.format("%.2f", d.epfAmount)}</td></tr>
            <tr><td style="border:1.2px solid #222; padding:6px 8px;">E.S.I.C. @ 3.25%</td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;">${String.format("%.2f", d.esicAmount)}</td></tr>
            <tr><td style="border:1.2px solid #222; padding:6px 8px;">Bonus @ 8.33%</td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;">${String.format("%.2f", d.bonusAmount)}</td></tr>
            <tr style="font-weight:bold; background:#f2f2f2;"><td style="border:1.2px solid #222; padding:6px 8px;">Total(B)</td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;">${String.format("%.2f", d.totalB)}</td></tr>
            <tr><td style="border:1.2px solid #222; padding:6px 8px;">Rs. ${String.format("%.2f", d.totalB)}*$additionalDriverCount Nos. Additional Driver Wages(B*$additionalDriverCount)</td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;">${String.format("%.2f", d.totalC)}</td></tr>
            <tr style="font-weight:bold; background:#f2f2f2;"><td style="border:1.2px solid #222; padding:6px 8px;">Total Amount(A+C)</td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;">${String.format("%.2f", d.totalAC)}</td></tr>
            """.trimIndent()
        } else ""

        val gstRowsHtml = if (d.vehicle.gstEnabled) {
            """
            <tr><td style="border:1.2px solid #222; padding:6px 8px;">CGST 9%</td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;">${String.format("%.2f", d.cgst)}</td></tr>
            <tr><td style="border:1.2px solid #222; padding:6px 8px;">SGST 9%</td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;">${String.format("%.2f", d.sgst)}</td></tr>
            """.trimIndent()
        } else ""

        val toAddressFormatted = d.vehicle.toAddress.replace("\n", "<br>")

        val isMongraBai = d.vehicle.id == "v4" || 
                          d.vehicle.vehicleNo.contains("7408") || 
                          d.vehicle.ownerName.contains("MONGRA", ignoreCase = true)
        val ownerSignatureName = if (isMongraBai) "MISS M. RATHORE" else d.vehicle.ownerName

        return """
            <div style="font-size:17pt; font-weight:bold; letter-spacing:0.5px;">$mainBillHeaderTitle</div>
            <div style="margin-top:4px; font-size:11pt; line-height:1.6;">
                <div><b>ADD.</b> - ${d.vehicle.ownerAddress}</div>
                <div><b>PAN NO.</b> – ${d.vehicle.panNo} | <b>GSTIN</b> – ${d.vehicle.gstin}</div>
            </div>
            <hr style="border:none; border-top:2px solid #000; margin:10px 0;">
            <div style="display:flex; justify-content:space-between; font-weight:bold; font-size:12pt;">
                <span>BILL-MONTH – ${d.billMonth} (${d.billYear}) / REF. NO. – ${d.refNo}</span>
                <span>DATE – ${d.billDate}</span>
            </div>
            <div style="margin-top:16px; font-size:11.5pt; line-height:1.6;"><b>To,</b><br>$toAddressFormatted</div>
            <div style="margin-top:16px; font-size:11.5pt; line-height:1.7;">
                <div><b>Sub :-</b> Submission Bill of Vehicle no. <b>${d.vehicle.vehicleNo}</b></div>
                <div style="display:flex; justify-content:space-between; margin-top:6px;">
                    <div><b>Ref :-</b> 1. Your Order No. <b>${d.orderNo}</b><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;2. The SE (O&M)Circle janjgir's U.O. <b>${d.uoNo}</b></div>
                    <div><b>Date – ${d.orderDate}</b><br><b>Date. - ${d.uoDate}</b></div>
                </div>
            </div>
            <h3 style="text-align:center; text-decoration:underline; margin:18px 0 12px 0; font-size:13pt; letter-spacing:1px;">PARTICULARS</h3>
            <table style="width:100%; border-collapse:collapse; font-size:11pt;">
                <tr><td style="border:1.2px solid #222; padding:6px 8px;">Opening reading as on <b>${d.openingDate}</b></td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;"><b>${d.openingKm.toLong()} KM</b></td></tr>
                <tr><td style="border:1.2px solid #222; padding:6px 8px;">Closing reading as on <b>${d.closingDate}</b></td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;"><b>${d.closingKm.toLong()} KM</b></td></tr>
                <tr><td style="border:1.2px solid #222; padding:6px 8px;">Total Run covered during period</td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;"><b>${d.totalRun.toLong()} KM</b></td></tr>
                <tr><td style="border:1.2px solid #222; padding:6px 8px;">Monthly charges for 1250 k.m. (Monthly)</td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;">${String.format("%.2f", d.monthlyCharges)}</td></tr>
                <tr><td style="border:1.2px solid #222; padding:6px 8px;">Extra Run <b>${d.extraRun.toLong()}</b> k.m. * Rs. ${String.format("%.2f", d.extraRate)} Per k.m.</td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;">${String.format("%.2f", d.extraAmount)}</td></tr>
                <tr style="font-weight:bold; background:#f2f2f2;"><td style="border:1.2px solid #222; padding:6px 8px;">Total (A)</td><td style="border:1.2px solid #222; padding:6px 8px; text-align:right;">${String.format("%.2f", d.totalA)}</td></tr>
                $driverRowsHtml
                $gstRowsHtml
                <tr style="font-weight:bold; background:#e0e0e0; font-size:12pt;"><td style="border:1.2px solid #222; padding:8px 8px;">GRAND TOTAL</td><td style="border:1.2px solid #222; padding:8px 8px; text-align:right;">${String.format("%.2f", d.grandTotal)}</td></tr>
            </table>
            <!-- Signature block moved 3 lines down for generous seal/rubber stamp and physical signature space -->
            <div style="margin-top:80px; display:flex; justify-content:flex-end;">
                <div style="text-align:center; min-width:240px;">
                    <div style="height:55px;"></div>
                    <div style="border-top:1.5px dashed #222; padding-top:8px; font-size:12pt;"><b>Signature Of Owner</b></div>
                    <div style="font-size:12.5pt; font-weight:bold; margin-top:4px;">$ownerSignatureName</div>
                </div>
            </div>
        """.trimIndent()
    }

    private fun generateCertificate(d: Bill): String {
        return """
            <div style="text-align:center; padding-top:14mm;"><h2 style="text-decoration:underline; font-size:18pt; letter-spacing:1px;">CERTIFICATE</h2></div>
            <div style="line-height:2.6; margin-top:35px; font-size:13pt; text-align:justify;">
                <p>Certificate that the vehicle has been covered under minimum guarantee run <b>1250</b> Km (monthly) and actual run covered <b>${d.totalRun.toLong()}</b> Km During the period from <b>${d.openingDate}</b> to <b>${d.closingDate}</b>. In the interest of company work.</p>
                <p style="margin-top:14px;">• No any break down during the period .</p>
                <p style="margin-top:14px;">• No any amount paid to vehicle owner .</p>
                <p style="margin-top:14px;">• The payment of this bill has not been made previously.</p>
                <p style="margin-top:14px;">• This bill entered in the log book vol. no. <b>${d.logbookVol}</b> . Page No. <b>${d.logbookPageFrom}</b> To <b>${d.logbookPageTo}</b></p>
            </div>
            <div style="margin-top:65px; display:flex; justify-content:space-between; text-align:center; font-weight:bold; font-size:12.5pt;">
                <div><div style="border-top:1.5px solid #000; padding-top:6px; width:200px;">JUNIOR ENGINEER</div><b>C.S.P.D.C.L. SAKTI</b></div>
                <div><div style="border-top:1.5px solid #000; padding-top:6px; width:200px;">ASSISTANT ENGINEER</div><b>C.S.P.D.C.L. SAKTI</b></div>
            </div>
        """.trimIndent()
    }

    private fun generateTaxInvoice(d: Bill): String {
        val defaultDesc = "Order for Hiring of Vehicle\n(${d.vehicle.vehicleNo}) SAKTI TOWN\nUNDER E.E (O&M) CSPDCL SAKTI"
        val itemDesc = if (d.itemDescription.isNotBlank()) d.itemDescription else defaultDesc
        val itemDescHtml = itemDesc.replace("\n", "<br>")

        val isMongraBai = d.vehicle.id == "v4" || 
                          d.vehicle.vehicleNo.contains("7408") || 
                          d.vehicle.ownerName.contains("MONGRA", ignoreCase = true)
        val ownerSignatureName = if (isMongraBai) "MISS M. RATHORE" else d.vehicle.ownerName

        return """
            <div style="flex-grow:1;">
                <div style="text-align:center; background:#e0e0e0; padding:6px; font-weight:bold; text-decoration:underline; border:1.5px solid black; font-size:13pt; letter-spacing:1px;">TAX INVOICE</div>
                
                <table style="width:100%; margin-top:10px; border-collapse:collapse;">
                    <tr>
                        <td style="text-align:left; width:50%; vertical-align:top; border:1.2px solid #222; padding:6px; font-size:10pt; line-height:1.5;">
                            <b>M/S ${d.vehicle.ownerName}</b><br>
                            <b>ADD.</b> – ${d.vehicle.ownerAddress}<br>
                            <b>GSTN</b> - ${d.vehicle.gstin}<br>
                            <b>Vendor No.</b> - ${d.vehicle.vendorNo.ifBlank { "318806" }} | <b>Mobile No.</b> - 9630565781
                        </td>
                        <td style="text-align:left; width:50%; vertical-align:top; border:1.2px solid #222; padding:6px; font-size:10pt; line-height:1.5;">
                            <b>Invoice No.</b> : ${d.refNo}<br>
                            <b>Date</b> : ${d.billDate}<br>
                            <b>Order No.</b> : ${d.orderNo}<br>
                            <b>Date</b> : ${d.orderDate}
                        </td>
                    </tr>
                    <tr>
                        <td style="text-align:left; vertical-align:top; border:1.2px solid #222; padding:6px; font-size:10pt; line-height:1.5;">
                            <b>Invoice to : R.A.O. CSPDCL RAIGARH</b><br>
                            <u><b>Detail of Receiver : (Billed To)</b></u><br>
                            <b>Name</b> : ${d.receiverName.ifBlank { "Assistant Engineer (Dn.)" }}<br>
                            <b>Address</b> : CSPDCL SAKTI<br>
                            <b>GSTN</b> : 22AADCC6047K1ZR<br>
                            <b>State</b> : Chhattisgarh, <b>Code</b> : 22
                        </td>
                        <td style="text-align:left; vertical-align:top; border:1.2px solid #222; padding:6px; font-size:10pt; line-height:1.5;">
                            <u><b>Detail of Consignee : (Shipped To)</b></u><br>
                            <b>Name</b> : Executive Engineer (O&M) Dn.<br>
                            <b>Address</b> : CSPDCL SAKTI<br>
                            <b>GSTN Of Buyer</b> : 22AADCC6047K1ZR<br>
                            <b>State</b> : Chhattisgarh, <b>Code</b> : 22
                        </td>
                    </tr>
                </table>

                <table style="width:100%; margin-top:10px; border-collapse:collapse;">
                    <thead>
                        <tr style="background:#f2f2f2;">
                            <th style="border:1.2px solid #222; padding:6px; font-size:9.5pt;">SN.</th>
                            <th style="border:1.2px solid #222; padding:6px; font-size:9.5pt;">Description</th>
                            <th style="border:1.2px solid #222; padding:6px; font-size:9.5pt;">HSN/SAC</th>
                            <th style="border:1.2px solid #222; padding:6px; font-size:9.5pt;">Total Basic</th>
                            <th style="border:1.2px solid #222; padding:6px; font-size:9.5pt;">SGST (9%)</th>
                            <th style="border:1.2px solid #222; padding:6px; font-size:9.5pt;">CGST (9%)</th>
                            <th style="border:1.2px solid #222; padding:6px; font-size:9.5pt;">IGST</th>
                            <th style="border:1.2px solid #222; padding:6px; font-size:9.5pt;">Total GST</th>
                            <th style="border:1.2px solid #222; padding:6px; font-size:9.5pt;">Grand Total</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td style="border:1.2px solid #222; padding:6px; font-size:9.5pt; text-align:center;">01.</td>
                            <td style="border:1.2px solid #222; padding:6px; font-size:9.5pt; text-align:left;">$itemDescHtml</td>
                            <td style="border:1.2px solid #222; padding:6px; font-size:9.5pt; text-align:center;">9985</td>
                            <td style="border:1.2px solid #222; padding:6px; font-size:9.5pt; text-align:right;">${String.format("%.2f", d.totalAC)}</td>
                            <td style="border:1.2px solid #222; padding:6px; font-size:9.5pt; text-align:right;">${String.format("%.2f", d.cgst)}</td>
                            <td style="border:1.2px solid #222; padding:6px; font-size:9.5pt; text-align:right;">${String.format("%.2f", d.sgst)}</td>
                            <td style="border:1.2px solid #222; padding:6px; font-size:9.5pt; text-align:right;">0.00</td>
                            <td style="border:1.2px solid #222; padding:6px; font-size:9.5pt; text-align:right;">${String.format("%.2f", d.cgst + d.sgst)}</td>
                            <td style="border:1.2px solid #222; padding:6px; font-size:9.5pt; text-align:right;"><b>${String.format("%.2f", d.grandTotal)}</b></td>
                        </tr>
                    </tbody>
                </table>

                <div style="margin-top:10px; font-size:10.5pt;">
                    <b>Bill Period :- ${d.openingDate} to ${d.closingDate}</b>
                </div>

                <table style="width:100%; margin-top:10px; border-collapse:collapse;">
                    <tr>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:left; width:55%;"><b>Name of Firm:</b> M/S ${d.vehicle.ownerName}</td>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:left; width:25%;"><b>Total Basic Amount :-</b></td>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:right; width:20%;"><b>${String.format("%.2f", d.totalAC)}</b></td>
                    </tr>
                    <tr>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:left;"><b>Name of Bank:</b> ${d.vehicle.bankName}</td>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:left;"><b>SGST Amount :-</b></td>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:right;">${String.format("%.2f", d.sgst)}</td>
                    </tr>
                    <tr>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:left;"><b>Bank Account No.:</b> ${d.vehicle.bankAccount}</td>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:left;"><b>CGST Amount :-</b></td>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:right;">${String.format("%.2f", d.cgst)}</td>
                    </tr>
                    <tr>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:left;"><b>Ifsc code:</b> ${d.vehicle.ifscCode}</td>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:left;"><b>IGST Amount :-</b></td>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:right;">0.00</td>
                    </tr>
                    <tr>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:left;"><b>Branch Name:</b> ${d.vehicle.branchName}</td>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:left;"><b>Total GST Amount :-</b></td>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:right;">${String.format("%.2f", d.cgst + d.sgst)}</td>
                    </tr>
                    <tr style="background:#e0e0e0; font-weight:bold;">
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:left;"><b>Remark:</b></td>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:left;"><b>Grand Total :-</b></td>
                        <td style="border:1.2px solid #222; padding:6px; font-size:10pt; text-align:right;"><b>${String.format("%.2f", d.grandTotal)}</b></td>
                    </tr>
                </table>
            </div>
            
            <!-- Signature block moved 3 lines down for stamp and signature space -->
            <div style="margin-top:80px; display:flex; justify-content:flex-end;">
                <div style="text-align:center;">
                    <div style="padding: 30px 45px 0 45px; border-bottom: 1.5px solid #000; margin-bottom: 6px;"></div>
                    <b style="font-size:11pt;">For M/s. ${d.vehicle.ownerName}</b><br>
                    <span style="font-size:10pt;">Authorised Signatory ($ownerSignatureName)</span>
                </div>
            </div>
        """.trimIndent()
    }
}
