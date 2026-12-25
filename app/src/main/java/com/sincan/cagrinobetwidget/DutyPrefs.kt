package com.sincan.cagrinobetwidget

import android.content.Context
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object DutyPrefs {
    private const val PREF_NAME = "cagri_duty_prefs"
    private const val KEY_DISPLAY_TEXT = "display_text"
    private const val KEY_CACHED_DATE = "cached_date"
    private const val KEY_LAST_UPDATED = "last_updated"
    private const val KEY_DOCTOR_NAME = "doctor_name"

    private val TURKEY_ZONE: ZoneId = ZoneId.of("Europe/Istanbul")
    private val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun saveResult(context: Context, text: String) {
        val today = LocalDate.now(TURKEY_ZONE).toString()
        val nowTime = LocalTime.now(TURKEY_ZONE).format(TIME_FORMATTER)
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DISPLAY_TEXT, text)
            .putString(KEY_CACHED_DATE, today)
            .putString(KEY_LAST_UPDATED, nowTime)
            .apply()
    }

    fun getDisplayText(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val cachedDate = prefs.getString(KEY_CACHED_DATE, null)
        val today = LocalDate.now(TURKEY_ZONE).toString()
        return if (cachedDate == today) {
            prefs.getString(KEY_DISPLAY_TEXT, null) ?: "Yükleniyor..."
        } else {
            "Güncelleniyor..."
        }
    }

    fun getLastUpdated(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LAST_UPDATED, "Henüz güncellenmedi") ?: "Henüz güncellenmedi"
    }

    fun getDoctorName(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_DOCTOR_NAME, ScheduleParser.DEFAULT_DOCTOR_NAME)
            ?: ScheduleParser.DEFAULT_DOCTOR_NAME
    }

    fun setDoctorName(context: Context, name: String) {
        val clean = name.trim().ifEmpty { ScheduleParser.DEFAULT_DOCTOR_NAME }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_DOCTOR_NAME, clean)
            .apply()
    }
}
