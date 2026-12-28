package com.junkfood.seal.util

import android.content.res.Resources
import android.text.TextUtils
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.core.os.ConfigurationCompat
import androidx.core.os.LocaleListCompat
import com.junkfood.seal.R
import java.util.Locale

// Do not modify existing integer IDs for backward compatibility with older MMKV preferences.
private const val SIMPLIFIED_CHINESE = 1
private const val ENGLISH = 2
private const val CZECH = 3
private const val FRENCH = 4
private const val GERMAN = 5
private const val NORWEGIAN_BOKMAL = 6
private const val DANISH = 7
private const val SPANISH = 8
private const val TURKISH = 9
private const val UKRAINIAN = 10
private const val RUSSIAN = 11
private const val ARABIC = 12
private const val PERSIAN = 13
private const val INDONESIAN = 14
private const val FILIPINO = 15
private const val ITALIAN = 16
private const val DUTCH = 17
private const val PORTUGUESE_BRAZIL = 18
private const val JAPANESE = 19
private const val POLISH = 20
private const val HUNGARIAN = 21
private const val MALAY = 22
private const val TRADITIONAL_CHINESE = 23
private const val VIETNAMESE = 24
private const val BELARUSIAN = 25
private const val CROATIAN = 26
private const val BASQUE = 27
private const val HINDI = 28
private const val MALAYALAM = 29
private const val SINHALA = 30
private const val SERBIAN = 31
private const val AZERBAIJANI = 32
private const val NORWEGIAN_NYNORSK = 33
private const val PUNJABI = 34
private const val TAMIL = 35
private const val KOREAN = 36
private const val SWEDISH = 37
private const val PORTUGUESE_PORTUGAL = 38
private const val CATALAN = 39
private const val HEBREW = 40
private const val PORTUGUESE = 41
private const val THAI = 42
private const val BENGALI = 43
private const val KHMER = 44
private const val KANNADA = 45
private const val GREEK = 46
private const val MONGOLIAN = 47
private const val ARABIC_SAUDI = 48
private const val KURDISH_SORANI = 49
private const val GALICIAN = 50
private const val KABYLE = 51
private const val KURDISH_KURMANJI = 52
private const val LITHUANIAN = 53
private const val LATVIAN = 54
private const val MARATHI = 55
private const val ODIA = 56
private const val ROMANIAN = 57
private const val SLOVAK = 58
private const val SLOVENIAN = 59
private const val URDU = 60
private const val UZBEK = 61
private const val YIDDISH = 62

/**
 * Every built-in translated resource locale shipped inside `app/src/main/res/values-*`.
 */
