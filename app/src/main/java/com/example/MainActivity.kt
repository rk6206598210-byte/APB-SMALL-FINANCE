package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppPreferences
import com.example.data.LoanDatabase
import com.example.data.LoanRepository
import com.example.data.ThemeMode
import com.example.ui.AppTab
import com.example.ui.LoanViewModel
import com.example.ui.components.CibilAndLoansDialog
import com.example.ui.components.ConfirmationDialog
import com.example.ui.screens.ApplicationsScreen
import com.example.ui.screens.ApplyScreen
import com.example.ui.screens.EmiCalculatorScreen
import com.example.ui.screens.PaymentScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LoanSaathiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = LoanDatabase.getInstance(applicationContext)
        val repository = LoanRepository(
            dao = database.loanApplicationDao(),
            paymentDao = database.loanPaymentDao(),
            existingLoanDao = database.existingLoanDao(),
        )
        val preferences = AppPreferences(applicationContext)
        val viewModelFactory = LoanViewModel.Factory(repository, preferences)

        setContent {
            val vm: LoanViewModel = viewModel(factory = viewModelFactory)
            val themeMode by vm.themeMode.collectAsStateWithLifecycle()
            val useDarkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            LoanSaathiTheme(darkTheme = useDarkTheme) {
                LoanSaathiApp(viewModel = vm)
            }
        }
    }
}

