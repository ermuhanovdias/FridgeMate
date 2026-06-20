package com.fridgemate.app.data

data class UserProfile(
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val status: String = "Кулинар",
    val notificationsEnabled: Boolean = true,
    val languageCode: String = "ru",
    val privacyLevel: String = PRIVACY_STANDARD
) {
    val languageLabel: String
        get() = when (languageCode) {
            "kk" -> "Қазақша"
            "en" -> "English"
            else -> "Русский"
        }

    val privacyLabel: String
        get() = when (privacyLevel) {
            PRIVACY_STRICT -> "Строгая"
            else -> "Стандартная"
        }

    companion object {
        const val PRIVACY_STANDARD = "standard"
        const val PRIVACY_STRICT = "strict"
    }
}
