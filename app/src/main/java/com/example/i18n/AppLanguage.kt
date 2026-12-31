package com.example.i18n

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.ConnectionRole
import com.example.data.DayFilter
import com.example.data.TaskCategory
import com.example.data.TaskScheduleType
import com.example.data.TaskStatus
import com.example.data.TaskVisibility
import com.example.data.UserGender
import com.example.ui.theme.DarkModePreference
import com.example.ui.theme.PosterPreset
import com.example.ui.theme.ThemePalette

enum class AppLanguage(val code: String, val nativeLabel: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

object LanguagePreferences {
    private const val PREFS_NAME = "sankalp_prefs"
    private const val KEY_LANGUAGE = "app_language"

    fun load(context: Context): AppLanguage {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code))
    }

    fun save(context: Context, language: AppLanguage) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }
}

/**
 * Interface (rather than a data class) so adding localized strings can never exceed
 * the JVM/DEX 255-parameter constructor limit.
 */
@Immutable
interface AppStrings {
    val language: AppLanguage
    // Brand & Auth
    val appName: String
    val appTagline: String
    val signInGoogle: String
    val signingIn: String
    val signInSessionNote: String
    val signInPhoneNote: String
    val authFeatureTasks: String
    val authFeatureAi: String
    val authFeaturePartner: String
    val authErrNoActivity: String
    val authErrMissingConfig: String
    val authErrInvalidCred: String
    val authErrFailed: String
    // Navigation & Top bar
    val navTasks: String
    val navWorkout: String
    val navStudy: String
    val navProgress: String
    val navPartner: String
    val topBarProgress: String
    val topBarPartner: String
    // Day filters
    val dateYesterday: String
    val dateToday: String
    val dateTomorrow: String
    // Categories & Statuses
    val catGeneral: String
    val catWorkout: String
    val catStudy: String
    val statusPending: String
    val statusCompleted: String
    val statusMissed: String
    val statusPendingApproval: String
    val statusRejected: String
    // Common actions
    val addTask: String
    val deleteTask: String
    val markDone: String
    val markMissed: String
    val cancel: String
    val delete: String
    val save: String
    val accept: String
    val decline: String
    val minutesShort: String
    // Tasks screen
    val goalForDay: (String) -> String
    val tasksForDay: (String) -> String
    val doneLabel: String
    val doneCountLabel: String
    val pendingCountLabel: String
    val missedCountLabel: String
    val noTasksHint: String
    val totalTasksMeta: (Int, String) -> String
    val partnerSentHeader: (Int) -> String
    val emptyDayTitle: (String) -> String
    val emptyDaySubtitle: String
    val addFirstTask: String
    val sentByUser: (String) -> String
    // Category screen
    val categoryProgressTitle: (String) -> String
    val workoutSessionsSummary: (Int, Int, Int) -> String
    val studyGoalsSummary: (Int, Int, Int) -> String
    val daySummaryLine: (String, Int, Int) -> String
    val quickAddForDay: (String) -> String
    val emptyCategoryTitle: (String, String) -> String
    val addCategoryTask: (String) -> String
    val days21Label: String
    val workoutPresets: List<Pair<String, Int>>
    val studyPresets: List<Pair<String, Int>>
    val generalPresets: List<Pair<String, Int>>
    // Add task sheet
    val newTaskTitle: String
    val taskNameLabel: String
    val taskNamePlaceholder: String
    val taskNotesLabel: String
    val taskNotesPlaceholder: String
    val chooseCategory: String
    val chooseDay: String
    val targetMinutesLabel: String
    val targetMinutesPlaceholder: String
    val saveTaskButton: String
    val editTaskTitle: String
    val updateTaskButton: String
    val editTaskCd: String
    val snackTaskUpdated: String
    // Reminder Type (Notification Only vs Alarm)
    val reminderTypeLabel: String
    val reminderTypeNotification: String
    val reminderTypeAlarm: String
    val taskReminderTimeLabel: String
    val taskReminderTimePlaceholder: String
    val taskReminderTimeClearCd: String
    val exactAlarmPermissionTitle: String
    val exactAlarmPermissionSubtitle: String
    val exactAlarmAllowBtn: String
    val cdReminderNotification: String
    val cdReminderAlarm: String
    // Partner approval card
    val partnerSentTaskTitle: (String) -> String
    // Progress & AI screen
    val last3WeeksTitle: String
    val last21Summary: (Int, Int, Int) -> String
    val streakLabel: (Int) -> String
    val graph21Title: String
    val dailyCompletionSubtitle: String
    val heatmapTitle: String
    val categoryBreakdownTitle: String
    val aiTitle: String
    val aiSubtitle: String
    val aiEasyTitle: String
    val aiNeedsWorkTitle: String
    val aiTipsTitle: String
    val aiEmptyDescription: String
    val aiLoading: String
    val aiGenerateBtn: String
    val aiRefreshBtn: String
    // Partner screen
    val myInviteCodeLabel: String
    val copyCodeCd: String
    val shareCodeCd: String
    val rotateCodeCd: String
    val shareChooserTitle: String
    val shareMessage: (String) -> String
    val inviteCodePrivacyNote: String
    val incomingForYouTitle: (Int) -> String
    val enterPartnerCodeTitle: String
    val addAnotherPartnerTitle: String
    val enterPartnerCodeSubtitle: String
    val codeInputLabel: String
    val codeInputPlaceholder: String
    val linkPartnerBtn: String
    val unlinkDialogTitle: String
    val unlinkDialogMessage: String
    val linkedBadge: (String) -> String
    val linkedPartnersHeader: (Int) -> String
    val privacyIsolatedBadge: String
    val myDaySummaryTitle: (String) -> String
    val statsLine: (Int, Int, Int) -> String
    val partnerDayProgress: (String, Int, Int) -> String
    val unlinkCd: String
    val sendTaskToPartnerTitle: (String) -> String
    val writeTaskLabel: String
    val writeTaskPlaceholder: String
    val sendWithNotificationBtn: String
    val viewPartnerTasksTitle: (String) -> String
    val partnerEmptyTasks: (String, String) -> String
    val defaultPartnerName: String
    val snackCodeRotated: (String) -> String
    // Settings sheet
    val settingsTitle: String
    val languageTitle: String
    val languageSubtitle: String
    val yourNameLabel: String
    val saveNameBtn: String
    // User Profile & Onboarding
    val profileSectionTitle: String
    val profileCompleteTitle: String
    val profileCompleteSubtitle: String
    val profileFullNameLabel: String
    val profileEmailReadOnlyLabel: String
    val profileAgeLabel: String
    val profileAgePlaceholder: String
    val profileAgeInvalidError: String
    val profileGenderLabel: String
    val genderMale: String
    val genderFemale: String
    val genderOther: String
    val profilePhotoChooseBtn: String
    val profilePhotoChangeBtn: String
    val profilePhotoRemoveBtn: String
    val profilePhotoOptionalNote: String
    val profilePhotoProcessing: String
    val profilePhotoError: String
    val profileSaveBtn: String
    val profileSaveContinueBtn: String
    val profileSkipBtn: String
    val snackProfileSaved: String
    val cdProfilePhoto: String
    val profileAndSettingsTitle: String
    val profileGuestEmailHint: String
    val profileGuestSyncHint: String
    val backCd: String
    val settingsRowPersonalTitle: String
    val settingsRowPersonalSubtitle: String
    val settingsRowRemindersTitle: String
    val settingsRowRemindersSubtitleOff: String
    val settingsRowRemindersSubtitleOn: (Int) -> String
    val settingsRowAccountTitle: String
    val settingsRowAccountSubtitleSignedIn: String
    val settingsRowAccountSubtitleGuest: String
    val settingsGuestDisplayName: String
    // Theme & Appearance
    val themeSectionTitle: String
    val themeSectionSubtitle: String
    val themePaletteLabel: String
    val paletteForestGreen: String
    val paletteSunsetOrange: String
    val paletteOceanBlue: String
    val paletteRoyalPurple: String
    val paletteRosePink: String
    val paletteClassicDark: String
    val themeModeLabel: String
    val modeSystem: String
    val modeLight: String
    val modeDark: String
    val frostedGlassTitle: String
    val frostedGlassSubtitle: String
    val posterSectionLabel: String
    val posterNone: String
    val posterMorningMist: String
    val posterGoldenSunset: String
    val posterOceanHorizon: String
    val posterAuroraNight: String
    val posterBlossomRose: String
    val posterCustom: String
    val posterUploadBtn: String
    val posterChangeBtn: String
    val posterRemoveBtn: String
    val posterProcessing: String
    val posterError: String
    val posterDimSliderLabel: (Int) -> String
    val resetThemeBtn: String
    val snackThemeReset: String
    val autoReminderTitle: String
    val autoReminderSubtitle: String
    val reminderTimeTitle: String
    val reminderTimesHint: String
    val reminderActiveTimesLabel: (Int) -> String
    val reminderPresetsLabel: String
    val reminderAddCustomBtn: String
    val reminderTimePickerTitle: String
    val reminderConfirmAdd: String
    val reminderRemoveTimeCd: String
    val reminderMinOneWarning: String
    val reminderMaxLimitWarning: String
    val reminderAlreadyAdded: String
    val reminderTimeSlots: List<Pair<Int, String>>
    val signOutBtn: String
    // Snackbars & Errors
    val snackTaskAdded: String
    val snackTaskCompleted: String
    val snackTaskMissed: String
    val snackTaskMissedWithReason: String
    // Missed Reason Prompt & Breakdown
    val missedReasonDialogTitle: String
    val missedReasonDialogSubtitle: (String) -> String
    val missedReasonPresets: List<String>
    val missedReasonCustomLabel: String
    val missedReasonCustomPlaceholder: String
    val missedReasonSkipBtn: String
    val missedReasonSaveBtn: String
    val missedReasonTagPrefix: String
    val topMissedReasonsTitle: String
    val topMissedReasonsSubtitle: String
    val topMissedReasonsEmpty: String
    val recentMissedHistoryTitle: String
    val missedCountTimes: (Int) -> String
    val snackTaskAccepted: String
    val snackTaskDeclined: String
    val snackTaskDeleted: String
    val snackPartnerLinked: (String) -> String
    val snackPartnerUnlinked: String
    val snackTaskSent: String
    val snackReminderSet: (Int, Int) -> String
    val snackRemindersUpdated: (Int) -> String
    val snackReminderOff: String
    val snackNameUpdated: String
    val snackAiReady: String
    val snackCodeCopied: String
    val snackLanguageChanged: String
    val errAiNeedTasks: String
    val errNeedPartnerFirst: String
    // Local / Guest Mode
    val continueGuestBtn: String
    val guestModeBadge: String
    val guestCloudOnlyError: String
    val guestAiNoticeTitle: String
    val guestAiNoticeSubtitle: String
    val guestPartnerNoticeTitle: String
    val guestPartnerNoticeSubtitle: String
    val guestExitToSignInBtn: String
    val guestConfigUnavailableNote: String
    val guestSettingsSignInTitle: String
    val guestSettingsSignInSubtitle: String
    val guestAiUnlockedNote: String
    val guestPartnerUnlockedNote: String
    // Content descriptions
    val cdLoginHero: String
    val cdPartnerSync: String
    val cdAppLogo: String
    // In-App Update modal
    val updateDialogTitle: String
    val updateDialogForceTitle: String
    val updateVersionBadge: (String) -> String
    val updateCurrentVersionMeta: (String) -> String
    val updateDefaultMessage: String
    val updateNowBtn: String
    val updateLaterBtn: String
    val cdUpdateIcon: String
    // Task Visibility, Schedule & Co-op Task Invites
    val visibilityLabel: String
    val visibilityPrivate: String
    val visibilityShare: String
    val visibilityInvite: String
    val visibilityPrivateHint: String
    val visibilityShareHint: String
    val visibilityInviteHint: String
    val scheduleLabel: String
    val scheduleToday: String
    val scheduleTomorrow: String
    val scheduleEveryday: String
    val invitePartnerPickerLabel: String
    val inviteNoLinkedPartnerHint: String
    val invitePickPartnerError: String
    val incomingTaskInvitesHeader: (Int) -> String
    val incomingTaskInviteTitle: (String) -> String
    val jointTaskBadge: (String) -> String
    val jointStatusYou: String
    val jointStatusWaiting: String
    val snackInviteSent: String
    val snackInviteAccepted: String
    val snackInviteDeclined: String
    val snackInviteAcceptedBy: (String) -> String
    val cdVisibilityPrivate: String
    val cdVisibilityShare: String
    val cdVisibilityInvite: String
    val cdJointTask: String
    // Direct Offline-to-Gmail Linking & Built-in Avatar Picker
    val linkGmailBtn: String
    val linkGmailCompactHint: String
    val snackLocalTasksSynced: (Int) -> String
    val avatarPickerTitle: String
    val avatarChooseGalleryBtn: String
    val avatarMaleGroupLabel: String
    val avatarFemaleGroupLabel: String
    val avatarDefaultBadge: String
    val profileUsernameLabel: String
    val accountSwitchOfflineNote: String
    // Connection Roles, Upgrade Requests & Role Codes
    val roleFriend: String
    val rolePartner: String
    val roleFriendDesc: String
    val rolePartnerDesc: String
    val roleCodesTitle: String
    val roleCodesSubtitle: String
    val roleFriendCodeLabel: String
    val rolePartnerCodeLabel: String
    val roleCodeShareMessage: (String, String) -> String
    val roleUpgradeBtn: (String) -> String
    val roleUpgradePendingBadge: (String) -> String
    val roleConnectRequestSent: (String, String) -> String
    val roleUpgradeRequestSent: (String, String) -> String
    val roleRequestAccepted: (String, String) -> String
    val roleRequestDeclined: String
    val roleIncomingConnectTitle: (String, String) -> String
    val roleIncomingUpgradeTitle: (String, String, String) -> String
    val roleIncomingAcceptedNotice: (String, String) -> String
    val roleViewOnlyFriendNote: String
    val roleFullPartnerNote: String
    val roleSendRequestBtn: String
    val roleCodeRotated: (String, String) -> String
    val roleConnectionsHeader: (Int) -> String
    val roleEnterCodeSubtitle: String
    val roleFriendHintShort: String
    // Notification Center (Header Bell Icon)
    val notificationsTitle: String
    val notificationsMarkAllRead: String
    val notificationsEmptyTitle: String
    val notificationsEmptySubtitle: String
    val notificationsSectionRequests: (Int) -> String
    val notificationsSectionInvites: (Int) -> String
    val notificationsSectionReminders: (Int) -> String
    val notificationReminderText: (String) -> String
    val cdNotificationsBell: String
    val snackAllNotificationsRead: String
    // Granular Per-Task Recipient Selection
    val shareRecipientsLabel: String
    val inviteRecipientsLabel: String
    val recipientSelectAll: String
    val recipientClear: String
    val recipientNoConnectionsHint: String
    val recipientSelectedCount: (Int) -> String
    val recipientPickOneShareError: String
    val recipientPickOneInviteError: String
    // 1-to-1 Partner Chat, Themes, Disappearing Messages & Screenshot Alert
    val openChatBtn: String
    val chatSubtitleOnline: String
    val chatInputPlaceholder: String
    val chatSendCd: String
    val chatMenuCd: String
    val chatThemeCd: String
    val chatEmptyTitle: (String) -> String
    val chatEmptySubtitle: String
    val chatQuickPrompts: List<String>
    val chatThemePickerTitle: String
    val chatThemePickerSubtitle: String
    val chatThemeGreenGlass: String
    val chatThemeOceanBlue: String
    val chatThemeMidnightPurple: String
    val chatThemeWarmAmber: String
    val chatThemeStealthDark: String
    val chatDisappearingTitle: String
    val chatDisappearingSubtitle: String
    val chatModeOffTitle: String
    val chatModeOffDesc: String
    val chatMode24hTitle: String
    val chatMode24hDesc: String
    val chatModeVanishTitle: String
    val chatModeVanishDesc: String
    val chatModeOffBadge: String
    val chatMode24hBadge: String
    val chatModeVanishBadge: String
    val chatNoticeModeOff: String
    val chatNoticeMode24h: String
    val chatNoticeModeVanish: String
    val chatScreenshotAlertText: (String) -> String
    val chatScreenshotToast: String
    val chatBlockScreenshotsTitle: String
    val chatBlockScreenshotsSubtitle: String
    val chatBlockScreenshotsOnToast: String
    val chatBlockScreenshotsOffToast: String
    val chatVanishExitNote: String
    val chatSeenLabel: String
    val chatMessageSentError: String
    // Task form, Yesterday/Today summary, Profile analysis cards, Reminders manager, Partner detail
    val yesterdayEmptyMessage: String
    val summaryTotalTasks: String
    val summaryCompleted: String
    val summaryPending: String
    val summaryMissed: String
    val schedulePickDate: String
    val scheduleCustomDateLabel: (String) -> String
    val taskReminderToggleTitle: String
    val taskAlarmToggleTitle: String
    val taskReminderTimesLabel: String
    val taskAddReminderTimeBtn: String
    val taskRepeatCountLabel: String
    val taskRepeatCountValue: (Int) -> String
    val taskTargetTimeMinutesLabel: String
    val taskTargetTimePlaceholder: String
    val profileHistoryCardTitle: String
    val profileHistoryCardSubtitle: String
    val profileAiCardTitle: String
    val profileAiCardSubtitle: String
    val activeTaskRemindersTitle: String
    val activeTaskRemindersEmpty: String
    val reminderSkipTodayBtn: String
    val reminderSkippedTodayBadge: String
    val reminderPausedBadge: String
    val reminderDeleteCd: String
    val reminderResumedSnack: String
    val reminderPausedSnack: String
    val reminderSkippedTodaySnack: String
    val reminderDeletedSnack: String
    val reminderUpdateFailedSnack: String
    val partnerListTitle: String
    val partnerListEmptyHint: String
    val partnerDetailSharedTasksTitle: String
    val partnerDetailNoSharedTasks: String
    val cdBack: String
    val taskRepeatBadge: (Int) -> String
    val taskMultipleTimesCount: (Int) -> String
    val addNewFriendOrPartnerTitle: String
    val addNewFriendOrPartnerSubtitle: String
    val friendInviteCodeTitle: String
    val partnerInviteCodeTitle: String
    val enterFriendCodeTitle: String
    val connectBtn: String
    val partnerTabNew: String
    val partnerTabCircle: String
    val themeTextColorLabel: String
    val textColorAuto: String
    val textColorWhite: String
    val textColorCream: String
    val textColorMint: String
    val textColorBlue: String
    val textColorLavender: String
    val textColorGold: String
    val textColorRose: String
    val textColorCharcoal: String
    // Accept-task category picker & task card quick circular actions
    val acceptChooseTabTitle: String
    val acceptChooseTabSubtitle: (String) -> String
    val taskAddedToTabToast: (String) -> String
    val taskActionCompleteLabel: String
    val taskActionMissedLabel: String
    val taskActionReminderLabel: String
    val taskActionDeleteLabel: String
    val deleteTaskConfirmTitle: String
    val deleteTaskConfirmMessage: (String) -> String
    val reminderTimeUpdatedSnack: (String) -> String
    val setTaskReminderTitle: String
    val perTabPastelTitle: String
    val perTabPastelSubtitle: String
    val cdCustomizeTabTheme: (String) -> String
    val customizeTabThemeTitle: (String) -> String
    val customizeTabThemeSubtitle: String
    val tabThemeLightPastelsLabel: String
    val tabThemeDarkThemesLabel: String
    val tabThemeResetBtn: String
    val tabThemeDoneBtn: String
    val tabThemeDefaultBadge: String
    val tabThemeSavedToast: (String) -> String
    val tabThemeResetToast: (String) -> String
    val tabPresetSky: String
    val tabPresetMint: String
    val tabPresetPeach: String
    val tabPresetLavender: String
    val tabPresetRose: String
    val tabPresetCream: String
    val tabPresetAqua: String
    val tabPresetDarkEmerald: String
    val tabPresetDarkMidnight: String
    val tabPresetDarkPlum: String
    val tabPresetDarkSunset: String
    val tabPresetDarkSlate: String
    val celebrationTaskMessages: List<String>
    val celebrationAllDoneToday: String
    val celebrationAllDoneTab: (String) -> String
    val profileAppearanceTitle: String
    val profileAppearanceDarkSubtitle: String
    val profileAppearanceLightSubtitle: String
    val taskDonePillLabel: String
    val navTasksMain: String
    val navMyProgress: String
    val chatScreenshotSelfNotice: String
    val chatScreenshotPartnerNotice: (String) -> String
    val taskScheduledPrefix: String
    val progressSubTabToday: String
    val progressSubTabHistory: String
    val progressSubTabAi: String
    val progressPickDateBtn: String
    val progressBackToToday: String
    val progressNoTasksForDate: (String) -> String
    val progressTasksForDateTitle: (String) -> String
    val progressDateWiseTitle: String
    val progressDateWiseSubtitle: String
    val progressTapDateHint: String
    val progressDatePickerTitle: String
    val progressDatePickerConfirm: String
    val progressDatePickerCancel: String
    val progressTodayBreakdownLabel: String
    val chatActionReply: String
    val chatActionCopy: String
    val chatActionDelete: String
    val chatCopiedToast: String
    val chatReplyingTo: (String) -> String
    val chatCancelReplyCd: String
    val chatMessageDeletedSelf: String
    val chatMessageDeletedPartner: (String) -> String
    val chatMessageActionError: String
    val taskReminderCompactLabel: String
    val wheelHourLabel: String
    val wheelMinuteLabel: String
    val wheelAmPmLabel: String
    val partnerDetailChatOptionSubtitle: String
    val partnerDetailTasksOptionTitle: String
    val partnerDetailTasksOptionSubtitle: String
    val partnerTasksViewTitle: (String) -> String
    val partnerStatsTotalCreated: String
    val partnerStatsSharedWithMe: String
    val partnerStatsCompleted: String
    val partnerStatsMissed: String
    val partnerSectionSharedTasks: (Int) -> String
    val partnerSectionOwnTasks: (String, Int) -> String
    val partnerEmptySharedSection: String
    val partnerEmptyOwnSection: String
    val themeStudioTitle: String
    val themeStudioSubtitle: (Int) -> String
    val themeStudioScopeEntireApp: String
    val themeStudioScopeTabs: String
    val themeStudioApplySubTabsTitle: String
    val themeStudioApplySubTabsSubtitle: String
    val themeStudioSelectScopeHint: String
    val themeStudioLivePreviewLabel: String
    val themeStudioPreviewSampleTitle: String
    val themeStudioPreviewSampleTime: String
    val themeStudioResetScopeBtn: String
    val themeStudioResetAllBtn: String
    val themeStudioMoreOptionsTitle: String
    val themeStudioCustomBadge: String
    val themeStudioInheritedBadge: String
    val themeStudioScopeResetToast: (String) -> String
    val themeStudioAppliedGlobalToast: (String) -> String
    val themeStudioAppliedScopeToast: (String, String) -> String
    val themeStudioProfileBadge: (Int) -> String
    val chatFreezeToggleTitle: String
    val chatFreezeToggleSubtitle: String
    val chatFreezeOnToast: String
    val chatFreezeOffToast: String
    val chatFreezeTapToThaw: String
    val storiesYourStory: String
    val storiesAddTitle: String
    val storiesTypeText: String
    val storiesTypePhoto: String
    val storiesTextPlaceholder: String
    val storiesPickPhotoBtn: String
    val storiesPostBtn: String
    val storiesPosting: String
    val storiesPostedToast: String
    val storiesPostError: String
    val storiesDeletedToast: String
    val storiesDeleteCd: String
    val storiesJustNow: String
    val storiesMinutesAgo: (Int) -> String
    val storiesHoursAgo: (Int) -> String
    val storiesViewMine: String
    val storiesAddAnother: String
    val storiesNoPhotoHint: String
    val storiesActionHeaderSub: String
    val storiesActionAddStory: String
    val storiesActionAddStorySub: String
    val storiesActionChangeDp: String
    val storiesActionChangeDpSub: String
    val storiesActionViewStorySub: String
    val storiesDpUpdatedToast: String
    val exactAlarmDialogTitle: String
    val exactAlarmDialogBody: String
    val exactAlarmDialogNotNow: String
    val profileStateLabel: String
    val profileStatePlaceholder: String
    val profileDistrictLabel: String
    val profileDistrictPlaceholder: String
    val profileTapToEditHint: String
    val accountSwitchOnlineBtn: String
}

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.HINDI -> HindiStrings
    AppLanguage.ENGLISH -> EnglishStrings
}

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnglishStrings }

