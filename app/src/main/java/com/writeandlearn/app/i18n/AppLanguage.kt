package com.writeandlearn.app.i18n

import android.app.LocaleManager
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

/**
 * 应用支持的界面语言枚举：
 * - SYSTEM: 跟随系统（未命中 7 语时回退英文 en）
 * - 其余 7 种为内置完整本地化语种（所有语言 app_name 均为 Write & Learn）
 */
enum class AppLanguage(
    val prefTag: String,
    val bcp47Tag: String,
    val badgeText: String,
    val nativeName: String
) {
    SYSTEM("system", "", "", ""),
    ZH_CN("zh-CN", "zh-CN", "简", "简体中文"),
    ZH_TW("zh-TW", "zh-TW", "繁", "繁體中文"),
    EN("en", "en", "EN", "English"),
    FR("fr", "fr", "FR", "Français"),
    DE("de", "de", "DE", "Deutsch"),
    ES("es", "es", "ES", "Español"),
    HI("hi", "hi", "हिं", "हिन्दी");

    fun toJavaLocale(): Locale = when (this) {
        SYSTEM -> Locale.ENGLISH
        ZH_CN -> Locale.SIMPLIFIED_CHINESE
        ZH_TW -> Locale.TRADITIONAL_CHINESE
        EN -> Locale.ENGLISH
        FR -> Locale.FRENCH
        DE -> Locale.GERMAN
        ES -> Locale.forLanguageTag("es")
        HI -> Locale.forLanguageTag("hi")
    }

    companion object {
        val selectableLanguages: List<AppLanguage> = listOf(
            ZH_CN, ZH_TW, EN, FR, DE, ES, HI
        )

        fun fromPrefTag(tag: String?): AppLanguage =
            entries.firstOrNull { it.prefTag.equals(tag, ignoreCase = true) } ?: SYSTEM

        fun fromBcp47Tag(tag: String?): AppLanguage? {
            if (tag.isNullOrBlank()) return null
            val locale = Locale.forLanguageTag(tag)
            return matchSupportedLocale(locale)
        }

        /**
         * 将任意系统 Locale 映射到最匹配的受支持语言；未命中则默认回退 English
         */
        fun resolveFromLocale(locale: Locale?): AppLanguage =
            matchSupportedLocale(locale) ?: EN

        private fun matchSupportedLocale(locale: Locale?): AppLanguage? {
            if (locale == null) return null
            val lang = locale.language.lowercase(Locale.ROOT)
            val script = locale.script
            val country = locale.country.uppercase(Locale.ROOT)
            return when (lang) {
                "zh" -> if (script.equals("Hant", ignoreCase = true) || country in setOf("TW", "HK", "MO")) {
                    ZH_TW
                } else {
                    ZH_CN
                }
                "en" -> EN
                "fr" -> FR
                "de" -> DE
                "es" -> ES
                "hi" -> HI
                else -> null
            }
        }

        /**
         * 读取设备真实系统语言（不受 App 专属语言覆盖影响）
         */
        fun detectSystemLanguage(context: Context): AppLanguage {
            val systemLocale: Locale? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val lm = context.getSystemService(LocaleManager::class.java)
                val list = lm?.systemLocales
                if (list != null && !list.isEmpty) list.get(0) else null
            } else {
                val list = Resources.getSystem().configuration.locales
                if (!list.isEmpty) list.get(0) else null
            }
            return resolveFromLocale(systemLocale ?: Locale.getDefault())
        }

        /**
         * 计算实际生效的具体语言（SYSTEM 会解析为当前系统匹配到的 7 语之一，未命中回退 EN）
         */
        fun resolveEffective(selected: AppLanguage, context: Context): AppLanguage =
            if (selected == SYSTEM) detectSystemLanguage(context) else selected

        /**
         * Android 13+ (API 33+) 读取系统设置中配置的「应用专属语言」
         */
        fun readPlatformAppLanguage(context: Context): AppLanguage? {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
            val lm = context.getSystemService(LocaleManager::class.java) ?: return null
            val locales = lm.applicationLocales
            return if (locales.isEmpty) {
                SYSTEM
            } else {
                resolveFromLocale(locales.get(0))
            }
        }

        /**
         * Android 13+ (API 33+) 将 App 内选择的语言双向同步给系统 LocaleManager
         */
        fun applyPlatformAppLanguage(context: Context, language: AppLanguage) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
            val lm = context.getSystemService(LocaleManager::class.java) ?: return
            val targetLocales = if (language == SYSTEM) {
                LocaleList.getEmptyLocaleList()
            } else {
                LocaleList.forLanguageTags(language.bcp47Tag)
            }
            if (lm.applicationLocales != targetLocales) {
                lm.applicationLocales = targetLocales
            }
        }
    }
}

/**
 * 当前实际生效语言（永不为 SYSTEM），供任意深层 Compose 组件实时感知语种与印地语行高冗余
 */
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }

/**
 * 生成携带指定语言 Configuration 的 Context，同时保留原始 Activity ContextWrapper 链不断裂，
 * 避免文件选择器、弹窗或主题属性解析失败。
 */
fun createLocalizedConfigPair(baseContext: Context, language: AppLanguage): Pair<Context, Configuration> {
    val effectiveLocale = language.toJavaLocale()
    val config = Configuration(baseContext.resources.configuration).apply {
        setLocales(LocaleList(effectiveLocale))
        setLayoutDirection(effectiveLocale)
    }
    val resContext = baseContext.createConfigurationContext(config)
    val wrapped = LocalizedContextWrapper(baseContext, resContext)
    return wrapped to config
}

private class LocalizedContextWrapper(
    base: Context,
    private val localizedResContext: Context
) : ContextWrapper(base) {
    override fun getResources(): Resources = localizedResContext.resources
}
