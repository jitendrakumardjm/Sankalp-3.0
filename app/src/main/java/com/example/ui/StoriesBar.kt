package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AuthorStoriesGroup
import com.example.data.ProfilePhotoHelper
import com.example.data.StoryGradient
import com.example.data.StoryItem
import com.example.i18n.appStrings
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle
import com.google.firebase.Timestamp
import kotlinx.coroutines.launch

@Composable
fun StoriesBar(
    myUserId: String,
    myDisplayName: String,
    myPhotoBase64: String?,
    myPhotoUrl: String?,
    storyGroups: List<AuthorStoriesGroup>,
    onMyStoryTap: (hasActiveStory: Boolean) -> Unit,
    onOpenGroup: (AuthorStoriesGroup) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val glass = glassStyle()
    val accent = MaterialTheme.colorScheme.primary
    val myGroup = remember(storyGroups, myUserId) {
        storyGroups.firstOrNull { it.authorUid == myUserId }
    }
    val friendGroups = remember(storyGroups, myUserId) {
        storyGroups.filter { it.authorUid != myUserId }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
        border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("circle_stories_bar"),
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 1. My Story Circle (always first)
            item(key = "my_story_circle") {
                StoryAvatarItem(
                    name = s.storiesYourStory,
                    avatarName = myDisplayName,
                    photoBase64 = myPhotoBase64,
                    photoUrl = myPhotoUrl,
                    hasActiveStory = myGroup != null && myGroup.stories.isNotEmpty(),
                    showAddBadge = true,
                    accent = accent,
                    onClick = { onMyStoryTap(myGroup != null && myGroup.stories.isNotEmpty()) },
                    testTag = "story_circle_mine",
                )
            }

            // 2. Friends' / Partners' Active Stories
            items(
                items = friendGroups,
                key = { group -> "story_group_${group.authorUid}" },
            ) { group ->
                val isBase64 = group.authorPhotoUrl != null && !group.authorPhotoUrl.startsWith("http", ignoreCase = true)
                StoryAvatarItem(
                    name = group.authorName.split(" ").firstOrNull().orEmpty().ifBlank { group.authorName },
                    avatarName = group.authorName,
                    photoBase64 = if (isBase64) group.authorPhotoUrl else null,
                    photoUrl = if (!isBase64) group.authorPhotoUrl else null,
                    hasActiveStory = true,
                    showAddBadge = false,
                    accent = accent,
                    onClick = { onOpenGroup(group) },
                    testTag = "story_circle_${group.authorUid}",
                )
            }
        }
    }
}

@Composable
private fun StoryAvatarItem(
    name: String,
    avatarName: String,
    photoBase64: String?,
    photoUrl: String?,
    hasActiveStory: Boolean,
    showAddBadge: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .width(66.dp)
            .minimumInteractiveComponentSize()
            .floatingPressScale(interaction, pressedScale = 0.94f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(vertical = 2.dp)
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier.size(58.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (hasActiveStory) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                colors = listOf(
                                    accent,
                                    Color(0xFF38BDF8),
                                    Color(0xFFA78BFA),
                                    accent,
                                )
                            )
                        )
                        .padding(2.5.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.background),
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                )
            }

            UserAvatar(
                name = avatarName,
                photoBase64 = photoBase64,
                photoUrl = photoUrl,
                size = 50.dp,
                singleInitialOnly = true,
            )

            if (showAddBadge) {
                Surface(
                    shape = CircleShape,
                    color = accent,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.background),
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = (-1).dp, y = (-1).dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = Color(0xFF061322),
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }
        }
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (hasActiveStory) FontWeight.Bold else FontWeight.Medium,
            color = if (hasActiveStory) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyStoryActionSheet(
    myDisplayName: String,
    myPhotoBase64: String?,
    myPhotoUrl: String?,
    hasActiveStory: Boolean,
    isUpdatingDp: Boolean = false,
    onAddStory: () -> Unit,
    onChangeDp: () -> Unit,
    onViewStory: () -> Unit,
    onDismiss: () -> Unit,
) {
    val s = appStrings()
    val glass = glassStyle()
    val accent = MaterialTheme.colorScheme.primary
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0A111E).copy(alpha = 0.92f),
        scrimColor = Color.Black.copy(alpha = 0.58f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = Color(0xFFBAE6FD).copy(alpha = 0.34f),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 4.dp, bottom = 24.dp)
                .testTag("my_story_action_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Compact frosted preview header with user's current avatar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasActiveStory) {
                                Brush.sweepGradient(
                                    listOf(accent, Color(0xFF38BDF8), Color(0xFFA78BFA), accent)
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(
                                        accent.copy(alpha = 0.45f),
                                        Color(0xFF38BDF8).copy(alpha = 0.25f),
                                    )
                                )
                            }
                        )
                        .padding(2.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0A111E)),
                    contentAlignment = Alignment.Center,
                ) {
                    UserAvatar(
                        name = myDisplayName,
                        photoBase64 = myPhotoBase64,
                        photoUrl = myPhotoUrl,
                        size = 40.dp,
                        singleInitialOnly = true,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.storiesYourStory,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF1F5F9),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = s.storiesActionHeaderSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // 1. Add Story (24h text status card or compressed photo story)
            FrostedStoryActionRow(
                icon = Icons.Rounded.AddCircleOutline,
                iconTint = accent,
                iconBg = accent.copy(alpha = 0.16f),
                title = s.storiesActionAddStory,
                subtitle = s.storiesActionAddStorySub,
                glassFill = glass.cardFill(Color(0xFF131F33).copy(alpha = 0.62f)),
                border = glass.border() ?: BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
                testTag = "my_story_add_new_button",
                onClick = {
                    onDismiss()
                    onAddStory()
                },
            )

            // 2. Change DP (Zero-permission Android Photo Picker -> updates Firestore photoBase64 everywhere)
            FrostedStoryActionRow(
                icon = Icons.Rounded.PhotoCamera,
                iconTint = Color(0xFF38BDF8),
                iconBg = Color(0xFF38BDF8).copy(alpha = 0.16f),
                title = s.storiesActionChangeDp,
                subtitle = s.storiesActionChangeDpSub,
                glassFill = glass.cardFill(Color(0xFF131F33).copy(alpha = 0.62f)),
                border = glass.border() ?: BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.28f)),
                isLoading = isUpdatingDp,
                testTag = "my_story_change_dp_button",
                onClick = {
                    onDismiss()
                    onChangeDp()
                },
            )

            // 3. View Story (ONLY displayed when the user already has an active non-expired story)
            if (hasActiveStory) {
                FrostedStoryActionRow(
                    icon = Icons.Rounded.Visibility,
                    iconTint = Color(0xFF34D399),
                    iconBg = Color(0xFF34D399).copy(alpha = 0.16f),
                    title = s.storiesViewMine,
                    subtitle = s.storiesActionViewStorySub,
                    glassFill = glass.cardFill(Color(0xFF131F33).copy(alpha = 0.62f)),
                    border = glass.border() ?: BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.28f)),
                    testTag = "my_story_view_button",
                    onClick = {
                        onDismiss()
                        onViewStory()
                    },
                )
            }
        }
    }
}

