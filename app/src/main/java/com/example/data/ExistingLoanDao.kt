package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExistingLoanDao {
    @Query("SELECT * FROM existing_loans ORDER BY addedAtMillis DESC")
    fun getAllExistingLoans(): Flow<List<ExistingLoan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExistingLoan(loan: ExistingLoan): Long

    @Query("DELETE FROM existing_loans WHERE id = :id")
    suspend fun deleteExistingLoanById(id: Int)
}
