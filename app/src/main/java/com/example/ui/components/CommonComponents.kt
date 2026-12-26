package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.LoanApplication
import com.example.data.LoanCategory
import com.example.data.LoanPurpose
import com.example.util.formatInr
import com.example.util.formatMaskedMobile
import com.example.util.formatMaskedPan
import com.example.util.formatSubmittedDate
import java.io.File

fun LoanPurpose.icon(): ImageVector = when (this) {
    LoanPurpose.GHAR -> Icons.Rounded.Home
    LoanPurpose.GAADI -> Icons.Rounded.DirectionsCar
    LoanPurpose.DUKAAN -> Icons.Rounded.Storefront
    LoanPurpose.PADHAI -> Icons.Rounded.School
    LoanPurpose.DOOSRA -> Icons.Rounded.AccountBalanceWallet
}

fun LoanCategory.icon(): ImageVector = when (this) {
    LoanCategory.PERSONAL -> Icons.Rounded.Person
    LoanCategory.GROUP -> Icons.Rounded.Groups
    LoanCategory.BUSINESS -> Icons.Rounded.BusinessCenter
}

@Composable
fun CategoryBadge(
    category: LoanCategory,
    modifier: Modifier = Modifier,
) {
    val containerColor = when (category) {
        LoanCategory.GROUP -> MaterialTheme.colorScheme.secondaryContainer
        LoanCategory.BUSINESS -> MaterialTheme.colorScheme.primaryContainer
        LoanCategory.PERSONAL -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val contentColor = when (category) {
        LoanCategory.GROUP -> MaterialTheme.colorScheme.onSecondaryContainer
        LoanCategory.BUSINESS -> MaterialTheme.colorScheme.onPrimaryContainer
        LoanCategory.PERSONAL -> MaterialTheme.colorScheme.onTertiaryContainer
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = category.icon(),
                contentDescription = null,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = category.shortLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun PurposeBadge(
    purpose: LoanPurpose,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = purpose.icon(),
                contentDescription = null,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = purpose.shortLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun ReceiptRow(
    label: String,
    value: String,
    highlightValue: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = if (highlightValue) {
                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            } else {
                MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            },
            color = if (highlightValue) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            textAlign = TextAlign.End,
        )
    }
}

@Composable
fun ApplicantAvatar(
    fullName: String,
    selfiePath: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val fileExists = selfiePath.isNotBlank() && File(selfiePath).exists()
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        if (fileExists) {
            AsyncImage(
                model = File(selfiePath),
                contentDescription = stringResource(R.string.selfie_cd_preview),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size),
            )
        } else {
            val initials = fullName.trim()
                .split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }
                .ifEmpty { "A" }
            Text(
                text = initials,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun ConfirmationDialog(
    application: LoanApplication,
    onNewApplication: () -> Unit,
    onViewApplications: () -> Unit,
    onCheckCibil: () -> Unit,
) {
    Dialog(
        onDismissRequest = onNewApplication,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .testTag("confirmation_dialog"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (application.selfiePath.isNotBlank() && File(application.selfiePath).exists()) {
                    ApplicantAvatar(
                        fullName = application.fullName,
                        selfiePath = application.selfiePath,
                        size = 82.dp,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Application confirmed",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Dhanyawad ${application.fullName}!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tumhara ${formatInr(application.loanAmount)} ka ${application.loanCategory} (${application.loanType}) ke liye application mil gaya hai.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ReceiptRow("Reference ID", application.referenceCode, highlightValue = true)
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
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
                        ReceiptRow("Mobile", formatMaskedMobile(application.mobileNumber))
                        ReceiptRow("PAN Number", formatMaskedPan(application.panNumber))
                        ReceiptRow("Gaon / Sheher", application.address)
                        ReceiptRow("Mahine Ki Kamai", formatInr(application.monthlyIncome))
                        ReceiptRow("Est. EMI (${application.tenureMonths}m)", "${formatInr(application.estimatedEmi)}/mo")
                        ReceiptRow("Tarikh", formatSubmittedDate(application.submittedAtMillis))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.local_storage_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onCheckCibil,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("confirmation_check_cibil_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CIBIL & Chal Rahe Loans Check Karo",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onViewApplications,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirmation_view_apps_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(
                        text = stringResource(R.string.btn_view_applications),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                androidx.compose.material3.TextButton(
                    onClick = onNewApplication,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirmation_new_app_button"),
                ) {
                    Text(
                        text = stringResource(R.string.btn_new_application),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
fun EmiDonutChart(
    principal: Long,
    totalInterest: Long,
    modifier: Modifier = Modifier,
) {
    val principalColor = MaterialTheme.colorScheme.primary
    val interestColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val total = (principal + totalInterest).coerceAtLeast(1L)
    val principalSweep = (principal.toFloat() / total.toFloat()) * 360f
    val interestSweep = (totalInterest.toFloat() / total.toFloat()) * 360f

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(164.dp)) {
            val strokeWidth = 20.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            if (principal > 0L) {
                drawArc(
                    color = principalColor,
                    startAngle = -90f,
                    sweepAngle = principalSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                )
            }
            if (totalInterest > 0L) {
                drawArc(
                    color = interestColor,
                    startAngle = -90f + principalSweep,
                    sweepAngle = interestSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val interestPercent = ((totalInterest.toDouble() / total.toDouble()) * 100.0).toInt()
            Text(
                text = "${100 - interestPercent}%",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Principal",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
