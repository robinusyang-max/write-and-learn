package com.writeandlearn.app

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.writeandlearn.app.i18n.AppLanguage
import com.writeandlearn.app.i18n.LocalAppLanguage
import com.writeandlearn.app.i18n.createLocalizedConfigPair
import com.writeandlearn.app.ui.AppTab
import com.writeandlearn.app.ui.MainViewModel
import com.writeandlearn.app.ui.components.AutoSizeSingleLineText
import com.writeandlearn.app.ui.components.ImportDeckDialog
import com.writeandlearn.app.ui.components.LanguagePickerDialog
import com.writeandlearn.app.ui.copybook.CopybookScreen
import com.writeandlearn.app.ui.dictation.DictationScreen
import com.writeandlearn.app.ui.home.DashboardScreen
import com.writeandlearn.app.ui.settings.SettingsScreen
import com.writeandlearn.app.ui.theme.WriteAndLearnTheme
import com.writeandlearn.app.ui.tracing.TracingScreen

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableFullImmersiveScreen()
        mainViewModel.syncPlatformAppLanguage(this)
        setContent {
            val selectedLanguage by mainViewModel.appLanguage.collectAsState()
            val systemLocaleRevision by mainViewModel.systemLocaleRevision.collectAsState()
            val effectiveLanguage = remember(selectedLanguage, systemLocaleRevision) {
                AppLanguage.resolveEffective(selectedLanguage, this@MainActivity)
            }
            val (localizedContext, localizedConfig) = remember(effectiveLanguage, systemLocaleRevision) {
                createLocalizedConfigPair(this@MainActivity, effectiveLanguage)
            }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedConfig,
                LocalAppLanguage provides effectiveLanguage
            ) {
                WriteAndLearnTheme {
                    WriteAndLearnApp(
                        onExitApp = { finishAffinity() },
                        viewModel = mainViewModel,
                        onSelectLanguage = { lang ->
                            mainViewModel.setAppLanguage(lang, this@MainActivity)
                        }
                    )
                }
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        mainViewModel.onSystemConfigurationChanged(this)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            enableFullImmersiveScreen()
        }
    }

    /**
     * 启动后完全占据整块屏幕，隐藏系统状态栏与安卓底部快捷导航键，防止竖屏手写时手掌误触退回主页
     */
    private fun enableFullImmersiveScreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
fun WriteAndLearnApp(
    onExitApp: () -> Unit,
    viewModel: MainViewModel,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val statusBanner by viewModel.statusBanner.collectAsState()
    val selectedLanguage by viewModel.appLanguage.collectAsState()
    val systemLocaleRevision by viewModel.systemLocaleRevision.collectAsState()
    val localizedContext = LocalContext.current
    val effectiveLanguage = LocalAppLanguage.current
    val resolvedSystemLanguage = remember(systemLocaleRevision) {
        AppLanguage.detectSystemLanguage(localizedContext)
    }

    var showImportDialog by remember { mutableStateOf(false) }
    var importDefaultCategory by remember { mutableStateOf("CUSTOM") }
    var showLanguageDialog by remember { mutableStateOf(false) }

    val openImport: (String) -> Unit = { category ->
        importDefaultCategory = category
        showImportDialog = true
    }

    val navItems = listOf(
        AppTab.DASHBOARD to Icons.Outlined.Home,
        AppTab.TRACING to Icons.Outlined.Create,
        AppTab.DICTATION to Icons.Outlined.RecordVoiceOver,
        AppTab.COPYBOOK to Icons.Outlined.Article,
        AppTab.SETTINGS to Icons.Outlined.Settings
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 方案 A 全局顶栏：[5 等宽主 Tab] | [语言 52dp] [退出 54dp]
            TopIconNavBar(
                selectedTab = selectedTab,
                navItems = navItems,
                effectiveLanguage = effectiveLanguage,
                isLanguageDialogOpen = showLanguageDialog,
                onSelectTab = { viewModel.selectTab(it) },
                onOpenLanguagePicker = { showLanguageDialog = true },
                onExitApp = onExitApp
            )

            // 全局提示条（导入结果 / 语音状态提示）
            AnimatedVisibility(visible = statusBanner != null) {
                statusBanner?.let { banner ->
                    val message = banner.resolve(localizedContext)
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = message,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { viewModel.clearBanner() },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.banner_close),
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // 中间超大工作区（边到边占据全部剩余屏幕）
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTab) {
                    AppTab.DASHBOARD -> DashboardScreen(
                        viewModel = viewModel,
                        onOpenImport = { openImport("CUSTOM") }
                    )
                    AppTab.TRACING -> TracingScreen(viewModel = viewModel)
                    AppTab.DICTATION -> DictationScreen(viewModel = viewModel)
                    AppTab.COPYBOOK -> CopybookScreen(
                        viewModel = viewModel,
                        onOpenImport = { openImport("MOVIE_AND_READING") }
                    )
                    AppTab.SETTINGS -> SettingsScreen(
                        viewModel = viewModel,
                        selectedLanguage = selectedLanguage,
                        resolvedSystemLanguage = resolvedSystemLanguage,
                        onOpenLanguagePicker = { showLanguageDialog = true },
                        onOpenImport = { openImport("CUSTOM") }
                    )
                }
            }
        }
    }

    if (showImportDialog) {
        ImportDeckDialog(
            initialCategory = importDefaultCategory,
            onDismiss = { showImportDialog = false },
            onConfirmImport = { rawText, title, category, fileName ->
                viewModel.importTextDeck(rawText, title, category, fileName, localizedContext)
            }
        )
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            selectedLanguage = selectedLanguage,
            resolvedSystemLanguage = resolvedSystemLanguage,
            onSelectLanguage = onSelectLanguage,
            onDismiss = { showLanguageDialog = false }
        )
    }
}

