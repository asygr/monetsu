package com.monetcarlos.monetsu.manager

import androidx.annotation.StringRes
import java.util.Locale

internal enum class ServiceSubjectGender(@StringRes val label: Int) {
    FEMALE(R.string.ms_gender_female),
    MALE(R.string.ms_gender_male),
    INTERSEX(R.string.ms_gender_intersex),
    OTHER(R.string.ms_gender_other),
    UNSET(R.string.ms_gender_unset);

    companion object {
        // The picker is localized; stored values and backup compatibility are unchanged.
        fun optionsFor(locale: Locale?): List<ServiceSubjectGender> {
            val simplified = locale != null && locale.language == "zh" && when (locale.script) {
                "Hans" -> true
                "Hant" -> false
                "" -> locale.country !in setOf("TW", "HK", "MO")
                else -> false
            }
            return if (simplified) listOf(FEMALE, MALE, UNSET) else entries
        }
    }
}
