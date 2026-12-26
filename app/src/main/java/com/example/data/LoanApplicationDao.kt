package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanApplicationDao {
    @Query("SELECT * FROM loan_applications ORDER BY submittedAtMillis DESC")
    fun getAllApplications(): Flow<List<LoanApplication>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApplication(application: LoanApplication): Long

    @Query("DELETE FROM loan_applications WHERE id = :id")
    suspend fun deleteApplicationById(id: Int)

    @Query("DELETE FROM loan_applications")
    suspend fun clearAllApplications()

    @Query("UPDATE loan_applications SET cibilScore = :score, cibilCheckedAtMillis = :checkedAtMillis WHERE id = :id")
    suspend fun updateCibilScore(id: Int, score: Int?, checkedAtMillis: Long)
}
