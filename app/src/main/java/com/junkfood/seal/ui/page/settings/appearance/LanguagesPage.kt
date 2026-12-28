package com.junkfood.seal.ui.page.settings.appearance

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SettingsSuggest
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.junkfood.seal.R
import com.junkfood.seal.ui.component.BackButton
import com.junkfood.seal.ui.component.PreferenceSubtitle
import com.junkfood.seal.ui.theme.SealTheme
import com.junkfood.seal.util.PreferenceUtil
import com.junkfood.seal.util.PreferenceUtil.updateString
import com.junkfood.seal.util.SUBTITLE_LANGUAGE
import com.junkfood.seal.util.ToastUtil
import com.junkfood.seal.util.allWorldLocales
import com.junkfood.seal.util.builtInTranslationLocales
import com.junkfood.seal.util.findBestMatchingBuiltInLocale
import com.junkfood.seal.util.getPinnedAppLocale
import com.junkfood.seal.util.getSystemDeviceLocale
import com.junkfood.seal.util.getSystemDeviceLocales
import com.junkfood.seal.util.isBuiltInTranslation
import com.junkfood.seal.util.isFollowingSystemLanguage
import com.junkfood.seal.util.isRtlLocale
import com.junkfood.seal.util.matchesSameLanguage
import com.junkfood.seal.util.setLanguage
import com.junkfood.seal.util.toLocalizedSubtitle
import com.junkfood.seal.util.toNativeDisplayName
import java.util.Locale

