package com.example.data.model

enum class PrintDocumentType(val label: String, val description: String) {
    ALL("संपूर्ण पैकेज", "कवरिंग पत्र, मुख्य बिल, प्रमाणपत्र, टैक्स इनवॉइस व सभी सैलरी स्लिप्स"),
    BILL_SET("केवल बिल सेट", "मुख्य बिल, प्रमाणपत्र एवं टैक्स इनवॉइस (यदि लागू हो)"),
    COVERING_ONLY("केवल हिंदी कवरिंग पत्र", "अधिकारी को प्रस्तुत करने हेतु कवरिंग लेटर"),
    SALARY_ONLY("केवल ड्राइवर सैलरी स्लिप्स", "ड्राइवरों की मासिक सैलरी भुगतान रसीदें")
}

enum class SyncStatus {
    SAVED_LOCALLY,
    SYNC_PENDING,
    SYNCED_SUCCESSFULLY,
    SYNC_FAILED
}
