package com.example.pdf

import com.example.data.model.Bill
import com.example.data.model.PrintDocumentType

object HtmlTemplateEngine {

    private val monthNames = listOf(
        "JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE",
        "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER"
    )

    data class BillPagesHtml(
        val coveringLetterHtml: String,
        val mainBillHtml: String,
        val certificateHtml: String,
        val taxInvoiceHtml: String?,
        val driverSalarySlipsHtml: List<String>
    )

    fun generatePages(bill: Bill): BillPagesHtml {
        val covering = generateCoveringLetter(bill)
        val mainBill = generateMainBill(bill)
        val certificate = generateCertificate(bill)
        val taxInvoice = if (bill.vehicle.gstEnabled) generateTaxInvoice(bill) else null
        val salarySlips = generateDriverSalarySlips(bill)

        return BillPagesHtml(
            coveringLetterHtml = covering,
            mainBillHtml = mainBill,
            certificateHtml = certificate,
            taxInvoiceHtml = taxInvoice,
            driverSalarySlipsHtml = salarySlips
        )
    }

    /**
     * Generates a single complete standalone HTML document containing all or selected pages
     * formatted precisely for A4 printing and WebView PDF rendering.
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
                pageList.addAll(pages.driverSalarySlipsHtml)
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
                pageList.addAll(pages.driverSalarySlipsHtml)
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
                        padding: 15mm;
                        margin: 10px auto;
                        background: #ffffff;
                        box-shadow: 0 4px 12px rgba(0,0,0,0.15);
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
                            padding: 15mm;
                            page-break-after: always;
                        }
                    }
                    table { border-collapse: collapse; width: 100%; }
                    th, td { border: 1px solid #333; padding: 5px; font-size: 10pt; }
                    .center { text-align: center; }
                    .right { text-align: right; }
                    .left { text-align: left; }
                    .bold { font-weight: bold; }
                    .gray-bg { background: #f2f2f2 !important; }
                    .dark-bg { background: #e0e0e0 !important; }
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

        return """
            <div style="font-size:12pt; line-height:1.8; padding: 5mm 0;">
                <div style="display:flex; justify-content:space-between; align-items:center; font-weight:bold;">
                    <span>क्र/स.य.(वि)/सक्ती/................</span>
                    <span>दिनांक:- ....................</span>
                </div>

                <div style="margin-top:35px; line-height:1.8; font-weight:bold;">
                    प्रति,<br>
                    कार्यपालन यंत्री (सं./स.) संभाग सक्ती,<br>
                    छ.ग.राज्य वि.वि.कंपनी लिमिटेड सक्ती,
                </div>
                
                <div style="margin-top:30px; line-height:1.6;">
                    <b>विषय :-</b> वाहन क्रमांक <b>$shortVehicleNo</b> देयक भुगतान बाबत।
                </div>
                
                <div style="margin-top:15px; line-height:1.6;">
                    <b>संदर्भ :-</b> आपका आदेश क्रमांक <b>${d.orderNo}</b> Dt. <b>${d.orderDate}</b>
                </div>

                <div style="margin-top:35px; text-align:justify; line-height:2.2; text-indent:40px;">
                    उपरोक्त विषयांतर्गत लेख है की <b>${d.vehicle.ownerName}</b> के द्वारा <b>${d.subDivisionName.ifBlank { "उपसंभाग सक्ती (Dn.)" }}</b> मे <b>${d.vehicle.vehicleNo}</b> बिजली सुधार एवम् मरम्मत हेतु लगाया है। जिसका माह <b>$periodText</b> तक का बिल प्रस्तुत कर रहे है।
                </div>

                <div style="margin-top:25px; text-align:justify; line-height:2.0; text-indent:40px;">
                    अतः आपसे निवेदन है की हमारे बिल की आगे की प्रक्रिया और भुगतान करने की कृपा करे।
                </div>

                <div style="margin-top:100px; display:flex; justify-content:flex-end;">
                    <div style="text-align:center; font-weight:bold; line-height:1.5;">
                        <div style="margin-bottom:50px;">....................................................</div>
                        <div style="font-size:13pt;">सहायकयंत्री</div>
                        <div style="font-size:12pt; margin-top:2px;">छ.ग.रा.वि.वि.क.लिमि. सक्ती</div>
                    </div>
                </div>
            </div>
        """.trimIndent()
    }

    private fun generateMainBill(d: Bill): String {
        // SPECIAL REQUIREMENT:
        // For VEHICLE 4 only, change heading at the top of MAIN BILL to "MISS M. RATHORE"
        // Other vehicles use their ownerName.
        val mainBillHeaderTitle = d.vehicle.getMainBillHeaderTitle()

        val driverCount = d.vehicle.driverCount
        val additionalDriverCount = d.additionalDriverCount

        val driverRowsHtml = if (driverCount > 0) {
            """
            <tr><td style="border:1px solid #333; padding:4px;">Daily wages including variable D.A.</td><td style="border:1px solid #333; padding:4px; text-align:right;">${String.format("%.2f", d.dailyWages)}</td></tr>
            <tr><td style="border:1px solid #333; padding:4px;">EPF @ 13.00%</td><td style="border:1px solid #333; padding:4px; text-align:right;">${String.format("%.2f", d.epfAmount)}</td></tr>
            <tr><td style="border:1px solid #333; padding:4px;">E.S.I.C. @ 3.25%</td><td style="border:1px solid #333; padding:4px; text-align:right;">${String.format("%.2f", d.esicAmount)}</td></tr>
            <tr><td style="border:1px solid #333; padding:4px;">Bonus @ 8.33%</td><td style="border:1px solid #333; padding:4px; text-align:right;">${String.format("%.2f", d.bonusAmount)}</td></tr>
            <tr style="font-weight:bold; background:#f2f2f2;"><td style="border:1px solid #333; padding:4px;">Total(B)</td><td style="border:1px solid #333; padding:4px; text-align:right;">${String.format("%.2f", d.totalB)}</td></tr>
            <tr><td style="border:1px solid #333; padding:4px;">Rs. ${String.format("%.2f", d.totalB)}*$additionalDriverCount Nos. Additional Driver Wages(B*$additionalDriverCount)</td><td style="border:1px solid #333; padding:4px; text-align:right;">${String.format("%.2f", d.totalC)}</td></tr>
            <tr style="font-weight:bold; background:#f2f2f2;"><td style="border:1px solid #333; padding:4px;">Total Amount(A+C)</td><td style="border:1px solid #333; padding:4px; text-align:right;">${String.format("%.2f", d.totalAC)}</td></tr>
            """.trimIndent()
        } else ""

        val gstRowsHtml = if (d.vehicle.gstEnabled) {
            """
            <tr><td style="border:1px solid #333; padding:4px;">CGST 9%</td><td style="border:1px solid #333; padding:4px; text-align:right;">${String.format("%.2f", d.cgst)}</td></tr>
            <tr><td style="border:1px solid #333; padding:4px;">SGST 9%</td><td style="border:1px solid #333; padding:4px; text-align:right;">${String.format("%.2f", d.sgst)}</td></tr>
            """.trimIndent()
        } else ""

        val toAddressFormatted = d.vehicle.toAddress.replace("\n", "<br>")

            val isMongraBai = d.vehicle.id == "v4" || 
                              d.vehicle.vehicleNo.contains("7408") || 
                              d.vehicle.ownerName.contains("MONGRA", ignoreCase = true)
            val ownerSignatureName = if (isMongraBai) "MISS M. RATHORE" else d.vehicle.ownerName

            return """
            <div style="font-size:16pt; font-weight:bold;">$mainBillHeaderTitle</div>
            <div><b>ADD.</b> - ${d.vehicle.ownerAddress}</div>
            <div><b>PAN NO.</b> – ${d.vehicle.panNo}</div>
            <div><b>GSTIN</b> – ${d.vehicle.gstin}</div>
            <hr style="border:none; border-top:2px solid #000; margin:10px 0;">
            <div style="display:flex; justify-content:space-between; font-weight:bold;">
                <span>BILL-MONTH – ${d.billMonth} (${d.billYear}) / REF. NO. – ${d.refNo}</span>
                <span>DATE – ${d.billDate}</span>
            </div>
            <div style="margin-top:15px;"><b>To,</b><br>$toAddressFormatted</div>
            <div style="margin-top:15px;">
                <div><b>Sub :-</b> Submission Bill of Vehicle no. <b>${d.vehicle.vehicleNo}</b></div>
                <div style="display:flex; justify-content:space-between; margin-top:5px;">
                    <div><b>Ref :-</b> 1. Your Order No. <b>${d.orderNo}</b><br>&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;2. The SE (O&M)Circle janjgir's U.O. <b>${d.uoNo}</b></div>
                    <div><b>Date – ${d.orderDate}</b><br><b>Date. - ${d.uoDate}</b></div>
                </div>
            </div>
            <h4 style="text-align:center; text-decoration:underline; margin:15px 0;">PARTICULARS</h4>
            <table style="width:100%; border-collapse:collapse; font-size:10pt;">
                <tr><td style="border:1px solid #333; padding:4px;">Opening reading as on <b>${d.openingDate}</b></td><td style="border:1px solid #333; padding:4px; text-align:right;"><b>${d.openingKm.toLong()} KM</b></td></tr>
                <tr><td style="border:1px solid #333; padding:4px;">Closing reading as on <b>${d.closingDate}</b></td><td style="border:1px solid #333; padding:4px; text-align:right;"><b>${d.closingKm.toLong()} KM</b></td></tr>
                <tr><td style="border:1px solid #333; padding:4px;">Total Run covered during period</td><td style="border:1px solid #333; padding:4px; text-align:right;"><b>${d.totalRun.toLong()} KM</b></td></tr>
                <tr><td style="border:1px solid #333; padding:4px;">Monthly charges for 1250 k.m. (Monthly)</td><td style="border:1px solid #333; padding:4px; text-align:right;">${String.format("%.2f", d.monthlyCharges)}</td></tr>
                <tr><td style="border:1px solid #333; padding:4px;">Extra Run <b>${d.extraRun.toLong()}</b> k.m. * Rs. ${String.format("%.2f", d.extraRate)} Per k.m.</td><td style="border:1px solid #333; padding:4px; text-align:right;">${String.format("%.2f", d.extraAmount)}</td></tr>
                <tr style="font-weight:bold; background:#f2f2f2;"><td style="border:1px solid #333; padding:4px;">Total (A)</td><td style="border:1px solid #333; padding:4px; text-align:right;">${String.format("%.2f", d.totalA)}</td></tr>
                $driverRowsHtml
                $gstRowsHtml
                <tr style="font-weight:bold; background:#e0e0e0;"><td style="border:1px solid #333; padding:4px;">GRAND TOTAL</td><td style="border:1px solid #333; padding:4px; text-align:right;">${String.format("%.2f", d.grandTotal)}</td></tr>
            </table>
            <!-- Ample vertical spacing (65px) so official stamp/seal and physical signature can be placed cleanly without touching borders -->
            <div style="margin-top:70px; display:flex; justify-content:flex-end;">
                <div style="text-align:center; min-width:230px;">
                    <div style="height:55px;"></div>
                    <div style="border-top:1px dashed #333; padding-top:6px; font-size:11pt;"><b>Signature Of Owner</b></div>
                    <div style="font-size:11.5pt; font-weight:bold; margin-top:3px;">$ownerSignatureName</div>
                </div>
            </div>
        """.trimIndent()
    }

    private fun generateCertificate(d: Bill): String {
        return """
            <div style="text-align:center; padding-top:20mm;"><h2 style="text-decoration:underline;">CERTIFICATE</h2></div>
            <div style="line-height:2.5; margin-top:30px; font-size:12pt;">
                <p>Certificate that the vehicle has been covered under minimum guarantee run <b>1250</b> Km (monthly) and actual run covered <b>${d.totalRun.toLong()}</b> Km During the period from <b>${d.openingDate}</b> to <b>${d.closingDate}</b>. In the interest of company work.</p>
                <p>No any break down during the period .</p>
                <p>No any amount paid to vehicle owner .</p>
                <p>The payment of this bill has not been made previously.</p>
                <p>This bill entered in the log book vol. no.<b>${d.logbookVol}</b> . Page No. <b>${d.logbookPageFrom}</b> To <b>${d.logbookPageTo}</b></p>
            </div>
            <div style="margin-top:100px; display:flex; justify-content:space-between; text-align:center; font-weight:bold;">
                <div><div style="border-top:1px solid #000; padding-top:5px; width:180px;">JUNIOR ENGINEER</div><b>C.S.P.D.C.L. SAKTI</b></div>
                <div><div style="border-top:1px solid #000; padding-top:5px; width:180px;">ASSISTANT ENGINEER</div><b>C.S.P.D.C.L. SAKTI</b></div>
            </div>
        """.trimIndent()
    }

    private fun generateTaxInvoice(d: Bill): String {
        val defaultDesc = "Order for Hiring of Vehicle\n(${d.vehicle.vehicleNo}) SAKTI TOWN\nUNDER E.E (O&M) CSPDCL SAKTI"
        val itemDesc = if (d.itemDescription.isNotBlank()) d.itemDescription else defaultDesc
        val itemDescHtml = itemDesc.replace("\n", "<br>")

        return """
            <div style="flex-grow:1;">
                <div style="text-align:center; background:#e0e0e0; padding:4px; font-weight:bold; text-decoration:underline; border:1px solid black; font-size:11pt;">TAX INVOICE</div>
                
                <table style="width:100%; margin-top:8px; border-collapse:collapse;">
                    <tr>
                        <td style="text-align:left; width:50%; vertical-align:top; border:1px solid #333; padding:4px; font-size:9pt;">
                            <b>M/S ${d.vehicle.ownerName}</b><br>
                            <b>ADD.</b> – ${d.vehicle.ownerAddress}<br>
                            <b>GSTN</b> - ${d.vehicle.gstin}<br>
                            <b>Vendor No.</b> - ${d.vehicle.vendorNo.ifBlank { "318806" }} | <b>Mobile No.</b> - 9630565781
                        </td>
                        <td style="text-align:left; width:50%; vertical-align:top; border:1px solid #333; padding:4px; font-size:9pt;">
                            <b>Invoice No.</b> : ${d.refNo}<br>
                            <b>Date</b> : ${d.billDate}<br>
                            <b>Order No.</b> : ${d.orderNo}<br>
                            <b>Date</b> : ${d.orderDate}
                        </td>
                    </tr>
                    <tr>
                        <td style="text-align:left; vertical-align:top; border:1px solid #333; padding:4px; font-size:9pt;">
                            <b>Invoice to : R.A.O. CSPDCL RAIGARH</b><br>
                            <u><b>Detail of Receiver : (Billed To)</b></u><br>
                            <b>Name</b> : ${d.receiverName.ifBlank { "Assistant Engineer (Dn.)" }}<br>
                            <b>Address</b> : CSPDCL SAKTI<br>
                            <b>GSTN</b> : 22AADCC6047K1ZR<br>
                            <b>State</b> : Chhattisgarh, <b>Code</b> : 22
                        </td>
                        <td style="text-align:left; vertical-align:top; border:1px solid #333; padding:4px; font-size:9pt;">
                            <u><b>Detail of Consignee : (Shipped To)</b></u><br>
                            <b>Name</b> : Executive Engineer (O&M) Dn.<br>
                            <b>Address</b> : CSPDCL SAKTI<br>
                            <b>GSTN Of Buyer</b> : 22AADCC6047K1ZR<br>
                            <b>State</b> : Chhattisgarh, <b>Code</b> : 22
                        </td>
                    </tr>
                </table>

                <table style="width:100%; margin-top:8px; border-collapse:collapse;">
                    <thead>
                        <tr style="background:#f2f2f2;">
                            <th style="border:1px solid #333; padding:4px; font-size:9pt;">SN.</th>
                            <th style="border:1px solid #333; padding:4px; font-size:9pt;">Description</th>
                            <th style="border:1px solid #333; padding:4px; font-size:9pt;">HSN/SAC</th>
                            <th style="border:1px solid #333; padding:4px; font-size:9pt;">Total bill Amount (without)</th>
                            <th style="border:1px solid #333; padding:4px; font-size:9pt;">SGST (9%)</th>
                            <th style="border:1px solid #333; padding:4px; font-size:9pt;">CGST (9%)</th>
                            <th style="border:1px solid #333; padding:4px; font-size:9pt;">IGST</th>
                            <th style="border:1px solid #333; padding:4px; font-size:9pt;">Total GST</th>
                            <th style="border:1px solid #333; padding:4px; font-size:9pt;">Grand Total</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:center;">01.</td>
                            <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:left;">$itemDescHtml</td>
                            <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:center;">9985</td>
                            <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:right;">${String.format("%.2f", d.totalAC)}</td>
                            <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:right;">${String.format("%.2f", d.cgst)}</td>
                            <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:right;">${String.format("%.2f", d.sgst)}</td>
                            <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:right;">0.00</td>
                            <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:right;">${String.format("%.2f", d.cgst + d.sgst)}</td>
                            <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:right;"><b>${String.format("%.2f", d.grandTotal)}</b></td>
                        </tr>
                    </tbody>
                </table>

                <div style="margin-top:8px; font-size:9.5pt;">
                    <b>Bill Period :- ${d.openingDate} to ${d.closingDate}</b>
                </div>

                <table style="width:100%; margin-top:8px; border-collapse:collapse;">
                    <tr>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:left; width:55%;"><b>Name of Firm:</b> M/S ${d.vehicle.ownerName}</td>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:left; width:25%;"><b>Total Basic Amount :-</b></td>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:right; width:20%;"><b>${String.format("%.2f", d.totalAC)}</b></td>
                    </tr>
                    <tr>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:left;"><b>Name of Bank:</b> ${d.vehicle.bankName}</td>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:left;"><b>SGST Amount :-</b></td>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:right;">${String.format("%.2f", d.sgst)}</td>
                    </tr>
                    <tr>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:left;"><b>Bank Account No.:</b> ${d.vehicle.bankAccount}</td>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:left;"><b>CGST Amount :-</b></td>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:right;">${String.format("%.2f", d.cgst)}</td>
                    </tr>
                    <tr>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:left;"><b>Ifsc code:</b> ${d.vehicle.ifscCode}</td>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:left;"><b>IGST Amount :-</b></td>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:right;">0.00</td>
                    </tr>
                    <tr>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:left;"><b>Branch Name:</b> ${d.vehicle.branchName}</td>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:left;"><b>Total GST Amount :-</b></td>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:right;">${String.format("%.2f", d.cgst + d.sgst)}</td>
                    </tr>
                    <tr>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:left;"><b>Remark:</b></td>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:left;"><b>Grand Total :-</b></td>
                        <td style="border:1px solid #333; padding:4px; font-size:9pt; text-align:right;"><b>${String.format("%.2f", d.grandTotal)}</b></td>
                    </tr>
                </table>
            </div>
            
            <div style="margin-top:40px; display:flex; justify-content:flex-end;">
                <div style="text-align:center;">
                    <div style="padding: 20px 40px 0 40px; border-bottom: 1px solid #000; margin-bottom: 5px;"></div>
                    <b>For M/s. ${d.vehicle.ownerName}</b><br>
                    <span style="font-size:9pt;">Authorised Signatory</span>
                </div>
            </div>
        """.trimIndent()
    }

    private fun generateDriverSalarySlips(d: Bill): List<String> {
        val count = d.vehicle.driverCount
        if (count <= 0) return emptyList()

        val driverNames = listOf(
            d.driver1Name.ifBlank { "SANJAY KUMAR YADAV" },
            d.driver2Name.ifBlank { "DIPESH KUMAR RATHORE" },
            d.driver3Name.ifBlank { "SHANTA KUMAR RATHORE" }
        )

        val idx = monthNames.indexOf(d.billMonth.uppercase())
        val prevM1 = if (idx >= 1) monthNames[idx - 1] else monthNames[11]
        val prevM2 = if (idx >= 2) monthNames[idx - 2] else (if (idx == 1) monthNames[11] else monthNames[10])

        val isMongraBai = d.vehicle.id == "v4" || 
                          d.vehicle.vehicleNo.contains("7408") || 
                          d.vehicle.ownerName.contains("MONGRA", ignoreCase = true)
        val ownerSigName = if (isMongraBai) "MISS M. RATHORE" else d.vehicle.ownerName

        val slips = mutableListOf<String>()
        for (i in 0 until minOf(count, driverNames.size)) {
            val driverName = driverNames[i]
            val slip = """
                <div style="display:flex; flex-direction:column; min-height:260mm;">
                    <div style="text-align:center; margin-bottom:15px;">
                        <div style="border:2px solid #000; display:inline-block; padding:5px 25px; font-weight:800; font-size:16pt;">SALARY SLIP</div>
                    </div>

                    <div style="line-height:1.9; font-size:10.5pt; margin-bottom:15px;">
                        <div style="display:flex;"><span style="width:160px;"><b>Contractor Name</b></span>: <b>${d.vehicle.ownerName}</b></div>
                        <div style="display:flex;"><span style="width:160px;"><b>Employee Name</b></span>: <b>$driverName</b></div>
                        <div style="display:flex;"><span style="width:160px;"><b>Designation</b></span>: <b>DRIVER</b></div>
                        <div style="display:flex;"><span style="width:160px;"><b>BILL PERIOD</b></span>: <b>${d.openingDate} TO ${d.closingDate}</b></div>
                    </div>

                    <h4 style="text-align:center; margin:10px 0 6px 0; border-bottom:1px solid #000; padding-bottom:4px; text-transform:uppercase;">SALARY PAYMENT DETAIL</h4>
                    <table style="width:100%; border-collapse:collapse; text-align:center; font-size:9.5pt;">
                        <thead>
                            <tr style="background:#f2f2f2;">
                                <th style="border:1px solid #000; padding:5px;">MONTH</th>
                                <th style="border:1px solid #000; padding:5px;">DAILY WAGES<br>INCLUDING DA</th>
                                <th style="border:1px solid #000; padding:5px;">BONUS</th>
                                <th style="border:1px solid #000; padding:5px;">GROSS<br>SALARY</th>
                                <th style="border:1px solid #000; padding:5px;">DEDUCTION<br>(EPF+ESIC)</th>
                                <th style="border:1px solid #000; padding:5px;">NET SALARY<br>PAID</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td style="border:1px solid #000; padding:5px;">$prevM2</td>
                                <td style="border:1px solid #000; padding:5px;">11,810</td>
                                <td style="border:1px solid #000; padding:5px;">983</td>
                                <td style="border:1px solid #000; padding:5px;">12,793</td>
                                <td style="border:1px solid #000; padding:5px;">1,506</td>
                                <td style="border:1px solid #000; padding:5px;">11,287</td>
                            </tr>
                            <tr>
                                <td style="border:1px solid #000; padding:5px;">$prevM1</td>
                                <td style="border:1px solid #000; padding:5px;">11,810</td>
                                <td style="border:1px solid #000; padding:5px;">983</td>
                                <td style="border:1px solid #000; padding:5px;">12,793</td>
                                <td style="border:1px solid #000; padding:5px;">1,506</td>
                                <td style="border:1px solid #000; padding:5px;">11,287</td>
                            </tr>
                            <tr style="font-weight:bold; background:#fff;">
                                <td style="border:1px solid #000; padding:5px;">${d.billMonth}</td>
                                <td style="border:1px solid #000; padding:5px;">11,810</td>
                                <td style="border:1px solid #000; padding:5px;">983</td>
                                <td style="border:1px solid #000; padding:5px;">12,793</td>
                                <td style="border:1px solid #000; padding:5px;">1,506</td>
                                <td style="border:1px solid #000; padding:5px;">11,287</td>
                            </tr>
                        </tbody>
                        <tfoot>
                            <tr style="font-weight:bold; border-top:2px solid #000;">
                                <td colspan="5" style="border:1px solid #000; text-align:right; padding:5px 10px;">TOTAL NET SALARY</td>
                                <td style="border:1px solid #000; padding:5px;">33,861</td>
                            </tr>
                        </tfoot>
                    </table>

                    <h4 style="text-align:center; margin:20px 0 6px 0; border-bottom:1px solid #000; padding-bottom:4px; text-transform:uppercase;">PAYMENT INFORMATION (MONTH WISE)</h4>
                    <table style="width:100%; border-collapse:collapse; text-align:center; font-size:9.5pt;">
                        <thead>
                            <tr style="background:#f2f2f2;">
                                <th style="border:1px solid #000; padding:5px;">MONTH</th>
                                <th style="border:1px solid #000; padding:5px;">PAYMENT MODE</th>
                                <th style="border:1px solid #000; padding:5px;">PAYMENT DATE</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr><td style="border:1px solid #000; padding:5px;">$prevM2</td><td style="border:1px solid #000; padding:5px;">${d.salaryPayMode}</td><td style="border:1px solid #000; padding:5px;">${d.salaryPayDate}</td></tr>
                            <tr><td style="border:1px solid #000; padding:5px;">$prevM1</td><td style="border:1px solid #000; padding:5px;">${d.salaryPayMode}</td><td style="border:1px solid #000; padding:5px;">${d.salaryPayDate}</td></tr>
                            <tr><td style="border:1px solid #000; padding:5px;"><b>${d.billMonth}</b></td><td style="border:1px solid #000; padding:5px;"><b>${d.salaryPayMode}</b></td><td style="border:1px solid #000; padding:5px;"><b>${d.salaryPayDate}</b></td></tr>
                        </tbody>
                        <tfoot>
                            <tr style="font-weight:bold; border-top:2px solid #000;">
                                <td style="border:1px solid #000; text-align:left; padding:5px;">TOTAL NET PAID</td>
                                <td colspan="2" style="border:1px solid #000; text-align:left; padding:5px;">
                                    <div><b>33,861 /-</b></div>
                                    <div style="font-size:9.5pt; font-style:italic; color:#333;">( IN WORDS: THIRTY THREE THOUSAND EIGHT HUNDRED AND SIXTY ONE RUPEES ONLY )</div>
                                </td>
                            </tr>
                        </tfoot>
                    </table>

                    <div style="margin-top:auto; padding-top:60px; display:flex; justify-content:space-between;">
                        <div style="width:200px; text-align:center;">
                            <div style="height:45px;"></div>
                            <div style="border-top:1px solid #000; padding-top:6px; font-weight:bold; font-size:10pt;">Signature Of The Employee</div>
                            <div style="font-size:9pt; font-style:italic;">( Received in Cash )</div>
                        </div>
                        <div style="width:220px; text-align:center;">
                            <div style="height:45px;"></div>
                            <div style="border-top:1px solid #000; padding-top:6px; font-weight:bold; font-size:10pt;">Signature Of The Owner</div>
                            <div style="font-size:9.5pt; font-weight:bold; margin-top:2px;">$ownerSigName</div>
                        </div>
                    </div>
                </div>
            """.trimIndent()
            slips.add(slip)
        }
        return slips
    }
}
