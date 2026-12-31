package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.UserGender
import com.example.data.UserProfile
import com.example.i18n.appStrings
import com.example.i18n.localizedLabel
import com.example.ui.theme.floatingPressScale

/**
 * Sleek dark-mode Liquid/Frosted Glass bottom sheet opened when tapping the top Profile
 * header card. Holds all Personal Details in one place:
 * DP photo, Display Name, read-only Gmail, Age, Gender, State, and District / City.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PersonalDetailsSheet(
    profile: UserProfile?,
    isOfflineGuest: Boolean,
    isDefaultGuestName: Boolean,
    isProcessingPhoto: Boolean,
    isBusy: Boolean,
    photoBase64: String?,
    photoError: String?,
    onPickFromGallery: () -> Unit,
    onSelectAvatar: (String) -> Unit,
    onRemovePhoto: () -> Unit,
    onSave: (
        displayName: String,
        age: Int?,
        gender: String?,
        photoBase64: String?,
        state: String?,
        district: String?,
    ) -> Unit,
    onDismiss: () -> Unit,
) {
    val s = appStrings()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(profile?.displayName) { mutableStateOf(profile?.displayName.orEmpty()) }
    var ageText by remember(profile?.age) { mutableStateOf(profile?.age?.toString().orEmpty()) }
    var selectedGender by remember(profile?.gender) { mutableStateOf(profile?.parsedGender) }
    var stateText by remember(profile?.state) { mutableStateOf(profile?.state.orEmpty()) }
    var districtText by remember(profile?.district) { mutableStateOf(profile?.district.orEmpty()) }
    var ageError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0A111E).copy(alpha = 0.94f),
        scrimColor = Color.Black.copy(alpha = 0.60f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = Color(0xFFBAE6FD).copy(alpha = 0.34f))
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 28.dp)
                .testTag("personal_details_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = s.settingsRowPersonalTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF1F5F9),
                )
                Text(
                    text = s.settingsRowPersonalSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8),
                )
            }

            if (isOfflineGuest) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = s.profileGuestSyncHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    )
                }
            }

            // 1. Profile Photo (DP) with change/edit & avatars
            CompactAvatarEditor(
                displayName = if (isDefaultGuestName && name == profile?.displayName) "" else name,
                photoBase64 = photoBase64,
                photoUrl = if (photoBase64 == null) profile?.photoUrl else null,
                isProcessingPhoto = isProcessingPhoto,
                isBusy = isBusy,
                photoError = photoError,
                onPickFromGallery = onPickFromGallery,
                onSelectAvatar = onSelectAvatar,
                onRemovePhoto = onRemovePhoto,
                avatarSize = 68.dp,
                testTagPrefix = "settings",
            )

            // 2. Display Name
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 80) name = it },
                label = { Text(s.profileUsernameLabel) },
                leadingIcon = {
                    Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_name_input"),
            )

            // 3. Gmail / Email Address (read-only)
            OutlinedTextField(
                value = profile?.email?.takeIf { it.isNotBlank() } ?: s.profileGuestEmailHint,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                label = { Text(s.profileEmailReadOnlyLabel) },
                leadingIcon = {
                    Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_email_field"),
            )

            // 4 & 5. Age + Gender
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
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
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .width(104.dp)
                        .testTag("profile_age_input"),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = s.profileGenderLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        UserGender.entries.forEach { genderOption ->
                            val selected = selectedGender == genderOption
                            val chipInteraction = remember { MutableInteractionSource() }
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedGender = if (selected) null else genderOption
                                },
                                interactionSource = chipInteraction,
                                label = {
                                    Text(
                                        text = genderOption.localizedLabel(s),
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                } else null,
                                modifier = Modifier
                                    .floatingPressScale(chipInteraction)
                                    .testTag("profile_gender_${genderOption.raw.lowercase()}"),
                            )
                        }
                    }
                }
            }

            // 6. State (optional)
            OutlinedTextField(
                value = stateText,
                onValueChange = { if (it.length <= 80) stateText = it },
                label = { Text(s.profileStateLabel) },
                placeholder = { Text(s.profileStatePlaceholder) },
                leadingIcon = {
                    Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_state_input"),
            )

            // 7. District / City (optional)
            OutlinedTextField(
                value = districtText,
                onValueChange = { if (it.length <= 80) districtText = it },
                label = { Text(s.profileDistrictLabel) },
                placeholder = { Text(s.profileDistrictPlaceholder) },
                leadingIcon = {
                    Icon(Icons.Rounded.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_district_input"),
            )

            val hasChanges = name.trim() != profile?.displayName.orEmpty().trim() ||
                ageText.trim() != profile?.age?.toString().orEmpty() ||
                selectedGender?.raw != profile?.gender ||
                stateText.trim() != profile?.state.orEmpty().trim() ||
                districtText.trim() != profile?.district.orEmpty().trim() ||
                photoBase64 != profile?.photoBase64

            val saveInteraction = remember { MutableInteractionSource() }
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
                        name.trim(),
                        parsedAge,
                        selectedGender?.raw,
                        photoBase64,
                        stateText.trim().takeIf { it.isNotEmpty() },
                        districtText.trim().takeIf { it.isNotEmpty() },
                    )
                    onDismiss()
                },
                enabled = name.trim().isNotEmpty() && hasChanges && !isProcessingPhoto && !isBusy,
                interactionSource = saveInteraction,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .floatingPressScale(saveInteraction)
                    .testTag("save_profile_button"),
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(8.dp))
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(s.profileSaveBtn, fontWeight = FontWeight.Bold)
            }
        }
    }
}
