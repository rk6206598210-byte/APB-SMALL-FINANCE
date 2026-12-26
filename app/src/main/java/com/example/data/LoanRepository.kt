package com.example.data

import kotlinx.coroutines.flow.Flow

class LoanRepository(
    private val dao: LoanApplicationDao,
    private val paymentDao: LoanPaymentDao,
    private val existingLoanDao: ExistingLoanDao,
) {
    val allApplications: Flow<List<LoanApplication>> = dao.getAllApplications()
    val allPayments: Flow<List<LoanPayment>> = paymentDao.getAllPayments()
    val allExistingLoans: Flow<List<ExistingLoan>> = existingLoanDao.getAllExistingLoans()
    val paymentConfig: Flow<PaymentConfig?> = paymentDao.observePaymentConfig()

    suspend fun saveApplication(application: LoanApplication): Long {
        return dao.insertApplication(application)
    }

    suspend fun deleteApplication(id: Int) {
        dao.deleteApplicationById(id)
    }

    suspend fun clearAllApplications() {
        dao.clearAllApplications()
    }

    suspend fun updateCibilScore(id: Int, score: Int?, checkedAtMillis: Long) {
        dao.updateCibilScore(id, score, checkedAtMillis)
    }

    suspend fun addExistingLoan(loan: ExistingLoan): Long {
        return existingLoanDao.insertExistingLoan(loan)
    }

    suspend fun deleteExistingLoan(id: Int) {
        existingLoanDao.deleteExistingLoanById(id)
    }

    suspend fun savePayment(payment: LoanPayment): Long {
        return paymentDao.insertPayment(payment)
    }

    suspend fun deletePayment(id: Int) {
        paymentDao.deletePaymentById(id)
    }

    suspend fun clearAllPayments() {
        paymentDao.clearAllPayments()
    }

    suspend fun savePaymentConfig(config: PaymentConfig) {
        paymentDao.savePaymentConfig(config)
    }
}
