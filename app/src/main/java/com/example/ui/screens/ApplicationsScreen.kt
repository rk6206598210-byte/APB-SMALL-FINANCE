package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ExistingLoan
import com.example.data.LoanApplication
import com.example.data.LoanCategory
import com.example.data.LoanPurpose
import com.example.ui.ApplicationsUiState
import com.example.ui.components.ApplicantAvatar
import com.example.ui.components.CategoryBadge
import com.example.ui.components.CibilScoreBadge
import com.example.ui.components.PurposeBadge
import com.example.ui.components.ReceiptRow
import com.example.util.formatInr
import com.example.util.formatMaskedMobile
import com.example.util.formatMaskedPan
import com.example.util.formatSubmittedDate

@Composable
fun ApplicationsScreen(
    uiState: ApplicationsUiState,
    existingLoansByApp: Map<Int, List<ExistingLoan>>,
    selectedDetail: LoanApplication?,
    onCategoryFilterSelect: (LoanCategory?) -> Unit,
    onFilterSelect: (LoanPurpose?) -> Unit,
    onClearAllFilters: () -> Unit,
    onCardClick: (LoanApplication) -> Unit,
    onCloseDetail: () -> Unit,
    onDeleteApplication: (Int) -> Unit,
    onPayEmi: (LoanApplication) -> Unit,
    onCheckCibil: (LoanApplication) -> Unit,
    onStartNewApplication: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDelete by remember { mutableStateOf<LoanApplication?>(null) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
        ) {
            // Header + Summary
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
            ) {
                Text(
                    text = stringResource(R.string.apps_header_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.apps_total_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatInr(uiState.totalRequestedAmount),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "${uiState.filteredApplications.size}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                                Text(
                                    text = "Saved",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                                )
                            }
                        }
                    }
                }

                // Filter chips when there is at least 1 saved application
                if (uiState.allApplications.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val allSelected = uiState.selectedCategoryFilter == null && uiState.selectedFilter == null
                        FilterChip(
                            selected = allSelected,
                            onClick = onClearAllFilters,
                            label = { Text("Sab (${uiState.allApplications.size})") },
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier.testTag("filter_all"),
                        )
                        LoanCategory.entries.forEach { category ->
                            val selected = uiState.selectedCategoryFilter == category
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onCategoryFilterSelect(if (selected) null else category)
                                },
                                label = { Text(category.displayLabel) },
                                shape = RoundedCornerShape(999.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                ),
                                modifier = Modifier.testTag("filter_category_${category.name.lowercase()}"),
                            )
                        }
                        LoanPurpose.entries.forEach { purpose ->
                            FilterChip(
                                selected = uiState.selectedFilter == purpose,
                                onClick = { onFilterSelect(if (uiState.selectedFilter == purpose) null else purpose) },
                                label = { Text(purpose.shortLabel) },
                                shape = RoundedCornerShape(999.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                                modifier = Modifier.testTag("filter_${purpose.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            if (uiState.filteredApplications.isEmpty()) {
                EmptyApplicationsState(
                    hasFilter = uiState.selectedFilter != null || uiState.selectedCategoryFilter != null,
                    onClearFilter = onClearAllFilters,
                    onStartNewApplication = onStartNewApplication,
                    modifier = Modifier.weight(1f),
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("applications_list"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(
                        items = uiState.filteredApplications,
                        key = { it.id },
                    ) { app ->
                        ApplicationListCard(
                            application = app,
                            existingLoans = existingLoansByApp[app.id].orEmpty(),
                            onClick = { onCardClick(app) },
                            onDeleteClick = { pendingDelete = app },
                            onPayEmiClick = { onPayEmi(app) },
                            onCheckCibilClick = { onCheckCibil(app) },
                        )
                    }
                }
            }
        }
    }

    if (selectedDetail != null) {
        ApplicationDetailDialog(
            application = selectedDetail,
            existingLoans = existingLoansByApp[selectedDetail.id].orEmpty(),
            onDismiss = onCloseDetail,
            onDeleteClick = { pendingDelete = selectedDetail },
            onPayEmiClick = { onPayEmi(selectedDetail) },
            onCheckCibilClick = { onCheckCibil(selectedDetail) },
        )
    }

    val deleteTarget = pendingDelete
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_msg)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteApplication(deleteTarget.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    modifier = Modifier.testTag("confirm_delete_button"),
                ) {
                    Text(stringResource(R.string.btn_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.btn_cancel))
                }
            },
        )
    }
}