@Composable
fun appStrings(): AppStrings = LocalAppStrings.current

fun TaskCategory.localizedLabel(strings: AppStrings): String = when (this) {
    TaskCategory.GENERAL -> strings.catGeneral
    TaskCategory.WORKOUT -> strings.catWorkout
    TaskCategory.STUDY -> strings.catStudy
}

fun TaskStatus.localizedLabel(strings: AppStrings): String = when (this) {
    TaskStatus.PENDING -> strings.statusPending
    TaskStatus.COMPLETED -> strings.statusCompleted
    TaskStatus.MISSED -> strings.statusMissed
    TaskStatus.PENDING_APPROVAL -> strings.statusPendingApproval
    TaskStatus.REJECTED -> strings.statusRejected
}

fun DayFilter.localizedLabel(strings: AppStrings): String = when (this) {
    DayFilter.YESTERDAY -> strings.dateYesterday
    DayFilter.TODAY -> strings.dateToday
    DayFilter.TOMORROW -> strings.dateTomorrow
}

fun TaskVisibility.localizedLabel(strings: AppStrings): String = when (this) {
    TaskVisibility.PRIVATE -> strings.visibilityPrivate
    TaskVisibility.SHARE -> strings.visibilityShare
    TaskVisibility.INVITE -> strings.visibilityInvite
}

