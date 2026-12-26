package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.data.LoanCategory
import com.example.data.LoanPurpose
import com.example.ui.LoanFormState
import com.example.ui.components.icon
import com.example.util.SelfieStorage
import com.example.util.formatInr
import java.io.File
import kotlinx.coroutines.launch

private val QuickLoanAmounts = listOf(25_000L, 50_000L, 100_000L, 250_000L)
private val BusinessTypes = listOf(
    "Kirana / Shop",
    "Trading",
    "Manufacturing",
    "Service",
    "Dairy / Agri",
    "Other",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ApplyScreen(
    formState: LoanFormState,
    onCategorySelect: (LoanCategory) -> Unit,
    onGroupNameChange: (String) -> Unit,
    onGroupMembersChange: (String) -> Unit,
    onBusinessNameChange: (String) -> Unit,
    onBusinessTypeSelect: (String) -> Unit,
    onGstUdyamChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onMobileChange: (String) -> Unit,
    onPanChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onQuickAmountSelect: (Long) -> Unit,
    onPurposeSelect: (LoanPurpose) -> Unit,
    onIncomeChange: (String) -> Unit,
    onSelfieSelected: (String) -> Unit,
    onSelfieRemoved: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var purposeMenuExpanded by remember { mutableStateOf(false) }
    var pendingCameraPath by remember { mutableStateOf("") }
    var selfieMessage by remember { mutableStateOf<String?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { saved ->
        if (saved && pendingCameraPath.isNotBlank()) {
            onSelfieSelected(pendingCameraPath)
            selfieMessage = null
        } else if (pendingCameraPath.isNotBlank()) {
            SelfieStorage.deleteSelfieFile(pendingCameraPath)
        }
        pendingCameraPath = ""
    }

    val launchCamera: () -> Unit = {
        runCatching {
            val file = SelfieStorage.createSelfieFile(context)
            val uri: Uri = SelfieStorage.uriForFile(context, file)
            pendingCameraPath = file.absolutePath
            selfieMessage = null
            takePictureLauncher.launch(uri)
        }.onFailure {
            pendingCameraPath = ""
            selfieMessage = context.getString(R.string.selfie_camera_unavailable)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            launchCamera()
        } else {
            selfieMessage = context.getString(R.string.selfie_camera_denied)
        }
    }

    val pickMediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val copiedPath = SelfieStorage.copyPickedImageToSelfie(context, uri)
                if (copiedPath != null) {
                    onSelfieSelected(copiedPath)
                    selfieMessage = null
                }
            }
        }
    }

    val scrollState = rememberScrollState()

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_loan_hero)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero Banner Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                ) {
                    AsyncImage(
                        model = R.drawable.img_loan_hero,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    // Subtle bottom gradient scrim so typography stays crisp and legible
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.28f),
                                        Color(0xCC063B25),
                                    ),
                                ),
                            ),
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp),
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.92f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = stringResource(R.string.hero_badge),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF0A4D31),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.hero_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(R.string.hero_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f),
                        )
                    }
                }
            }

            // Main Loan Form Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // 0. Personal / Group / Business Loan selector
                    FormFieldContainer(label = stringResource(R.string.label_category)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LoanCategory.entries.forEach { category ->
                                val selected = formState.selectedCategory == category
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = BorderStroke(
                                        width = if (selected) 0.dp else 1.dp,
                                        color = if (selected) {
                                            Color.Transparent
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onCategorySelect(category) }
                                        .testTag("category_toggle_${category.name.lowercase()}"),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = category.icon(),
                                            contentDescription = null,
                                            tint = if (selected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = category.shortLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Conditional Group Loan Fields
                    AnimatedVisibility(
                        visible = formState.selectedCategory == LoanCategory.GROUP,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                FormFieldContainer(label = stringResource(R.string.label_group_name)) {
                                    OutlinedTextField(
                                        value = formState.groupName,
                                        onValueChange = onGroupNameChange,
                                        placeholder = { Text(stringResource(R.string.hint_group_name)) },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Groups, contentDescription = null)
                                        },
                                        isError = formState.groupNameError != null,
                                        supportingText = formState.groupNameError?.let { err -> { Text(err) } },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Words,
                                            imeAction = ImeAction.Next,
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = loanFieldColors(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("input_group_name"),
                                    )
                                }

                                FormFieldContainer(label = stringResource(R.string.label_group_members)) {
                                    OutlinedTextField(
                                        value = formState.groupMembersInput,
                                        onValueChange = onGroupMembersChange,
                                        placeholder = { Text(stringResource(R.string.hint_group_members)) },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Person, contentDescription = null)
                                        },
                                        isError = formState.groupMembersError != null,
                                        supportingText = {
                                            val err = formState.groupMembersError
                                            if (err != null) {
                                                Text(err)
                                            } else {
                                                Text("Group loan mein 0.5% kam byaj dar milta hai")
                                            }
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                            imeAction = ImeAction.Next,
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = loanFieldColors(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("input_group_members"),
                                    )
                                }
                            }
                        }
                    }

                    // Conditional Business Loan Fields
                    AnimatedVisibility(
                        visible = formState.selectedCategory == LoanCategory.BUSINESS,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                FormFieldContainer(label = stringResource(R.string.label_business_name)) {
                                    OutlinedTextField(
                                        value = formState.businessName,
                                        onValueChange = onBusinessNameChange,
                                        placeholder = { Text(stringResource(R.string.hint_business_name)) },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.BusinessCenter, contentDescription = null)
                                        },
                                        isError = formState.businessNameError != null,
                                        supportingText = formState.businessNameError?.let { err -> { Text(err) } },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Words,
                                            imeAction = ImeAction.Next,
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = loanFieldColors(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("input_business_name"),
                                    )
                                }

                                FormFieldContainer(label = stringResource(R.string.label_business_type)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        BusinessTypes.forEach { bType ->
                                            FilterChip(
                                                selected = formState.businessType == bType,
                                                onClick = { onBusinessTypeSelect(bType) },
                                                label = { Text(bType) },
                                                shape = RoundedCornerShape(999.dp),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                                ),
                                            )
                                        }
                                    }
                                }

                                FormFieldContainer(label = stringResource(R.string.label_gst_udyam)) {
                                    OutlinedTextField(
                                        value = formState.gstOrUdyamNumber,
                                        onValueChange = onGstUdyamChange,
                                        placeholder = { Text(stringResource(R.string.hint_gst_udyam)) },
                                        leadingIcon = {
                                            Icon(Icons.Rounded.Badge, contentDescription = null)
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Characters,
                                            imeAction = ImeAction.Next,
                                        ),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = loanFieldColors(),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("input_gst_udyam"),
                                    )
                                }
                            }
                        }
                    }

                    // 0.5 Applicant Selfie Photo Card
                    FormFieldContainer(label = stringResource(R.string.label_selfie)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (formState.selfiePath.isNotBlank()) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                },
                            ),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(76.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (formState.selfiePath.isNotBlank()) {
                                        AsyncImage(
                                            model = File(formState.selfiePath),
                                            contentDescription = stringResource(R.string.selfie_cd_preview),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .testTag("selfie_preview_image"),
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.CameraAlt,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(30.dp),
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (formState.selfiePath.isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                text = "Selfie Add Ho Gayi",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = stringResource(R.string.selfie_helper),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                val hasPermission = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.CAMERA,
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (hasPermission) {
                                                    launchCamera()
                                                } else {
                                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("btn_take_selfie"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CameraAlt,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = if (formState.selfiePath.isNotBlank()) {
                                                    stringResource(R.string.selfie_btn_retake)
                                                } else {
                                                    stringResource(R.string.selfie_btn_camera)
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                pickMediaLauncher.launch(
                                                    PickVisualMediaRequest(
                                                        ActivityResultContracts.PickVisualMedia.ImageOnly,
                                                    ),
                                                )
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("btn_pick_gallery"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PhotoLibrary,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = stringResource(R.string.selfie_btn_gallery),
                                                style = MaterialTheme.typography.labelMedium,
                                            )
                                        }
                                    }

                                    if (formState.selfiePath.isNotBlank()) {
                                        TextButton(
                                            onClick = {
                                                onSelfieRemoved()
                                                selfieMessage = null
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("btn_remove_selfie"),
                                        ) {
                                            Text(
                                                text = stringResource(R.string.selfie_btn_remove),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.error,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (selfieMessage != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = selfieMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }

                    // 1. Poora Naam
                    FormFieldContainer(label = stringResource(R.string.label_full_name)) {
                        OutlinedTextField(
                            value = formState.fullName,
                            onValueChange = onNameChange,
                            placeholder = { Text(stringResource(R.string.hint_full_name)) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Person, contentDescription = null)
                            },
                            trailingIcon = {
                                if (formState.fullName.isNotEmpty()) {
                                    IconButton(onClick = { onNameChange("") }) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.cd_clear_field),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            },
                            isError = formState.nameError != null,
                            supportingText = formState.nameError?.let { err -> { Text(err) } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = loanFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_full_name"),
                        )
                    }

                    // 2. Mobile Number
                    FormFieldContainer(label = stringResource(R.string.label_mobile)) {
                        OutlinedTextField(
                            value = formState.mobileNumber,
                            onValueChange = onMobileChange,
                            placeholder = { Text(stringResource(R.string.hint_mobile)) },
                            leadingIcon = {
                                Icon(Icons.Rounded.PhoneAndroid, contentDescription = null)
                            },
                            prefix = {
                                Text(
                                    text = "+91 ",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            supportingText = {
                                val errorText = formState.mobileError
                                if (errorText != null) {
                                    Text(errorText)
                                } else {
                                    Text("${formState.mobileNumber.length}/10 digits")
                                }
                            },
                            isError = formState.mobileError != null,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = loanFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_mobile"),
                        )
                    }

                    // 2.5 PAN Number
                    FormFieldContainer(label = stringResource(R.string.label_pan)) {
                        OutlinedTextField(
                            value = formState.panNumber,
                            onValueChange = onPanChange,
                            placeholder = { Text(stringResource(R.string.hint_pan)) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Badge, contentDescription = null)
                            },
                            trailingIcon = {
                                if (formState.panNumber.isNotEmpty()) {
                                    IconButton(onClick = { onPanChange("") }) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = stringResource(R.string.cd_clear_field),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            },
                            isError = formState.panError != null,
                            supportingText = {
                                val errorText = formState.panError
                                if (errorText != null) {
                                    Text(errorText)
                                } else {
                                    Text("Format: ABCDE1234F (${formState.panNumber.length}/10)")
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Next,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = loanFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_pan_number"),
                        )
                    }

                    // 3. Gaon / Sheher
                    FormFieldContainer(label = stringResource(R.string.label_address)) {
                        OutlinedTextField(
                            value = formState.address,
                            onValueChange = onAddressChange,
                            placeholder = { Text(stringResource(R.string.hint_address)) },
                            leadingIcon = {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null)
                            },
                            isError = formState.addressError != null,
                            supportingText = formState.addressError?.let { err -> { Text(err) } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = loanFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_address"),
                        )
                    }

                    // 4. Kitna Loan Chahiye? + quick chips
                    FormFieldContainer(label = stringResource(R.string.label_amount)) {
                        OutlinedTextField(
                            value = formState.loanAmountInput,
                            onValueChange = onAmountChange,
                            placeholder = { Text(stringResource(R.string.hint_amount)) },
                            leadingIcon = {
                                Icon(Icons.Rounded.CurrencyRupee, contentDescription = null)
                            },
                            isError = formState.amountError != null,
                            supportingText = {
                                if (formState.amountError != null) {
                                    Text(formState.amountError)
                                } else if (formState.parsedAmount > 0L) {
                                    Text("Chuna gaya: ${formatInr(formState.parsedAmount)}")
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = loanFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_loan_amount"),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            QuickLoanAmounts.forEach { quick ->
                                val selected = formState.parsedAmount == quick
                                FilterChip(
                                    selected = selected,
                                    onClick = { onQuickAmountSelect(quick) },
                                    label = {
                                        Text(
                                            text = formatInr(quick),
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    ),
                                    modifier = Modifier.testTag("quick_amount_$quick"),
                                )
                            }
                        }
                    }

                    // 5. Loan Kis Cheez Ke Liye? (Dropdown + quick purpose visual chips)
                    FormFieldContainer(label = stringResource(R.string.label_purpose)) {
                        ExposedDropdownMenuBox(
                            expanded = purposeMenuExpanded,
                            onExpandedChange = { purposeMenuExpanded = it },
                        ) {
                            OutlinedTextField(
                                value = formState.selectedPurpose.displayLabel,
                                onValueChange = {},
                                readOnly = true,
                                leadingIcon = {
                                    Icon(
                                        imageVector = formState.selectedPurpose.icon(),
                                        contentDescription = null,
                                    )
                                },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Select loan purpose",
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = loanFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("dropdown_purpose"),
                            )
                            ExposedDropdownMenu(
                                expanded = purposeMenuExpanded,
                                onDismissRequest = { purposeMenuExpanded = false },
                            ) {
                                LoanPurpose.entries.forEach { purpose ->
                                    DropdownMenuItem(
                                        text = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                Icon(
                                                    imageVector = purpose.icon(),
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                                Text(purpose.displayLabel)
                                            }
                                        },
                                        onClick = {
                                            onPurposeSelect(purpose)
                                            purposeMenuExpanded = false
                                        },
                                        modifier = Modifier.testTag("purpose_option_${purpose.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            LoanPurpose.entries.forEach { purpose ->
                                val isSelected = formState.selectedPurpose == purpose
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLow
                                    },
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onPurposeSelect(purpose) }
                                        .testTag("purpose_chip_${purpose.name.lowercase()}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(
                                            imageVector = purpose.icon(),
                                            contentDescription = null,
                                            tint = if (isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = purpose.shortLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 6. Mahine Ki Kamai
                    FormFieldContainer(label = stringResource(R.string.label_income)) {
                        OutlinedTextField(
                            value = formState.monthlyIncomeInput,
                            onValueChange = onIncomeChange,
                            placeholder = { Text(stringResource(R.string.hint_income)) },
                            leadingIcon = {
                                Icon(Icons.Rounded.TrendingUp, contentDescription = null)
                            },
                            isError = formState.incomeError != null,
                            supportingText = {
                                if (formState.incomeError != null) {
                                    Text(formState.incomeError)
                                } else if (formState.parsedIncome > 0L) {
                                    Text("Mahine ki kamai: ${formatInr(formState.parsedIncome)}")
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = loanFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_monthly_income"),
                        )
                    }

                    // Live EMI preview strip when valid amount entered
                    val emiPreview = formState.quickEmiPreview
                    AnimatedVisibility(
                        visible = emiPreview != null,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        if (emiPreview != null) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column {
                                            Text(
                                                text = "Andaazit EMI (${formState.selectedPurpose.defaultTenureMonths} mahine)",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Text(
                                                text = "@ ${formState.effectiveRatePercent}% saalana (${formState.selectedCategory.shortLabel})",
                                                style = MaterialTheme.typography.bodySmall,
                                            )
                                        }
                                        Text(
                                            text = "${formatInr(emiPreview.monthlyEmi)}/mo",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    if (formState.selectedCategory == LoanCategory.GROUP && formState.parsedGroupMembers in 2..20) {
                                        val members = formState.parsedGroupMembers
                                        val perMemberLoan = formState.parsedAmount / members
                                        val perMemberEmi = emiPreview.monthlyEmi / members
                                        Text(
                                            text = "Har member (${members} log): ${formatInr(perMemberLoan)} | EMI ~${formatInr(perMemberEmi)}/mo",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Primary Submit Button: Apply Karo
                    Button(
                        onClick = onSubmit,
                        enabled = !formState.isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("submit_apply_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Text(
                            text = stringResource(R.string.btn_apply),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Honest local storage note
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.local_storage_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FormFieldContainer(
    label: String,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        content()
    }
}

@Composable
private fun loanFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
)
