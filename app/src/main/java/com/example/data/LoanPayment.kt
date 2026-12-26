package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PaymentPurpose(val label: String) {
    EMI("EMI Kist"),
    PROCESSING("Processing Fee"),
    ADVANCE("Advance Jama"),
    OTHER("Doosra"),
}

enum class PaymentStatus(val label: String) {
    SUCCESS("Successful"),
    PENDING("Pending"),
    FAILED("Failed"),
    CANCELLED("Cancelled"),
}

@Entity(tableName = "loan_payments")
data class LoanPayment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val txnRef: String,
    val applicationRef: String = "",
    val receiverUpiId: String,
    val receiverName: String,
    val amount: Long,
    val purpose: String,
    val note: String,
    val status: String,
    val upiResponseRef: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "payment_config")
data class PaymentConfig(
    @PrimaryKey val id: Int = 1,
    val receiverUpiId: String = "",
    val receiverName: String = "Apb Small Finance",
)
