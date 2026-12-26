package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.ExistingLoan
import com.example.data.LoanApplication
import com.example.data.LoanCategory
import com.example.data.LoanPayment
import com.example.data.LoanPurpose
import com.example.data.LoanRepository
import com.example.data.PaymentConfig
import com.example.data.PaymentPurpose
import com.example.data.PaymentStatus
import com.example.data.ThemeMode
import com.example.util.EmiBreakdown
import com.example.util.calculateEmi
import com.example.util.formatInr
import com.example.util.formatMaskedPan
import com.example.util.generatePaymentTxnRef
import com.example.util.generateReferenceCode
import com.example.util.isValidPan
import com.example.util.isValidUpiId
import com.example.util.SelfieStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    APPLY,
    APPLICATIONS,
    PAY,
    EMI,
}

data class LoanFormState(
    val selectedCategory: LoanCategory = LoanCategory.PERSONAL,
    val groupName: String = "",
    val groupMembersInput: String = "5",
    val businessName: String = "",
    val businessType: String = "Kirana / Shop",
    val gstOrUdyamNumber: String = "",
    val fullName: String = "",
    val mobileNumber: String = "",
    val panNumber: String = "",
    val address: String = "",
    val loanAmountInput: String = "",
    val selectedPurpose: LoanPurpose = LoanPurpose.GHAR,
    val monthlyIncomeInput: String = "",
    val selfiePath: String = "",
    val groupNameError: String? = null,
    val groupMembersError: String? = null,
    val businessNameError: String? = null,
    val nameError: String? = null,
    val mobileError: String? = null,
    val panError: String? = null,
    val addressError: String? = null,
    val amountError: String? = null,
    val incomeError: String? = null,
    val isSubmitting: Boolean = false,
) {
    val parsedAmount: Long
        get() = loanAmountInput.toLongOrNull() ?: 0L

    val parsedIncome: Long
        get() = monthlyIncomeInput.toLongOrNull() ?: 0L

    val parsedGroupMembers: Int
        get() = groupMembersInput.toIntOrNull() ?: 0

    val effectiveRatePercent: Double
        get() = (selectedPurpose.defaultRatePercent + selectedCategory.rateAdjustmentPercent)
            .coerceAtLeast(6.0)

    val quickEmiPreview: EmiBreakdown?
        get() = if (parsedAmount >= 1_000L) {
            calculateEmi(
                principalAmount = parsedAmount,
                annualRatePercent = effectiveRatePercent,
                tenureMonths = selectedPurpose.defaultTenureMonths,
            )
        } else {
            null
        }
}

data class EmiCalcState(
    val principal: Long = 50_000L,
    val annualRatePercent: Double = 10.5,
    val tenureMonths: Int = 36,
) {
    val breakdown: EmiBreakdown
        get() = calculateEmi(principal, annualRatePercent, tenureMonths)
}

data class ApplicationsUiState(
    val allApplications: List<LoanApplication> = emptyList(),
    val filteredApplications: List<LoanApplication> = emptyList(),
    val selectedCategoryFilter: LoanCategory? = null,
    val selectedFilter: LoanPurpose? = null,
    val totalRequestedAmount: Long = 0L,
)

data class PaymentFormState(
    val receiverUpiId: String = "",
    val receiverName: String = "Apb Small Finance",
    val amountInput: String = "",
    val selectedPurpose: PaymentPurpose = PaymentPurpose.EMI,
    val applicationRef: String = "",
    val note: String = "",
    val upiError: String? = null,
    val amountError: String? = null,
    val statusBanner: String? = null,
    val statusBannerIsError: Boolean = false,
) {
    val parsedAmount: Long
        get() = amountInput.toLongOrNull() ?: 0L
}

data class PendingUpiRequest(
    val txnRef: String,
    val applicationRef: String,
    val receiverUpiId: String,
    val receiverName: String,
    val amount: Long,
    val purpose: String,
    val note: String,
)