val LocaleLanguageCodeMap: Map<Locale, Int> =
    linkedMapOf(
        Locale.forLanguageTag("ar") to ARABIC,
        Locale.forLanguageTag("ar-SA") to ARABIC_SAUDI,
        Locale.forLanguageTag("az") to AZERBAIJANI,
        Locale.forLanguageTag("eu") to BASQUE,
        Locale.forLanguageTag("be") to BELARUSIAN,
        Locale.forLanguageTag("bn") to BENGALI,
        Locale.forLanguageTag("ca") to CATALAN,
        Locale.forLanguageTag("zh-Hans") to SIMPLIFIED_CHINESE,
        Locale.forLanguageTag("zh-Hant") to TRADITIONAL_CHINESE,
        Locale.forLanguageTag("hr") to CROATIAN,
        Locale.forLanguageTag("cs") to CZECH,
        Locale.forLanguageTag("da") to DANISH,
        Locale.forLanguageTag("nl") to DUTCH,
        Locale.forLanguageTag("en-US") to ENGLISH,
        Locale.forLanguageTag("fil") to FILIPINO,
        Locale.forLanguageTag("fr") to FRENCH,
        Locale.forLanguageTag("gl") to GALICIAN,
        Locale.forLanguageTag("de") to GERMAN,
        Locale.forLanguageTag("el") to GREEK,
        Locale.forLanguageTag("he") to HEBREW,
        Locale.forLanguageTag("hi") to HINDI,
        Locale.forLanguageTag("hu") to HUNGARIAN,
        Locale.forLanguageTag("id") to INDONESIAN,
        Locale.forLanguageTag("it") to ITALIAN,
        Locale.forLanguageTag("ja") to JAPANESE,
        Locale.forLanguageTag("kab") to KABYLE,
        Locale.forLanguageTag("kn") to KANNADA,
        Locale.forLanguageTag("km") to KHMER,
        Locale.forLanguageTag("ko") to KOREAN,
        Locale.forLanguageTag("kmr") to KURDISH_KURMANJI,
        Locale.forLanguageTag("ckb") to KURDISH_SORANI,
        Locale.forLanguageTag("lv") to LATVIAN,
        Locale.forLanguageTag("lt") to LITHUANIAN,
        Locale.forLanguageTag("ms") to MALAY,
        Locale.forLanguageTag("ml") to MALAYALAM,
        Locale.forLanguageTag("mr") to MARATHI,
        Locale.forLanguageTag("mn") to MONGOLIAN,
        Locale.forLanguageTag("nb") to NORWEGIAN_BOKMAL,
        Locale.forLanguageTag("nn") to NORWEGIAN_NYNORSK,
        Locale.forLanguageTag("or") to ODIA,
        Locale.forLanguageTag("fa") to PERSIAN,
        Locale.forLanguageTag("pl") to POLISH,
        Locale.forLanguageTag("pt") to PORTUGUESE,
        Locale.forLanguageTag("pt-PT") to PORTUGUESE_PORTUGAL,
        Locale.forLanguageTag("pt-BR") to PORTUGUESE_BRAZIL,
        Locale.forLanguageTag("pa") to PUNJABI,
        Locale.forLanguageTag("ro") to ROMANIAN,
        Locale.forLanguageTag("ru") to RUSSIAN,
        Locale.forLanguageTag("sr") to SERBIAN,
        Locale.forLanguageTag("si") to SINHALA,
        Locale.forLanguageTag("sk") to SLOVAK,
        Locale.forLanguageTag("sl") to SLOVENIAN,
        Locale.forLanguageTag("es") to SPANISH,
        Locale.forLanguageTag("sv") to SWEDISH,
        Locale.forLanguageTag("ta") to TAMIL,
        Locale.forLanguageTag("th") to THAI,
        Locale.forLanguageTag("tr") to TURKISH,
        Locale.forLanguageTag("uk") to UKRAINIAN,
        Locale.forLanguageTag("ur") to URDU,
        Locale.forLanguageTag("uz") to UZBEK,
        Locale.forLanguageTag("vi") to VIETNAMESE,
        Locale.forLanguageTag("yi") to YIDDISH,
    )

val builtInTranslationLocales: List<Locale> =
    LocaleLanguageCodeMap.keys.sortedBy { it.getDisplayName(it).lowercase(Locale.ROOT) }

private val rtlLanguageCodes =
    setOf("ar", "ckb", "dv", "fa", "he", "iw", "ku", "ps", "sd", "ug", "ur", "yi", "ji")

/**
 * All unique world languages available on the device ICU/JVM locale registry,
 * sorted alphabetically by their native display name.
 */
val allWorldLocales: List<Locale> by lazy {
    val seenTags = mutableSetOf<String>()
    Locale.getAvailableLocales()
        .asSequence()
        .filter { it.language.isNotBlank() && it.language.length in 2..3 }
        .filter { !it.language.all(Char::isDigit) }
        .map { locale ->
            // Prefer language + script when distinct, otherwise keep clean language-only or language-country
            when {
                locale.script.isNotBlank() ->
                    Locale.forLanguageTag("${locale.language}-${locale.script}")
                locale.country.isNotBlank() && locale.language in setOf("zh", "pt", "en", "es", "ar") ->
                    Locale.forLanguageTag("${locale.language}-${locale.country}")
                else -> Locale.forLanguageTag(locale.language)
            }
        }
        .filter { candidate ->
            val tag = candidate.toLanguageTag()
            tag.isNotBlank() && tag != "und" && seenTags.add(tag.lowercase(Locale.ROOT))
        }
        .sortedBy { it.getDisplayName(it).lowercase(Locale.ROOT) }
        .toList()
}

