package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.ProfilePhotoHelper
import com.example.data.UserGender
import com.example.data.UserProfile
import com.example.i18n.appStrings
import com.example.i18n.localizedLabel
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompleteProfileScreen(
    profile: UserProfile,
    isBusy: Boolean,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onSave: (displayName: String, age: Int?, gender: String?, photoBase64: String?) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onSkip() }

    val s = appStrings()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var fullName by remember(profile.userId) { mutableStateOf(profile.displayName) }
    var ageText by remember(profile.userId) { mutableStateOf(profile.age?.toString().orEmpty()) }
    var selectedGender by remember(profile.userId) { mutableStateOf(profile.parsedGender) }
    var photoBase64 by remember(profile.userId) { mutableStateOf(profile.photoBase64) }
    var isProcessingPhoto by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }
    var ageError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            photoError = null
            isProcessingPhoto = true
            scope.launch {
                ProfilePhotoHelper.encodeUriToBase64(context, uri)
                    .onSuccess { encoded ->
                        photoBase64 = encoded
                    }
                    .onFailure {
                        photoError = s.profilePhotoError
                    }
                isProcessingPhoto = false
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier.fillMaxSize(),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = onSkip,
                        enabled = !isBusy && !isProcessingPhoto,
                        modifier = Modifier.testTag("complete_profile_skip_button"),
                    ) {
                        Text(
                            text = s.profileSkipBtn,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = s.profileCompleteTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = s.profileCompleteSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }

                // Avatar picker card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            UserAvatar(
                                name = fullName.ifBlank { profile.displayName },
                                photoBase64 = photoBase64,
                                photoUrl = if (photoBase64 == null) profile.photoUrl else null,
                                size = 96.dp,
                            )
                            if (isProcessingPhoto) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(36.dp),
                                    strokeWidth = 3.dp,
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                                enabled = !isProcessingPhoto && !isBusy,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("complete_profile_pick_photo_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddAPhoto,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (photoBase64.isNullOrBlank()) {
                                        s.profilePhotoChooseBtn
                                    } else {
                                        s.profilePhotoChangeBtn
                                    },
                                )
                            }

                            if (!photoBase64.isNullOrBlank()) {
                                TextButton(
                                    onClick = {
                                        photoBase64 = null
                                        photoError = null
                                    },
                                    enabled = !isProcessingPhoto && !isBusy,
                                    modifier = Modifier.testTag("complete_profile_remove_photo_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = s.profilePhotoRemoveBtn,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }

                        Text(
                            text = when {
                                isProcessingPhoto -> s.profilePhotoProcessing
                                photoError != null -> photoError.orEmpty()
                                else -> s.profilePhotoOptionalNote
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (photoError != null) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // Profile form fields
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { if (it.length <= 80) fullName = it },
                            label = { Text(s.profileFullNameLabel) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Person, contentDescription = null)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("complete_profile_name_input"),
                        )

                        if (!profile.email.isNullOrBlank()) {
                            OutlinedTextField(
                                value = profile.email.orEmpty(),
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                label = { Text(s.profileEmailReadOnlyLabel) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Email, contentDescription = null)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("complete_profile_email_field"),
                            )
                        }

                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { raw ->
                                ageText = raw.filter { it.isDigit() }.take(3)
                                ageError = null
                            },
                            label = { Text(s.profileAgeLabel) },
                            placeholder = { Text(s.profileAgePlaceholder) },
                            isError = ageError != null,
                            supportingText = ageError?.let { err -> { Text(err) } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("complete_profile_age_input"),
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = s.profileGenderLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                UserGender.entries.forEach { genderOption ->
                                    val selected = selectedGender == genderOption
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            selectedGender = if (selected) null else genderOption
                                        },
                                        label = { Text(genderOption.localizedLabel(s)) },
                                        leadingIcon = if (selected) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        } else null,
                                        modifier = Modifier.testTag("complete_profile_gender_${genderOption.raw.lowercase()}"),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = {
                        val trimmedAge = ageText.trim()
                        val parsedAge = if (trimmedAge.isEmpty()) {
                            null
                        } else {
                            val num = trimmedAge.toIntOrNull()
                            if (num == null || num !in 5..120) {
                                ageError = s.profileAgeInvalidError
                                return@Button
                            }
                            num
                        }
                        onSave(
                            fullName.trim(),
                            parsedAge,
                            selectedGender?.raw,
                            photoBase64,
                        )
                    },
                    enabled = fullName.trim().isNotEmpty() && !isBusy && !isProcessingPhoto,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("complete_profile_save_button"),
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = s.profileSaveContinueBtn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
