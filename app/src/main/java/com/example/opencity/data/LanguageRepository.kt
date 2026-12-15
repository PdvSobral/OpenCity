package com.example.opencity.data

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.opencity.R
import com.example.opencity.models.AppLanguage
import kotlin.text.startsWith

interface LanguageRepositoryInterface {
    fun getLanguages(): List<AppLanguage>
    fun setAppLanguage(newLang: AppLanguage)
    fun getAppLanguage(): AppLanguage?
}
class LanguageRepository : LanguageRepositoryInterface {
    private val languagesList: List<AppLanguage> = listOf(
        AppLanguage(R.string.language_system_default, null, null),
        AppLanguage(R.string.language_english, R.drawable.flag_en, "en"),
        AppLanguage(R.string.language_portuguese, R.drawable.flag_pt_pt, "pt-PT"),
    )

    override fun getLanguages(): List<AppLanguage> { return languagesList }

    override fun setAppLanguage(newLang: AppLanguage) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(newLang.tag.orEmpty()))
    }

    override fun getAppLanguage(): AppLanguage? {
        // Retrieve the currently configured app locale.
        // If no app-specific locale is set, LocaleListCompat.get(0) returns null,
        // so we safely fall back to a default (e.g., "en").
        val currentLocaleTag = AppCompatDelegate.getApplicationLocales().get(0)?.toLanguageTag()
        // Compare to options. if not found, fallback to first, which should be system default.
        return languagesList.firstOrNull { option ->
            val languageCode = option.tag
            if (currentLocaleTag.isNullOrBlank()) { languageCode == null }
            else {
                languageCode != null && (
                    currentLocaleTag.equals(languageCode, ignoreCase = true) ||
                    currentLocaleTag.startsWith("$languageCode-", ignoreCase = true) ||
                    languageCode.startsWith("$currentLocaleTag-", ignoreCase = true)
                )
            }
        } ?: languagesList.firstOrNull() // why does it repear? no idea, but works
    }
}
