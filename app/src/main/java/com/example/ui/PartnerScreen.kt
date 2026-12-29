package com.example.ui

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DateKeys
import com.example.data.DayFilter
import com.example.data.PartnerLink
import com.example.data.TaskCategory
import com.example.data.TaskItem
import com.example.data.TaskStatus
import com.example.data.UserProfile
import com.example.i18n.appStrings
import com.example.i18n.localizedLabel
import com.example.ui.theme.MissedRed
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle
import com.example.viewmodel.DataUiState

@Composable
fun PartnerScreen(
    userId: String,
    profileState: DataUiState<UserProfile?>,
    partnerLinksState: DataUiState<List<PartnerLink>>,
    tasksState: DataUiState<List<TaskItem>>,
    selectedDay: DayFilter,
    isBusy: Boolean,
    isOfflineGuest: Boolean = false,
    canSignInWithGoogle: Boolean = true,
    credentialManager: CredentialManager? = null,
    onGoogleSignInSuccess: () -> Unit = {},
    onSelectDay: (DayFilter) -> Unit,
    onLinkPartner: (String) -> Unit,
    onRotateInviteCode: () -> Unit,
    onUnlinkPartner: (PartnerLink) -> Unit,
    onSendTask: (partnerUid: String, title: String, notes: String, category: TaskCategory, dateKey: String, targetMinutes: Int) -> Unit,
    onSetStatus: (String, TaskStatus) -> Unit,
    onDeleteTask: (String) -> Unit,
    onNotifyCopied: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val glass = glassStyle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val profile = (profileState as? DataUiState.Success)?.data
    val partnerLinks = (partnerLinksState as? DataUiState.Success)?.data.orEmpty()
    val dayLabel = selectedDay.localizedLabel(s)

    var selectedPartnerLinkId by remember { mutableStateOf<String?>(null) }
    val activeLink = partnerLinks.firstOrNull { it.id == selectedPartnerLinkId } ?: partnerLinks.firstOrNull()
    val activePartnerUid = activeLink?.partnerUidFor(userId)
    val activePartnerName = activeLink?.partnerNameFor(userId) ?: s.defaultPartnerName

    var codeInput by remember { mutableStateOf("") }
    var showAddPartnerForm by remember { mutableStateOf(false) }
    var sendTitle by remember { mutableStateOf("") }
    var sendCategory by remember { mutableStateOf(TaskCategory.GENERAL) }
    var sendDay by remember { mutableStateOf(DayFilter.TODAY) }
    var linkToUnlink by remember { mutableStateOf<PartnerLink?>(null) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_partner_sync_1798487444212)
    } else {
        null
    }

    val allTasks = (tasksState as? DataUiState.Success)?.data.orEmpty()
    val pendingApprovals = remember(allTasks, userId) {
        allTasks.filter {
            it.ownerUid == userId && it.parsedStatus == TaskStatus.PENDING_APPROVAL
        }
    }
    val activeDateKey = remember(selectedDay) { DateKeys.keyForOffset(selectedDay.offsetDays) }

    // My stats for selected day
    val myDayTasks = remember(allTasks, userId, activeDateKey) {
        allTasks.filter {
            it.ownerUid == userId &&
                it.dateKey == activeDateKey &&
                it.parsedStatus != TaskStatus.PENDING_APPROVAL &&
                it.parsedStatus != TaskStatus.REJECTED
        }
    }
    val myDone = myDayTasks.count { it.parsedStatus == TaskStatus.COMPLETED }
    val myPending = myDayTasks.count { it.parsedStatus == TaskStatus.PENDING }
    val myMissed = myDayTasks.count { it.parsedStatus == TaskStatus.MISSED }

    // Active partner stats & tasks for selected day
    val partnerDayTasks = remember(allTasks, activePartnerUid, activeDateKey) {
        if (activePartnerUid.isNullOrBlank()) emptyList()
        else allTasks.filter {
            it.ownerUid == activePartnerUid && it.dateKey == activeDateKey
        }
    }
    val partnerDone = partnerDayTasks.count { it.parsedStatus == TaskStatus.COMPLETED }
    val partnerPending = partnerDayTasks.count { it.parsedStatus == TaskStatus.PENDING }
    val partnerMissed = partnerDayTasks.count { it.parsedStatus == TaskStatus.MISSED }
    val partnerPercent = if (partnerDayTasks.isEmpty()) 0 else (partnerDone * 100) / partnerDayTasks.size

    if (linkToUnlink != null) {
        val targetName = linkToUnlink?.partnerNameFor(userId) ?: s.defaultPartnerName
        AlertDialog(
            onDismissRequest = { linkToUnlink = null },
            containerColor = glass.dialogFill(MaterialTheme.colorScheme.surfaceContainerHigh),
            title = { Text("${s.unlinkDialogTitle} ($targetName)") },
            text = { Text(s.unlinkDialogMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val target = linkToUnlink
                        linkToUnlink = null
                        if (target != null) onUnlinkPartner(target)
                    }
                ) {
                    Text(s.delete, color = MissedRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { linkToUnlink = null }) {
                    Text(s.cancel)
                }
            },
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 104.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "partner_banner") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AsyncImage(
                        model = R.drawable.img_partner_sync_1798487444212,
                        contentDescription = s.cdPartnerSync,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 7.5f)
                            .clip(RoundedCornerShape(24.dp)),
                    )
                }
            }

            if (isOfflineGuest) {
                item(key = "guest_partner_notice") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guest_partner_notice_card"),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = s.guestPartnerNoticeTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text(
                                text = s.guestPartnerUnlockedNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (canSignInWithGoogle) {
                                InlineGoogleSignInButton(
                                    testTag = "partner_google_sign_in_button",
                                    credentialManager = credentialManager,
                                    onAuthSuccess = onGoogleSignInSuccess,
                                )
                            } else {
                                Text(
                                    text = s.guestConfigUnavailableNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                return@LazyColumn
            }

            item(key = "invite_code_card") {
                val myCode = profile?.inviteCode.orEmpty()
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = glass.tintedCardFill(MaterialTheme.colorScheme.primaryContainer),
                    border = glass.border(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassSpecularHighlight(cornerRadius = 22.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.myInviteCodeLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = myCode.ifBlank { "......" },
                                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 4.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("my_invite_code_text"),
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = onRotateInviteCode,
                                    enabled = !isBusy && myCode.isNotBlank(),
                                    modifier = Modifier.testTag("rotate_invite_code_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = s.rotateCodeCd,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (myCode.isNotBlank()) {
                                            clipboard.setText(AnnotatedString(myCode))
                                            onNotifyCopied()
                                        }
                                    },
                                    modifier = Modifier.testTag("copy_invite_code_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = s.copyCodeCd,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        if (myCode.isNotBlank()) {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, s.shareMessage(myCode))
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, s.shareChooserTitle))
                                        }
                                    },
                                    modifier = Modifier.testTag("share_invite_code_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = s.shareCodeCd,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                        Text(
                            text = s.inviteCodePrivacyNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        )
                    }
                }
            }

            if (pendingApprovals.isNotEmpty()) {
                item(key = "partner_approvals_title") {
                    Text(
                        text = s.incomingForYouTitle(pendingApprovals.size),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = PendingAmber,
                    )
                }
                items(pendingApprovals, key = { "p_approval_${it.id}" }) { task ->
                    PartnerApprovalCard(
                        task = task,
                        onAccept = { onSetStatus(task.id, TaskStatus.PENDING) },
                        onDecline = { onSetStatus(task.id, TaskStatus.REJECTED) },
                    )
                }
            }

            // Show Link Partner form prominently if no partners linked yet, otherwise collapsible card
            if (partnerLinks.isEmpty()) {
                item(key = "link_partner_form") {
                    AddPartnerFormCard(
                        title = s.enterPartnerCodeTitle,
                        subtitle = s.enterPartnerCodeSubtitle,
                        codeInput = codeInput,
                        onCodeChange = { codeInput = it },
                        isBusy = isBusy,
                        onSubmit = {
                            onLinkPartner(codeInput)
                            codeInput = ""
                        },
                    )
                }
            } else {
                // Privacy isolation badge
                item(key = "privacy_isolation_badge") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = s.privacyIsolatedBadge,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }

                // My own daily progress summary card (side-by-side comparison)
                item(key = "my_summary_pill") {
                    val myPct = if (myDayTasks.isEmpty()) 0 else (myDone * 100) / myDayTasks.size
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSpecularHighlight(cornerRadius = 18.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            UserAvatar(
                                name = profile?.displayName ?: s.appName,
                                photoBase64 = profile?.photoBase64,
                                photoUrl = profile?.photoUrl,
                                size = 40.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.myDaySummaryTitle(dayLabel),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = s.statsLine(myDone, myPending, myMissed),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            CircularProgressRing(
                                percent = myPct,
                                accentColor = SuccessGreen,
                                size = 48.dp,
                                strokeWidth = 5.dp,
                            )
                        }
                    }
                }

                // Linked partners switcher header + scrollable cards
                item(key = "linked_partners_switcher") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = s.linkedPartnersHeader(partnerLinks.size),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            TextButton(
                                onClick = { showAddPartnerForm = !showAddPartnerForm },
                                modifier = Modifier.testTag("toggle_add_partner_button"),
                            ) {
                                Icon(
                                    imageVector = if (showAddPartnerForm) Icons.Rounded.ExpandLess else Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(s.addAnotherPartnerTitle)
                            }
                        }

                        AnimatedVisibility(visible = showAddPartnerForm) {
                            AddPartnerFormCard(
                                title = s.addAnotherPartnerTitle,
                                subtitle = s.enterPartnerCodeSubtitle,
                                codeInput = codeInput,
                                onCodeChange = { codeInput = it },
                                isBusy = isBusy,
                                onSubmit = {
                                    onLinkPartner(codeInput)
                                    codeInput = ""
                                    showAddPartnerForm = false
                                },
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            partnerLinks.forEach { link ->
                                val pUid = link.partnerUidFor(userId)
                                val pName = link.partnerNameFor(userId) ?: s.defaultPartnerName
                                val isSelected = link.id == activeLink?.id
                                val pTasks = allTasks.filter {
                                    it.ownerUid == pUid && it.dateKey == activeDateKey
                                }
                                val pDone = pTasks.count { it.parsedStatus == TaskStatus.COMPLETED }
                                val pPending = pTasks.count { it.parsedStatus == TaskStatus.PENDING }
                                val pMissed = pTasks.count { it.parsedStatus == TaskStatus.MISSED }
                                val pPct = if (pTasks.isEmpty()) 0 else (pDone * 100) / pTasks.size

                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerLowest
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.secondary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        },
                                    ),
                                    modifier = Modifier
                                        .widthIn(min = 168.dp, max = 230.dp)
                                        .minimumInteractiveComponentSize()
                                        .clickable { selectedPartnerLinkId = link.id }
                                        .testTag("partner_chip_${link.id}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        UserAvatar(
                                            name = pName,
                                            photoBase64 = link.partnerPhotoBase64For(userId),
                                            size = 42.dp,
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = pName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = s.statsLine(pDone, pPending, pMissed),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Active partner header with unlink button
                if (activeLink != null && !activePartnerUid.isNullOrBlank()) {
                    item(key = "linked_partner_header") {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSpecularHighlight(cornerRadius = 22.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                UserAvatar(
                                    name = activePartnerName,
                                    photoBase64 = activeLink.partnerPhotoBase64For(userId),
                                    size = 50.dp,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.linkedBadge(activePartnerName),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = s.statsLine(partnerDone, partnerPending, partnerMissed),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${s.partnerDayProgress(dayLabel, partnerDone, partnerDayTasks.size)} ($partnerPercent%)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                                OutlinedButton(
                                    onClick = { linkToUnlink = activeLink },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MissedRed.copy(alpha = 0.55f)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("unlink_partner_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LinkOff,
                                        contentDescription = s.unlinkCd,
                                        tint = MissedRed,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = s.delete,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MissedRed,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }

                    item(key = "send_task_composer") {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
                            border = glass.border(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSpecularHighlight(cornerRadius = 22.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = s.sendTaskToPartnerTitle(activePartnerName),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                OutlinedTextField(
                                    value = sendTitle,
                                    onValueChange = { if (it.length <= 140) sendTitle = it },
                                    label = { Text(s.writeTaskLabel) },
                                    placeholder = { Text(s.writeTaskPlaceholder) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("send_partner_task_input"),
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TaskCategory.entries.forEach { cat ->
                                        FilterChip(
                                            selected = sendCategory == cat,
                                            onClick = { sendCategory = cat },
                                            label = { Text(cat.localizedLabel(s)) },
                                        )
                                    }
                                }
                                DaySwitcherRow(selectedDay = sendDay, onSelect = { sendDay = it })
                                Button(
                                    onClick = {
                                        onSendTask(
                                            activePartnerUid,
                                            sendTitle.trim(),
                                            "",
                                            sendCategory,
                                            DateKeys.keyForOffset(sendDay.offsetDays),
                                            0,
                                        )
                                        sendTitle = ""
                                    },
                                    enabled = sendTitle.trim().isNotEmpty() && !isBusy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary,
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("send_partner_task_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(s.sendWithNotificationBtn)
                                }
                            }
                        }
                    }

                    item(key = "partner_day_switcher") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = s.viewPartnerTasksTitle(activePartnerName),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            DaySwitcherRow(selectedDay = selectedDay, onSelect = onSelectDay)
                        }
                    }

                    if (partnerDayTasks.isEmpty()) {
                        item(key = "partner_empty_tasks") {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = s.partnerEmptyTasks(dayLabel, activePartnerName),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(24.dp),
                                )
                            }
                        }
                    } else {
                        items(partnerDayTasks, key = { "partner_${it.id}" }) { task ->
                            TaskRowCard(
                                task = task,
                                isOwner = false,
                                showCategoryChip = true,
                                onSetStatus = {},
                                onDelete = { onDeleteTask(task.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddPartnerFormCard(
    title: String,
    subtitle: String,
    codeInput: String,
    onCodeChange: (String) -> Unit,
    isBusy: Boolean,
    onSubmit: () -> Unit,
) {
    val s = appStrings()
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = codeInput,
                onValueChange = { raw ->
                    onCodeChange(raw.uppercase().filter { it.isLetterOrDigit() }.take(6))
                },
                label = { Text(s.codeInputLabel) },
                placeholder = { Text(s.codeInputPlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("partner_code_input"),
            )
            Button(
                onClick = onSubmit,
                enabled = codeInput.length == 6 && !isBusy,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("link_partner_button"),
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.linkPartnerBtn)
                }
            }
        }
    }
}
