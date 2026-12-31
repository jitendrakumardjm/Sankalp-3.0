package com.example.i18n

object EnglishStrings : AppStrings {
    override val language = AppLanguage.ENGLISH
    override val appName = "Sankalp"
    override val appTagline = "Daily goals, workouts, study & partner sync — all in one place."
    override val signInGoogle = "Sign in with Google (Gmail)"
    override val signingIn = "Signing in..."
    override val signInSessionNote = "Your session stays signed in securely across restarts."
    override val signInPhoneNote = "For phone OTP login, enable Phone Auth in the Firebase Console."
    override val authFeatureTasks = "Tasks & History"
    override val authFeatureAi = "AI Insights"
    override val authFeaturePartner = "Partner Sync"
    override val authErrNoActivity = "Couldn't launch sign-in. Please try again."
    override val authErrMissingConfig = "Google Sign-In configuration not found."
    override val authErrInvalidCred = "Invalid login credential."
    override val authErrFailed = "Sign-in failed. Please try again."
    override val navTasks = "General"
    override val navWorkout = "Workout"
    override val navStudy = "Study"
    override val navProgress = "Progress"
    override val navPartner = "Partner"
    override val topBarProgress = "History & Progress"
    override val topBarPartner = "Partner Sync"
    override val dateYesterday = "Yesterday"
    override val dateToday = "Today"
    override val dateTomorrow = "Tomorrow"
    override val catGeneral = "General"
    override val catWorkout = "Workout"
    override val catStudy = "Study"
    override val statusPending = "Pending"
    override val statusCompleted = "Completed"
    override val statusMissed = "Missed"
    override val statusPendingApproval = "Awaiting Reply"
    override val statusRejected = "Declined"
    override val addTask = "New Task"
    override val deleteTask = "Delete"
    override val markDone = "Mark completed"
    override val markMissed = "Mark missed"
    override val cancel = "Cancel"
    override val delete = "Remove"
    override val save = "Save"
    override val accept = "Accept"
    override val decline = "Decline"
    override val minutesShort = "min"
    override val goalForDay: (String) -> String = { day -> "$day's Goal" }
    override val tasksForDay: (String) -> String = { day -> "$day's Tasks" }
    override val doneLabel = "Done"
    override val doneCountLabel = "Done"
    override val pendingCountLabel = "Left"
    override val missedCountLabel = "Missed"
    override val noTasksHint = "No tasks yet — tap + to get started."
    override val totalTasksMeta: (Int, String) -> String = { count, date -> "$count tasks total • $date" }
    override val partnerSentHeader: (Int) -> String = { count -> "From Your Partner ($count)" }
    override val emptyDayTitle: (String) -> String = { day -> "$day's list is empty" }
    override val emptyDaySubtitle = "Add your first task, workout, or study goal."
    override val addFirstTask = "Add First Task"
    override val sentByUser: (String) -> String = { name -> "By $name" }
    override val categoryProgressTitle: (String) -> String = { cat -> "$cat Progress" }
    override val workoutSessionsSummary: (Int, Int, Int) -> String = { done, total, mins -> "Sessions done: $done/$total • $mins min total" }
    override val studyGoalsSummary: (Int, Int, Int) -> String = { done, total, mins -> "Goals done: $done/$total • $mins min studied" }
    override val daySummaryLine: (String, Int, Int) -> String = { day, done, missed -> "$day: $done done • $missed missed" }
    override val quickAddForDay: (String) -> String = { day -> "Quick add ($day)" }
    override val emptyCategoryTitle: (String, String) -> String = { day, cat -> "No $cat tasks for $day" }
    override val addCategoryTask: (String) -> String = { cat -> "Add $cat Task" }
    override val days21Label = "21 days"
    override val workoutPresets = listOf(
        "Morning Run" to 30,
        "Surya Namaskar" to 15,
        "Strength Training" to 45,
        "Stretching & Yoga" to 20,
    )
    override val studyPresets = listOf(
        "Revision Session" to 45,
        "Mock Test" to 60,
        "Read Notes" to 30,
        "Practice Questions" to 40,
    )
    override val generalPresets = listOf(
        "Priority Task" to 20,
        "Read a Book" to 25,
    )
    override val newTaskTitle = "Add New Task"
    override val taskNameLabel = "Task name"
    override val taskNamePlaceholder = "e.g. 30 min morning run"
    override val taskNotesLabel = "Notes (optional)"
    override val taskNotesPlaceholder = "Short note or target..."
    override val chooseCategory = "Category"
    override val chooseDay = "Day"
    override val targetMinutesLabel = "Target time in minutes (optional)"
    override val targetMinutesPlaceholder = "e.g. 30"
    override val saveTaskButton = "Save Task"
    override val editTaskTitle = "Edit Task"
    override val updateTaskButton = "Save Changes"
    override val editTaskCd = "Edit task"
    override val snackTaskUpdated = "Task updated!"
    override val reminderTypeLabel = "Reminder Type"
    override val reminderTypeNotification = "Notification Only"
    override val reminderTypeAlarm = "Alarm"
    override val taskReminderTimeLabel = "Alert time (optional)"
    override val taskReminderTimePlaceholder = "Pick a time (e.g. 7:00 AM)"
    override val taskReminderTimeClearCd = "Clear time"
    override val exactAlarmPermissionTitle = "Exact Alarm Permission Needed"
    override val exactAlarmPermissionSubtitle = "Allow Alarms & Reminders so this task alarm rings right on time."
    override val exactAlarmAllowBtn = "Allow"
    override val cdReminderNotification = "Notification reminder"
    override val cdReminderAlarm = "Alarm reminder"
    override val partnerSentTaskTitle: (String) -> String = { name -> "$name sent you a task" }
    override val last3WeeksTitle = "Last 3 Weeks Overview"
    override val last21Summary: (Int, Int, Int) -> String = { done, total, missed -> "$done/$total tasks completed • $missed missed" }
    override val streakLabel: (Int) -> String = { days -> "$days-day streak" }
    override val graph21Title = "21-Day Completion (%)"
    override val dailyCompletionSubtitle = "Daily rate"
    override val heatmapTitle = "Activity Heatmap (3 Weeks)"
    override val categoryBreakdownTitle = "Category Progress"
    override val aiTitle = "AI Smart Suggestions"
    override val aiSubtitle = "Based on your last 21 days of tasks"
    override val aiEasyTitle = "Going Smoothly"
    override val aiNeedsWorkTitle = "Needs Improvement"
    override val aiTipsTitle = "Actionable Tips"
    override val aiEmptyDescription = "AI analyzes your completed and missed tasks to highlight what's working well and where you can improve."
    override val aiLoading = "Analyzing your progress..."
    override val aiGenerateBtn = "Get Smart Suggestions"
    override val aiRefreshBtn = "Refresh Suggestions"
    override val myInviteCodeLabel = "Your Unique Invite Code"
    override val copyCodeCd = "Copy code"
    override val shareCodeCd = "Share code"
    override val rotateCodeCd = "Generate new code"
    override val shareChooserTitle = "Share invite code"
    override val shareMessage: (String) -> String = { code -> "Sync your daily tasks with me on Sankalp! My invite code: $code" }
    override val inviteCodePrivacyNote = "Tap ↻ to generate a fresh code for a new partner without breaking existing links."
    override val incomingForYouTitle: (Int) -> String = { count -> "New Tasks for You ($count)" }
    override val enterPartnerCodeTitle = "Enter Partner Code"
    override val addAnotherPartnerTitle = "Add Another Partner"
    override val enterPartnerCodeSubtitle = "Link multiple partners privately. Each partner sees your tasks, and you see theirs — but partners can never see each other's tasks."
    override val codeInputLabel = "6-character invite code"
    override val codeInputPlaceholder = "e.g. SK7P9Q"
    override val linkPartnerBtn = "Link Partner"
    override val unlinkDialogTitle = "Unlink partner?"
    override val unlinkDialogMessage = "After unlinking, you will no longer see each other's tasks. Your other partners stay linked."
    override val linkedBadge: (String) -> String = { name -> "$name (Linked)" }
    override val linkedPartnersHeader: (Int) -> String = { count -> "Linked Partners ($count)" }
    override val privacyIsolatedBadge = "Privacy protected: your partners can never see each other's tasks."
    override val myDaySummaryTitle: (String) -> String = { day -> "My Progress ($day)" }
    override val statsLine: (Int, Int, Int) -> String = { done, pending, missed -> "$done done • $pending left • $missed missed" }
    override val partnerDayProgress: (String, Int, Int) -> String = { day, done, total -> "$day: $done/$total tasks done" }
    override val unlinkCd = "Unlink partner"
    override val sendTaskToPartnerTitle: (String) -> String = { name -> "Send a private task to $name" }
    override val writeTaskLabel = "Write a task"
    override val writeTaskPlaceholder = "e.g. 20 min evening walk"
    override val sendWithNotificationBtn = "Send (with Notification)"
    override val viewPartnerTasksTitle: (String) -> String = { name -> "$name's Tasks" }
    override val partnerEmptyTasks: (String, String) -> String = { day, name -> "No tasks for $name on $day." }
    override val defaultPartnerName = "Partner"
    override val snackCodeRotated: (String) -> String = { code -> "New invite code ready: $code (existing partners stay linked)" }
    override val settingsTitle = "Profile, Language & Reminders"
    override val languageTitle = "Language"
    override val languageSubtitle = "Switch anytime between English and Hindi"
    override val yourNameLabel = "Your name"
    override val saveNameBtn = "Save Name"
    override val profileSectionTitle = "User Profile"
    override val profileCompleteTitle = "Complete Your Profile"
    override val profileCompleteSubtitle = "Your name and photo appear to your linked partners. Email, age, and gender always stay private."
    override val profileFullNameLabel = "Full Name"
    override val profileEmailReadOnlyLabel = "Email / Gmail (read-only)"
    override val profileAgeLabel = "Age (optional)"
    override val profileAgePlaceholder = "e.g. 24"
    override val profileAgeInvalidError = "Enter a valid age between 5 and 120, or leave blank."
    override val profileGenderLabel = "Gender (optional)"
    override val genderMale = "Male"
    override val genderFemale = "Female"
    override val genderOther = "Other"
    override val profilePhotoChooseBtn = "Add Photo"
    override val profilePhotoChangeBtn = "Change Photo"
    override val profilePhotoRemoveBtn = "Remove"
    override val profilePhotoOptionalNote = "Pick from gallery — compressed safely to keep it lightweight."
    override val profilePhotoProcessing = "Compressing photo..."
    override val profilePhotoError = "Couldn't process photo. Please choose a different image."
    override val profileSaveBtn = "Save Profile"
    override val profileSaveContinueBtn = "Save & Continue"
    override val profileSkipBtn = "Skip for Now"
    override val snackProfileSaved = "Profile saved!"
    override val cdProfilePhoto = "Profile photo"
    override val profileAndSettingsTitle = "Profile & Settings"
    override val profileGuestEmailHint = "Sign in with Google to link Gmail"
    override val profileGuestSyncHint = "Sign in with Google below to save your profile & DP online and sync with partners."
    override val backCd = "Back"
    override val settingsRowPersonalTitle = "Personal Details / Profile"
    override val settingsRowPersonalSubtitle = "Photo, name, age & gender"
    override val settingsRowRemindersTitle = "Reminders & Timers"
    override val settingsRowRemindersSubtitleOff = "Reminders paused"
    override val settingsRowRemindersSubtitleOn: (Int) -> String = { count -> if (count == 1) "1 daily reminder active" else "$count daily reminders active" }
    override val settingsRowAccountTitle = "Account"
    override val settingsRowAccountSubtitleSignedIn = "Connected with Google"
    override val settingsRowAccountSubtitleGuest = "Guest Mode • sign in to sync"
    override val settingsGuestDisplayName = "Guest User"
    override val themeSectionTitle = "Theme & Appearance"
    override val themeSectionSubtitle = "Personalize colors, poster backdrop & glass look"
    override val themePaletteLabel = "Color Theme (Accent)"
    override val paletteForestGreen = "Forest Green"
    override val paletteSunsetOrange = "Sunset Orange"
    override val paletteOceanBlue = "Ocean Blue"
    override val paletteRoyalPurple = "Royal Purple"
    override val paletteRosePink = "Rose Pink"
    override val paletteClassicDark = "Classic Dark"
    override val themeModeLabel = "Appearance Mode"
    override val modeSystem = "System"
    override val modeLight = "Light"
    override val modeDark = "Dark"
    override val frostedGlassTitle = "Frosted Glass Effect"
    override val frostedGlassSubtitle = "Translucent crystal glass look for cards, header & nav bar"
    override val posterSectionLabel = "Poster / Background Theme (Optional)"
    override val posterNone = "None"
    override val posterMorningMist = "Morning Mist"
    override val posterGoldenSunset = "Golden Sunset"
    override val posterOceanHorizon = "Ocean View"
    override val posterAuroraNight = "Aurora"
    override val posterBlossomRose = "Blossom"
    override val posterCustom = "My Poster"
    override val posterUploadBtn = "Upload Custom Poster"
    override val posterChangeBtn = "Change Poster"
    override val posterRemoveBtn = "Remove Poster"
    override val posterProcessing = "Optimizing poster..."
    override val posterError = "Couldn't load poster. Please pick another image."
    override val posterDimSliderLabel: (Int) -> String = { pct -> "Background Dim / Readability: $pct%" }
    override val resetThemeBtn = "Reset to Default Theme"
    override val snackThemeReset = "Theme reset to default!"
    override val autoReminderTitle = "Automatic Reminders"
    override val autoReminderSubtitle = "Send daily alerts at every selected time when tasks are pending"
    override val reminderTimeTitle = "Reminder times (add multiple)"
    override val reminderTimesHint = "e.g. 12:00 PM & 4:00 PM — you'll be reminded every day at each selected time."
    override val reminderActiveTimesLabel: (Int) -> String = { count -> "Active times ($count)" }
    override val reminderPresetsLabel = "Quick toggle"
    override val reminderAddCustomBtn = "Add custom time"
    override val reminderTimePickerTitle = "Pick a reminder time"
    override val reminderConfirmAdd = "Add"
    override val reminderRemoveTimeCd = "Remove reminder time"
    override val reminderMinOneWarning = "Keep at least 1 reminder time or turn reminders off."
    override val reminderMaxLimitWarning = "You can add up to 12 reminder times."
    override val reminderAlreadyAdded = "This time is already added."
    override val reminderTimeSlots = listOf(
        9 to "9:00 AM",
        12 to "12:00 PM",
        16 to "4:00 PM",
        20 to "8:00 PM",
    )
    override val signOutBtn = "Sign Out"
    override val snackTaskAdded = "Task added!"
    override val snackTaskCompleted = "Great! Task completed."
    override val snackTaskMissed = "Marked as missed."
    override val snackTaskMissedWithReason = "Marked as missed with reason saved."
    override val missedReasonDialogTitle = "Why was this missed?"
    override val missedReasonDialogSubtitle: (String) -> String = { title -> "Optional — helps AI give smarter tips for \"$title\"" }
    override val missedReasonPresets = listOf(
        "Busy / No Time",
        "Tired / Low Energy",
        "Forgot",
        "Health / Not Feeling Well",
        "Mood / Procrastination",
        "Unexpected Work",
    )
    override val missedReasonCustomLabel = "Custom reason (optional)"
    override val missedReasonCustomPlaceholder = "Write custom reason..."
    override val missedReasonSkipBtn = "Skip"
    override val missedReasonSaveBtn = "Save"
    override val missedReasonTagPrefix = "Reason:"
    override val topMissedReasonsTitle = "Top Reasons for Missed Tasks"
    override val topMissedReasonsSubtitle = "Last 21 days breakdown"
    override val topMissedReasonsEmpty = "When you mark a task as missed and pick a reason, your top patterns will appear here."
    override val recentMissedHistoryTitle = "Recent Missed Tasks"
    override val missedCountTimes: (Int) -> String = { count -> if (count == 1) "1 time" else "$count times" }
    override val snackTaskAccepted = "Task accepted and added to your list."
    override val snackTaskDeclined = "Partner task declined."
    override val snackTaskDeleted = "Task deleted."
    override val snackPartnerLinked: (String) -> String = { name -> "Linked successfully with $name!" }
    override val snackPartnerUnlinked = "Partner unlinked."
    override val snackTaskSent = "Task sent! Your partner will be notified."
    override val snackReminderSet: (Int, Int) -> String = { h, m -> String.format("Daily reminder set for %02d:%02d.", h, m) }
    override val snackRemindersUpdated: (Int) -> String = { count -> if (count == 1) "1 daily reminder time saved!" else "$count daily reminder times saved!" }
    override val snackReminderOff = "Reminders turned off."
    override val snackNameUpdated = "Name updated."
    override val snackAiReady = "AI smart suggestions are ready!"
    override val snackCodeCopied = "Invite code copied!"
    override val snackLanguageChanged = "Language switched to English!"
    override val errAiNeedTasks = "Add and track at least 1 task first to get AI suggestions."
    override val errNeedPartnerFirst = "Link a partner using an invite code first."
    override val continueGuestBtn = "Continue Offline (Guest Mode)"
    override val guestModeBadge = "Local mode • saved on this device"
    override val guestCloudOnlyError = "This feature (AI insights & partner sync) requires cloud sign-in."
    override val guestAiNoticeTitle = "AI insights are unavailable offline"
    override val guestAiNoticeSubtitle = "Tasks, Workout, Study, 21-day progress, and daily reminders all work normally. Firebase setup and Google Sign-In are needed for AI suggestions."
    override val guestPartnerNoticeTitle = "Partner sync is paused in local mode"
    override val guestPartnerNoticeSubtitle = "You're currently in offline guest mode because cloud sign-in isn't active. All your tasks stay safely saved on this device."
    override val guestExitToSignInBtn = "Back to Sign-In"
    override val guestConfigUnavailableNote = "Firebase / Google Sign-In is not configured — running in local offline mode."
    override val guestSettingsSignInTitle = "Enable Cloud Backup & Sync"
    override val guestSettingsSignInSubtitle = "Sign in with Google to save tasks & progress online, unlock real-time Partner Sync, and enable AI Smart Suggestions."
    override val guestAiUnlockedNote = "Sign in with Google to unlock AI Smart Suggestions."
    override val guestPartnerUnlockedNote = "Sign in with Google to unlock real-time Partner Sync & invite codes."
    override val cdLoginHero = "Sankalp daily task tracker illustration"
    override val cdPartnerSync = "Partner sync illustration"
    override val cdAppLogo = "Sankalp app logo"
    override val updateDialogTitle = "Update Available"
    override val updateDialogForceTitle = "Update Required"
    override val updateVersionBadge = { name: String -> "Version $name" }
    override val updateCurrentVersionMeta = { current: String -> "Current: v$current" }
    override val updateDefaultMessage = "A new version of Sankalp is ready with improvements and bug fixes."
    override val updateNowBtn = "Update Now"
    override val updateLaterBtn = "Later"
    override val cdUpdateIcon = "App update icon"
    override val visibilityLabel = "Task Visibility"
    override val visibilityPrivate = "Private"
    override val visibilityShare = "Share"
    override val visibilityInvite = "Invite"
    override val visibilityPrivateHint = "Visible only to you."
    override val visibilityShareHint = "Linked partners can view and remind you (not added to their list)."
    override val visibilityInviteHint = "Invite a linked partner to do this exact task together."
    override val scheduleLabel = "Schedule"
    override val scheduleToday = "Today"
    override val scheduleTomorrow = "Tomorrow"
    override val scheduleEveryday = "Everyday"
    override val invitePartnerPickerLabel = "Invite a partner"
    override val inviteNoLinkedPartnerHint = "Link a partner in the Partner tab first to send a joint task invite."
    override val invitePickPartnerError = "Please select a linked partner to invite."
    override val incomingTaskInvitesHeader: (Int) -> String = { count -> "Task Invites ($count)" }
    override val incomingTaskInviteTitle: (String) -> String = { name -> "$name invited you to do this together" }
    override val jointTaskBadge: (String) -> String = { name -> "With $name" }
    override val jointStatusYou = "You"
    override val jointStatusWaiting = "Pending"
    override val snackInviteSent = "Task invite sent! Waiting for partner."
    override val snackInviteAccepted = "Joint task accepted and added to your list!"
    override val snackInviteDeclined = "Task invite declined."
    override val snackInviteAcceptedBy: (String) -> String = { name -> "$name accepted your task invite!" }
    override val cdVisibilityPrivate = "Private task"
    override val cdVisibilityShare = "Shared view-only task"
    override val cdVisibilityInvite = "Joint task invite"
    override val cdJointTask = "Joint task"
    override val linkGmailBtn = "Continue with Google / Link Gmail"
    override val linkGmailCompactHint = "Syncs & preserves your local tasks without signing out."
    override val snackLocalTasksSynced: (Int) -> String = { count ->
        if (count == 1) "1 local task synced to your Gmail account!" else "$count local tasks synced to your Gmail account!"
    }
    override val avatarPickerTitle = "Or pick a cartoon avatar"
    override val avatarChooseGalleryBtn = "Choose from Gallery"
    override val avatarMaleGroupLabel = "Male"
    override val avatarFemaleGroupLabel = "Female"
    override val avatarDefaultBadge = "Optional • Tap to switch"
    override val profileUsernameLabel = "Username"
    override val accountSwitchOfflineNote = "Offline / Guest Mode active"
    // Connection Roles, Upgrade Requests & Role Codes
    override val roleFriend = "Friend"
    override val rolePartner = "Partner"
    override val roleFriendDesc = "Shared tasks, task invites & reminders (no chat)"
    override val rolePartnerDesc = "Full access: shared, invites, reminders & chat"
    override val roleCodesTitle = "Your 2 Role Invite Codes"
    override val roleCodesSubtitle = "Share the right code — connections & upgrades always need your approval."
    override val roleFriendCodeLabel = "Friend Code"
    override val rolePartnerCodeLabel = "Partner Code"
    override val roleCodeShareMessage: (String, String) -> String = { role, code ->
        "Connect with me on Sankalp as my $role! Invite code: $code"
    }
    override val roleUpgradeBtn: (String) -> String = { role -> "Request $role Upgrade" }
    override val roleUpgradePendingBadge: (String) -> String = { role -> "$role pending" }
    override val roleConnectRequestSent: (String, String) -> String = { name, role ->
        "$role request sent to $name! Waiting for approval."
    }
    override val roleUpgradeRequestSent: (String, String) -> String = { name, role ->
        "Upgrade request to $role sent to $name!"
    }
    override val roleRequestAccepted: (String, String) -> String = { name, role ->
        "$name is now connected as your $role!"
    }
    override val roleRequestDeclined = "Request declined. Existing role unchanged."
    override val roleIncomingConnectTitle: (String, String) -> String = { name, role ->
        "$name wants to connect as $role"
    }
    override val roleIncomingUpgradeTitle: (String, String, String) -> String = { name, from, to ->
        "$name requested upgrade: $from → $to"
    }
    override val roleIncomingAcceptedNotice: (String, String) -> String = { name, role ->
        "$name accepted your $role request!"
    }
    override val roleViewOnlyFriendNote = "Friend access: Shared tasks, Co-op invites & reminders. Upgrade to Partner for 1-to-1 Chat."
    override val roleFullPartnerNote = "Full Partner access enabled (including 1-to-1 Chat)."
    override val roleSendRequestBtn = "Send Request"
    override val roleCodeRotated: (String, String) -> String = { role, code ->
        "New $role code ready: $code"
    }
    override val roleConnectionsHeader: (Int) -> String = { count -> "Connections ($count)" }
    override val roleEnterCodeSubtitle = "Enter a Friend or Partner code to send a request. Nothing changes until they tap Accept."
    override val roleFriendHintShort = "No chat"
    // Notification Center (Header Bell Icon)
    override val notificationsTitle = "Notifications"
    override val notificationsMarkAllRead = "Mark all read"
    override val notificationsEmptyTitle = "All caught up!"
    override val notificationsEmptySubtitle = "Requests, task invites, and pending reminders will appear here."
    override val notificationsSectionRequests: (Int) -> String = { count -> "Connection & Role Requests ($count)" }
    override val notificationsSectionInvites: (Int) -> String = { count -> "Co-op Task Invites ($count)" }
    override val notificationsSectionReminders: (Int) -> String = { count -> "Task Reminders ($count)" }
    override val notificationReminderText: (String) -> String = { title ->
        "Reminder: Your task '$title' is still pending!"
    }
    override val cdNotificationsBell = "Notifications"
    override val snackAllNotificationsRead = "All notifications marked as read."
    // Granular Per-Task Recipient Selection
    override val shareRecipientsLabel = "Choose who can view this task"
    override val inviteRecipientsLabel = "Choose Friends / Partners to invite"
    override val recipientSelectAll = "All"
    override val recipientClear = "Clear"
    override val recipientNoConnectionsHint = "Connect with someone in the Partner tab first to share tasks."
    override val recipientSelectedCount: (Int) -> String = { count -> "$count selected" }
    override val recipientPickOneShareError = "Select at least one person to share with, or choose Private."
    override val recipientPickOneInviteError = "Select at least one Friend or Partner to invite."
    // 1-to-1 Partner Chat, Themes, Disappearing Messages & Screenshot Alert
    override val openChatBtn = "Chat"
    override val chatSubtitleOnline = "Private Partner Chat"
    override val chatInputPlaceholder = "Write a message..."
    override val chatSendCd = "Send message"
    override val chatMenuCd = "Chat settings"
    override val chatThemeCd = "Chat theme"
    override val chatEmptyTitle: (String) -> String = { name -> "Say hello to $name" }
    override val chatEmptySubtitle = "End-to-synced private partner space with Liquid Glass themes & disappearing modes."
    override val chatQuickPrompts = listOf("Let's crush today!", "Reminder: Stay on track", "Proud of you!", "Ready for workout?")
    override val chatThemePickerTitle = "Chat Theme"
    override val chatThemePickerSubtitle = "Synced live for both partners"
    override val chatThemeGreenGlass = "Default Green Glass"
    override val chatThemeOceanBlue = "Ocean Blue"
    override val chatThemeMidnightPurple = "Midnight Purple"
    override val chatThemeWarmAmber = "Warm Amber"
    override val chatThemeStealthDark = "Stealth Matte Dark"
    override val chatDisappearingTitle = "Disappearing Messages"
    override val chatDisappearingSubtitle = "Choose how long new messages stay visible"
    override val chatModeOffTitle = "Off (Keep Messages)"
    override val chatModeOffDesc = "Messages stay saved normally until deleted."
    override val chatMode24hTitle = "24 Hours"
    override val chatMode24hDesc = "Messages expire and delete 24 hours after sending."
    override val chatModeVanishTitle = "Auto / Vanish Mode"
    override val chatModeVanishDesc = "Messages disappear after viewing once the receiver leaves chat."
    override val chatModeOffBadge = "Off"
    override val chatMode24hBadge = "24h"
    override val chatModeVanishBadge = "Vanish"
    override val chatNoticeModeOff = "Disappearing messages turned off"
    override val chatNoticeMode24h = "Disappearing messages set to 24 hours"
    override val chatNoticeModeVanish = "Vanish mode enabled — messages disappear after viewing"
    override val chatScreenshotAlertText: (String) -> String = { name ->
        "$name may have taken a screenshot."
    }
    override val chatScreenshotToast = "Screenshot detected — partner notified."
    override val chatBlockScreenshotsTitle = "Block Screenshots"
    override val chatBlockScreenshotsSubtitle = "Prevent screenshots & screen recording on this chat (FLAG_SECURE)"
    override val chatBlockScreenshotsOnToast = "Screenshots blocked in this chat."
    override val chatBlockScreenshotsOffToast = "Screenshots allowed again."
    override val chatVanishExitNote = "Vanish messages disappear when you leave this chat."
    override val chatSeenLabel = "Seen"
    override val chatMessageSentError = "Could not send message. Check your connection."
    // Task form, Yesterday/Today summary, Profile analysis cards, Reminders manager, Partner detail
    override val yesterdayEmptyMessage = "Sorry, you did not add any tasks yesterday."
    override val summaryTotalTasks = "Total Tasks"
    override val summaryCompleted = "Completed"
    override val summaryPending = "Pending"
    override val summaryMissed = "Missed"
    override val schedulePickDate = "Pick Date"
    override val scheduleCustomDateLabel: (String) -> String = { date -> "Date: $date" }
    override val taskReminderToggleTitle = "Reminder"
    override val taskAlarmToggleTitle = "Alarm"
    override val taskReminderTimesLabel = "Reminder Times"
    override val taskAddReminderTimeBtn = "Add Time"
    override val taskRepeatCountLabel = "Repeat Count"
    override val taskRepeatCountValue: (Int) -> String = { count -> if (count == 1) "1 time" else "$count times" }
    override val taskTargetTimeMinutesLabel = "Target Time (in minutes)"
    override val taskTargetTimePlaceholder = "e.g., 30"
    override val profileHistoryCardTitle = "History & Analysis"
    override val profileHistoryCardSubtitle = "21-day heatmap, completion rates & missed reasons"
    override val profileAiCardTitle = "AI Summary & Suggestions"
    override val profileAiCardSubtitle = "Smart insights, strengths & tailored tips"
    override val activeTaskRemindersTitle = "Active Task Reminders & Alarms"
    override val activeTaskRemindersEmpty = "No active reminders or alarms on your tasks yet."
    override val reminderSkipTodayBtn = "Skip"
    override val reminderSkippedTodayBadge = "Skipped today"
    override val reminderPausedBadge = "Paused"
    override val reminderDeleteCd = "Remove reminder"
    override val reminderResumedSnack = "Reminder turned on."
    override val reminderPausedSnack = "Reminder paused."
    override val reminderSkippedTodaySnack = "Reminder skipped for today."
    override val reminderDeletedSnack = "Reminder removed from task."
    override val reminderUpdateFailedSnack = "Could not update reminder."
    override val partnerListTitle = "Your Circle"
    override val partnerListEmptyHint = "Tap above to enter a Friend or Partner code and connect."
    override val partnerDetailSharedTasksTitle = "Shared Tasks"
    override val partnerDetailNoSharedTasks = "No tasks shared for this day."
    override val cdBack = "Back"
    override val taskRepeatBadge: (Int) -> String = { count -> "${count}x" }
    override val taskMultipleTimesCount: (Int) -> String = { count -> "$count times" }
    override val addNewFriendOrPartnerTitle = "Add New Friend or Partner"
    override val addNewFriendOrPartnerSubtitle = "Select a role below to view your invite code or connect with someone."
    override val friendInviteCodeTitle = "Friend Invite Code"
    override val partnerInviteCodeTitle = "Partner Invite Code"
    override val enterFriendCodeTitle = "Enter Friend Code"
    override val connectBtn = "Connect"
    override val partnerTabNew = "New"
    override val partnerTabCircle = "Your Circle"
    override val themeTextColorLabel = "Text Color"
    override val textColorAuto = "Auto"
    override val textColorWhite = "White"
    override val textColorCream = "Cream"
    override val textColorMint = "Mint"
    override val textColorBlue = "Sky"
    override val textColorLavender = "Lavender"
    override val textColorGold = "Gold"
    override val textColorRose = "Rose"
    override val textColorCharcoal = "Dark"
    override val acceptChooseTabTitle = "Where should we add this task?"
    override val acceptChooseTabSubtitle: (String) -> String = { title -> "Choose a tab for \"$title\"" }
    override val taskAddedToTabToast: (String) -> String = { tab -> "Task added to $tab" }
    override val taskActionCompleteLabel = "Done"
    override val taskActionMissedLabel = "Missed"
    override val taskActionReminderLabel = "Reminder"
    override val taskActionDeleteLabel = "Delete"
    override val deleteTaskConfirmTitle = "Delete Task?"
    override val deleteTaskConfirmMessage: (String) -> String = { title -> "Remove \"$title\" from your list?" }
    override val reminderTimeUpdatedSnack: (String) -> String = { time -> "Reminder set for $time" }
    override val setTaskReminderTitle = "Set Reminder Time"
    override val perTabPastelTitle = "Per-Tab Pastel Colors"
    override val perTabPastelSubtitle = "Sky, Mint, Peach & Lavender tints per tab"
    override val cdCustomizeTabTheme: (String) -> String = { tab -> "Customize $tab theme" }
    override val customizeTabThemeTitle: (String) -> String = { tab -> "Customize $tab Theme" }
    override val customizeTabThemeSubtitle = "Saved just for this tab — other tabs stay untouched."
    override val tabThemeLightPastelsLabel = "Soft Light Pastels"
    override val tabThemeDarkThemesLabel = "Dark Themes"
    override val tabThemeResetBtn = "Reset Default"
    override val tabThemeDoneBtn = "Done"
    override val tabThemeDefaultBadge = "Default"
    override val tabThemeSavedToast: (String) -> String = { tab -> "$tab theme saved!" }
    override val tabThemeResetToast: (String) -> String = { tab -> "$tab theme reset to default." }
    override val tabPresetSky = "Sky Blue"
    override val tabPresetMint = "Mint Green"
    override val tabPresetPeach = "Peach"
    override val tabPresetLavender = "Lavender"
    override val tabPresetRose = "Rose"
    override val tabPresetCream = "Butter"
    override val tabPresetAqua = "Aqua"
    override val tabPresetDarkEmerald = "Emerald"
    override val tabPresetDarkMidnight = "Midnight"
    override val tabPresetDarkPlum = "Plum"
    override val tabPresetDarkSunset = "Sunset"
    override val tabPresetDarkSlate = "Slate"
    override val celebrationTaskMessages = listOf(
        "Awesome! Task Completed! \uD83C\uDF89",
        "Great job! Keep it up! \uD83C\uDF8A",
        "Crushed it! Nice work! \u2728",
        "Way to go! One step closer! \uD83C\uDF89",
    )
    override val celebrationAllDoneToday = "All tasks done for today! \uD83C\uDFC6\uD83C\uDF89"
    override val celebrationAllDoneTab: (String) -> String = { tab -> "100% $tab tasks done! \uD83C\uDFC6\uD83C\uDF89" }
    override val profileAppearanceTitle = "Appearance"
    override val profileAppearanceDarkSubtitle = "Dark Mode (Default) • Frosted glass tints"
    override val profileAppearanceLightSubtitle = "Light Mode • Soft pastel tints"
    override val taskDonePillLabel = "Done \u2713"
}
