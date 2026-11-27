package com.selim.marinelog.ui.settings

import android.app.LocaleManager
import android.content.Context
import android.os.LocaleList
import java.util.Locale

enum class AppLanguage(val languageTag: String) {
    ENGLISH("en"),
    ARABIC("ar");

    companion object {

        fun fromLocale(locale: Locale?): AppLanguage =
            if (locale?.language == ARABIC.languageTag)
                ARABIC
            else
                ENGLISH

        fun fromLanguageTags(tags: String?): AppLanguage =
            fromLocale(
                tags?.split(',')
                    ?.firstOrNull()
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
                    ?.let(Locale::forLanguageTag)
            )
    }
}

fun Context.applyAppLanguage(language: AppLanguage) {
    val localeManager =
        getSystemService(LocaleManager::class.java) ?: return

    val requested =
        LocaleList.forLanguageTags(language.languageTag)

    if (localeManager.applicationLocales.toLanguageTags() !=
        requested.toLanguageTags()
    ) {
        localeManager.applicationLocales = requested
    }
}