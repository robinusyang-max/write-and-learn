package com.writeandlearn.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.writeandlearn.app.ui.AppTab
import com.writeandlearn.app.ui.MainViewModel
import com.writeandlearn.app.ui.components.ImportDeckDialog
import com.writeandlearn.app.ui.copybook.CopybookScreen
import com.writeandlearn.app.ui.dictation.DictationScreen
import com.writeandlearn.app.ui.home.DashboardScreen
import com.writeandlearn.app.ui.settings.SettingsScreen
import com.writeandlearn.app.ui.theme.PenEnglishLabTheme
import com.writeandlearn.app.ui.tracing.TracingScreen

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableFullImmersiveScreen()
        setContent {
            PenEnglishLabTheme {
                PenEnglishLabApp(onExitApp = { finishAffinity() })
            }
        }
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
fun PenEnglishLabApp(
    onExitApp: () -> Unit,
    viewModel: MainViewModel = viewModel()
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val statusBanner by viewModel.statusBanner.collectAsState()

    var showImportDialog by remember { mutableStateOf(false) }
    var importDefaultCategory by remember { mutableStateOf("CUSTOM") }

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
            // 顶部极简导航栏（首页 / 描红 / 听写 / 文章 / 设置 / 退出）
            TopIconNavBar(
                selectedTab = selectedTab,
                navItems = navItems,
                onSelectTab = { viewModel.selectTab(it) },
                onExitApp = onExitApp
            )

            // 全局提示条（导入结果 / 语音状态提示）
            AnimatedVisibility(visible = !statusBanner.isNullOrBlank()) {
                statusBanner?.let { message ->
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
                                    contentDescription = "关闭提示",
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
                viewModel.importTextDeck(rawText, title, category, fileName)
            }
        )
    }
}

@Composable
private fun TopIconNavBar(
    selectedTab: AppTab,
    navItems: List<Pair<AppTab, ImageVector>>,
    onSelectTab: (AppTab) -> Unit,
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
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { (tab, icon) ->
                    val isSelected = selectedTab == tab
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
                        else MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 3.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectTab(tab) }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.title,
                                modifier = Modifier.size(21.dp),
                                tint = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // 设置后面的「退出」按钮（全屏隐藏系统导航键后的一键退出入口）
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onExitApp)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ExitToApp,
                            contentDescription = "退出",
                            modifier = Modifier.size(21.dp),
                            tint = Color(0xFFA84238)
                        )
                        Text(
                            text = "退出",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFA84238)
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}
