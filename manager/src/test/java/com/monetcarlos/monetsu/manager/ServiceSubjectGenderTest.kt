package com.monetcarlos.monetsu.manager

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class ServiceSubjectGenderTest {
    @Test fun simplifiedChineseShowsOnlyThreeChoices() {
        val expected = listOf(ServiceSubjectGender.FEMALE, ServiceSubjectGender.MALE, ServiceSubjectGender.UNSET)
        for (tag in listOf("zh-Hans", "zh-Hans-CN", "zh-CN", "zh-SG", "zh", "zh-Hans-TW")) {
            assertEquals(tag, expected, ServiceSubjectGender.optionsFor(Locale.forLanguageTag(tag)))
        }
    }

    @Test fun traditionalAndOtherLanguagesRetainAllExistingChoices() {
        for (tag in listOf("zh-Hant", "zh-Hant-CN", "zh-TW", "zh-HK", "zh-MO",
            "en", "bo", "tr", "ar", "id", "ru", "ja", "ko", "ug", "hi")) {
            assertEquals(tag, ServiceSubjectGender.entries, ServiceSubjectGender.optionsFor(Locale.forLanguageTag(tag)))
        }
        assertEquals(ServiceSubjectGender.entries, ServiceSubjectGender.optionsFor(null))
    }

    @Test fun previousStoredValuesStillResolve() {
        for (savedValue in listOf("INTERSEX", "OTHER")) {
            assertEquals(savedValue, ServiceSubjectGender.valueOf(savedValue).name)
        }
    }
}
