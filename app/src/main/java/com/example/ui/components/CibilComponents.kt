package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.ExistingLoan
import com.example.data.LoanApplication
import com.example.util.CibilBand
import com.example.util.classifyCibilScore
import com.example.util.emiToIncomePercent
import com.example.util.formatInr
import com.example.util.formatMaskedPan
import com.example.util.formatSubmittedDate

private data class CreditBureauPortal(
    val name: String,
    val url: String,
)

private val CreditBureauPortals = listOf(
    CreditBureauPortal("TransUnion CIBIL", "https://www.cibil.com/freecibilscore"),
    CreditBureauPortal("Experian India", "https://www.experian.in/consumer/free-credit-score"),
    CreditBureauPortal("CRIF High Mark", "https://www.crifhighmark.com/free-credit-score"),
    CreditBureauPortal("Equifax India", "https://www.equifax.co.in/personal"),
)

private val PopularBanks = listOf(
    "SBI", "HDFC", "ICICI", "PNB", "BOB", "Axis", "Bajaj", "Bandhan",
)

private val ExistingLoanTypes = listOf(
    "Personal", "Home", "Auto", "Business", "Gold", "Group/SHG", "Credit Card",
)

@Composable
fun cibilBandColor(band: CibilBand): Color = when (band) {
    CibilBand.EXCELLENT -> MaterialTheme.colorScheme.primary
    CibilBand.GOOD -> MaterialTheme.colorScheme.tertiary
    CibilBand.FAIR -> MaterialTheme.colorScheme.secondary
    CibilBand.LOW -> MaterialTheme.colorScheme.error
}