@Composable
private fun FrostedStoryActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    glassFill: Color,
    border: BorderStroke,
    testTag: String,
    isLoading: Boolean = false,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = glassFill,
        border = border,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .floatingPressScale(interaction, pressedScale = 0.97f)
            .clip(RoundedCornerShape(18.dp))
            .glassSpecularHighlight(cornerRadius = 18.dp)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = !isLoading,
                onClick = onClick,
            )
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = iconTint,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFF1F5F9),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF94A3B8).copy(alpha = 0.8f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStorySheet(
    isPosting: Boolean,
    onPostText: (text: String, gradientId: String) -> Unit,
    onPostImage: (base64: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val s = appStrings()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isPhotoMode by remember { mutableStateOf(false) }
    var textContent by remember { mutableStateOf("") }
    var selectedGradient by remember { mutableStateOf(StoryGradient.MIDNIGHT_CYAN) }
    var pickedImageBase64 by remember { mutableStateOf<String?>(null) }
    var isCompressing by remember { mutableStateOf(false) }
    var imageError by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            isCompressing = true
            imageError = null
            scope.launch {
                ProfilePhotoHelper.encodeStoryImageToBase64(context, uri)
                    .onSuccess { b64 -> pickedImageBase64 = b64 }
                    .onFailure { imageError = s.storiesPostError }
                isCompressing = false
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF0C121D).copy(alpha = 0.97f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color.White.copy(alpha = 0.35f)) },
        modifier = Modifier.testTag("create_story_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = s.storiesAddTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = s.cancel, tint = Color.White)
                }
            }

            // Mode toggle (Text Status vs Photo)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StoryModePill(
                    label = s.storiesTypeText,
                    icon = Icons.Rounded.TextFields,
                    selected = !isPhotoMode,
                    onClick = { isPhotoMode = false },
                    testTag = "story_mode_text",
                    modifier = Modifier.weight(1f),
                )
                StoryModePill(
                    label = s.storiesTypePhoto,
                    icon = Icons.Rounded.Image,
                    selected = isPhotoMode,
                    onClick = { isPhotoMode = true },
                    testTag = "story_mode_photo",
                    modifier = Modifier.weight(1f),
                )
            }

            if (!isPhotoMode) {
                // Live gradient text preview card
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.24f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .glassSpecularHighlight(cornerRadius = 22.dp, glowActive = true),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(selectedGradient.colors))
                            .padding(20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = textContent.ifBlank { s.storiesTextPlaceholder },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (textContent.isBlank()) Color.White.copy(alpha = 0.45f) else Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Gradient selector dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StoryGradient.entries.forEach { grad ->
                        val selected = selectedGradient == grad
                        Surface(
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.35f),
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable { selectedGradient = grad }
                                .testTag("story_gradient_${grad.id}"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.linearGradient(grad.colors)),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = textContent,
                    onValueChange = { if (it.length <= 220) textContent = it },
                    placeholder = { Text(s.storiesTextPlaceholder) },
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("story_text_input"),
                )
            } else {
                val decodedPreview = remember(pickedImageBase64) {
                    ProfilePhotoHelper.decodeBase64ToImageBitmap(pickedImageBase64)
                }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        when {
                            isCompressing -> CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            decodedPreview != null -> Image(
                                bitmap = decodedPreview,
                                contentDescription = s.storiesTypePhoto,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            else -> Text(
                                text = s.storiesNoPhotoHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.65f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(20.dp),
                            )
                        }
                    }
                }
                if (!imageError.isNullOrBlank()) {
                    Text(
                        text = imageError.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                OutlinedButton(
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isCompressing && !isPosting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("story_pick_photo_button"),
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.storiesPickPhotoBtn, fontWeight = FontWeight.SemiBold)
                }
            }

            val canPost = if (!isPhotoMode) {
                textContent.trim().isNotEmpty()
            } else {
                !pickedImageBase64.isNullOrBlank()
            }

            Button(
                onClick = {
                    if (!isPhotoMode) {
                        onPostText(textContent.trim(), selectedGradient.id)
                    } else {
                        pickedImageBase64?.let { onPostImage(it) }
                    }
                },
                enabled = canPost && !isPosting && !isCompressing,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("story_post_button"),
            ) {
                if (isPosting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(s.storiesPosting, fontWeight = FontWeight.Bold)
                } else {
                    Text(s.storiesPostBtn, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StoryModePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val accent = MaterialTheme.colorScheme.primary
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
        border = BorderStroke(
            width = if (selected) 1.4.dp else 1.dp,
            color = if (selected) accent.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.16f),
        ),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accent else Color.White.copy(alpha = 0.72f),
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accent else Color.White.copy(alpha = 0.84f),
            )
        }
    }
}

