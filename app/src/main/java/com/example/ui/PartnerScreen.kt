package com.example.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.data.ConnectionRole
import com.example.data.DateKeys
import com.example.data.DayFilter
import com.example.data.PartnerLink
import com.example.data.RoleRequest
import com.example.data.RoleRequestStatus
import com.example.data.RoleRequestType
import com.example.data.TaskItem
import com.example.data.TaskStatus
import com.example.data.UserProfile
import com.example.i18n.appStrings
import com.example.i18n.localizedDescription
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
    roleRequests: List<RoleRequest> = emptyList(),
    tasksState: DataUiState<List<TaskItem>>,
    selectedDay: DayFilter,
    isBusy: Boolean,
    isOfflineGuest: Boolean = false,
    canSignInWithGoogle: Boolean = true,
    credentialManager: CredentialManager? = null,
    onGoogleSignInSuccess: () -> Unit = {},
    onLinkPartner: (String) -> Unit,
    onRotateInviteCode: (ConnectionRole) -> Unit,
    onAcceptRoleRequest: (RoleRequest) -> Unit = {},
    onDeclineRoleRequest: (String) -> Unit = {},
    onSetStatus: (String, TaskStatus) -> Unit,
    onOpenPartnerDetail: (PartnerLink) -> Unit,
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

    var codeInput by remember { mutableStateOf("") }
    var showAddPartnerForm by remember { mutableStateOf(false) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_partner_sync_1798487444212)
    } else {
        null
    }

    val allTasks = (tasksState as? DataUiState.Success)?.data.orEmpty()
    val pendingIncomingRoleRequests = remember(roleRequests, userId) {
        roleRequests.filter {
            it.receiverId == userId && it.parsedStatus == RoleRequestStatus.PENDING
        }
    }
    val pendingApprovals = remember(allTasks, userId) {
        allTasks.filter {
            it.ownerUid == userId && it.parsedStatus == TaskStatus.PENDING_APPROVAL
        }
    }
    val activeDateKey = remember(selectedDay) { DateKeys.keyForOffset(selectedDay.offsetDays) }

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
                            if (!canSignInWithGoogle) {
                                Text(
                                    text = s.guestConfigUnavailableNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            InlineGoogleSignInButton(
                                testTag = "partner_google_sign_in_button",
                                credentialManager = credentialManager,
                                onAuthSuccess = onGoogleSignInSuccess,
                            )
                        }
                    }
                }
                return@LazyColumn
            }

            item(key = "invite_code_card") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = glass.tintedCardFill(MaterialTheme.colorScheme.primaryContainer),
                    border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .glassSpecularHighlight(cornerRadius = 22.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = s.roleCodesTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = s.roleCodesSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                            )
                        }

                        ConnectionRole.entries.forEachIndexed { idx, role ->
                            if (idx > 0) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                            }
                            val codeForRole = profile?.codeFor(role).orEmpty()
                            val roleLabel = role.localizedLabel(s)
                            val roleCodeTitle = when (role) {
                                ConnectionRole.FRIEND -> s.roleFriendCodeLabel
                                ConnectionRole.PARTNER -> s.rolePartnerCodeLabel
                            }
                            val accent = roleAccentColor(role)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        RoleBadgePill(role = role)
                                        Text(
                                            text = roleCodeTitle,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = codeForRole.ifBlank { "......" },
                                        style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 3.sp),
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                        modifier = Modifier.testTag("invite_code_${role.name.lowercase()}"),
                                    )
                                    Text(
                                        text = role.localizedDescription(s),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = { onRotateInviteCode(role) },
                                        enabled = !isBusy && codeForRole.isNotBlank(),
                                        modifier = Modifier.testTag("rotate_code_${role.name.lowercase()}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = s.rotateCodeCd,
                                            tint = accent,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (codeForRole.isNotBlank()) {
                                                clipboard.setText(AnnotatedString(codeForRole))
                                                onNotifyCopied()
                                            }
                                        },
                                        modifier = Modifier.testTag("copy_code_${role.name.lowercase()}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ContentCopy,
                                            contentDescription = s.copyCodeCd,
                                            tint = accent,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (codeForRole.isNotBlank()) {
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, s.roleCodeShareMessage(roleLabel, codeForRole))
                                                }
                                                context.startActivity(Intent.createChooser(shareIntent, s.shareChooserTitle))
                                            }
                                        },
                                        modifier = Modifier.testTag("share_code_${role.name.lowercase()}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = s.shareCodeCd,
                                            tint = accent,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (pendingIncomingRoleRequests.isNotEmpty()) {
                item(key = "incoming_role_requests_title") {
                    Text(
                        text = s.notificationsSectionRequests(pendingIncomingRoleRequests.size),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                items(pendingIncomingRoleRequests, key = { "role_req_${it.id}" }) { req ->
                    val senderName = req.senderName.ifBlank { s.defaultPartnerName }
                    val targetRole = req.parsedRequestedRole
                    val isUpgrade = req.parsedType == RoleRequestType.UPGRADE
                    val headline = if (isUpgrade && req.parsedCurrentRole != null) {
                        s.roleIncomingUpgradeTitle(
                            senderName,
                            req.parsedCurrentRole!!.localizedLabel(s),
                            targetRole.localizedLabel(s),
                        )
                    } else {
                        s.roleIncomingConnectTitle(senderName, targetRole.localizedLabel(s))
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = glass.tintedCardFill(MaterialTheme.colorScheme.primaryContainer),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSpecularHighlight(cornerRadius = 18.dp, glowActive = true)
                            .testTag("partner_role_request_card_${req.id}"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                UserAvatar(
                                    name = senderName,
                                    photoBase64 = req.senderPhotoBase64,
                                    size = 40.dp,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = headline,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    RoleBadgePill(role = targetRole)
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Button(
                                    onClick = { onAcceptRoleRequest(req) },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("partner_accept_role_req_${req.id}"),
                                ) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(s.accept, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onDeclineRoleRequest(req.id) },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MissedRed.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MissedRed),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("partner_decline_role_req_${req.id}"),
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(s.decline, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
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

            if (partnerLinks.isEmpty()) {
                item(key = "link_partner_form") {
                    AddPartnerFormCard(
                        title = s.enterPartnerCodeTitle,
                        subtitle = s.roleEnterCodeSubtitle,
                        codeInput = codeInput,
                        onCodeChange = { codeInput = it },
                        isBusy = isBusy,
                        onSubmit = {
                            onLinkPartner(codeInput)
                            codeInput = ""
                        },
                    )
                }
                item(key = "partner_empty_hint") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
                        border = glass.border(),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = s.partnerListEmptyHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(18.dp),
                        )
                    }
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

                // My own daily progress summary pill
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

                // Header + collapsible Add Friend/Partner form
                item(key = "linked_partners_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = s.partnerListTitle,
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
                                subtitle = s.roleEnterCodeSubtitle,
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
                    }
                }

                // Vertical single-column list of minimal connection cards
                items(partnerLinks, key = { "partner_row_${it.id}" }) { link ->
                    val pName = link.partnerNameFor(userId)?.ifBlank { s.defaultPartnerName } ?: s.defaultPartnerName
                    val roleAccent = roleAccentColor(link.parsedRole)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = glass.border() ?: BorderStroke(1.dp, roleAccent.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .glassSpecularHighlight(cornerRadius = 18.dp, accentColor = roleAccent)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onOpenPartnerDetail(link) }
                            .testTag("partner_list_card_${link.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            UserAvatar(
                                name = pName,
                                photoBase64 = link.partnerPhotoBase64For(userId),
                                size = 46.dp,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = pName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                RoleBadgePill(role = link.parsedRole)
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = pName,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartnerDetailScreen(
    userId: String,
    link: PartnerLink,
    roleRequests: List<RoleRequest> = emptyList(),
    tasksState: DataUiState<List<TaskItem>>,
    selectedDay: DayFilter,
    isBusy: Boolean,
    onSelectDay: (DayFilter) -> Unit,
    onRequestUpgrade: (PartnerLink, ConnectionRole) -> Unit,
    onUnlinkPartner: (PartnerLink) -> Unit,
    onDeleteTask: (String) -> Unit,
    onOpenChat: (PartnerLink) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val s = appStrings()
    val glass = glassStyle()
    val partnerUid = link.partnerUidFor(userId)
    val partnerName = link.partnerNameFor(userId)?.ifBlank { s.defaultPartnerName } ?: s.defaultPartnerName
    val role = link.parsedRole
    val nextUpgradeRole = role.nextUpgradeRole()
    val dayLabel = selectedDay.localizedLabel(s)
    val activeDateKey = remember(selectedDay) { DateKeys.keyForOffset(selectedDay.offsetDays) }

    val allTasks = (tasksState as? DataUiState.Success)?.data.orEmpty()
    val partnerDayTasks = remember(allTasks, partnerUid, activeDateKey) {
        if (partnerUid.isNullOrBlank()) emptyList()
        else allTasks.filter {
            it.ownerUid == partnerUid && it.dateKey == activeDateKey
        }
    }
    val partnerDone = partnerDayTasks.count { it.parsedStatus == TaskStatus.COMPLETED }
    val partnerPending = partnerDayTasks.count { it.parsedStatus == TaskStatus.PENDING }
    val partnerMissed = partnerDayTasks.count { it.parsedStatus == TaskStatus.MISSED }
    val partnerPercent = if (partnerDayTasks.isEmpty()) 0 else (partnerDone * 100) / partnerDayTasks.size

    val pendingUpgrade = remember(roleRequests, userId, partnerUid) {
        roleRequests.firstOrNull {
            it.senderId == userId &&
                it.receiverId == partnerUid &&
                it.parsedStatus == RoleRequestStatus.PENDING &&
                it.parsedType == RoleRequestType.UPGRADE
        }
    }

    var showUnlinkDialog by remember { mutableStateOf(false) }

    if (showUnlinkDialog) {
        AlertDialog(
            onDismissRequest = { showUnlinkDialog = false },
            containerColor = glass.dialogFill(MaterialTheme.colorScheme.surfaceContainerHigh),
            title = { Text("${s.unlinkDialogTitle} ($partnerName)") },
            text = { Text(s.unlinkDialogMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showUnlinkDialog = false
                        onUnlinkPartner(link)
                        onBack()
                    }
                ) {
                    Text(s.delete, color = MissedRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnlinkDialog = false }) {
                    Text(s.cancel)
                }
            },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = if (glass.enabled) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("partner_detail_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = s.cdBack,
                            )
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            UserAvatar(
                                name = partnerName,
                                photoBase64 = link.partnerPhotoBase64For(userId),
                                size = 34.dp,
                            )
                            Column {
                                Text(
                                    text = partnerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                RoleBadgePill(role = role)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = glass.barFill(MaterialTheme.colorScheme.background),
                    ),
                )
                if (glass.enabled) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(glass.barEdgeColor()),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 48.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Prominent glowing Chat button ONLY for Partner role (hidden for Friend).
                if (role.canChat) {
                    item(key = "partner_chat_cta") {
                        Button(
                            onClick = { onOpenChat(link) },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .glassSpecularHighlight(cornerRadius = 18.dp, glowActive = true)
                                .testTag("open_partner_chat_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChatBubbleOutline,
                                contentDescription = s.openChatBtn,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = s.openChatBtn,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // Compact 3-stat card (Completed, Missed, Pending) + percentage ring
                item(key = "partner_stats_card") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSpecularHighlight(cornerRadius = 22.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.partnerDayProgress(dayLabel, partnerDone, partnerDayTasks.size),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = when (role) {
                                            ConnectionRole.FRIEND -> s.roleViewOnlyFriendNote
                                            ConnectionRole.PARTNER -> s.roleFullPartnerNote
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                CircularProgressRing(
                                    percent = partnerPercent,
                                    accentColor = SuccessGreen,
                                    size = 54.dp,
                                    strokeWidth = 6.dp,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                PartnerDetailStatCell(
                                    label = s.summaryCompleted,
                                    value = partnerDone,
                                    color = SuccessGreen,
                                )
                                PartnerDetailStatCell(
                                    label = s.summaryMissed,
                                    value = partnerMissed,
                                    color = MissedRed,
                                )
                                PartnerDetailStatCell(
                                    label = s.summaryPending,
                                    value = partnerPending,
                                    color = PendingAmber,
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                if (nextUpgradeRole != null) {
                                    if (pendingUpgrade != null) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = PendingAmber.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, PendingAmber.copy(alpha = 0.45f)),
                                        ) {
                                            Text(
                                                text = s.roleUpgradePendingBadge(pendingUpgrade.parsedRequestedRole.localizedLabel(s)),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PendingAmber,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            )
                                        }
                                    } else {
                                        val targetRoleLabel = nextUpgradeRole.localizedLabel(s)
                                        val upAccent = roleAccentColor(nextUpgradeRole)
                                        OutlinedButton(
                                            onClick = { onRequestUpgrade(link, nextUpgradeRole) },
                                            enabled = !isBusy,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, upAccent.copy(alpha = 0.55f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = upAccent),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("request_role_upgrade_button"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Upgrade,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = s.roleUpgradeBtn(targetRoleLabel),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.width(1.dp))
                                }

                                OutlinedButton(
                                    onClick = { showUnlinkDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MissedRed.copy(alpha = 0.55f)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("unlink_partner_button"),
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
                }

                item(key = "partner_detail_day_switcher") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = s.partnerDetailSharedTasksTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        DaySwitcherRow(selectedDay = selectedDay, onSelect = onSelectDay)
                    }
                }

                if (partnerDayTasks.isEmpty()) {
                    item(key = "partner_detail_empty_tasks") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
                            border = glass.border(),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = s.partnerDetailNoSharedTasks,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(24.dp),
                            )
                        }
                    }
                } else {
                    items(partnerDayTasks, key = { "partner_detail_${it.id}" }) { task ->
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

@Composable
private fun PartnerDetailStatCell(
    label: String,
    value: Int,
    color: Color,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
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
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.roleSendRequestBtn)
                }
            }
        }
    }
}
