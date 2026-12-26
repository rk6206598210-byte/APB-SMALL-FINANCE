package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "existing_loans",
    foreignKeys = [
        ForeignKey(
            entity = LoanApplication::class,
            parentColumns = ["id"],
            childColumns = ["applicationId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["applicationId"])],
)
data class ExistingLoan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val applicationId: Int,
    val bankName: String,
    val loanType: String,
    val remainingBalance: Long,
    val monthlyEmi: Long,
    val isActive: Boolean = true,
    val addedAtMillis: Long = System.currentTimeMillis(),
)
