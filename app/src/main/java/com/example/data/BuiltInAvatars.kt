package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

data class BuiltInAvatar(
    val key: String,
    @DrawableRes val drawableRes: Int,
    val gender: UserGender,
    val labelEn: String,
    val labelHi: String,
)

/**
 * Built-in lightweight cartoon vector avatars stored inside the existing `photoBase64`
 * field using a compact sentinel prefix (`"avatar:<id>"`).
 * This avoids extra Firestore schema changes while automatically syncing to partners.
 */
object BuiltInAvatars {
    const val PREFIX = "avatar:"

    val maleAvatars: List<BuiltInAvatar> = listOf(
        BuiltInAvatar(
            key = "avatar:male_1",
            drawableRes = R.drawable.ic_avatar_male_1,
            gender = UserGender.MALE,
            labelEn = "Emerald Hoodie",
            labelHi = "एमरल्ड हुडी",
        ),
        BuiltInAvatar(
            key = "avatar:male_2",
            drawableRes = R.drawable.ic_avatar_male_2,
            gender = UserGender.MALE,
            labelEn = "Classic Glasses",
            labelHi = "क्लासिक चश्मा",
        ),
        BuiltInAvatar(
            key = "avatar:male_3",
            drawableRes = R.drawable.ic_avatar_male_3,
            gender = UserGender.MALE,
            labelEn = "Sporty Cap",
            labelHi = "स्पोर्टी कैप",
        ),
    )

    val femaleAvatars: List<BuiltInAvatar> = listOf(
        BuiltInAvatar(
            key = "avatar:female_1",
            drawableRes = R.drawable.ic_avatar_female_1,
            gender = UserGender.FEMALE,
            labelEn = "Sage Bob",
            labelHi = "सेज बॉब",
        ),
        BuiltInAvatar(
            key = "avatar:female_2",
            drawableRes = R.drawable.ic_avatar_female_2,
            gender = UserGender.FEMALE,
            labelEn = "Round Glasses",
            labelHi = "गोल चश्मा",
        ),
        BuiltInAvatar(
            key = "avatar:female_3",
            drawableRes = R.drawable.ic_avatar_female_3,
            gender = UserGender.FEMALE,
            labelEn = "Cozy Scarf",
            labelHi = "कोज़ी स्कार्फ़",
        ),
    )

    val all: List<BuiltInAvatar> = maleAvatars + femaleAvatars

    fun isBuiltInAvatar(raw: String?): Boolean =
        !raw.isNullOrBlank() && raw.startsWith(PREFIX)

    @DrawableRes
    fun drawableFor(raw: String?): Int? {
        if (!isBuiltInAvatar(raw)) return null
        return all.firstOrNull { it.key == raw }?.drawableRes
    }
}
