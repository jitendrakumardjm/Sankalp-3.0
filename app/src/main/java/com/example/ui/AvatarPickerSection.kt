package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.BuiltInAvatar
import com.example.data.BuiltInAvatars
import com.example.i18n.AppLanguage
import com.example.i18n.appStrings
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle
import com.example.ui.theme.rememberGlassGlowBorder

/**
 * Compact, Liquid-Glass DP editor supporting:
 * 1) Optional blank/default initials avatar ("Remove DP")
 * 2) Zero-permission "Choose from Gallery" photo picker
 * 3) Built-in 3 Male + 3 Female cartoon vector avatars
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompactAvatarEditor(
    displayName: String,
    photoBase64: String?,
    photoUrl: String?,
    isProcessingPhoto: Boolean,
    isBusy: Boolean,
    photoError: String?,
    onPickFromGallery: () -> Unit,
    onSelectAvatar: (String) -> Unit,
    onRemovePhoto: () -> Unit,
    avatarSize: Dp = 60.dp,
    testTagPrefix: String = "settings",
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val glass = glassStyle()
    val isEn = s.language == AppLanguage.ENGLISH
    val hasPhotoOrAvatar = !photoBase64.isNullOrBlank()
    val galleryInteraction = remember { MutableInteractionSource() }
    val removeInteraction = remember { MutableInteractionSource() }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Top preview + compact Gallery & Remove buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                UserAvatar(
                    name = displayName,
                    photoBase64 = photoBase64,
                    photoUrl = if (photoBase64 == null) photoUrl else null,
                    size = avatarSize,
                    singleInitialOnly = true,
                    preferPersonIconWhenBlank = true,
                )
                if (isProcessingPhoto) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(26.dp),
                        strokeWidth = 2.5.dp,
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OutlinedButton(
                        onClick = onPickFromGallery,
                        enabled = !isProcessingPhoto && !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        interactionSource = galleryInteraction,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .floatingPressScale(galleryInteraction)
                            .testTag("${testTagPrefix}_pick_photo_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddAPhoto,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (hasPhotoOrAvatar) s.profilePhotoChangeBtn else s.avatarChooseGalleryBtn,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (hasPhotoOrAvatar) {
                        TextButton(
                            onClick = onRemovePhoto,
                            enabled = !isProcessingPhoto && !isBusy,
                            interactionSource = removeInteraction,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error,
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .floatingPressScale(removeInteraction)
                                .testTag("${testTagPrefix}_remove_photo_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = s.profilePhotoRemoveBtn,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = s.profilePhotoRemoveBtn,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Text(
                    text = when {
                        isProcessingPhoto -> s.profilePhotoProcessing
                        photoError != null -> photoError
                        else -> s.avatarDefaultBadge
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (photoError != null) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Compact frosted-glass built-in cartoon avatar tray (3 Male + 3 Female)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = glass.tintedCardFill(MaterialTheme.colorScheme.surfaceContainerLow),
            border = rememberGlassGlowBorder(
                active = BuiltInAvatars.isBuiltInAvatar(photoBase64),
                fallback = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.40f),
                ),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .glassSpecularHighlight(cornerRadius = 16.dp)
                .testTag("${testTagPrefix}_avatar_picker_card"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = s.avatarPickerTitle,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Row 1: 3 Male avatars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = s.avatarMaleGroupLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.width(64.dp),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BuiltInAvatars.maleAvatars.forEach { avatar ->
                            AvatarThumbnail(
                                avatar = avatar,
                                selected = photoBase64 == avatar.key,
                                enabled = !isProcessingPhoto && !isBusy,
                                contentDescription = if (isEn) avatar.labelEn else avatar.labelHi,
                                testTag = "${testTagPrefix}_${avatar.key.replace(':', '_')}",
                                onClick = { onSelectAvatar(avatar.key) },
                            )
                        }
                    }
                }

                // Row 2: 3 Female avatars
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = s.avatarFemaleGroupLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.width(64.dp),
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BuiltInAvatars.femaleAvatars.forEach { avatar ->
                            AvatarThumbnail(
                                avatar = avatar,
                                selected = photoBase64 == avatar.key,
                                enabled = !isProcessingPhoto && !isBusy,
                                contentDescription = if (isEn) avatar.labelEn else avatar.labelHi,
                                testTag = "${testTagPrefix}_${avatar.key.replace(':', '_')}",
                                onClick = { onSelectAvatar(avatar.key) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AvatarThumbnail(
    avatar: BuiltInAvatar,
    selected: Boolean,
    enabled: Boolean,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val ringColor = when {
        selected -> MaterialTheme.colorScheme.primary
        isPressed -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp) // Enforce 48dp minimum accessible touch target
            .clip(CircleShape)
            .floatingPressScale(interactionSource)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Image(
                painter = painterResource(id = avatar.drawableRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = ringColor,
                        shape = CircleShape,
                    ),
            )
            if (selected) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(10.dp),
                    )
                }
            }
        }
    }
}