@Composable
fun LanguagePage(onNavigateBack: () -> Unit = {}) {
    val context = LocalContext.current
    val followSystem = isFollowingSystemLanguage()
    val pinnedLocale = getPinnedAppLocale()
    val systemLocales = remember { getSystemDeviceLocales() }
    val detectedDeviceLocale = remember(systemLocales) { getSystemDeviceLocale() }

    val intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Intent(Settings.ACTION_APP_LOCALE_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        } else {
            Intent()
        }

    val isSystemLocaleSettingsAvailable =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager
                .queryIntentActivities(intent, PackageManager.MATCH_ALL)
                .isNotEmpty()
        } else {
            false
        }

    val suggestedLocales = remember(systemLocales) { findBestMatchingBuiltInLocale(systemLocales) }

    val builtInOtherLocales =
        remember(suggestedLocales) {
            val suggestedTags =
                suggestedLocales.map { it.toLanguageTag().lowercase(Locale.ROOT) }.toSet()
            builtInTranslationLocales.filterNot {
                suggestedTags.contains(it.toLanguageTag().lowercase(Locale.ROOT))
            }
        }

    val extraWorldLocales =
        remember {
            allWorldLocales.filterNot { it.isBuiltInTranslation() }
        }

    LanguagePageImpl(
        onNavigateBack = onNavigateBack,
        followSystem = followSystem,
        detectedDeviceLocale = detectedDeviceLocale,
        selectedLocale = if (followSystem) null else pinnedLocale,
        suggestedLocales = suggestedLocales,
        builtInLocales = builtInOtherLocales,
        extraWorldLocales = extraWorldLocales,
        isSystemLocaleSettingsAvailable = isSystemLocaleSettingsAvailable,
        onNavigateToSystemLocaleSettings = {
            if (isSystemLocaleSettingsAvailable) {
                context.startActivity(intent)
            }
        },
        onSyncSubtitleLanguage = { locale ->
            val langCode = locale.language.ifBlank { "en" }
            SUBTITLE_LANGUAGE.updateString("$langCode.*,.*-orig")
            ToastUtil.makeToast(
                context.getString(R.string.subtitle_language_synced, locale.toNativeDisplayName())
            )
        },
        onLanguageSelected = { locale ->
            PreferenceUtil.saveLocalePreference(locale)
            setLanguage(locale)
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguagePageImpl(
    onNavigateBack: () -> Unit = {},
    followSystem: Boolean,
    detectedDeviceLocale: Locale,
    selectedLocale: Locale?,
    suggestedLocales: List<Locale>,
    builtInLocales: List<Locale>,
    extraWorldLocales: List<Locale>,
    isSystemLocaleSettingsAvailable: Boolean = false,
    onNavigateToSystemLocaleSettings: () -> Unit,
    onSyncSubtitleLanguage: (Locale) -> Unit,
    onLanguageSelected: (Locale?) -> Unit = {},
) {
    val scrollBehavior =
        TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
            rememberTopAppBarState(),
            canScroll = { true },
        )
    var searchQuery by remember { mutableStateOf("") }
    var showAllWorld by remember { mutableStateOf(false) }

    val displayLocale = remember(selectedLocale, detectedDeviceLocale) {
        selectedLocale ?: detectedDeviceLocale
    }

    fun matchesQuery(locale: Locale, query: String): Boolean {
        if (query.isBlank()) return true
        val q = query.trim().lowercase(Locale.ROOT)
        return locale.toNativeDisplayName().lowercase(Locale.ROOT).contains(q) ||
            locale.getDisplayName(displayLocale).lowercase(Locale.ROOT).contains(q) ||
            locale.getDisplayName(Locale.ENGLISH).lowercase(Locale.ROOT).contains(q) ||
            locale.toLanguageTag().lowercase(Locale.ROOT).contains(q) ||
            locale.language.lowercase(Locale.ROOT).contains(q)
    }

    val filteredSuggested =
        remember(searchQuery, suggestedLocales, displayLocale) {
            suggestedLocales.filter { matchesQuery(it, searchQuery) }
        }
    val filteredBuiltIn =
        remember(searchQuery, builtInLocales, displayLocale) {
            builtInLocales.filter { matchesQuery(it, searchQuery) }
        }
    val filteredWorld =
        remember(searchQuery, extraWorldLocales, displayLocale) {
            extraWorldLocales.filter { matchesQuery(it, searchQuery) }
        }

    val showExtraWorldList = showAllWorld || searchQuery.isNotBlank()
    val hasAnyResults =
        searchQuery.isBlank() ||
            filteredSuggested.isNotEmpty() ||
            filteredBuiltIn.isNotEmpty() ||
            filteredWorld.isNotEmpty()

    Scaffold(
        modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(text = stringResource(id = R.string.language)) },
                navigationIcon = { BackButton { onNavigateBack() } },
                scrollBehavior = scrollBehavior,
            )
        },
        content = { paddingValues ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding =
                    PaddingValues(
                        top = paddingValues.calculateTopPadding(),
                        bottom = paddingValues.calculateBottomPadding() + 24.dp,
                    ),
            ) {
                item(key = "auto_detect_card") {
                    AutoDetectLanguageCard(
                        detectedLocale = detectedDeviceLocale,
                        isSelected = followSystem,
                        onSelectAuto = { onLanguageSelected(null) },
                        onSyncSubtitle = { onSyncSubtitleLanguage(displayLocale) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }

                item(key = "search_bar") {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier =
                            Modifier.fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("language_search_input"),
                        placeholder = { Text(stringResource(R.string.search_languages)) },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        Icons.Outlined.Clear,
                                        contentDescription = stringResource(R.string.clear),
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                    )
                }

                if (!hasAnyResults) {
                    item(key = "empty_search") {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(36.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Outlined.Public,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(48.dp),
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.no_matching_languages),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                if (filteredSuggested.isNotEmpty()) {
                    item(key = "suggested_header") {
                        PreferenceSubtitle(text = stringResource(id = R.string.suggested))
                    }
                    items(
                        items = filteredSuggested,
                        key = { "sug_${it.toLanguageTag()}" },
                    ) { locale ->
                        WorldLanguageRow(
                            locale = locale,
                            displayLocale = displayLocale,
                            selected = !followSystem && locale.matchesSameLanguage(selectedLocale),
                            isBuiltIn = true,
                            onClick = { onLanguageSelected(locale) },
                        )
                    }
                }

                if (filteredBuiltIn.isNotEmpty()) {
                    item(key = "builtin_header") {
                        PreferenceSubtitle(
                            text =
                                stringResource(
                                    R.string.builtin_languages,
                                    filteredBuiltIn.size + filteredSuggested.size,
                                )
                        )
                    }
                    items(
                        items = filteredBuiltIn,
                        key = { "bi_${it.toLanguageTag()}" },
                    ) { locale ->
                        WorldLanguageRow(
                            locale = locale,
                            displayLocale = displayLocale,
                            selected = !followSystem && locale.matchesSameLanguage(selectedLocale),
                            isBuiltIn = true,
                            onClick = { onLanguageSelected(locale) },
                        )
                    }
                }

                if (filteredWorld.isNotEmpty()) {
                    item(key = "world_header") {
                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clickable { showAllWorld = !showAllWorld }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.world_languages, filteredWorld.size),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = { showAllWorld = !showAllWorld },
                                modifier = Modifier.testTag("toggle_world_languages_button"),
                            ) {
                                Text(
                                    text =
                                        stringResource(
                                            if (showExtraWorldList) R.string.hide_world_languages
                                            else R.string.show_world_languages
                                        )
                                )
                                Icon(
                                    imageVector =
                                        if (showExtraWorldList) Icons.Outlined.ExpandLess
                                        else Icons.Outlined.ExpandMore,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    if (showExtraWorldList) {
                        items(
                            items = filteredWorld,
                            key = { "world_${it.toLanguageTag()}" },
                        ) { locale ->
                            WorldLanguageRow(
                                locale = locale,
                                displayLocale = displayLocale,
                                selected =
                                    !followSystem && locale.matchesSameLanguage(selectedLocale),
                                isBuiltIn = false,
                                onClick = { onLanguageSelected(locale) },
                            )
                        }
                    }
                }

                if (isSystemLocaleSettingsAvailable) {
                    item(key = "system_locale_settings") {
                        HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
                        Surface(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .clickable(onClick = onNavigateToSystemLocaleSettings)
                                    .testTag("system_locale_settings_row")
                        ) {
                            Row(
                                modifier =
                                    Modifier.fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.system_settings),
                                        maxLines = 1,
                                        style =
                                            MaterialTheme.typography.titleLarge.copy(
                                                fontSize = 18.sp
                                            ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun AutoDetectLanguageCard(
    detectedLocale: Locale,
    isSelected: Boolean,
    onSelectAuto: () -> Unit,
    onSyncSubtitle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth().testTag("auto_detect_language_card"),
        shape = RoundedCornerShape(24.dp),
        color =
            if (isSelected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainerHigh,
        onClick = onSelectAuto,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    color =
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector =
                                if (isSelected) Icons.Outlined.CheckCircle
                                else Icons.Outlined.SettingsSuggest,
                            contentDescription = null,
                            tint =
                                if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.auto_detect_language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color =
                            if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text =
                            stringResource(
                                R.string.detected_device_language,
                                detectedLocale.toNativeDisplayName(),
                            ),
                        style = MaterialTheme.typography.bodyMedium,
                        color =
                            if (isSelected)
                                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                RadioButton(selected = isSelected, onClick = onSelectAuto)
            }
            Spacer(Modifier.height(10.dp))
            FilledTonalButton(
                onClick = onSyncSubtitle,
                modifier = Modifier.testTag("sync_subtitle_language_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Subtitles,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(text = stringResource(R.string.sync_subtitle_language))
            }
        }
    }
}

@Composable
private fun WorldLanguageRow(
    locale: Locale,
    displayLocale: Locale,
    selected: Boolean,
    isBuiltIn: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color =
            if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = locale.toNativeDisplayName(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = locale.toLocalizedSubtitle(displayLocale),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (locale.isRtlLocale()) {
                    LanguageBadge(
                        text = stringResource(R.string.rtl_badge),
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                }
                LanguageBadge(
                    text =
                        stringResource(
                            if (isBuiltIn) R.string.full_translation_badge
                            else R.string.locale_only_badge
                        ),
                    containerColor =
                        if (isBuiltIn) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor =
                        if (isBuiltIn) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun LanguageBadge(
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
) {
    Surface(shape = CircleShape, color = containerColor) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
        )
    }
}

@Preview
@Composable
private fun LanguagePagePreview() {
    var language by remember { mutableStateOf<Locale?>(null) }
    val en = Locale.forLanguageTag("en-US")
    val ar = Locale.forLanguageTag("ar")
    SealTheme {
        LanguagePageImpl(
            followSystem = language == null,
            detectedDeviceLocale = ar,
            selectedLocale = language,
            suggestedLocales = listOf(ar, en),
            builtInLocales = listOf(Locale.JAPANESE, Locale.FRENCH),
            extraWorldLocales = listOf(Locale.forLanguageTag("sw")),
            isSystemLocaleSettingsAvailable = true,
            onNavigateToSystemLocaleSettings = {},
            onSyncSubtitleLanguage = {},
        ) {
            language = it
        }
    }
}