private data class NavItem(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val NavItems = listOf(
    NavItem(
        tab = AppTab.APPLY,
        labelRes = R.string.nav_apply,
        selectedIcon = Icons.Rounded.EditNote,
        unselectedIcon = Icons.Outlined.EditNote,
        testTag = "nav_tab_apply",
    ),
    NavItem(
        tab = AppTab.APPLICATIONS,
        labelRes = R.string.nav_applications,
        selectedIcon = Icons.Rounded.Description,
        unselectedIcon = Icons.Outlined.Description,
        testTag = "nav_tab_applications",
    ),
    NavItem(
        tab = AppTab.PAY,
        labelRes = R.string.nav_pay,
        selectedIcon = Icons.Rounded.Payments,
        unselectedIcon = Icons.Outlined.Payments,
        testTag = "nav_tab_pay",
    ),
    NavItem(
        tab = AppTab.EMI,
        labelRes = R.string.nav_emi,
        selectedIcon = Icons.Rounded.Calculate,
        unselectedIcon = Icons.Outlined.Calculate,
        testTag = "nav_tab_emi",
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanSaathiApp(viewModel: LoanViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettings.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val defaultCategory by viewModel.defaultCategory.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val applicationsState by viewModel.applicationsUiState.collectAsStateWithLifecycle()
    val paymentForm by viewModel.paymentForm.collectAsStateWithLifecycle()
    val paymentHistory by viewModel.paymentHistory.collectAsStateWithLifecycle()
    val confirmationApp by viewModel.confirmationApplication.collectAsStateWithLifecycle()
    val detailApp by viewModel.selectedDetailApplication.collectAsStateWithLifecycle()
    val cibilDialogApp by viewModel.cibilDialogApplication.collectAsStateWithLifecycle()
    val existingLoansByApp by viewModel.existingLoansByApp.collectAsStateWithLifecycle()
    val emiState by viewModel.emiState.collectAsStateWithLifecycle()

    if (showSettings) {
        SettingsScreen(
            themeMode = themeMode,
            defaultCategory = defaultCategory,
            paymentForm = paymentForm,
            applicationsCount = applicationsState.allApplications.size,
            paymentsCount = paymentHistory.size,
            onBack = viewModel::closeSettings,
            onThemeModeSelect = viewModel::setThemeMode,
            onDefaultCategorySelect = viewModel::setDefaultCategory,
            onUpiIdChange = viewModel::updatePaymentUpiId,
            onReceiverNameChange = viewModel::updatePaymentReceiverName,
            onSaveReceiver = viewModel::saveReceiverConfig,
            onBuildExportSummary = viewModel::buildExportSummary,
            onClearApplications = viewModel::clearAllApplications,
            onClearPayments = viewModel::clearAllPayments,
        )
        return
    }

    val savedCount = applicationsState.allApplications.size

    if (currentTab != AppTab.APPLY) {
        BackHandler { viewModel.selectTab(AppTab.APPLY) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val useNavRail = maxWidth >= 600.dp

        if (useNavRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    header = {
                        IconButton(
                            onClick = viewModel::openSettings,
                            modifier = Modifier.testTag("open_settings_rail_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.settings_cd_open),
                            )
                        }
                    },
                ) {
                    NavItems.forEach { item ->
                        val selected = currentTab == item.tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(item.tab) },
                            icon = {
                                NavTabIcon(
                                    item = item,
                                    selected = selected,
                                    savedCount = savedCount,
                                )
                            },
                            label = { Text(stringResource(item.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                            ),
                            modifier = Modifier.testTag(item.testTag),
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    TabContent(
                        currentTab = currentTab,
                        viewModel = viewModel,
                        formState = formState,
                        applicationsState = applicationsState,
                        existingLoansByApp = existingLoansByApp,
                        detailApp = detailApp,
                        emiState = emiState,
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        },
                        actions = {
                            IconButton(
                                onClick = viewModel::openSettings,
                                modifier = Modifier.testTag("open_settings_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = stringResource(R.string.settings_cd_open),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                    ) {
                        NavItems.forEach { item ->
                            val selected = currentTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    NavTabIcon(
                                        item = item,
                                        selected = selected,
                                        savedCount = savedCount,
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                ),
                                modifier = Modifier.testTag(item.testTag),
                            )
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    TabContent(
                        currentTab = currentTab,
                        viewModel = viewModel,
                        formState = formState,
                        applicationsState = applicationsState,
                        existingLoansByApp = existingLoansByApp,
                        detailApp = detailApp,
                        emiState = emiState,
                    )
                }
            }
        }
    }

    val confirmed = confirmationApp
    if (confirmed != null) {
        ConfirmationDialog(
            application = confirmed,
            onNewApplication = { viewModel.dismissConfirmation(goToHistory = false) },
            onViewApplications = { viewModel.dismissConfirmation(goToHistory = true) },
            onCheckCibil = { viewModel.openCibilDialog(confirmed) },
        )
    }

    val cibilApp = cibilDialogApp
    if (cibilApp != null) {
        CibilAndLoansDialog(
            application = cibilApp,
            existingLoans = existingLoansByApp[cibilApp.id].orEmpty(),
            onDismiss = viewModel::closeCibilDialog,
            onSaveCibilScore = { id, score -> viewModel.saveCibilScore(id, score) },
            onAddExistingLoan = { bank, type, balance, emi, isActive ->
                viewModel.addExistingLoan(cibilApp.id, bank, type, balance, emi, isActive)
            },
            onDeleteExistingLoan = viewModel::deleteExistingLoan,
        )
    }
}

@Composable
private fun NavTabIcon(
    item: NavItem,
    selected: Boolean,
    savedCount: Int,
) {
    val iconVector = if (selected) item.selectedIcon else item.unselectedIcon
    val label = stringResource(item.labelRes)
    if (item.tab == AppTab.APPLICATIONS && savedCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Text(if (savedCount > 99) "99+" else "$savedCount")
                }
            },
        ) {
            Icon(imageVector = iconVector, contentDescription = label)
        }
    } else {
        Icon(imageVector = iconVector, contentDescription = label)
    }
}

@Composable
private fun TabContent(
    currentTab: AppTab,
    viewModel: LoanViewModel,
    formState: com.example.ui.LoanFormState,
    applicationsState: com.example.ui.ApplicationsUiState,
    existingLoansByApp: Map<Int, List<com.example.data.ExistingLoan>>,
    detailApp: com.example.data.LoanApplication?,
    emiState: com.example.ui.EmiCalcState,
) {
    when (currentTab) {
        AppTab.APPLY -> ApplyScreen(
            formState = formState,
            onCategorySelect = viewModel::selectCategory,
            onGroupNameChange = viewModel::updateGroupName,
            onGroupMembersChange = viewModel::updateGroupMembers,
            onBusinessNameChange = viewModel::updateBusinessName,
            onBusinessTypeSelect = viewModel::selectBusinessType,
            onGstUdyamChange = viewModel::updateGstOrUdyamNumber,
            onNameChange = viewModel::updateFullName,
            onMobileChange = viewModel::updateMobileNumber,
            onPanChange = viewModel::updatePanNumber,
            onAddressChange = viewModel::updateAddress,
            onAmountChange = viewModel::updateLoanAmount,
            onQuickAmountSelect = viewModel::selectQuickAmount,
            onPurposeSelect = viewModel::selectPurpose,
            onIncomeChange = viewModel::updateMonthlyIncome,
            onSelfieSelected = viewModel::updateSelfiePath,
            onSelfieRemoved = viewModel::clearSelfiePath,
            onSubmit = viewModel::submitApplication,
        )

        AppTab.APPLICATIONS -> ApplicationsScreen(
            uiState = applicationsState,
            existingLoansByApp = existingLoansByApp,
            selectedDetail = detailApp,
            onCategoryFilterSelect = viewModel::setCategoryFilter,
            onFilterSelect = viewModel::setFilter,
            onClearAllFilters = viewModel::clearAllFilters,
            onCardClick = viewModel::openApplicationDetail,
            onCloseDetail = viewModel::closeApplicationDetail,
            onDeleteApplication = viewModel::deleteApplication,
            onPayEmi = viewModel::startPaymentForApplication,
            onCheckCibil = viewModel::openCibilDialog,
            onStartNewApplication = { viewModel.selectTab(AppTab.APPLY) },
        )

        AppTab.PAY -> {
            val paymentForm by viewModel.paymentForm.collectAsStateWithLifecycle()
            val paymentHistory by viewModel.paymentHistory.collectAsStateWithLifecycle()
            val lastSavedPayment by viewModel.lastSavedPayment.collectAsStateWithLifecycle()
            PaymentScreen(
                formState = paymentForm,
                paymentHistory = paymentHistory,
                lastSavedPayment = lastSavedPayment,
                onUpiIdChange = viewModel::updatePaymentUpiId,
                onReceiverNameChange = viewModel::updatePaymentReceiverName,
                onSaveReceiver = viewModel::saveReceiverConfig,
                onAmountChange = viewModel::updatePaymentAmount,
                onQuickAmountSelect = viewModel::selectPaymentQuickAmount,
                onPurposeSelect = viewModel::selectPaymentPurpose,
                onNoteChange = viewModel::updatePaymentNote,
                onClearAppLink = viewModel::clearPaymentApplicationLink,
                onPreparePayment = viewModel::prepareUpiPayment,
                onNoUpiApp = viewModel::onNoUpiAppFound,
                onUpiResult = viewModel::onUpiPaymentResult,
                onDismissBanner = viewModel::dismissPaymentBanner,
                onDismissReceipt = viewModel::dismissPaymentReceipt,
                onDeletePayment = viewModel::deletePayment,
            )
        }

        AppTab.EMI -> EmiCalculatorScreen(
            state = emiState,
            onPrincipalChange = viewModel::updateEmiPrincipal,
            onRateChange = viewModel::updateEmiRate,
            onTenureChange = viewModel::updateEmiTenure,
            onApplyWithAmount = viewModel::applyFromCalculator,
        )
    }
}