private val builtInNormalizedKeys: Set<String> by lazy {
    LocaleLanguageCodeMap.keys.map { it.toLanguageTag().lowercase(Locale.ROOT) }.toSet()
}

fun Locale.isBuiltInTranslation(): Boolean =
    builtInNormalizedKeys.contains(toLanguageTag().lowercase(Locale.ROOT))

fun Locale.isRtlLocale(): Boolean {
    if (language.lowercase(Locale.ROOT) in rtlLanguageCodes) return true
    return TextUtils.getLayoutDirectionFromLocale(this) == View.LAYOUT_DIRECTION_RTL
}

fun getSystemDeviceLocales(): List<Locale> {
    val systemLocales = ConfigurationCompat.getLocales(Resources.getSystem().configuration)
    return buildList {
        for (index in 0 until systemLocales.size()) {
            systemLocales[index]?.let(::add)
        }
    }
}

fun getSystemDeviceLocale(): Locale = getSystemDeviceLocales().firstOrNull() ?: Locale.getDefault()

fun getPinnedAppLocale(): Locale? {
    val appLocales = AppCompatDelegate.getApplicationLocales()
    if (!appLocales.isEmpty) {
        return appLocales[0]
    }
    return PreferenceUtil.getLocaleFromPreference()
}

fun isFollowingSystemLanguage(): Boolean = AppCompatDelegate.getApplicationLocales().isEmpty

fun findBestMatchingBuiltInLocale(desiredLocales: List<Locale>): List<Locale> {
    val result = linkedSetOf<Locale>()
    val builtIn = LocaleLanguageCodeMap.keys
    desiredLocales.forEach { desired ->
        val exact =
            builtIn.firstOrNull {
                it.toLanguageTag().equals(desired.toLanguageTag(), ignoreCase = true)
            }
        val scriptMatch =
            builtIn.firstOrNull { LocaleListCompat.matchesLanguageAndScript(desired, it) }
        val langMatch =
            builtIn.firstOrNull {
                normalizeLegacyLanguageCode(it.language) ==
                    normalizeLegacyLanguageCode(desired.language)
            }
        listOfNotNull(exact, scriptMatch, langMatch).forEach { result.add(it) }
    }
    return result.toList()
}

fun Locale.matchesSameLanguage(other: Locale?): Boolean {
    if (other == null) return false
    val thisTag = toLanguageTag()
    val otherTag = other.toLanguageTag()
    if (thisTag.equals(otherTag, ignoreCase = true)) return true
    return false
}

private fun normalizeLegacyLanguageCode(code: String): String =
    when (code.lowercase(Locale.ROOT)) {
        "in" -> "id"
        "iw" -> "he"
        "ji" -> "yi"
        else -> code.lowercase(Locale.ROOT)
    }

fun Locale.toNativeDisplayName(): String =
    getDisplayName(this).replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(this) else it.toString()
    }

fun Locale.toLocalizedSubtitle(displayLocale: Locale = Locale.getDefault()): String {
    val localized = getDisplayName(displayLocale)
    val tag = toLanguageTag()
    return if (localized.equals(toNativeDisplayName(), ignoreCase = true)) {
        tag
    } else {
        "$localized • $tag"
    }
}

@Composable
fun Locale?.toDisplayName(): String =
    this?.toNativeDisplayName() ?: stringResource(id = R.string.follow_system)

@Composable
fun formatActiveLanguageLabel(): String {
    val pinned = getPinnedAppLocale()
    return if (isFollowingSystemLanguage() || pinned == null) {
        stringResource(
            id = R.string.follow_system_with_locale,
            getSystemDeviceLocale().toNativeDisplayName(),
        )
    } else {
        pinned.toNativeDisplayName()
    }
}

fun setLanguage(locale: Locale?) {
    val localeList =
        if (locale == null) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.create(locale)
        }
    AppCompatDelegate.setApplicationLocales(localeList)
}