class LoanViewModel(
    private val repository: LoanRepository,
    private val preferences: AppPreferences,
) : ViewModel() {

    private val _currentTab = MutableStateFlow(AppTab.APPLY)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _showSettings = MutableStateFlow(false)
    val showSettings: StateFlow<Boolean> = _showSettings.asStateFlow()

    private val _themeMode = MutableStateFlow(preferences.getThemeMode())
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _defaultCategory = MutableStateFlow(preferences.getDefaultCategory())
    val defaultCategory: StateFlow<LoanCategory> = _defaultCategory.asStateFlow()

    private val _formState = MutableStateFlow(
        LoanFormState(selectedCategory = preferences.getDefaultCategory()),
    )
    val formState: StateFlow<LoanFormState> = _formState.asStateFlow()

    private val _confirmationApplication = MutableStateFlow<LoanApplication?>(null)
    val confirmationApplication: StateFlow<LoanApplication?> = _confirmationApplication.asStateFlow()

    private val _selectedDetailApplication = MutableStateFlow<LoanApplication?>(null)
    val selectedDetailApplication: StateFlow<LoanApplication?> = _selectedDetailApplication.asStateFlow()

    private val _cibilDialogApplication = MutableStateFlow<LoanApplication?>(null)
    val cibilDialogApplication: StateFlow<LoanApplication?> = _cibilDialogApplication.asStateFlow()

    val existingLoansByApp: StateFlow<Map<Int, List<ExistingLoan>>> = repository.allExistingLoans
        .combine(MutableStateFlow(Unit)) { loans, _ ->
            loans.groupBy { it.applicationId }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyMap(),
        )

    private val _selectedCategoryFilter = MutableStateFlow<LoanCategory?>(null)
    private val _selectedFilter = MutableStateFlow<LoanPurpose?>(null)

    private val _emiState = MutableStateFlow(EmiCalcState())
    val emiState: StateFlow<EmiCalcState> = _emiState.asStateFlow()

    private val _paymentForm = MutableStateFlow(PaymentFormState())
    val paymentForm: StateFlow<PaymentFormState> = _paymentForm.asStateFlow()

    private val _pendingUpiRequest = MutableStateFlow<PendingUpiRequest?>(null)
    val pendingUpiRequest: StateFlow<PendingUpiRequest?> = _pendingUpiRequest.asStateFlow()

    private val _lastSavedPayment = MutableStateFlow<LoanPayment?>(null)
    val lastSavedPayment: StateFlow<LoanPayment?> = _lastSavedPayment.asStateFlow()

    val paymentHistory: StateFlow<List<LoanPayment>> = repository.allPayments
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private var configHydrated = false

    init {
        viewModelScope.launch {
            repository.paymentConfig.collect { saved ->
                if (saved != null && !configHydrated) {
                    configHydrated = true
                    _paymentForm.update {
                        it.copy(
                            receiverUpiId = saved.receiverUpiId,
                            receiverName = saved.receiverName,
                        )
                    }
                }
            }
        }
    }

    val applicationsUiState: StateFlow<ApplicationsUiState> = combine(
        repository.allApplications,
        _selectedCategoryFilter,
        _selectedFilter,
    ) { all, categoryFilter, purposeFilter ->
        val filtered = all.filter { app ->
            val matchesCategory = categoryFilter == null || app.loanCategory == categoryFilter.displayLabel
            val matchesPurpose = purposeFilter == null || app.loanType == purposeFilter.displayLabel
            matchesCategory && matchesPurpose
        }
        ApplicationsUiState(
            allApplications = all,
            filteredApplications = filtered,
            selectedCategoryFilter = categoryFilter,
            selectedFilter = purposeFilter,
            totalRequestedAmount = filtered.sumOf { it.loanAmount },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ApplicationsUiState(),
    )

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun selectCategory(category: LoanCategory) {
        _formState.update {
            it.copy(
                selectedCategory = category,
                groupNameError = null,
                groupMembersError = null,
                businessNameError = null,
                selectedPurpose = if (category == LoanCategory.BUSINESS) {
                    LoanPurpose.DUKAAN
                } else {
                    it.selectedPurpose
                },
            )
        }
    }

    fun updateGroupName(value: String) {
        _formState.update { it.copy(groupName = value, groupNameError = null) }
    }

    fun updateGroupMembers(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(2)
        _formState.update { it.copy(groupMembersInput = digitsOnly, groupMembersError = null) }
    }

    fun updateBusinessName(value: String) {
        _formState.update { it.copy(businessName = value, businessNameError = null) }
    }

    fun selectBusinessType(type: String) {
        _formState.update { it.copy(businessType = type) }
    }

    fun updateGstOrUdyamNumber(value: String) {
        val sanitized = value.filter { it.isLetterOrDigit() || it == '-' }
            .uppercase()
            .take(19)
        _formState.update { it.copy(gstOrUdyamNumber = sanitized) }
    }

    fun updateFullName(value: String) {
        _formState.update { it.copy(fullName = value, nameError = null) }
    }

    fun updateMobileNumber(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(10)
        _formState.update { it.copy(mobileNumber = digitsOnly, mobileError = null) }
    }

    fun updatePanNumber(value: String) {
        val sanitized = value
            .filter { it.isLetterOrDigit() }
            .uppercase()
            .take(10)
        _formState.update { it.copy(panNumber = sanitized, panError = null) }
    }

    fun updateAddress(value: String) {
        _formState.update { it.copy(address = value, addressError = null) }
    }

    fun updateLoanAmount(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(8)
        _formState.update { it.copy(loanAmountInput = digitsOnly, amountError = null) }
    }

    fun selectQuickAmount(amount: Long) {
        _formState.update { it.copy(loanAmountInput = amount.toString(), amountError = null) }
    }

    fun selectPurpose(purpose: LoanPurpose) {
        _formState.update { it.copy(selectedPurpose = purpose) }
    }

    fun updateMonthlyIncome(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(8)
        _formState.update { it.copy(monthlyIncomeInput = digitsOnly, incomeError = null) }
    }

    fun updateSelfiePath(newPath: String) {
        val oldPath = _formState.value.selfiePath
        if (oldPath.isNotBlank() && oldPath != newPath) {
            SelfieStorage.deleteSelfieFile(oldPath)
        }
        _formState.update { it.copy(selfiePath = newPath) }
    }

    fun clearSelfiePath() {
        val oldPath = _formState.value.selfiePath
        if (oldPath.isNotBlank()) {
            SelfieStorage.deleteSelfieFile(oldPath)
        }
        _formState.update { it.copy(selfiePath = "") }
    }

    fun submitApplication() {
        val current = _formState.value
        val trimmedName = current.fullName.trim()
        val trimmedAddress = current.address.trim()
        val amount = current.parsedAmount
        val income = current.parsedIncome

        val isGroup = current.selectedCategory == LoanCategory.GROUP
        val isBusiness = current.selectedCategory == LoanCategory.BUSINESS
        val trimmedGroupName = current.groupName.trim()
        val groupMembers = current.parsedGroupMembers
        val trimmedBusinessName = current.businessName.trim()

        val groupNameErr = if (isGroup && trimmedGroupName.isEmpty()) {
            "Group ka naam likho"
        } else {
            null
        }
        val groupMembersErr = if (isGroup && groupMembers !in 2..20) {
            "Group mein 2 se 20 members hone chahiye"
        } else {
            null
        }
        val businessNameErr = if (isBusiness && trimmedBusinessName.isEmpty()) {
            "Business ya dukaan ka naam likho"
        } else {
            null
        }
        val nameErr = if (trimmedName.isEmpty()) "Kripya apna poora naam likho" else null
        val mobileErr = if (current.mobileNumber.length != 10) {
            "Mobile number 10 digit ka hona chahiye"
        } else {
            null
        }
        val panErr = if (!isValidPan(current.panNumber)) {
            "Sahi PAN number darj karo (jaise ABCDE1234F)"
        } else {
            null
        }
        val addressErr = if (trimmedAddress.isEmpty()) "Gaon ya sheher ka naam likho" else null
        val amountErr = if (amount < 1_000L) {
            "Sahi loan amount darj karo (kam se kam ₹1,000)"
        } else {
            null
        }
        val incomeErr = if (income <= 0L) "Mahine ki sahi kamai darj karo" else null

        if (listOf(groupNameErr, groupMembersErr, businessNameErr, nameErr, mobileErr, panErr, addressErr, amountErr, incomeErr).any { it != null }) {
            _formState.update {
                it.copy(
                    groupNameError = groupNameErr,
                    groupMembersError = groupMembersErr,
                    businessNameError = businessNameErr,
                    nameError = nameErr,
                    mobileError = mobileErr,
                    panError = panErr,
                    addressError = addressErr,
                    amountError = amountErr,
                    incomeError = incomeErr,
                )
            }
            return
        }

        val now = System.currentTimeMillis()
        val effectiveRate = current.effectiveRatePercent
        val emi = calculateEmi(
            principalAmount = amount,
            annualRatePercent = effectiveRate,
            tenureMonths = current.selectedPurpose.defaultTenureMonths,
        )
        val application = LoanApplication(
            referenceCode = generateReferenceCode(now),
            loanCategory = current.selectedCategory.displayLabel,
            groupName = if (isGroup) trimmedGroupName else "",
            groupMemberCount = if (isGroup) groupMembers else 1,
            businessName = if (isBusiness) trimmedBusinessName else "",
            businessType = if (isBusiness) current.businessType else "",
            gstOrUdyamNumber = if (isBusiness) current.gstOrUdyamNumber.trim() else "",
            fullName = trimmedName,
            mobileNumber = current.mobileNumber,
            panNumber = current.panNumber,
            address = trimmedAddress,
            loanAmount = amount,
            loanType = current.selectedPurpose.displayLabel,
            monthlyIncome = income,
            estimatedEmi = emi.monthlyEmi,
            tenureMonths = current.selectedPurpose.defaultTenureMonths,
            interestRatePercent = effectiveRate,
            selfiePath = current.selfiePath,
            submittedAtMillis = now,
        )

        _formState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val insertedId = repository.saveApplication(application)
            val saved = application.copy(id = insertedId.toInt())
            _formState.value = LoanFormState(selectedCategory = _defaultCategory.value)
            _confirmationApplication.value = saved
        }
    }

    fun dismissConfirmation(goToHistory: Boolean = false) {
        _confirmationApplication.value = null
        if (goToHistory) {
            _currentTab.value = AppTab.APPLICATIONS
        }
    }

    fun setCategoryFilter(category: LoanCategory?) {
        _selectedCategoryFilter.value = category
    }

    fun setFilter(purpose: LoanPurpose?) {
        _selectedFilter.value = purpose
    }

    fun clearAllFilters() {
        _selectedCategoryFilter.value = null
        _selectedFilter.value = null
    }

    fun openApplicationDetail(application: LoanApplication) {
        _selectedDetailApplication.value = application
    }

    fun closeApplicationDetail() {
        _selectedDetailApplication.value = null
    }

    fun deleteApplication(id: Int) {
        val existingPath = applicationsUiState.value.allApplications
            .firstOrNull { it.id == id }
            ?.selfiePath
            .orEmpty()
        viewModelScope.launch {
            repository.deleteApplication(id)
            SelfieStorage.deleteSelfieFile(existingPath)
            if (_selectedDetailApplication.value?.id == id) {
                _selectedDetailApplication.value = null
            }
        }
    }

    fun updateEmiPrincipal(amount: Long) {
        _emiState.update { it.copy(principal = amount.coerceIn(10_000L, 2_500_000L)) }
    }

    fun updateEmiRate(rate: Double) {
        val rounded = (rate * 2.0).toInt() / 2.0
        _emiState.update { it.copy(annualRatePercent = rounded.coerceIn(6.0, 24.0)) }
    }

    fun updateEmiTenure(months: Int) {
        _emiState.update { it.copy(tenureMonths = months.coerceIn(6, 120)) }
    }

    fun applyFromCalculator() {
        val amount = _emiState.value.principal
        _formState.update { it.copy(loanAmountInput = amount.toString(), amountError = null) }
        _currentTab.value = AppTab.APPLY
    }

    fun updatePaymentUpiId(value: String) {
        _paymentForm.update {
            it.copy(receiverUpiId = value.trim(), upiError = null, statusBanner = null)
        }
    }

    fun updatePaymentReceiverName(value: String) {
        _paymentForm.update { it.copy(receiverName = value, statusBanner = null) }
    }

    fun saveReceiverConfig() {
        val current = _paymentForm.value
        val cleanUpi = current.receiverUpiId.trim()
        val cleanName = current.receiverName.trim().ifEmpty { "Apb Small Finance" }
        if (!isValidUpiId(cleanUpi)) {
            _paymentForm.update {
                it.copy(upiError = "Sahi UPI ID darj karo (jaise name@upi)")
            }
            return
        }
        viewModelScope.launch {
            repository.savePaymentConfig(
                PaymentConfig(
                    id = 1,
                    receiverUpiId = cleanUpi,
                    receiverName = cleanName,
                ),
            )
            _paymentForm.update {
                it.copy(
                    receiverUpiId = cleanUpi,
                    receiverName = cleanName,
                    upiError = null,
                    statusBanner = "Receiver UPI details save ho gayi.",
                    statusBannerIsError = false,
                )
            }
        }
    }

    fun updatePaymentAmount(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(7)
        _paymentForm.update { it.copy(amountInput = digitsOnly, amountError = null, statusBanner = null) }
    }

    fun selectPaymentQuickAmount(amount: Long) {
        _paymentForm.update { it.copy(amountInput = amount.toString(), amountError = null, statusBanner = null) }
    }

    fun selectPaymentPurpose(purpose: PaymentPurpose) {
        _paymentForm.update { it.copy(selectedPurpose = purpose, statusBanner = null) }
    }

    fun updatePaymentNote(value: String) {
        _paymentForm.update { it.copy(note = value.take(80), statusBanner = null) }
    }

    fun startPaymentForApplication(application: LoanApplication) {
        _selectedDetailApplication.value = null
        _paymentForm.update {
            it.copy(
                amountInput = application.estimatedEmi.coerceAtLeast(1L).toString(),
                selectedPurpose = PaymentPurpose.EMI,
                applicationRef = application.referenceCode,
                note = "EMI for ${application.referenceCode} (${application.fullName})",
                amountError = null,
                statusBanner = null,
            )
        }
        _currentTab.value = AppTab.PAY
    }

    fun clearPaymentApplicationLink() {
        _paymentForm.update { it.copy(applicationRef = "", note = "") }
    }

    fun prepareUpiPayment(): PendingUpiRequest? {
        val current = _paymentForm.value
        val cleanUpi = current.receiverUpiId.trim()
        val cleanName = current.receiverName.trim().ifEmpty { "Apb Small Finance" }
        val amount = current.parsedAmount

        val upiErr = if (!isValidUpiId(cleanUpi)) {
            "Sahi UPI ID darj karo (jaise name@upi)"
        } else {
            null
        }
        val amountErr = if (amount <= 0L) {
            "Kam se kam ₹1 ka sahi amount darj karo"
        } else {
            null
        }
        if (upiErr != null || amountErr != null) {
            _paymentForm.update { it.copy(upiError = upiErr, amountError = amountErr) }
            return null
        }

        val now = System.currentTimeMillis()
        val noteText = current.note.trim().ifEmpty {
            if (current.applicationRef.isNotEmpty()) {
                "${current.selectedPurpose.label} - ${current.applicationRef}"
            } else {
                current.selectedPurpose.label
            }
        }
        val request = PendingUpiRequest(
            txnRef = generatePaymentTxnRef(now),
            applicationRef = current.applicationRef,
            receiverUpiId = cleanUpi,
            receiverName = cleanName,
            amount = amount,
            purpose = current.selectedPurpose.label,
            note = noteText,
        )
        viewModelScope.launch {
            repository.savePaymentConfig(
                PaymentConfig(id = 1, receiverUpiId = cleanUpi, receiverName = cleanName),
            )
        }
        _pendingUpiRequest.value = request
        return request
    }

    fun onNoUpiAppFound() {
        _pendingUpiRequest.value = null
        _paymentForm.update {
            it.copy(
                statusBanner = "Is device mein koi UPI app (GPay, PhonePe, Paytm, BHIM) install nahi mila.",
                statusBannerIsError = true,
            )
        }
    }

    fun onUpiPaymentResult(rawResponse: String?) {
        val request = _pendingUpiRequest.value ?: return
        _pendingUpiRequest.value = null

        val params = parseUpiResponse(rawResponse)
        val statusRaw = params["status"]?.uppercase().orEmpty()
        val approvalRef = params["approvalrefno"] ?: params["txnref"] ?: ""

        val status = when {
            statusRaw == "SUCCESS" -> PaymentStatus.SUCCESS
            statusRaw == "SUBMITTED" || statusRaw == "PENDING" -> PaymentStatus.PENDING
            rawResponse.isNullOrBlank() -> PaymentStatus.CANCELLED
            else -> PaymentStatus.FAILED
        }

        val payment = LoanPayment(
            txnRef = request.txnRef,
            applicationRef = request.applicationRef,
            receiverUpiId = request.receiverUpiId,
            receiverName = request.receiverName,
            amount = request.amount,
            purpose = request.purpose,
            note = request.note,
            status = status.label,
            upiResponseRef = approvalRef,
            createdAtMillis = System.currentTimeMillis(),
        )

        viewModelScope.launch {
            val id = repository.savePayment(payment)
            val saved = payment.copy(id = id.toInt())
            _lastSavedPayment.value = saved
            _paymentForm.update {
                it.copy(
                    amountInput = if (status == PaymentStatus.SUCCESS) "" else it.amountInput,
                    note = if (status == PaymentStatus.SUCCESS) "" else it.note,
                    applicationRef = if (status == PaymentStatus.SUCCESS) "" else it.applicationRef,
                    statusBanner = when (status) {
                        PaymentStatus.SUCCESS -> "Payment safal raha (${request.txnRef})."
                        PaymentStatus.PENDING -> "Payment pending hai — UPI app mein status check karein."
                        PaymentStatus.CANCELLED -> "Payment cancel kiya gaya."
                        PaymentStatus.FAILED -> "Payment fail ho gaya. Kripya dobara koshish karein."
                    },
                    statusBannerIsError = status == PaymentStatus.FAILED,
                )
            }
        }
    }

    fun dismissPaymentBanner() {
        _paymentForm.update { it.copy(statusBanner = null) }
    }

    fun dismissPaymentReceipt() {
        _lastSavedPayment.value = null
    }

    fun deletePayment(id: Int) {
        viewModelScope.launch {
            repository.deletePayment(id)
        }
    }

    private fun parseUpiResponse(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split("&")
            .mapNotNull { pair ->
                val idx = pair.indexOf('=')
                if (idx <= 0) {
                    null
                } else {
                    pair.substring(0, idx).lowercase() to pair.substring(idx + 1)
                }
            }
            .toMap()
    }

    fun openCibilDialog(application: LoanApplication) {
        _confirmationApplication.value = null
        _selectedDetailApplication.value = null
        _cibilDialogApplication.value = application
    }

    fun closeCibilDialog() {
        _cibilDialogApplication.value = null
    }

    fun saveCibilScore(applicationId: Int, score: Int?) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            repository.updateCibilScore(applicationId, score, now)
            _cibilDialogApplication.update { current ->
                if (current?.id == applicationId) {
                    current.copy(cibilScore = score, cibilCheckedAtMillis = now)
                } else {
                    current
                }
            }
            _selectedDetailApplication.update { current ->
                if (current?.id == applicationId) {
                    current.copy(cibilScore = score, cibilCheckedAtMillis = now)
                } else {
                    current
                }
            }
        }
    }

    fun addExistingLoan(
        applicationId: Int,
        bankName: String,
        loanType: String,
        remainingBalance: Long,
        monthlyEmi: Long,
        isActive: Boolean,
    ) {
        viewModelScope.launch {
            repository.addExistingLoan(
                ExistingLoan(
                    applicationId = applicationId,
                    bankName = bankName,
                    loanType = loanType,
                    remainingBalance = remainingBalance,
                    monthlyEmi = monthlyEmi,
                    isActive = isActive,
                ),
            )
        }
    }

    fun deleteExistingLoan(id: Int) {
        viewModelScope.launch {
            repository.deleteExistingLoan(id)
        }
    }

    fun openSettings() {
        _showSettings.value = true
    }

    fun closeSettings() {
        _showSettings.value = false
    }

    fun setThemeMode(mode: ThemeMode) {
        preferences.setThemeMode(mode)
        _themeMode.value = mode
    }

    fun setDefaultCategory(category: LoanCategory) {
        preferences.setDefaultCategory(category)
        _defaultCategory.value = category
        _formState.update { it.copy(selectedCategory = category) }
    }

    fun clearAllApplications() {
        val paths = applicationsUiState.value.allApplications.map { it.selfiePath }
        viewModelScope.launch {
            repository.clearAllApplications()
            paths.forEach { SelfieStorage.deleteSelfieFile(it) }
            _selectedDetailApplication.value = null
        }
    }

    fun clearAllPayments() {
        viewModelScope.launch {
            repository.clearAllPayments()
            _lastSavedPayment.value = null
        }
    }

    fun buildExportSummary(): String {
        val apps = applicationsUiState.value.allApplications
        val payments = paymentHistory.value
        val totalRequested = apps.sumOf { it.loanAmount }
        val totalPaid = payments
            .filter { it.status == PaymentStatus.SUCCESS.label }
            .sumOf { it.amount }
        return buildString {
            appendLine("Apb Small Finance - Summary Report")
            appendLine("---------------------------------")
            appendLine("Saved Applications: ${apps.size}")
            appendLine("Total Requested: ${formatInr(totalRequested)}")
            appendLine("Payment Records: ${payments.size} (Success: ${formatInr(totalPaid)})")
            if (apps.isNotEmpty()) {
                appendLine()
                appendLine("Applications:")
                apps.take(25).forEachIndexed { idx, app ->
                    appendLine(
                        "${idx + 1}. ${app.referenceCode} | ${app.fullName} | ${app.loanCategory} (${app.loanType}) | ${formatInr(app.loanAmount)} | PAN: ${formatMaskedPan(app.panNumber)}",
                    )
                }
            }
            if (payments.isNotEmpty()) {
                appendLine()
                appendLine("Payments:")
                payments.take(25).forEachIndexed { idx, pay ->
                    appendLine(
                        "${idx + 1}. ${pay.txnRef} | ${pay.purpose} | ${formatInr(pay.amount)} | ${pay.status}",
                    )
                }
            }
        }
    }

    class Factory(
        private val repository: LoanRepository,
        private val preferences: AppPreferences,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(LoanViewModel::class.java)) {
                return LoanViewModel(repository, preferences) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
