package com.selim.marinelog.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class AppLanguageTest {

    @Test
    fun englishLocaleMapsToEnglish() {
        assertEquals(
            AppLanguage.ENGLISH,
            AppLanguage.fromLocale(Locale.ENGLISH)
        )
    }

    @Test
    fun arabicLocaleMapsToArabic() {
        assertEquals(
            AppLanguage.ARABIC,
            AppLanguage.fromLocale(Locale.forLanguageTag("ar"))
        )
    }

    @Test
    fun regionalArabicMapsToArabic() {
        assertEquals(
            AppLanguage.ARABIC,
            AppLanguage.fromLanguageTags("ar-EG")
        )
    }

    @Test
    fun unsupportedLanguageFallsBackToEnglish() {
        assertEquals(
            AppLanguage.ENGLISH,
            AppLanguage.fromLanguageTags("fr-FR")
        )
    }

    @Test
    fun emptyLanguageFallsBackToEnglish() {
        assertEquals(
            AppLanguage.ENGLISH,
            AppLanguage.fromLanguageTags("")
        )
    }

    @Test
    fun firstLanguageTagTakesPriority() {
        assertEquals(
            AppLanguage.ARABIC,
            AppLanguage.fromLanguageTags("ar,en")
        )
    }
}