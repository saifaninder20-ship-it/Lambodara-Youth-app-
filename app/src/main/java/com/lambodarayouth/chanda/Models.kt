package com.lambodarayouth.chanda

data class CollectionRecord(
    val id: Long = 0,
    val receiptNo: String,
    val createdAt: Long,
    val donorName: String,
    val mobile: String,
    val amount: Double,
    val paymentMode: String,
    val receivedBy: String,
    val status: String
)

data class AppSettings(
    val title: String = "LAMBODARA YOUTH",
    val subtitle: String = "KOTHIRAMPUR, KARIMNAGAR",
    val footer: String = "| Jay Ganesh",
    val logoUri: String? = null,
    val upiQrUri: String? = null,
    val printerAddress: String? = null,
    val paperWidth: Int = 58
)
