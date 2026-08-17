package com.example.translatorappproject.utils.manager

import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.os.LocaleListCompat
import com.example.translatorappproject.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.util.Locale

object LocaleManager {
    private val languages = listOf(
        LanguageItem("fr", R.string.language_french, R.drawable.img_flag_fr),
        LanguageItem("en-US", R.string.language_english, R.drawable.img_flag_en),
        LanguageItem("hi", R.string.language_marathi, R.drawable.img_flag_mr),
        LanguageItem("es", R.string.language_spanish, R.drawable.img_flag_es),
        LanguageItem("zh", R.string.language_chinese, R.drawable.img_flag_zh),
        LanguageItem("pt-PT", R.string.language_portuguese_pt, R.drawable.img_flag_pt_pt),
        LanguageItem("ru", R.string.language_russian, R.drawable.img_flag_ru),
        LanguageItem("in", R.string.language_indonesian, R.drawable.img_flag_id),
        LanguageItem("en-PH", R.string.language_filipino, R.drawable.img_flag_fil),
        LanguageItem("bn", R.string.language_bengali, R.drawable.img_flag_bn),
        LanguageItem("pt-BR", R.string.language_portuguese_br, R.drawable.img_flag_pt_br),
        LanguageItem("af", R.string.language_afrikaans, R.drawable.img_flag_af),
        LanguageItem("de", R.string.language_german, R.drawable.img_flag_de),
        LanguageItem("en-CA", R.string.language_english_ca, R.drawable.img_flag_en_ca),
        LanguageItem("en-GB", R.string.language_english_gb, R.drawable.img_flag_en_gb),
        LanguageItem("ko", R.string.language_korean, R.drawable.img_flag_ko),
        LanguageItem("nl", R.string.language_dutch, R.drawable.img_flag_nl)
    )

    private val _currentLocaleCode = MutableStateFlow(Language.DEFAULT_LANGUAGE_CODE)
    val currentLocaleCode: StateFlow<String> = _currentLocaleCode.asStateFlow()

    /**
     * Initialize LocaleManager with saved language code from DataStore
     * Should be called once during app startup (e.g., in SplashViewModel)
     */
    fun init(languageCode: String) {
        if (languageCode.isBlank()) return
        applyLocale(languageCode)
    }

    /**
     * Update locale and apply changes
     */
    fun updateLocale(languageCode: String) {
        if (languageCode.isBlank()) return
        applyLocale(languageCode)
    }

    private fun applyLocale(languageCode: String) {
        _currentLocaleCode.value = languageCode
        Locale.setDefault(Locale.forLanguageTag(toPlatformLanguageTag(languageCode)))
        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(toPlatformLanguageTag(languageCode))
        )
    }

    private fun isRtlLanguage(languageCode: String): Boolean {
        return when (languageCode) {
            "ar" -> true // Arabic
            else -> false
        }
    }
    fun setAppLocaleLegacy(languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)
    }

    fun getLayoutDirection(languageCode: String): LayoutDirection {
        return if (isRtlLanguage(languageCode)) {
            LayoutDirection.Rtl
        } else {
            LayoutDirection.Ltr
        }
    }

    fun getCurrentLayoutDirection(): LayoutDirection {
        return getLayoutDirection(_currentLocaleCode.value)
    }

    fun getAllLanguages(): List<LanguageItem> = languages

    fun getCurrentLanguageFlow(): Flow<LanguageItem> {
        return _currentLocaleCode
            .map { code ->
                languages.find { it.code.equals(code, ignoreCase = true) } ?: languages.first() // fallback
            }
    }

    private fun toPlatformLanguageTag(languageCode: String): String {
        return when (languageCode) {
            "in" -> "id"
            else -> languageCode
        }
    }

}

/**
 * CompositionLocal wrapper that applies the correct layout direction based on the current locale
 */
@Composable
fun LocaleAwareComposable(
    content: @Composable () -> Unit
) {
    val localeCode by LocaleManager.currentLocaleCode.collectAsState()
    val layoutDirection = LocaleManager.getLayoutDirection(localeCode)

    val locale = remember(localeCode) { Locale.forLanguageTag(localeCode) }

    val baseConfig = LocalConfiguration.current
    val context = LocalContext.current

    val newConfig = remember(localeCode) {
        Configuration(baseConfig).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }

    val localizedContext = remember(localeCode) {
        context.createConfigurationContext(newConfig)
    }

    CompositionLocalProvider(
        LocalResources provides localizedContext.resources,
        LocalLayoutDirection provides layoutDirection
    ) {
        content()
    }
}

@Immutable
data class LanguageItem(
    val code: String,
    val nameResId: Int,
    val flagResId: Int
)

object Language {
    const val DEFAULT_LANGUAGE_CODE = "en-US"
}
