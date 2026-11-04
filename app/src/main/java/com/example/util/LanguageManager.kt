package com.example.util

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppLanguage(val code: String, val label: String) {
    HINDI("hi", "हिन्दी"),
    ENGLISH("en", "English")
}

object LanguageManager {
    private const val PREF_NAME = "smart_bill_language_pref"
    private const val KEY_LANG = "selected_app_language"

    private val _currentLanguage = MutableStateFlow(AppLanguage.HINDI)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private var prefs: SharedPreferences? = null

    fun initialize(context: Context) {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs = sp
        val saved = sp.getString(KEY_LANG, AppLanguage.HINDI.code) ?: AppLanguage.HINDI.code
        _currentLanguage.value = if (saved == AppLanguage.ENGLISH.code) AppLanguage.ENGLISH else AppLanguage.HINDI
    }

    fun toggleLanguage() {
        val next = if (_currentLanguage.value == AppLanguage.HINDI) AppLanguage.ENGLISH else AppLanguage.HINDI
        setLanguage(next)
    }

    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
        prefs?.edit()?.putString(KEY_LANG, language.code)?.apply()
    }
}