fun TaskScheduleType.localizedLabel(strings: AppStrings): String = when (this) {
    TaskScheduleType.TODAY -> strings.scheduleToday
    TaskScheduleType.TOMORROW -> strings.scheduleTomorrow
    TaskScheduleType.EVERYDAY -> strings.scheduleEveryday
}

fun UserGender.localizedLabel(strings: AppStrings): String = when (this) {
    UserGender.MALE -> strings.genderMale
    UserGender.FEMALE -> strings.genderFemale
    UserGender.OTHER -> strings.genderOther
}

fun ThemePalette.localizedLabel(strings: AppStrings): String = when (this) {
    ThemePalette.FOREST_GREEN -> strings.paletteForestGreen
    ThemePalette.SUNSET_ORANGE -> strings.paletteSunsetOrange
    ThemePalette.OCEAN_BLUE -> strings.paletteOceanBlue
    ThemePalette.ROYAL_PURPLE -> strings.paletteRoyalPurple
    ThemePalette.ROSE_PINK -> strings.paletteRosePink
    ThemePalette.CLASSIC_DARK -> strings.paletteClassicDark
}

fun DarkModePreference.localizedLabel(strings: AppStrings): String = when (this) {
    DarkModePreference.SYSTEM -> strings.modeSystem
    DarkModePreference.LIGHT -> strings.modeLight
    DarkModePreference.DARK -> strings.modeDark
}

fun PosterPreset.localizedLabel(strings: AppStrings): String = when (this) {
    PosterPreset.NONE -> strings.posterNone
    PosterPreset.MORNING_MIST -> strings.posterMorningMist
    PosterPreset.GOLDEN_SUNSET -> strings.posterGoldenSunset
    PosterPreset.OCEAN_HORIZON -> strings.posterOceanHorizon
    PosterPreset.AURORA_NIGHT -> strings.posterAuroraNight
    PosterPreset.BLOSSOM_ROSE -> strings.posterBlossomRose
    PosterPreset.CUSTOM -> strings.posterCustom
}

fun ConnectionRole.localizedLabel(strings: AppStrings): String = when (this) {
    ConnectionRole.FRIEND -> strings.roleFriend
    ConnectionRole.PARTNER -> strings.rolePartner
}

fun ConnectionRole.localizedDescription(strings: AppStrings): String = when (this) {
    ConnectionRole.FRIEND -> strings.roleFriendDesc
    ConnectionRole.PARTNER -> strings.rolePartnerDesc
}
