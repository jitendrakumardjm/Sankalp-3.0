package com.example.data

/**
 * Fast, zero-lag keyword matcher mapping task titles (English, Hindi/Hinglish & Devanagari)
 * to crisp, relevant emojis for the task card avatar badge.
 */
object TaskIconMatcher {
    private data class IconRule(
        val emoji: String,
        val keywords: List<String>,
    )

    private val rules = listOf(
        // Water / Hydration
        IconRule(
            emoji = "\uD83D\uDCA7", // 💧
            keywords = listOf(
                "water", "pani", "paani", "hydrate", "hydration", "glass", "drink water",
                "bottle", "litre", "liter", "पानी", "जल", "हाइड्रेट",
            ),
        ),
        // Study / Reading / Exam
        IconRule(
            emoji = "\uD83D\uDCDA", // 📚
            keywords = listOf(
                "study", "padhai", "padhna", "book", "chapter", "notes", "revision", "revise",
                "exam", "pyq", "mcq", "test", "mock", "homework", "assignment", "lecture",
                "class", "course", "read", "reading", "math", "science", "gk", "history",
                "polity", "geography", "physics", "chemistry", "coding", "practice", "quiz",
                "पढ़ाई", "पढ़ना", "किताब", "नोट्स", "रिवीज़न", "परीक्षा", "टेस्ट", "अध्याय",
            ),
        ),
        // Running / Walking / Cardio
        IconRule(
            emoji = "\uD83C\uDFC3", // 🏃
            keywords = listOf(
                "run", "running", "jog", "jogging", "walk", "walking", "steps", "cardio",
                "sprint", "marathon", "daud", "daudna", "chalo", "tahalna", "morning walk",
                "evening walk", "दौड़", "वॉक", "टहलना", "कदम",
            ),
        ),
        // Yoga / Stretching / Meditation
        IconRule(
            emoji = "\uD83E\uDDD8", // 🧘
            keywords = listOf(
                "yoga", "stretch", "stretching", "meditat", "pranayam", "breathing",
                "surya namaskar", "dhyan", "mindful", "योग", "ध्यान", "प्राणायाम",
            ),
        ),
        // Workout / Gym / Fitness
        IconRule(
            emoji = "\uD83D\uDCAA", // 💪
            keywords = listOf(
                "workout", "gym", "exercise", "pushup", "push-up", "pullup", "squat",
                "dumbbell", "weight", "lift", "lifting", "fitness", "abs", "core",
                "plank", "bicep", "chest", "leg day", "training", "strength", "kasrat",
                "vyayam", "वर्कआउट", "जिम", "कसरत", "व्यायाम", "पुशअप",
            ),
        ),
        // Tea / Coffee / Milk
        IconRule(
            emoji = "\u2615", // ☕
            keywords = listOf(
                "chai", "tea", "coffee", "milk", "doodh", "dudh", "green tea", "shake",
                "protein", "juice", "drink", "चाय", "कॉफी", "दूध", "जूस",
            ),
        ),
        // Food / Meals / Fruits
        IconRule(
            emoji = "\uD83C\uDF7D\uFE0F", // 🍽️
            keywords = listOf(
                "khana", "food", "meal", "lunch", "dinner", "breakfast", "nashta", "tiffin",
                "eat", "cook", "cooking", "roti", "dal", "rice", "chawal", "fruit", "fruits",
                "salad", "diet", "snack", "medicine", "tablet", "dawai", "vitamin",
                "खाना", "नाश्ता", "भोजन", "फल", "दवा", "दवाई",
            ),
        ),
        // Alarm / Wake up
        IconRule(
            emoji = "\u23F0", // ⏰
            keywords = listOf(
                "wake up", "wakeup", "uthna", "subah uthna", "alarm", "early", "morning routine",
                "उठना", "अलार्म",
            ),
        ),
        // Sleep / Rest / Nap
        IconRule(
            emoji = "\uD83D\uDE34", // 😴
            keywords = listOf(
                "sona", "sleep", "rest", "nap", "bedtime", "bed", "so jana", "aram", "aaram",
                "सोना", "आराम", "नींद",
            ),
        ),
        // Phone Call / Talk
        IconRule(
            emoji = "\uD83D\uDCDE", // 📞
            keywords = listOf(
                "call", "phone", "baat", "dial", "ring", "mummy", "papa", "mom", "dad",
                "कॉल", "फ़ोन", "फोन", "बात",
            ),
        ),
        // Message / Chat / Meet / Friend / Partner
        IconRule(
            emoji = "\uD83D\uDCAC", // 💬
            keywords = listOf(
                "message", "msg", "reply", "chat", "text", "meet", "meeting", "friend",
                "partner", "dost", "whatsapp", "talk", "मैसेज", "चैट", "मिलना", "दोस्त",
            ),
        ),
        // Email / Mail
        IconRule(
            emoji = "\uD83D\uDCE7", // 📧
            keywords = listOf(
                "email", "e-mail", "mail", "gmail", "inbox", "ईमेल", "मेल",
            ),
        ),
        // Work / Duty / Office / Report / Transport
        IconRule(
            emoji = "\uD83D\uDCBC", // 💼
            keywords = listOf(
                "report", "duty", "shift", "office", "work", "cctv", "bus", "train",
                "ticket", "project", "deadline", "client", "boss", "salary", "bill", "bank",
                "pay", "payment", "form", "submit", "upload", "kaam", "ऑफिस", "ड्यूटी",
                "शिफ्ट", "रिपोर्ट", "काम", "बिल",
            ),
        ),
        // Shopping / Market
        IconRule(
            emoji = "\uD83D\uDED2", // 🛒
            keywords = listOf(
                "market", "bajar", "bazaar", "buy", "purchase", "sabzi", "vegetable",
                "grocery", "shop", "shopping", "order", "amazon", "flipkart", "khareed",
                "kharid", "बाज़ार", "बाजार", "सब्जी", "सब्ज़ी", "खरीदना", "सामान", "ऑर्डर",
            ),
        ),
        // Cleaning / Home Chores
        IconRule(
            emoji = "\uD83E\uDDF9", // 🧹
            keywords = listOf(
                "saaf", "safai", "clean", "cleaning", "room", "ghar", "house", "wash",
                "laundry", "kapde", "bartan", "jhadoo", "pocha", "dust", "organize",
                "tidy", "साफ", "सफाई", "सफ़ाई", "कमरा", "घर", "धोना", "कपड़े", "बर्तन",
            ),
        ),
    )