@Composable
fun StoryViewerDialog(
    group: AuthorStoriesGroup,
    onDeleteStory: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val s = appStrings()
    val stories = group.stories
    if (stories.isEmpty()) {
        onDismiss()
        return
    }
    var currentIndex by remember(group.authorUid) { mutableIntStateOf(0) }
    val safeIndex = currentIndex.coerceIn(0, stories.lastIndex)
    val activeStory = stories[safeIndex]
    val progress = remember { Animatable(0f) }

    LaunchedEffect(activeStory.id, safeIndex) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 5000, easing = LinearEasing),
        )
        if (safeIndex < stories.lastIndex) {
            currentIndex = safeIndex + 1
        } else {
            onDismiss()
        }
    }

    val timeLabel = remember(activeStory.createdAt, s.language.code) {
        val createdMs = activeStory.createdAt?.toDate()?.time ?: return@remember s.storiesJustNow
        val diffMin = ((System.currentTimeMillis() - createdMs) / 60_000L).coerceAtLeast(0)
        when {
            diffMin < 1 -> s.storiesJustNow
            diffMin < 60 -> s.storiesMinutesAgo(diffMin.toInt())
            else -> s.storiesHoursAgo((diffMin / 60L).toInt().coerceAtLeast(1))
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF05080F))
                .testTag("story_viewer_dialog"),
        ) {
            // Story Content Layer (Gradient text card or compressed photo)
            if (activeStory.isImage) {
                val bitmap = remember(activeStory.content) {
                    ProfilePhotoHelper.decodeBase64ToImageBitmap(activeStory.content)
                }
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = activeStory.authorName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(activeStory.parsedGradient.colors))
                        .padding(horizontal = 28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = activeStory.content,
                        style = MaterialTheme.typography.headlineMedium,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Invisible left/right tap zones for previous / next story
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(0.35f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            if (safeIndex > 0) {
                                currentIndex = safeIndex - 1
                            } else {
                                onDismiss()
                            }
                        },
                )
                Box(
                    modifier = Modifier
                        .weight(0.65f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            if (safeIndex < stories.lastIndex) {
                                currentIndex = safeIndex + 1
                            } else {
                                onDismiss()
                            }
                        },
                )
            }

            // Top progress bar + sender metadata + actions
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    stories.forEachIndexed { idx, _ ->
                        val frac = when {
                            idx < safeIndex -> 1f
                            idx == safeIndex -> progress.value
                            else -> 0f
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.30f)),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(frac)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val isBase64 = group.authorPhotoUrl != null && !group.authorPhotoUrl.startsWith("http", ignoreCase = true)
                    UserAvatar(
                        name = group.authorName,
                        photoBase64 = if (isBase64) group.authorPhotoUrl else null,
                        photoUrl = if (!isBase64) group.authorPhotoUrl else null,
                        size = 38.dp,
                        singleInitialOnly = true,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (group.isMine) s.storiesYourStory else group.authorName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                    }
                    if (group.isMine) {
                        IconButton(
                            onClick = { onDeleteStory(activeStory.id) },
                            modifier = Modifier.testTag("story_delete_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = s.storiesDeleteCd,
                                tint = Color.White,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("story_viewer_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = s.cancel,
                            tint = Color.White,
                        )
                    }
                }
            }
        }
    }
}