@Composable
fun CibilScoreBadge(
    score: Int?,
    modifier: Modifier = Modifier,
) {
    if (score == null) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = "CIBIL Pending",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    } else {
        val band = classifyCibilScore(score)
        val tint = cibilBandColor(band)
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(999.dp),
            color = tint.copy(alpha = 0.14f),
            contentColor = tint,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                )
                Text(
                    text = "CIBIL $score • ${band.label}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun CibilScoreGauge(
    score: Int,
    modifier: Modifier = Modifier,
) {
    val band = classifyCibilScore(score)
    val activeColor = cibilBandColor(band)
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val fraction = ((score - 300).toFloat() / 600f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(145.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .width(210.dp)
                .height(140.dp),
        ) {
            val strokeWidth = 18.dp.toPx()
            val arcDiameter = size.width - strokeWidth
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f + 12.dp.toPx())
            val arcSize = Size(arcDiameter, arcDiameter)

            drawArc(
                color = trackColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            drawArc(
                color = activeColor,
                startAngle = 180f,
                sweepAngle = 180f * fraction,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 42.dp),
        ) {
            Text(
                text = "$score",
                style = MaterialTheme.typography.displaySmall,
                color = activeColor,
            )
            Text(
                text = band.label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "300 – 900",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun CibilAndLoansDialog(
    application: LoanApplication,
    existingLoans: List<ExistingLoan>,
    onDismiss: () -> Unit,
    onSaveCibilScore: (Int, Int?) -> Unit,
    onAddExistingLoan: (bankName: String, loanType: String, balance: Long, monthlyEmi: Long, isActive: Boolean) -> Unit,
    onDeleteExistingLoan: (Int) -> Unit,
) {
    var activeTab by remember { mutableStateOf(0) } // 0 = CIBIL Score, 1 = Chal Rahe Loans

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("cibil_dialog"),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.cibil_dialog_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${application.fullName} • ${application.referenceCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.btn_close),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Inner 2-tab switch: CIBIL Score | Chal Rahe Loans
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DialogTabChip(
                        label = "CIBIL Score",
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cibil_tab_score"),
                    )
                    val activeCount = existingLoans.count { it.isActive }
                    DialogTabChip(
                        label = "Chal Rahe Loans ($activeCount)",
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cibil_tab_loans"),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (activeTab == 0) {
                        CibilScoreTabContent(
                            application = application,
                            existingLoans = existingLoans,
                            onSaveCibilScore = onSaveCibilScore,
                        )
                    } else {
                        ExistingLoansTabContent(
                            application = application,
                            existingLoans = existingLoans,
                            onAddExistingLoan = onAddExistingLoan,
                            onDeleteExistingLoan = onDeleteExistingLoan,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CibilScoreTabContent(
    application: LoanApplication,
    existingLoans: List<ExistingLoan>,
    onSaveCibilScore: (Int, Int?) -> Unit,
) {
    val context = LocalContext.current
    var scoreInput by remember(application.id, application.cibilScore) {
        mutableStateOf(application.cibilScore?.toString().orEmpty())
    }
    var scoreError by remember { mutableStateOf<String?>(null) }
    var savedFeedback by remember { mutableStateOf(false) }

    val currentScore = application.cibilScore
    if (currentScore != null) {
        val band = classifyCibilScore(currentScore)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CibilScoreGauge(score = currentScore)
                Text(
                    text = band.guidance,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                if (application.cibilCheckedAtMillis > 0L) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Updated: ${formatSubmittedDate(application.cibilCheckedAtMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    // Combined EMI-to-Income Ratio (real math from user data!)
    val existingEmi = existingLoans.filter { it.isActive }.sumOf { it.monthlyEmi }
    val totalMonthlyEmi = application.estimatedEmi + existingEmi
    val foirPercent = emiToIncomePercent(totalMonthlyEmi, application.monthlyIncome)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (foirPercent > 55) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "EMI-to-Income Ratio (FOIR)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${formatInr(totalMonthlyEmi)} / ${formatInr(application.monthlyIncome)} kamai",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(
                text = "$foirPercent%",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        }
    }

    // PAN copy card
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Applicant PAN",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatMaskedPan(application.panNumber),
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            if (application.panNumber.isNotBlank()) {
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("PAN", application.panNumber))
                        Toast.makeText(
                            context,
                            context.getString(R.string.cibil_pan_copied),
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.cibil_copy_pan))
                }
            }
        }
    }

    // Official Bureau Portals
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.cibil_official_title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.cibil_official_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CreditBureauPortals.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                pair.forEach { portal ->
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(portal.url))
                            runCatching { context.startActivity(intent) }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(
                            text = portal.name,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    // Manual CIBIL score entry & save
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.cibil_score_label),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        OutlinedTextField(
            value = scoreInput,
            onValueChange = { raw ->
                scoreInput = raw.filter { it.isDigit() }.take(3)
                scoreError = null
                savedFeedback = false
            },
            placeholder = { Text(stringResource(R.string.cibil_score_hint)) },
            leadingIcon = { Icon(Icons.Rounded.Speed, contentDescription = null) },
            isError = scoreError != null,
            supportingText = {
                when {
                    scoreError != null -> Text(scoreError!!)
                    savedFeedback -> Text("Score save ho gaya!")
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_cibil_score"),
        )
        Button(
            onClick = {
                val parsed = scoreInput.toIntOrNull()
                if (parsed == null || parsed !in 300..900) {
                    scoreError = "CIBIL score 300 se 900 ke beech hona chahiye"
                    return@Button
                }
                onSaveCibilScore(application.id, parsed)
                savedFeedback = true
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("save_cibil_score_button"),
        ) {
            Text(stringResource(R.string.cibil_btn_save))
        }
    }
}

@Composable
private fun ExistingLoansTabContent(
    application: LoanApplication,
    existingLoans: List<ExistingLoan>,
    onAddExistingLoan: (bankName: String, loanType: String, balance: Long, monthlyEmi: Long, isActive: Boolean) -> Unit,
    onDeleteExistingLoan: (Int) -> Unit,
) {
    var showAddForm by remember { mutableStateOf(existingLoans.isEmpty()) }
    var bankName by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(ExistingLoanTypes.first()) }
    var balanceInput by remember { mutableStateOf("") }
    var emiInput by remember { mutableStateOf("") }
    var isActive by remember { mutableStateOf(true) }
    var formError by remember { mutableStateOf<String?>(null) }

    val activeLoans = existingLoans.filter { it.isActive }
    val totalBalance = activeLoans.sumOf { it.remainingBalance }
    val totalRunningEmi = activeLoans.sumOf { it.monthlyEmi }

    // Summary Card
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("Active Banks", style = MaterialTheme.typography.labelSmall)
                Text(
                    text = "${activeLoans.size}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Total Balance", style = MaterialTheme.typography.labelSmall)
                Text(
                    text = formatInr(totalBalance),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Running EMI", style = MaterialTheme.typography.labelSmall)
                Text(
                    text = "${formatInr(totalRunningEmi)}/mo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }

    // Honest Bureau Disclaimer
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = Icons.Rounded.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp),
        )
        Text(
            text = "Credit report (CIBIL/Experian) mein dikhne wale active bank loans yahan jodein taaki kul karz aur EMI ka sahi hisaab dikhe.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    // Saved bank loans list
    if (existingLoans.isNotEmpty()) {
        existingLoans.forEach { loan ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalance,
                        contentDescription = null,
                        tint = if (loan.isActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${loan.bankName} • ${loan.loanType}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Bacha hua: ${formatInr(loan.remainingBalance)}  •  EMI: ${formatInr(loan.monthlyEmi)}/mo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = if (loan.isActive) "Status: Chal raha hai (Active)" else "Status: Band (Closed)",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (loan.isActive) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    IconButton(
                        onClick = { onDeleteExistingLoan(loan.id) },
                        modifier = Modifier.testTag("delete_existing_loan_${loan.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete existing loan",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }

    // Add New Bank Loan Form Toggle
    OutlinedButton(
        onClick = { showAddForm = !showAddForm },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("toggle_add_existing_loan"),
    ) {
        Icon(
            imageVector = if (showAddForm) Icons.Rounded.Close else Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(if (showAddForm) "Form Band Karo" else "Naya Bank Loan Jodo")
    }

    AnimatedVisibility(visible = showAddForm) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Bank / Lender Chuno",
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PopularBanks.forEach { bank ->
                        FilterChip(
                            selected = bankName.equals(bank, ignoreCase = true),
                            onClick = {
                                bankName = bank
                                formError = null
                            },
                            label = { Text(bank) },
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                        )
                    }
                }
                OutlinedTextField(
                    value = bankName,
                    onValueChange = {
                        bankName = it
                        formError = null
                    },
                    label = { Text("Bank ka Naam") },
                    placeholder = { Text("Jaise SBI, HDFC, Bajaj Finance") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_existing_bank_name"),
                )
                Text(
                    text = "Loan Type",
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ExistingLoanTypes.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type) },
                            shape = RoundedCornerShape(999.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = balanceInput,
                        onValueChange = {
                            balanceInput = it.filter { ch -> ch.isDigit() }.take(8)
                            formError = null
                        },
                        label = { Text("Balance (₹)") },
                        placeholder = { Text("50000") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_existing_balance"),
                    )
                    OutlinedTextField(
                        value = emiInput,
                        onValueChange = {
                            emiInput = it.filter { ch -> ch.isDigit() }.take(7)
                            formError = null
                        },
                        label = { Text("EMI (₹/mo)") },
                        placeholder = { Text("2500") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_existing_emi"),
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterChip(
                        selected = isActive,
                        onClick = { isActive = true },
                        label = { Text("Chal raha hai (Active)") },
                        shape = RoundedCornerShape(999.dp),
                    )
                    FilterChip(
                        selected = !isActive,
                        onClick = { isActive = false },
                        label = { Text("Band (Closed)") },
                        shape = RoundedCornerShape(999.dp),
                    )
                }
                if (formError != null) {
                    Text(
                        text = formError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Button(
                    onClick = {
                        val cleanBank = bankName.trim()
                        val balance = balanceInput.toLongOrNull() ?: 0L
                        val emi = emiInput.toLongOrNull() ?: 0L
                        if (cleanBank.isEmpty()) {
                            formError = "Kripya bank ya lender ka naam likho"
                            return@Button
                        }
                        if (balance <= 0L && isActive) {
                            formError = "Sahi bacha hua amount darj karo"
                            return@Button
                        }
                        onAddExistingLoan(cleanBank, selectedType, balance, emi, isActive)
                        bankName = ""
                        balanceInput = ""
                        emiInput = ""
                        isActive = true
                        formError = null
                        showAddForm = false
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_existing_loan_button"),
                ) {
                    Text("Bank Loan Save Karo")
                }
            }
        }
    }
}