@Composable
private fun TopIconNavBar(
    selectedTab: AppTab,
    navItems: List<Pair<AppTab, ImageVector>>,
    effectiveLanguage: AppLanguage,
    isLanguageDialogOpen: Boolean,
    onSelectTab: (AppTab) -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onExitApp: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 左侧：5 个等宽主导航 Tab
                navItems.forEach { (tab, icon) ->
                    val isSelected = selectedTab == tab
                    val label = stringResource(tab.titleResId)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
                        else MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectTab(tab) }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 2.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                modifier = Modifier.size(21.dp),
                                tint = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            AutoSizeSingleLineText(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface,
                                maxFontSizeSp = 13f,
                                minFontSizeSp = 10f
                            )
                        }
                    }
                }

                // 极细竖向分割线（1.dp × 24.dp）拉开导航与工具组层级
                Box(
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .width(1.dp)
                        .height(24.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )

                // 右侧工具组 1：语言快捷入口（52.dp）
                val langCd = stringResource(R.string.nav_language)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isLanguageDialogOpen) Color(0xFFE4F0FB) else MaterialTheme.colorScheme.surface,
                    border = if (isLanguageDialogOpen) BorderStroke(1.dp, Color(0xFF9AC4E9)) else null,
                    modifier = Modifier
                        .width(52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onOpenLanguagePicker)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Language,
                            contentDescription = langCd,
                            modifier = Modifier.size(21.dp),
                            tint = if (isLanguageDialogOpen) Color(0xFF1A4B7A)
                            else MaterialTheme.colorScheme.primary
                        )
                        AutoSizeSingleLineText(
                            text = effectiveLanguage.badgeText,
                            fontWeight = FontWeight.Bold,
                            color = if (isLanguageDialogOpen) Color(0xFF1A4B7A)
                            else MaterialTheme.colorScheme.primary,
                            maxFontSizeSp = 10.5f,
                            minFontSizeSp = 9f
                        )
                    }
                }

                // 右侧工具组 2：退出按钮（54.dp）
                val exitLabel = stringResource(R.string.nav_exit)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .width(54.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onExitApp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ExitToApp,
                            contentDescription = exitLabel,
                            modifier = Modifier.size(21.dp),
                            tint = Color(0xFFA84238)
                        )
                        AutoSizeSingleLineText(
                            text = exitLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFA84238),
                            maxFontSizeSp = 12.5f,
                            minFontSizeSp = 9.5f
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}
