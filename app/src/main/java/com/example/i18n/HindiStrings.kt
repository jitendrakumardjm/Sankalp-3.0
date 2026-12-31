package com.example.i18n

object HindiStrings : AppStrings {
    override val language = AppLanguage.HINDI
    override val appName = "संकल्प"
    override val appTagline = "रोज़ के संकल्प, वर्कआउट, स्टडी और पार्टनर सिंक — एक साथ।"
    override val signInGoogle = "Google (Gmail) से लॉग इन करें"
    override val signingIn = "लॉग इन हो रहा है..."
    override val signInSessionNote = "एक बार लॉग इन करने के बाद आपका सेशन सुरक्षित रहता है।"
    override val signInPhoneNote = "मोबाइल नंबर OTP लॉगिन के लिए Firebase Console में Phone Auth चालू करें।"
    override val authFeatureTasks = "टास्क व हिस्ट्री"
    override val authFeatureAi = "AI सुझाव"
    override val authFeaturePartner = "पार्टनर सिंक"
    override val authErrNoActivity = "साइन-इन शुरू करने में समस्या आई। कृपया पुनः प्रयास करें।"
    override val authErrMissingConfig = "Google साइन-इन कॉन्फ़िगरेशन नहीं मिला।"
    override val authErrInvalidCred = "अमान्य लॉगिन क्रेडेंशियल।"
    override val authErrFailed = "लॉग इन पूरा नहीं हो सका।"
    override val navTasks = "सामान्य"
    override val navWorkout = "वर्कआउट"
    override val navStudy = "स्टडी"
    override val navProgress = "प्रोग्रेस"
    override val navPartner = "पार्टनर"
    override val topBarProgress = "हिस्ट्री व प्रोग्रेस"
    override val topBarPartner = "पार्टनर सिंक"
    override val dateYesterday = "पिछला कल"
    override val dateToday = "आज"
    override val dateTomorrow = "आने-वाला कल"
    override val catGeneral = "सामान्य"
    override val catWorkout = "वर्कआउट"
    override val catStudy = "स्टडी"
    override val statusPending = "बाकी"
    override val statusCompleted = "पूरा हुआ"
    override val statusMissed = "छूट गया"
    override val statusPendingApproval = "स्वीकृति बाकी"
    override val statusRejected = "अस्वीकृत"
    override val addTask = "नया टास्क"
    override val deleteTask = "हटाएँ"
    override val markDone = "पूरा हुआ चिह्नित"
    override val markMissed = "छूट गया चिह्नित करें"
    override val cancel = "रद्द करें"
    override val delete = "हटाएँ"
    override val save = "सेव करें"
    override val accept = "स्वीकार करें"
    override val decline = "अस्वीकार"
    override val minutesShort = "मिनट"
    override val goalForDay: (String) -> String = { day -> "$day का लक्ष्य" }
    override val tasksForDay: (String) -> String = { day -> "$day के टास्क" }
    override val doneLabel = "पूरा"
    override val doneCountLabel = "पूरे"
    override val pendingCountLabel = "बाकी"
    override val missedCountLabel = "छूटे"
    override val noTasksHint = "अभी कोई टास्क नहीं है — शुरू करने के लिए + दबाएँ।"
    override val totalTasksMeta: (Int, String) -> String = { count, date -> "कुल $count टास्क • $date" }
    override val partnerSentHeader: (Int) -> String = { count -> "पार्टनर से मिले टास्क ($count)" }
    override val emptyDayTitle: (String) -> String = { day -> "$day की सूची खाली है" }
    override val emptyDaySubtitle = "अपना पहला टास्क, वर्कआउट या स्टडी लक्ष्य जोड़ें।"
    override val addFirstTask = "पहला टास्क जोड़ें"
    override val sentByUser: (String) -> String = { name -> "$name द्वारा" }
    override val categoryProgressTitle: (String) -> String = { cat -> "$cat प्रोग्रेस" }
    override val workoutSessionsSummary: (Int, Int, Int) -> String = { done, total, mins -> "पूरे सत्र: $done/$total • कुल $mins मिनट" }
    override val studyGoalsSummary: (Int, Int, Int) -> String = { done, total, mins -> "पूरे लक्ष्य: $done/$total • कुल $mins मिनट पढ़ाई" }
    override val daySummaryLine: (String, Int, Int) -> String = { day, done, missed -> "$day: $done पूरे • $missed छूटे" }
    override val quickAddForDay: (String) -> String = { day -> "झटपट जोड़ें ($day)" }
    override val emptyCategoryTitle: (String, String) -> String = { day, cat -> "$day का कोई $cat टास्क नहीं है" }
    override val addCategoryTask: (String) -> String = { cat -> "$cat टास्क जोड़ें" }
    override val days21Label = "21 दिन"
    override val workoutPresets = listOf(
        "सुबह की दौड़" to 30,
        "सूर्य नमस्कार" to 15,
        "स्ट्रेंथ ट्रेनिंग" to 45,
        "स्ट्रेचिंग व योग" to 20,
    )
    override val studyPresets = listOf(
        "रिवीज़न सत्र" to 45,
        "मॉक टेस्ट" to 60,
        "नोट्स पढ़ना" to 30,
        "प्रैक्टिस सवाल" to 40,
    )
    override val generalPresets = listOf(
        "महत्वपूर्ण काम" to 20,
        "किताब पढ़ना" to 25,
    )
    override val newTaskTitle = "नया टास्क जोड़ें"
    override val taskNameLabel = "टास्क का नाम"
    override val taskNamePlaceholder = "जैसे: सुबह 30 मिनट दौड़ना"
    override val taskNotesLabel = "विवरण (वैकल्पिक)"
    override val taskNotesPlaceholder = "कोई छोटा नोट या लक्ष्य..."
    override val chooseCategory = "कैटेगरी चुनें"
    override val chooseDay = "दिन चुनें"
    override val targetMinutesLabel = "समय लक्ष्य — मिनट में (वैकल्पिक)"
    override val targetMinutesPlaceholder = "उदाहरण: 30"
    override val saveTaskButton = "टास्क सेव करें"
    override val editTaskTitle = "टास्क संपादित करें"
    override val updateTaskButton = "बदलाव सेव करें"
    override val editTaskCd = "टास्क संपादित करें"
    override val snackTaskUpdated = "टास्क अपडेट हो गया!"
    override val reminderTypeLabel = "रिमाइंडर प्रकार"
    override val reminderTypeNotification = "सिर्फ नोटिफिकेशन"
    override val reminderTypeAlarm = "अलार्म"
    override val taskReminderTimeLabel = "अलर्ट समय (वैकल्पिक)"
    override val taskReminderTimePlaceholder = "समय चुनें (जैसे सुबह 7:00)"
    override val taskReminderTimeClearCd = "समय हटाएँ"
    override val exactAlarmPermissionTitle = "सटीक अलार्म अनुमति आवश्यक"
    override val exactAlarmPermissionSubtitle = "अलार्म ठीक चुने हुए समय पर बजे, इसके लिए कृपया सटीक अलार्म अनुमति दें।"
    override val exactAlarmAllowBtn = "अनुमति दें"
    override val cdReminderNotification = "नोटिफिकेशन रिमाइंडर"
    override val cdReminderAlarm = "अलार्म रिमाइंडर"
    override val partnerSentTaskTitle: (String) -> String = { name -> "$name ने टास्क भेजा" }
    override val last3WeeksTitle = "पिछले 3 हफ़्तों का प्रदर्शन"
    override val last21Summary: (Int, Int, Int) -> String = { done, total, missed -> "कुल $done/$total टास्क पूरे • $missed छूटे" }
    override val streakLabel: (Int) -> String = { days -> "$days दिन की स्ट्रीक" }
    override val graph21Title = "21 दिनों का ग्राफ़ (%)"
    override val dailyCompletionSubtitle = "प्रतिदिन कंप्लीशन"
    override val heatmapTitle = "हीटमैप हिस्ट्री (3 हफ़्ते)"
    override val categoryBreakdownTitle = "कैटेगरी अनुसार प्रोग्रेस"
    override val aiTitle = "AI स्मार्ट सुझाव"
    override val aiSubtitle = "आपके 21 दिनों के डेटा पर आधारित विश्लेषण"
    override val aiEasyTitle = "आसानी से पूरे हो रहे हैं"
    override val aiNeedsWorkTitle = "जहाँ सुधार की ज़रूरत है"
    override val aiTipsTitle = "सुधार के स्मार्ट टिप्स"
    override val aiEmptyDescription = "AI आपके पूरे व छूटे हुए टास्क का विश्लेषण करके बताएगा कि क्या अच्छा चल रहा है और किन आदतों पर ध्यान देना ज़रूरी है।"
    override val aiLoading = "AI विश्लेषण चल रहा है..."
    override val aiGenerateBtn = "स्मार्ट सुझाव प्राप्त करें"
    override val aiRefreshBtn = "नए सुझाव अपडेट करें"
    override val myInviteCodeLabel = "आपका यूनिक इनवाइट कोड"
    override val copyCodeCd = "कोड कॉपी करें"
    override val shareCodeCd = "कोड शेयर करें"
    override val rotateCodeCd = "नया कोड बनाएँ"
    override val shareChooserTitle = "इनवाइट कोड शेयर करें"
    override val shareMessage: (String) -> String = { code -> "संकल्प ऐप पर मेरे साथ टास्क सिंक करें! मेरा इनवाइट कोड: $code" }
    override val inviteCodePrivacyNote = "हर नए पार्टनर को अलग कोड देना हो तो ↻ दबाएँ। पहले से जुड़े पार्टनर सुरक्षित रहेंगे।"
    override val incomingForYouTitle: (Int) -> String = { count -> "आपके लिए आए नए टास्क ($count)" }
    override val enterPartnerCodeTitle = "पार्टनर का कोड दर्ज करें"
    override val addAnotherPartnerTitle = "एक और पार्टनर जोड़ें"
    override val enterPartnerCodeSubtitle = "आप एक से ज़्यादा पार्टनर जोड़ सकते हैं। आपके टास्क हर लिंक किए गए पार्टनर को दिखेंगे, पर वे एक-दूसरे के टास्क नहीं देख सकते।"
    override val codeInputLabel = "6-अक्षर का इनवाइट कोड"
    override val codeInputPlaceholder = "उदाहरण: SK7P9Q"
    override val linkPartnerBtn = "पार्टनर जोड़ें"
    override val unlinkDialogTitle = "पार्टनर कनेक्शन हटाएँ?"
    override val unlinkDialogMessage = "कनेक्शन हटाने के बाद आप दोनों एक-दूसरे के टास्क नहीं देख पाएंगे। बाकी पार्टनर जुड़े रहेंगे।"
    override val linkedBadge: (String) -> String = { name -> "$name (लिंक है)" }
    override val linkedPartnersHeader: (Int) -> String = { count -> "जुड़े हुए पार्टनर ($count)" }
    override val privacyIsolatedBadge = "प्राइवेसी सुरक्षित: आपके पार्टनर एक-दूसरे के टास्क कभी नहीं देख सकते।"
    override val myDaySummaryTitle: (String) -> String = { day -> "मेरी प्रोग्रेस ($day)" }
    override val statsLine: (Int, Int, Int) -> String = { done, pending, missed -> "$done पूरे • $pending बाकी • $missed छूटे" }
    override val partnerDayProgress: (String, Int, Int) -> String = { day, done, total -> "$day: $done/$total टास्क पूरे" }
    override val unlinkCd = "कनेक्शन हटाएँ"
    override val sendTaskToPartnerTitle: (String) -> String = { name -> "$name को प्राइवेट टास्क भेजें" }
    override val writeTaskLabel = "टास्क लिखें"
    override val writeTaskPlaceholder = "जैसे: शाम को 20 मिनट वॉक करें"
    override val sendWithNotificationBtn = "भेजें (नोटिफिकेशन सहित)"
    override val viewPartnerTasksTitle: (String) -> String = { name -> "$name के टास्क देखें" }
    override val partnerEmptyTasks: (String, String) -> String = { day, name -> "$day के लिए $name का कोई टास्क नहीं है।" }
    override val defaultPartnerName = "पार्टनर"
    override val snackCodeRotated: (String) -> String = { code -> "नया इनवाइट कोड तैयार: $code (पुराने पार्टनर सुरक्षित हैं)" }
    override val settingsTitle = "प्रोफ़ाइल और रिमाइंडर"
    override val languageTitle = "ऐप की भाषा / Language"
    override val languageSubtitle = "हिन्दी या English तुरंत बदलें"
    override val yourNameLabel = "आपका नाम"
    override val saveNameBtn = "नाम सेव करें"
    override val profileSectionTitle = "यूज़र प्रोफ़ाइल"
    override val profileCompleteTitle = "अपनी प्रोफ़ाइल पूरी करें"
    override val profileCompleteSubtitle = "आपकी फोटो और नाम आपके जुड़े हुए पार्टनर को दिखेंगे। ईमेल, उम्र और जेंडर हमेशा प्राइवेट रहते हैं।"
    override val profileFullNameLabel = "पूरा नाम"
    override val profileEmailReadOnlyLabel = "ईमेल / Gmail (सिर्फ पढ़ने के लिए)"
    override val profileAgeLabel = "उम्र (वैकल्पिक)"
    override val profileAgePlaceholder = "जैसे: 24"
    override val profileAgeInvalidError = "कृपया 5 से 120 के बीच सही उम्र लिखें या खाली छोड़ें।"
    override val profileGenderLabel = "जेंडर (वैकल्पिक)"
    override val genderMale = "पुरुष"
    override val genderFemale = "महिला"
    override val genderOther = "अन्य"
    override val profilePhotoChooseBtn = "फोटो चुनें"
    override val profilePhotoChangeBtn = "फोटो बदलें"
    override val profilePhotoRemoveBtn = "हटाएँ"
    override val profilePhotoOptionalNote = "गैलरी से चुनें (छोटी कॉम्प्रेस्ड फोटो सुरक्षित रूप से सेव होती है)।"
    override val profilePhotoProcessing = "फोटो तैयार हो रही है..."
    override val profilePhotoError = "फोटो सेव नहीं हो सकी। कृपया दूसरी फोटो चुनें।"
    override val profileSaveBtn = "प्रोफ़ाइल सेव करें"
    override val profileSaveContinueBtn = "सेव करें और आगे बढ़ें"
    override val profileSkipBtn = "अभी छोड़ें"
    override val snackProfileSaved = "प्रोफ़ाइल सेव हो गई!"
    override val cdProfilePhoto = "प्रोफ़ाइल फोटो"
    override val profileAndSettingsTitle = "प्रोफ़ाइल और सेटिंग्स"
    override val profileGuestEmailHint = "Gmail जोड़ने के लिए Google से लॉग इन करें"
    override val profileGuestSyncHint = "अपनी प्रोफ़ाइल व DP ऑनलाइन सेव करने और पार्टनर से सिंक करने के लिए नीचे Google से लॉग इन करें।"
    override val backCd = "वापस जाएँ"
    override val settingsRowPersonalTitle = "व्यक्तिगत जानकारी / प्रोफ़ाइल"
    override val settingsRowPersonalSubtitle = "फोटो, नाम, उम्र और जेंडर"
    override val settingsRowRemindersTitle = "रिमाइंडर और टाइमर"
    override val settingsRowRemindersSubtitleOff = "रिमाइंडर बंद हैं"
    override val settingsRowRemindersSubtitleOn: (Int) -> String = { count -> "रोज़ाना $count रिमाइंडर चालू" }
    override val settingsRowAccountTitle = "अकाउंट"
    override val settingsRowAccountSubtitleSignedIn = "Google से जुड़ा हुआ"
    override val settingsRowAccountSubtitleGuest = "लोकल मोड • सिंक के लिए साइन इन करें"
    override val settingsGuestDisplayName = "अतिथि यूज़र"
    override val themeSectionTitle = "थीम और अपीयरेंस"
    override val themeSectionSubtitle = "अपनी पसंद के रंग, पोस्टर और ग्लास लुक चुनें"
    override val themePaletteLabel = "रंग थीम (एक्सेंट कलर)"
    override val paletteForestGreen = "फ़ॉरेस्ट ग्रीन"
    override val paletteSunsetOrange = "सनसेट ऑरेंज"
    override val paletteOceanBlue = "ओशन ब्लू"
    override val paletteRoyalPurple = "रॉयल पर्पल"
    override val paletteRosePink = "रोज़ पिंक"
    override val paletteClassicDark = "क्लासिक डार्क"
    override val themeModeLabel = "डिस्प्ले मोड"
    override val modeSystem = "सिस्टम"
    override val modeLight = "लाइट"
    override val modeDark = "डार्क"
    override val frostedGlassTitle = "फ्रॉस्टेड ग्लास इफेक्ट"
    override val frostedGlassSubtitle = "कार्ड, हेडर और नेव बार पर हल्का पारदर्शी क्रिस्टल ग्लास लुक"
    override val posterSectionLabel = "पोस्टर / बैकग्राउंड थीम (वैकल्पिक)"
    override val posterNone = "कोई नहीं"
    override val posterMorningMist = "मॉर्निंग मिस्ट"
    override val posterGoldenSunset = "गोल्डन सनसेट"
    override val posterOceanHorizon = "ओशन व्यू"
    override val posterAuroraNight = "ऑरोरा"
    override val posterBlossomRose = "ब्लॉसम"
    override val posterCustom = "मेरी फोटो"
    override val posterUploadBtn = "गैलरी से पोस्टर चुनें"
    override val posterChangeBtn = "पोस्टर बदलें"
    override val posterRemoveBtn = "पोस्टर हटाएँ"
    override val posterProcessing = "पोस्टर तैयार हो रहा है..."
    override val posterError = "पोस्टर लोड नहीं हो सका। दूसरी फोटो चुनें।"
    override val posterDimSliderLabel: (Int) -> String = { pct -> "बैकग्राउंड डिम / कंट्रास्ट: $pct%" }
    override val resetThemeBtn = "डिफ़ॉल्ट थीम पर रीसेट करें"
    override val snackThemeReset = "डिफ़ॉल्ट थीम वापस सेट हो गई!"
    override val autoReminderTitle = "ऑटोमैटिक रिमाइंडर"
    override val autoReminderSubtitle = "अधूरे टास्क रहने पर चुने हुए हर समय पर रोज़ाना सूचना भेजें"
    override val reminderTimeTitle = "रिमाइंडर समय (एक से ज़्यादा जोड़ें)"
    override val reminderTimesHint = "जैसे दोपहर 12:00 और शाम 4:00 — हर चुने गए समय पर बार-बार रिमाइंडर मिलेगा।"
    override val reminderActiveTimesLabel: (Int) -> String = { count -> "सेव किए गए समय ($count)" }
    override val reminderPresetsLabel = "जल्दी चुनें / हटाएँ"
    override val reminderAddCustomBtn = "कस्टम समय जोड़ें"
    override val reminderTimePickerTitle = "नया रिमाइंडर समय चुनें"
    override val reminderConfirmAdd = "जोड़ें"
    override val reminderRemoveTimeCd = "रिमाइंडर समय हटाएँ"
    override val reminderMinOneWarning = "कम से कम 1 रिमाइंडर समय रखें या स्विच बंद करें।"
    override val reminderMaxLimitWarning = "अधिकतम 12 रिमाइंडर समय जोड़े जा सकते हैं।"
    override val reminderAlreadyAdded = "यह समय पहले से जुड़ा हुआ है।"
    override val reminderTimeSlots = listOf(
        9 to "सुबह 9:00",
        12 to "दोपहर 12:00",
        16 to "शाम 4:00",
        20 to "रात 8:00",
    )
    override val signOutBtn = "लॉग आउट करें"
    override val snackTaskAdded = "टास्क जुड़ गया!"
    override val snackTaskCompleted = "बढ़िया! टास्क पूरा हुआ।"
    override val snackTaskMissed = "छूट गया चिह्नित किया गया।"
    override val snackTaskMissedWithReason = "छूट गया और कारण सेव किया गया।"
    override val missedReasonDialogTitle = "यह टास्क क्यों छूटा?"
    override val missedReasonDialogSubtitle: (String) -> String = { title -> "वैकल्पिक — कारण चुनने से AI बेहतर सुझाव दे पाता है: \"$title\"" }
    override val missedReasonPresets = listOf(
        "व्यस्त / समय नहीं मिला",
        "थकान / कम ऊर्जा",
        "भूल गया",
        "सेहत / तबीयत ठीक नहीं",
        "मूड / टालमटोल",
        "अचानक कोई काम आ गया",
    )
    override val missedReasonCustomLabel = "अपना कारण लिखें (वैकल्पिक)"
    override val missedReasonCustomPlaceholder = "अपना कारण लिखें..."
    override val missedReasonSkipBtn = "छोड़ें"
    override val missedReasonSaveBtn = "सेव करें"
    override val missedReasonTagPrefix = "कारण:"
    override val topMissedReasonsTitle = "टास्क छूटने के प्रमुख कारण"
    override val topMissedReasonsSubtitle = "पिछले 21 दिनों का विश्लेषण"
    override val topMissedReasonsEmpty = "जब भी आप कोई टास्क 'छूट गया' चिह्नित करें और कारण चुनें, वह यहाँ दिखेगा।"
    override val recentMissedHistoryTitle = "हाल के छूटे हुए टास्क"
    override val missedCountTimes: (Int) -> String = { count -> "$count बार" }
    override val snackTaskAccepted = "टास्क स्वीकार होकर लिस्ट में जुड़ गया।"
    override val snackTaskDeclined = "पार्टनर टास्क अस्वीकार किया गया।"
    override val snackTaskDeleted = "टास्क हटा दिया गया।"
    override val snackPartnerLinked: (String) -> String = { name -> "$name से सफलतापूर्वक जुड़ गए!" }
    override val snackPartnerUnlinked = "पार्टनर कनेक्शन हटा दिया गया।"
    override val snackTaskSent = "टास्क भेजा गया! पार्टनर को नोटिफिकेशन मिलेगा।"
    override val snackReminderSet: (Int, Int) -> String = { h, m -> String.format("दैनिक रिमाइंडर %02d:%02d बजे सेट हुआ।", h, m) }
    override val snackRemindersUpdated: (Int) -> String = { count -> "रोज़ाना $count रिमाइंडर समय सेट हो गए!" }
    override val snackReminderOff = "रिमाइंडर बंद कर दिया गया।"
    override val snackNameUpdated = "नाम अपडेट हो गया।"
    override val snackAiReady = "AI स्मार्ट सुझाव तैयार हैं!"
    override val snackCodeCopied = "इनवाइट कोड कॉपी हो गया!"
    override val snackLanguageChanged = "भाषा हिन्दी सेट हो गई!"
    override val errAiNeedTasks = "सुझाव के लिए पहले कम से कम 1 टास्क जोड़ें और ट्रैक करें।"
    override val errNeedPartnerFirst = "पहले पार्टनर को इनवाइट कोड से लिंक करें।"
    override val continueGuestBtn = "बिना लॉग इन के जारी रखें (ऑफ़लाइन)"
    override val guestModeBadge = "लोकल मोड • डेटा इस फ़ोन पर सेव है"
    override val guestCloudOnlyError = "यह सुविधा (AI सुझाव और पार्टनर सिंक) केवल क्लाउड लॉगिन के साथ उपलब्ध है।"
    override val guestAiNoticeTitle = "AI सुझाव ऑफ़लाइन मोड में उपलब्ध नहीं हैं"
    override val guestAiNoticeSubtitle = "टास्क, वर्कआउट, स्टडी, 21-दिन प्रोग्रेस और रिमाइंडर सामान्य रूप से काम कर रहे हैं। AI सुझाव के लिए Firebase सेटअप और Google लॉगिन आवश्यक है।"
    override val guestPartnerNoticeTitle = "पार्टनर सिंक ऑफ़लाइन मोड में बंद है"
    override val guestPartnerNoticeSubtitle = "क्लाउड कॉन्फ़िगरेशन या लॉगिन न होने के कारण आप अभी लोकल मोड में हैं। आपके सभी टास्क सुरक्षित रूप से इसी फ़ोन पर सेव रहते हैं।"
    override val guestExitToSignInBtn = "लॉगिन स्क्रीन पर जाएँ"
    override val guestConfigUnavailableNote = "Firebase / Google Sign-In कॉन्फ़िगर नहीं है — ऐप ऑफ़लाइन मोड में चल रहा है।"
    override val guestSettingsSignInTitle = "क्लाउड बैकअप व सिंक चालू करें"
    override val guestSettingsSignInSubtitle = "Google से लॉग इन करके अपने टास्क, 21-दिन प्रोग्रेस, पार्टनर सिंक और AI सुझाव ऑनलाइन सेव करें।"
    override val guestAiUnlockedNote = "लॉग इन करते ही AI स्मार्ट सुझाव अनलॉक हो जाएँगे।"
    override val guestPartnerUnlockedNote = "लॉग इन करते ही रियल-टाइम पार्टनर सिंक और यूनिक इनवाइट कोड चालू हो जाएँगे।"
    override val cdLoginHero = "संकल्प दैनिक टास्क ट्रैकर इलस्ट्रेशन"
    override val cdPartnerSync = "पार्टनर सिंक इलस्ट्रेशन"
    override val cdAppLogo = "संकल्प ऐप लोगो"
    override val updateDialogTitle = "नया अपडेट उपलब्ध है"
    override val updateDialogForceTitle = "अपडेट ज़रूरी है"
    override val updateVersionBadge = { name: String -> "वर्ज़न $name" }
    override val updateCurrentVersionMeta = { current: String -> "मौजूदा: v$current" }
    override val updateDefaultMessage = "संकल्प का नया वर्ज़न नए सुधारों और बग फिक्स के साथ तैयार है।"
    override val updateNowBtn = "अभी अपडेट करें"
    override val updateLaterBtn = "बाद में"
    override val cdUpdateIcon = "ऐप अपडेट आइकन"
    override val visibilityLabel = "टास्क दृश्यता (Visibility)"
    override val visibilityPrivate = "प्राइवेट"
    override val visibilityShare = "शेयर"
    override val visibilityInvite = "इनवाइट"
    override val visibilityPrivateHint = "सिर्फ आपको ही दिखाई देगा।"
    override val visibilityShareHint = "जुड़े पार्टनर देख व रिमाइंडर भेज सकते हैं (उनकी लिस्ट में नहीं जुड़ेगा)।"
    override val visibilityInviteHint = "पार्टनर को यही टास्क साथ करने के लिए आमंत्रित करें।"
    override val scheduleLabel = "शेड्यूल"
    override val scheduleToday = "आज"
    override val scheduleTomorrow = "कल"
    override val scheduleEveryday = "रोज़ाना"
    override val invitePartnerPickerLabel = "पार्टनर चुनें"
    override val inviteNoLinkedPartnerHint = "जॉइंट टास्क इनवाइट भेजने के लिए पहले पार्टनर टैब में पार्टनर लिंक करें।"
    override val invitePickPartnerError = "कृपया इनवाइट करने के लिए एक पार्टनर चुनें।"
    override val incomingTaskInvitesHeader: (Int) -> String = { count -> "टास्क इनवाइट ($count)" }
    override val incomingTaskInviteTitle: (String) -> String = { name -> "$name ने आपको यह टास्क साथ करने का न्योता दिया" }
    override val jointTaskBadge: (String) -> String = { name -> "$name के साथ" }
    override val jointStatusYou = "आप"
    override val jointStatusWaiting = "बाकी"
    override val snackInviteSent = "टास्क इनवाइट भेज दिया गया! पार्टनर की पुष्टि का इंतज़ार है।"
    override val snackInviteAccepted = "जॉइंट टास्क स्वीकार होकर आपकी लिस्ट में जुड़ गया!"
    override val snackInviteDeclined = "टास्क इनवाइट अस्वीकार कर दिया गया।"
    override val snackInviteAcceptedBy: (String) -> String = { name -> "$name ने आपका टास्क इनवाइट स्वीकार कर लिया!" }
    override val cdVisibilityPrivate = "प्राइवेट टास्क"
    override val cdVisibilityShare = "पार्टनर के साथ शेयर किया गया"
    override val cdVisibilityInvite = "जॉइंट टास्क इनवाइट"
    override val cdJointTask = "जॉइंट टास्क"
    override val linkGmailBtn = "Google से जुड़ें / Gmail लिंक करें"
    override val linkGmailCompactHint = "साइन आउट किए बिना आपके लोकल टास्क सुरक्षित रूप से सिंक होंगे।"
    override val snackLocalTasksSynced: (Int) -> String = { count ->
        "$count लोकल टास्क आपके Gmail अकाउंट में सिंक हो गए!"
    }
    override val avatarPickerTitle = "या कार्टून अवतार चुनें"
    override val avatarChooseGalleryBtn = "गैलरी से चुनें"
    override val avatarMaleGroupLabel = "मेल"
    override val avatarFemaleGroupLabel = "फ़ीमेल"
    override val avatarDefaultBadge = "वैकल्पिक • बदलने के लिए टैप करें"
    override val profileUsernameLabel = "यूज़रनेम"
    override val accountSwitchOfflineNote = "ऑफ़लाइन / गेस्ट मोड चालू है"
    // Connection Roles, Upgrade Requests & Role Codes
    override val roleFriend = "फ़्रेंड"
    override val rolePartner = "पार्टनर"
    override val roleFriendDesc = "शेयर टास्क, टास्क इनवाइट व रिमाइंडर (चैट नहीं)"
    override val rolePartnerDesc = "पूरा एक्सेस: शेयर, इनवाइट, रिमाइंडर व चैट"
    override val roleCodesTitle = "आपके 2 रोल इनवाइट कोड"
    override val roleCodesSubtitle = "सही कोड शेयर करें — कोई भी कनेक्शन या अपग्रेड आपकी मंजूरी के बिना लागू नहीं होगा।"
    override val roleFriendCodeLabel = "फ़्रेंड कोड"
    override val rolePartnerCodeLabel = "पार्टनर कोड"
    override val roleCodeShareMessage: (String, String) -> String = { role, code ->
        "संकल्प ऐप पर मुझसे $role के रूप में जुड़ें! इनवाइट कोड: $code"
    }
    override val roleUpgradeBtn: (String) -> String = { role -> "$role अपग्रेड अनुरोध" }
    override val roleUpgradePendingBadge: (String) -> String = { role -> "$role बाकी" }
    override val roleConnectRequestSent: (String, String) -> String = { name, role ->
        "$name को $role अनुरोध भेजा गया! स्वीकृति का इंतज़ार है।"
    }
    override val roleUpgradeRequestSent: (String, String) -> String = { name, role ->
        "$name को $role अपग्रेड अनुरोध भेजा गया!"
    }
    override val roleRequestAccepted: (String, String) -> String = { name, role ->
        "$name अब आपके $role के रूप में जुड़ गए!"
    }
    override val roleRequestDeclined = "अनुरोध अस्वीकार किया गया। पुराना रोल सुरक्षित है।"
    override val roleIncomingConnectTitle: (String, String) -> String = { name, role ->
        "$name आपसे $role के रूप में जुड़ना चाहते हैं"
    }
    override val roleIncomingUpgradeTitle: (String, String, String) -> String = { name, from, to ->
        "$name ने अपग्रेड अनुरोध भेजा: $from → $to"
    }
    override val roleIncomingAcceptedNotice: (String, String) -> String = { name, role ->
        "$name ने आपका $role अनुरोध स्वीकार कर लिया!"
    }
    override val roleViewOnlyFriendNote = "फ़्रेंड एक्सेस: शेयर टास्क, जॉइंट इनवाइट व रिमाइंडर। चैट के लिए पार्टनर अपग्रेड अनुरोध भेजें।"
    override val roleFullPartnerNote = "पूरा पार्टनर एक्सेस सक्रिय है (1-टू-1 चैट सहित)।"
    override val roleSendRequestBtn = "अनुरोध भेजें"
    override val roleCodeRotated: (String, String) -> String = { role, code ->
        "नया $role कोड तैयार: $code"
    }
    override val roleConnectionsHeader: (Int) -> String = { count -> "कनेक्शन ($count)" }
    override val roleEnterCodeSubtitle = "अनुरोध भेजने के लिए फ़्रेंड या पार्टनर कोड डालें। सामने वाला 'स्वीकार करें' दबाने पर ही जुड़ेगा।"
    override val roleFriendHintShort = "चैट नहीं"
    // Notification Center (Header Bell Icon)
    override val notificationsTitle = "नोटिफ़िकेशन"
    override val notificationsMarkAllRead = "सभी पढ़ा हुआ चिह्नित करें"
    override val notificationsEmptyTitle = "सब अपडेटेड है!"
    override val notificationsEmptySubtitle = "कनेक्शन अनुरोध, टास्क इनवाइट और बाकी रिमाइंडर यहाँ दिखेंगे।"
    override val notificationsSectionRequests: (Int) -> String = { count -> "कनेक्शन व रोल अनुरोध ($count)" }
    override val notificationsSectionInvites: (Int) -> String = { count -> "जॉइंट टास्क इनवाइट ($count)" }
    override val notificationsSectionReminders: (Int) -> String = { count -> "टास्क रिमाइंडर ($count)" }
    override val notificationReminderText: (String) -> String = { title ->
        "रिमाइंडर: आपका टास्क '$title' अभी बाकी है!"
    }
    override val cdNotificationsBell = "नोटिफ़िकेशन"
    override val snackAllNotificationsRead = "सभी नोटिफ़िकेशन पढ़े हुए चिह्नित किए गए।"
    // Granular Per-Task Recipient Selection
    override val shareRecipientsLabel = "चुनें कि यह टास्क किसे दिखे"
    override val inviteRecipientsLabel = "इनवाइट के लिए फ़्रेंड / पार्टनर चुनें"
    override val recipientSelectAll = "सभी"
    override val recipientClear = "साफ़ करें"
    override val recipientNoConnectionsHint = "टास्क शेयर करने के लिए पहले पार्टनर टैब में किसी से जुड़ें।"
    override val recipientSelectedCount: (Int) -> String = { count -> "$count चुने गए" }
    override val recipientPickOneShareError = "शेयर करने के लिए कम से कम एक व्यक्ति चुनें या प्राइवेट रखें।"
    override val recipientPickOneInviteError = "इनवाइट करने के लिए कम से कम एक फ़्रेंड या पार्टनर चुनें।"
    // 1-to-1 Partner Chat, Themes, Disappearing Messages & Screenshot Alert
    override val openChatBtn = "चैट"
    override val chatSubtitleOnline = "प्राइवेट पार्टनर चैट"
    override val chatInputPlaceholder = "मैसेज लिखें..."
    override val chatSendCd = "मैसेज भेजें"
    override val chatMenuCd = "चैट सेटिंग्स"
    override val chatThemeCd = "चैट थीम"
    override val chatEmptyTitle: (String) -> String = { name -> "$name से बातचीत शुरू करें" }
    override val chatEmptySubtitle = "लिक्विड ग्लास थीम और डिसअपीयरिंग मोड के साथ सुरक्षित प्राइवेट चैट।"
    override val chatQuickPrompts = listOf("आज का टारगेट पूरा करें!", "रिमाइंडर: समय पर करें", "बहुत अच्छा कर रहे हो!", "वर्कआउट के लिए तैयार?")
    override val chatThemePickerTitle = "चैट थीम"
    override val chatThemePickerSubtitle = "दोनों पार्टनर के लिए तुरंत सिंक होती है"
    override val chatThemeGreenGlass = "डिफ़ॉल्ट ग्रीन ग्लास"
    override val chatThemeOceanBlue = "ओशन ब्लू"
    override val chatThemeMidnightPurple = "मिडनाइट पर्पल"
    override val chatThemeWarmAmber = "वॉर्म एम्बर"
    override val chatThemeStealthDark = "स्टेल्थ मैट डार्क"
    override val chatDisappearingTitle = "डिसअपीयरिंग मैसेज"
    override val chatDisappearingSubtitle = "चुनें कि नए मैसेज कितनी देर दिखें"
    override val chatModeOffTitle = "ऑफ़ (मैसेज सुरक्षित रखें)"
    override val chatModeOffDesc = "मैसेज सामान्य रूप से सेव रहते हैं।"
    override val chatMode24hTitle = "24 घंटे"
    override val chatMode24hDesc = "मैसेज भेजने के 24 घंटे बाद अपने आप हट जाते हैं।"
    override val chatModeVanishTitle = "ऑटो / वैनिश मोड"
    override val chatModeVanishDesc = "मैसेज पढ़ने के बाद चैट बंद करते ही गायब हो जाते हैं।"
    override val chatModeOffBadge = "ऑफ़"
    override val chatMode24hBadge = "24घं"
    override val chatModeVanishBadge = "वैनिश"
    override val chatNoticeModeOff = "डिसअपीयरिंग मैसेज बंद किए गए"
    override val chatNoticeMode24h = "डिसअपीयरिंग मैसेज 24 घंटे पर सेट किए गए"
    override val chatNoticeModeVanish = "वैनिश मोड चालू — पढ़ने के बाद मैसेज हट जाएंगे"
    override val chatScreenshotAlertText: (String) -> String = { name ->
        "$name ने स्क्रीनशॉट लिया हो सकता है।"
    }
    override val chatScreenshotToast = "स्क्रीनशॉट का पता चला — चैट में अलर्ट भेजा गया।"
    override val chatBlockScreenshotsTitle = "स्क्रीनशॉट ब्लॉक करें"
    override val chatBlockScreenshotsSubtitle = "इस चैट पर स्क्रीनशॉट व स्क्रीन रिकॉर्डिंग रोकें (FLAG_SECURE)"
    override val chatBlockScreenshotsOnToast = "इस चैट में स्क्रीनशॉट ब्लॉक किए गए।"
    override val chatBlockScreenshotsOffToast = "स्क्रीनशॉट की अनुमति फिर से दी गई।"
    override val chatVanishExitNote = "चैट बंद करने पर पढ़े गए वैनिश मैसेज हट जाएंगे।"
    override val chatSeenLabel = "देखा गया"
    override val chatMessageSentError = "मैसेज भेजा नहीं जा सका। कनेक्शन जांचें।"
    // Task form, Yesterday/Today summary, Profile analysis cards, Reminders manager, Partner detail
    override val yesterdayEmptyMessage = "क्षमा करें, आपने कल कोई टास्क नहीं जोड़ा था।"
    override val summaryTotalTasks = "कुल टास्क"
    override val summaryCompleted = "पूरे हुए"
    override val summaryPending = "बाकी"
    override val summaryMissed = "छूटे हुए"
    override val schedulePickDate = "तारीख चुनें"
    override val scheduleCustomDateLabel: (String) -> String = { date -> "तारीख: $date" }
    override val taskReminderToggleTitle = "रिमाइंडर"
    override val taskAlarmToggleTitle = "अलार्म"
    override val taskReminderTimesLabel = "रिमाइंडर समय"
    override val taskAddReminderTimeBtn = "समय जोड़ें"
    override val taskRepeatCountLabel = "दोहराव संख्या"
    override val taskRepeatCountValue: (Int) -> String = { count -> if (count == 1) "1 बार" else "$count बार" }
    override val taskTargetTimeMinutesLabel = "टारगेट समय (मिनटों में)"
    override val taskTargetTimePlaceholder = "जैसे 30"
    override val profileHistoryCardTitle = "हिस्ट्री और विश्लेषण"
    override val profileHistoryCardSubtitle = "21-दिन हीटमैप, पूरा प्रतिशत और छूटे कारण"
    override val profileAiCardTitle = "AI सारांश और सुझाव"
    override val profileAiCardSubtitle = "स्मार्ट विश्लेषण, ताकत और उपयोगी टिप्स"
    override val activeTaskRemindersTitle = "सक्रिय टास्क रिमाइंडर और अलार्म"
    override val activeTaskRemindersEmpty = "अभी किसी टास्क पर रिमाइंडर या अलार्म सेट नहीं है।"
    override val reminderSkipTodayBtn = "स्किप"
    override val reminderSkippedTodayBadge = "आज स्किप"
    override val reminderPausedBadge = "रुका हुआ"
    override val reminderDeleteCd = "रिमाइंडर हटाएं"
    override val reminderResumedSnack = "रिमाइंडर चालू किया गया।"
    override val reminderPausedSnack = "रिमाइंडर रोका गया।"
    override val reminderSkippedTodaySnack = "आज के लिए रिमाइंडर स्किप किया गया।"
    override val reminderDeletedSnack = "टास्क से रिमाइंडर हटा दिया गया।"
    override val reminderUpdateFailedSnack = "रिमाइंडर अपडेट नहीं हो सका।"
    override val partnerListTitle = "आपका सर्कल"
    override val partnerListEmptyHint = "फ़्रेंड या पार्टनर कोड दर्ज करके ऊपर से जुड़ें।"
    override val partnerDetailSharedTasksTitle = "शेयर किए गए टास्क"
    override val partnerDetailNoSharedTasks = "इस दिन के लिए कोई टास्क शेयर नहीं है।"
    override val cdBack = "वापस"
    override val taskRepeatBadge: (Int) -> String = { count -> "${count}x" }
    override val taskMultipleTimesCount: (Int) -> String = { count -> "$count बार" }
    override val addNewFriendOrPartnerTitle = "नया फ़्रेंड या पार्टनर जोड़ें"
    override val addNewFriendOrPartnerSubtitle = "अपना इनवाइट कोड देखने या किसी से जुड़ने के लिए नीचे एक रोल चुनें।"
    override val friendInviteCodeTitle = "फ़्रेंड इनवाइट कोड"
    override val partnerInviteCodeTitle = "पार्टनर इनवाइट कोड"
    override val enterFriendCodeTitle = "फ़्रेंड कोड दर्ज करें"
    override val connectBtn = "कनेक्ट करें"
    override val partnerTabNew = "नया"
    override val partnerTabCircle = "आपका सर्कल"
    override val themeTextColorLabel = "टेक्स्ट का रंग"
    override val textColorAuto = "ऑटो"
    override val textColorWhite = "सफ़ेद"
    override val textColorCream = "क्रीम"
    override val textColorMint = "मिंट"
    override val textColorBlue = "नीला"
    override val textColorLavender = "लैवेंडर"
    override val textColorGold = "सुनहरा"
    override val textColorRose = "गुलाबी"
    override val textColorCharcoal = "गहरा"
    override val acceptChooseTabTitle = "यह टास्क किस टैब में जोड़ें?"
    override val acceptChooseTabSubtitle: (String) -> String = { title -> "\"$title\" के लिए एक टैब चुनें" }
    override val taskAddedToTabToast: (String) -> String = { tab -> "टास्क $tab में जोड़ा गया" }
    override val taskActionCompleteLabel = "पूरा"
    override val taskActionMissedLabel = "छूटा"
    override val taskActionReminderLabel = "रिमाइंडर"
    override val taskActionDeleteLabel = "हटाएं"
    override val deleteTaskConfirmTitle = "टास्क हटाएं?"
    override val deleteTaskConfirmMessage: (String) -> String = { title -> "क्या आप \"$title\" को सूची से हटाना चाहते हैं?" }
    override val reminderTimeUpdatedSnack: (String) -> String = { time -> "रिमाइंडर $time पर सेट हुआ" }
    override val setTaskReminderTitle = "रिमाइंडर समय चुनें"
    override val perTabPastelTitle = "टैब-वार पेस्टल रंग"
    override val perTabPastelSubtitle = "हर टैब के लिए हल्का नीला, मिंट, पीच और लैवेंडर"
    override val cdCustomizeTabTheme: (String) -> String = { tab -> "$tab थीम बदलें" }
    override val customizeTabThemeTitle: (String) -> String = { tab -> "$tab थीम कस्टमाइज़ करें" }
    override val customizeTabThemeSubtitle = "सिर्फ़ इसी टैब के लिए सेव होगा — बाकी टैब नहीं बदलेंगे।"
    override val tabThemeLightPastelsLabel = "हल्के पेस्टल रंग"
    override val tabThemeDarkThemesLabel = "डार्क थीम"
    override val tabThemeResetBtn = "डिफ़ॉल्ट करें"
    override val tabThemeDoneBtn = "हो गया"
    override val tabThemeDefaultBadge = "डिफ़ॉल्ट"
    override val tabThemeSavedToast: (String) -> String = { tab -> "$tab की थीम सेव हो गई!" }
    override val tabThemeResetToast: (String) -> String = { tab -> "$tab की थीम डिफ़ॉल्ट हो गई।" }
    override val tabPresetSky = "नीला"
    override val tabPresetMint = "मिंट"
    override val tabPresetPeach = "पीच"
    override val tabPresetLavender = "लैवेंडर"
    override val tabPresetRose = "गुलाबी"
    override val tabPresetCream = "क्रीम"
    override val tabPresetAqua = "एक्वा"
    override val tabPresetDarkEmerald = "एमरल्ड"
    override val tabPresetDarkMidnight = "मिडनाइट"
    override val tabPresetDarkPlum = "प्लम"
    override val tabPresetDarkSunset = "सनसेट"
    override val tabPresetDarkSlate = "स्लेट"
    override val celebrationTaskMessages = listOf(
        "शानदार! टास्क पूरा हुआ! \uD83C\uDF89",
        "बहुत बढ़िया! ऐसे ही लगे रहो! \uD83C\uDF8A",
        "कमाल कर दिया! \u2728",
        "वाह! एक कदम और आगे! \uD83C\uDF89",
    )
    override val celebrationAllDoneToday = "आज के सभी टास्क पूरे हुए! \uD83C\uDFC6\uD83C\uDF89"
    override val celebrationAllDoneTab: (String) -> String = { tab -> "$tab के सभी टास्क पूरे! \uD83C\uDFC6\uD83C\uDF89" }
    override val profileAppearanceTitle = "अपीयरेंस (मोड)"
    override val profileAppearanceDarkSubtitle = "डार्क मोड (डिफ़ॉल्ट) • फ्रॉस्टेड ग्लास टिंट्स"
    override val profileAppearanceLightSubtitle = "लाइट मोड • हल्के पेस्टल रंग"
    override val taskDonePillLabel = "पूरा \u2713"
}