@Composable
private fun ApplicationListCard(
    application: LoanApplication,
    existingLoans: List<ExistingLoan>,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onPayEmiClick: () -> Unit,
    onCheckCibilClick: () -> Unit,
) {
    val purpose = LoanPurpose.fromLabel(application.loanType)
    val category = LoanCategory.fromLabel(application.loanCategory)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("application_card_${application.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    CategoryBadge(category = category)
                    PurposeBadge(purpose = purpose)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = application.referenceCode,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.testTag("delete_app_${application.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_app),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ApplicantAvatar(
                    fullName = application.fullName,
                    selfiePath = application.selfiePath,
                    size = 46.dp,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = application.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = application.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = formatMaskedMobile(application.mobileNumber),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatInr(application.loanAmount),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "EMI ~${formatInr(application.estimatedEmi)}/mo",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            val activeBanks = existingLoans.filter { it.isActive }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CibilScoreBadge(score = application.cibilScore)
                if (activeBanks.isNotEmpty()) {
                    val banksLabel = if (activeBanks.size == 1) {
                        activeBanks.first().bankName
                    } else {
                        "${activeBanks.size} Banks"
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ) {
                        Text(
                            text = "$banksLabel • ${formatInr(activeBanks.sumOf { it.monthlyEmi })}/mo",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = formatSubmittedDate(application.submittedAtMillis),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onCheckCibilClick,
                        modifier = Modifier.testTag("cibil_card_${application.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("CIBIL")
                    }
                    TextButton(
                        onClick = onPayEmiClick,
                        modifier = Modifier.testTag("pay_emi_card_${application.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("EMI Pay")
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyApplicationsState(
    hasFilter: Boolean,
    onClearFilter: () -> Unit,
    onStartNewApplication: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_apps)
    } else {
        null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AsyncImage(
            model = R.drawable.img_empty_apps,
            contentDescription = stringResource(R.string.cd_empty_apps),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .aspectRatio(4f / 3f),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (hasFilter) "Is category mein koi application nahi" else stringResource(R.string.empty_apps_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (hasFilter) {
                "Doosra filter chuno ya naya loan application bharo."
            } else {
                stringResource(R.string.empty_apps_subtitle)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        if (hasFilter) {
            OutlinedButton(
                onClick = onClearFilter,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp),
            ) {
                Text("Sab Applications Dikhao")
            }
        } else {
            Button(
                onClick = onStartNewApplication,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .height(50.dp)
                    .testTag("empty_state_apply_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_new_application))
            }
        }
    }
}

@Composable
private fun ApplicationDetailDialog(
    application: LoanApplication,
    existingLoans: List<ExistingLoan>,
    onDismiss: () -> Unit,
    onDeleteClick: () -> Unit,
    onPayEmiClick: () -> Unit,
    onCheckCibilClick: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("application_detail_dialog"),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CategoryBadge(category = LoanCategory.fromLabel(application.loanCategory))
                        PurposeBadge(purpose = LoanPurpose.fromLabel(application.loanType))
                    }
                    Text(
                        text = application.referenceCode,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ApplicantAvatar(
                        fullName = application.fullName,
                        selfiePath = application.selfiePath,
                        size = 56.dp,
                    )
                    Column {
                        Text(
                            text = application.fullName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = formatSubmittedDate(application.submittedAtMillis),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ReceiptRow("Loan Amount", formatInr(application.loanAmount), highlightValue = true)
                        ReceiptRow("Loan Category", application.loanCategory)
                        if (application.loanCategory == LoanCategory.GROUP.displayLabel) {
                            ReceiptRow("Group Name", application.groupName)
                            ReceiptRow("Members", "${application.groupMemberCount} log")
                            val perMember = application.loanAmount / application.groupMemberCount.coerceAtLeast(1)
                            ReceiptRow("Per Member Hissa", formatInr(perMember))
                        }
                        if (application.loanCategory == LoanCategory.BUSINESS.displayLabel) {
                            ReceiptRow("Business Name", application.businessName)
                            if (application.businessType.isNotBlank()) {
                                ReceiptRow("Business Type", application.businessType)
                            }
                            if (application.gstOrUdyamNumber.isNotBlank()) {
                                ReceiptRow("GST / Udyam", application.gstOrUdyamNumber)
                            }
                        }
                        ReceiptRow("Loan Type", application.loanType)
                        ReceiptRow("Mobile Number", formatMaskedMobile(application.mobileNumber))
                        ReceiptRow("PAN Number", formatMaskedPan(application.panNumber))
                        ReceiptRow("Gaon / Sheher", application.address)
                        ReceiptRow("Mahine Ki Kamai", formatInr(application.monthlyIncome))
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 6.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        ReceiptRow("Byaj Dar", "${application.interestRatePercent}% p.a.")
                        ReceiptRow("Samay", "${application.tenureMonths} mahine")
                        ReceiptRow("Est. EMI", "${formatInr(application.estimatedEmi)}/mo", highlightValue = true)
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 6.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        ReceiptRow(
                            "CIBIL Score",
                            application.cibilScore?.toString() ?: "Check Pending",
                            highlightValue = application.cibilScore != null,
                        )
                        val activeBanks = existingLoans.filter { it.isActive }
                        ReceiptRow(
                            "Chal Rahe Banks",
                            if (activeBanks.isEmpty()) {
                                "Koi record nahi"
                            } else {
                                activeBanks.joinToString(", ") { it.bankName }
                            },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = onCheckCibilClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("detail_check_cibil_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("CIBIL & Chal Rahe Loans")
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onPayEmiClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("detail_pay_emi_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("EMI Pay Karo (${formatInr(application.estimatedEmi)})")
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onDeleteClick,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error,
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_delete))
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Text(stringResource(R.string.btn_close))
                    }
                }
            }
        }
    }
}
