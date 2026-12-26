package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanPaymentDao {
    @Query("SELECT * FROM loan_payments ORDER BY createdAtMillis DESC")
    fun getAllPayments(): Flow<List<LoanPayment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: LoanPayment): Long

    @Query("DELETE FROM loan_payments WHERE id = :id")
    suspend fun deletePaymentById(id: Int)

    @Query("DELETE FROM loan_payments")
    suspend fun clearAllPayments()

    @Query("SELECT * FROM payment_config WHERE id = 1")
    fun observePaymentConfig(): Flow<PaymentConfig?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePaymentConfig(config: PaymentConfig)
}
