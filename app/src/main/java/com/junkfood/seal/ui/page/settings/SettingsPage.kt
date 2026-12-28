package com.junkfood.seal.ui.page.settings

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.EnergySavingsLeaf
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.SettingsApplications
import androidx.compose.material.icons.rounded.SignalCellular4Bar
import androidx.compose.material.icons.rounded.SignalWifi4Bar
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material.icons.rounded.ViewComfy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.junkfood.seal.App
import com.junkfood.seal.R
import com.junkfood.seal.ui.common.Route
import com.junkfood.seal.ui.component.BackButton
import com.junkfood.seal.ui.component.PreferencesHintCard
import com.junkfood.seal.ui.component.SettingItem
import com.junkfood.seal.util.EXTRACT_AUDIO
import com.junkfood.seal.util.PreferenceUtil.getBoolean
import com.junkfood.seal.util.formatActiveLanguageLabel

private data class SettingsEntry(
    val key: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String,
    val keywords: String = "",
)

@SuppressLint("BatteryLife")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPage(onNavigateBack: () -> Unit, onNavigateTo: (String) -> Unit) {
    val context = LocalContext.current
    val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    var showBatteryHint by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                !pm.isIgnoringBatteryOptimizations(context.packageName)
            } else {
                false
            }
        )
    }
    val intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        } else {
            Intent()
        }
    val isActivityAvailable: Boolean =
        if (Build.VERSION.SDK_INT < 23) false
        else if (Build.VERSION.SDK_INT < 33)
            context.packageManager
                .queryIntentActivities(intent, PackageManager.MATCH_ALL)
                .isNotEmpty()
        else
            context.packageManager
                .queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_SYSTEM_ONLY.toLong()),
                )
                .isNotEmpty()

    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                showBatteryHint = !pm.isIgnoringBatteryOptimizations(context.packageName)
            }
        }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var searchQuery by remember { mutableStateOf("") }

    val activeLanguageLabel = formatActiveLanguageLabel()
    val isAudioMode = EXTRACT_AUDIO.getBoolean()
    val isMetered = App.connectivityManager.isActiveNetworkMetered

    val allEntries =
        listOf(
            SettingsEntry(
                key = "language",
                title = stringResource(id = R.string.language),
                description = activeLanguageLabel,
                icon = Icons.Rounded.Language,
                route = Route.LANGUAGES,
                keywords = "language locale rtl arabic english translate لغة اللغات تلقائي",
            ),
            SettingsEntry(
                key = "general",
                title = stringResource(id = R.string.general_settings),
                description = stringResource(id = R.string.general_settings_desc),
                icon = Icons.Rounded.SettingsApplications,
                route = Route.GENERAL_DOWNLOAD_PREFERENCES,
                keywords = "general yt-dlp notification playlist عام إشعارات",
            ),
            SettingsEntry(
                key = "directory",
                title = stringResource(id = R.string.download_directory),
                description = stringResource(id = R.string.download_directory_desc),
                icon = Icons.Rounded.Folder,
                route = Route.DOWNLOAD_DIRECTORY,
                keywords = "folder path sdcard directory مجلد مسار تخزين",
            ),
            SettingsEntry(
                key = "format",
                title = stringResource(id = R.string.format),
                description = stringResource(id = R.string.format_settings_desc),
                icon = if (isAudioMode) Icons.Rounded.AudioFile else Icons.Rounded.VideoFile,
                route = Route.DOWNLOAD_FORMAT,
                keywords = "format video audio mp3 mp4 quality subtitle صيغة جودة صوت فيديو ترجمة",
            ),
            SettingsEntry(
                key = "network",
                title = stringResource(id = R.string.network),
                description = stringResource(id = R.string.network_settings_desc),
                icon =
                    if (isMetered) Icons.Rounded.SignalCellular4Bar
                    else Icons.Rounded.SignalWifi4Bar,
                route = Route.NETWORK_PREFERENCES,
                keywords = "network proxy cookie aria2 cellular rate limit شبكة بروكسي كوكيز سرعة",
            ),
            SettingsEntry(
                key = "command",
                title = stringResource(id = R.string.custom_command),
                description = stringResource(id = R.string.custom_command_desc),
                icon = Icons.Rounded.Terminal,
                route = Route.TEMPLATE,
                keywords = "command template terminal yt-dlp أمر أوامر قوالب",
            ),
            SettingsEntry(
                key = "appearance",
                title = stringResource(id = R.string.look_and_feel),
                description = stringResource(id = R.string.display_settings),
                icon = Icons.Rounded.Palette,
                route = Route.APPEARANCE,
                keywords = "theme dark mode color palette dynamic مظهر ثيم داكن ألوان",
            ),
            SettingsEntry(
                key = "interaction",
                title = stringResource(id = R.string.interface_and_interaction),
                description = stringResource(id = R.string.settings_before_download),
                icon = Icons.Rounded.ViewComfy,
                route = Route.INTERACTION,
                keywords = "interface interaction dialog configure واجهة تفاعل",
            ),
            SettingsEntry(
                key = "troubleshooting",
                title = stringResource(R.string.trouble_shooting),
                description = stringResource(R.string.trouble_shooting_desc),
                icon = Icons.Rounded.BugReport,
                route = Route.TROUBLESHOOTING,
                keywords = "troubleshoot update bug error أخطاء تحديث مشاكل",
            ),
            SettingsEntry(
                key = "about",
                title = stringResource(id = R.string.about),
                description = stringResource(id = R.string.copyright_notice),
                icon = Icons.Rounded.Info,
                route = Route.ABOUT,
                keywords = "about version credits copyright digital team حول حقوق إصدار ديجيتال تيم",
            ),
        )

    val filteredEntries =
        remember(searchQuery, allEntries) {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) allEntries
            else
                allEntries.filter {
                    it.title.lowercase().contains(q) ||
                        it.description.lowercase().contains(q) ||
                        it.keywords.lowercase().contains(q)
                }
        }

    val typography = MaterialTheme.typography

    Scaffold(
        modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            val overrideTypography =
                remember(typography) { typography.copy(headlineMedium = typography.displaySmall) }

            MaterialTheme(typography = overrideTypography) {
                LargeTopAppBar(
                    title = { Text(text = stringResource(id = R.string.settings)) },
                    navigationIcon = { BackButton(onNavigateBack) },
                    scrollBehavior = scrollBehavior,
                    expandedHeight = TopAppBarDefaults.LargeAppBarExpandedHeight + 24.dp,
                )
            }
        },
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding =
                PaddingValues(
                    top = paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding() + 24.dp,
                ),
        ) {
            item(key = "settings_search") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier =
                        Modifier.fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("settings_search_input"),
                    placeholder = { Text(stringResource(R.string.search_settings)) },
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

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && searchQuery.isBlank()) {
                item(key = "battery_hint") {
                    AnimatedVisibility(
                        visible = showBatteryHint && isActivityAvailable,
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        PreferencesHintCard(
                            title = stringResource(R.string.battery_configuration),
                            icon = Icons.Rounded.EnergySavingsLeaf,
                            description = stringResource(R.string.battery_configuration_desc),
                        ) {
                            launcher.launch(intent)
                            showBatteryHint =
                                !pm.isIgnoringBatteryOptimizations(context.packageName)
                        }
                    }
                }
            }

            if (filteredEntries.isEmpty()) {
                item(key = "empty_settings") {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(36.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(48.dp),
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.no_matching_settings),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(items = filteredEntries, key = { it.key }) { entry ->
                    SettingItem(
                        title = entry.title,
                        description = entry.description,
                        icon = entry.icon,
                    ) {
                        onNavigateTo(entry.route)
                    }
                }
            }
        }
    }
}
