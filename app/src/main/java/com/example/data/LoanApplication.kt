package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class LoanCategory(
    val displayLabel: String,
    val shortLabel: String,
    val rateAdjustmentPercent: Double,
) {
    PERSONAL("Personal Loan", "Personal", 0.0),
    GROUP("Group Loan", "Group", -0.5),
    BUSINESS("Business Loan", "Business", 0.0);

    companion object {
        fun fromLabel(label: String): LoanCategory {
            return entries.firstOrNull { it.displayLabel == label } ?: PERSONAL
        }
    }
}

enum class LoanPurpose(
    val displayLabel: String,
    val shortLabel: String,
    val defaultRatePercent: Double,
    val defaultTenureMonths: Int,
) {
    GHAR("Ghar", "Ghar", 8.75, 120),
    GAADI("Gaadi", "Gaadi", 10.5, 48),
    DUKAAN("Dukaan / Business", "Dukaan", 12.0, 36),
    PADHAI("Padhai", "Padhai", 9.5, 60),
    DOOSRA("Doosra", "Doosra", 13.5, 24);

    companion object {
        fun fromLabel(label: String): LoanPurpose {
            return entries.firstOrNull { it.displayLabel == label } ?: DOOSRA
        }
    }
}

@Entity(tableName = "loan_applications")
data class LoanApplication(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val referenceCode: String,
    val loanCategory: String = LoanCategory.PERSONAL.displayLabel,
    val groupName: String = "",
    val groupMemberCount: Int = 1,
    val businessName: String = "",
    val businessType: String = "",
    val gstOrUdyamNumber: String = "",
    val fullName: String,
    val mobileNumber: String,
    val panNumber: String = "",
    val address: String,
    val loanAmount: Long,
    val loanType: String,
    val monthlyIncome: Long,
    val estimatedEmi: Long,
    val tenureMonths: Int,
    val interestRatePercent: Double,
    val cibilScore: Int? = null,
    val cibilCheckedAtMillis: Long = 0L,
    val selfiePath: String = "",
    val submittedAtMillis: Long = System.currentTimeMillis(),
)