    /**
     * Returns a specific keyword-matched emoji, or null if no specific keyword matched.
     */
    fun matchSpecific(title: String): String? {
        val text = title.trim().lowercase()
        if (text.isEmpty()) return null
        for (rule in rules) {
            if (rule.keywords.any { kw ->
                    if (kw.contains(' ') || kw.any { it.code > 127 }) {
                        text.contains(kw)
                    } else {
                        Regex("\\b${Regex.escape(kw)}\\w*").containsMatchIn(text) ||
                            text == kw
                    }
                }
            ) {
                return rule.emoji
            }
        }
        return null
    }

    /**
     * Always returns an emoji: specific keyword match first, then clean category/tab fallback:
     * General -> ✅, Study -> 📖, Workout -> 🏋️, Partner -> 🤝.
     */
    fun match(
        title: String,
        category: TaskCategory,
        isPartnerContext: Boolean = false,
    ): String {
        matchSpecific(title)?.let { return it }
        if (isPartnerContext) return "\uD83E\uDD1D" // 🤝
        return when (category) {
            TaskCategory.GENERAL -> "\u2705" // ✅
            TaskCategory.STUDY -> "\uD83D\uDCD6" // 📖
            TaskCategory.WORKOUT -> "\uD83C\uDFCB\uFE0F" // 🏋️
        }
    }
}
