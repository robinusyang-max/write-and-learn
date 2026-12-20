package com.writeandlearn.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.writeandlearn.app.R
import com.writeandlearn.app.data.db.BuiltInDeckLocalizer
import com.writeandlearn.app.data.db.DeckWithCount
import com.writeandlearn.app.i18n.LocalAppLanguage
import com.writeandlearn.app.ui.AppTab
import com.writeandlearn.app.ui.MainViewModel
import com.writeandlearn.app.ui.components.AutoSizeSingleLineText

/**
 * 首页工作台（瘦身聚焦书架）：
 * - 去掉与顶部导航重复的三大模式入口卡及重复导入按钮；
 * - 紧凑四维 FSRS 记忆数字条 + 3–4 列轻彩质感教材书架。
 */
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onOpenImport: () -> Unit
) {
    val decks by viewModel.decks.collectAsState()
    val newCount by viewModel.newCount.collectAsState()
    val dueReviewCount by viewModel.dueReviewCount.collectAsState()
    val reinforceCount by viewModel.reinforceCount.collectAsState()
    val todayCount by viewModel.todayReviewCount.collectAsState()

    val visibleDecks = decks.filter { it.totalCards > 0 }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 820.dp) 4 else 3
        val deckRows = visibleDecks.chunked(columns)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 顶部精简标题栏 + 唯一导入主按钮
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.dashboard_title_format, visibleDecks.size),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (reinforceCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFFDF0E2),
                                border = BorderStroke(1.dp, Color(0xFFE8BE96)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.startReinforcementMode() }
                            ) {
                                Text(
                                    text = stringResource(R.string.dashboard_reinforce_btn, reinforceCount),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF9A4D1F),
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                )
                            }
                        }
                        Button(
                            onClick = onOpenImport,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4B75)),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = stringResource(R.string.dashboard_import_btn),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 轻巧四维记忆数字条
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(stringResource(R.string.stat_new), "$newCount", Color(0xFF1D4B75), Color(0xFFE4F0FB), Modifier.weight(1f))
                    StatCard(stringResource(R.string.stat_due), "$dueReviewCount", Color(0xFF1C5D4B), Color(0xFFE2F3EC), Modifier.weight(1f))
                    StatCard(stringResource(R.string.stat_reinforce), "$reinforceCount", Color(0xFF9A4D1F), Color(0xFFFDF0E2), Modifier.weight(1f))
                    StatCard(stringResource(R.string.stat_today), "$todayCount", Color(0xFF455568), Color(0xFFEEF2F6), Modifier.weight(1f))
                }
            }

            // 空书架引导态
            if (visibleDecks.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(stringResource(R.string.dashboard_empty_title), style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = stringResource(R.string.dashboard_empty_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // 3–4 列轻彩质感教材书架
                items(deckRows) { rowDecks ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowDecks.forEach { deck ->
                            CompactBookCard(
                                deck = deck,
                                onTrace = { viewModel.selectDeck(deck.id, AppTab.TRACING) },
                                onDictation = { viewModel.selectDeck(deck.id, AppTab.DICTATION) },
                                onCopybook = { viewModel.selectDeck(deck.id, AppTab.COPYBOOK) },
                                onDelete = { viewModel.deleteCustomDeck(deck.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowDecks.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    accent: Color,
    tintBg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.heightIn(min = 44.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AutoSizeSingleLineText(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxFontSizeSp = 11.5f,
                minFontSizeSp = 9.5f,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp)
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = tintBg
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

/**
 * 精致书架卡片（底部「描红 / 听写 / 抄写」三小键统一采用书房三色轻彩风格）
 */
@Composable
private fun CompactBookCard(
    deck: DeckWithCount,
    onTrace: () -> Unit,
    onDictation: () -> Unit,
    onCopybook: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLanguage = LocalAppLanguage.current
    val localizedContext = LocalContext.current
    val displayTitle = BuiltInDeckLocalizer.localizeDeckTitle(deck, activeLanguage, localizedContext)

    val (categoryResId, accent) = when (deck.category) {
        "BASIC" -> R.string.cat_basic_short to Color(0xFF1D4B75)
        "BUSINESS" -> R.string.cat_business_short to Color(0xFF236B58)
        "NCE" -> R.string.cat_nce_short to Color(0xFFB85D2B)
        "MOVIE_AND_READING" -> R.string.cat_media_short to Color(0xFF6B4C9A)
        else -> R.string.cat_custom_short to Color(0xFF526075)
    }
    val categoryLabel = stringResource(categoryResId)

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(accent)
            )
            Column(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = accent.copy(alpha = 0.11f),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(end = 6.dp)
                    ) {
                        Text(
                            text = categoryLabel,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (deck.isBuiltIn) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = accent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = stringResource(R.string.deck_builtin_badge),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = accent,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        IconButton(onClick = onDelete, modifier = Modifier.size(22.dp)) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = stringResource(R.string.deck_delete_cd),
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = stringResource(R.string.deck_count_format, deck.totalCards, deck.dueCards),
                    style = MaterialTheme.typography.bodySmall,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // 统一书房三色轻彩操作键（告别灰底）
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    MiniDeckAction(
                        label = stringResource(R.string.deck_action_trace),
                        bgColor = Color(0xFFE4F0FB),
                        borderColor = Color(0xFFA8CCEC),
                        textColor = Color(0xFF1A4B7A),
                        onClick = onTrace,
                        modifier = Modifier.weight(1f)
                    )
                    MiniDeckAction(
                        label = stringResource(R.string.deck_action_dictate),
                        bgColor = Color(0xFFE2F3EC),
                        borderColor = Color(0xFFA0D5C1),
                        textColor = Color(0xFF1C5D4B),
                        onClick = onDictation,
                        modifier = Modifier.weight(1f)
                    )
                    MiniDeckAction(
                        label = stringResource(R.string.deck_action_copy),
                        bgColor = Color(0xFFFDF0E2),
                        borderColor = Color(0xFFECC6A2),
                        textColor = Color(0xFF9A4D1F),
                        onClick = onCopybook,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniDeckAction(
    label: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(0.8.dp, borderColor),
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 3.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            AutoSizeSingleLineText(
                text = label,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                maxFontSizeSp = 12f,
                minFontSizeSp = 9.5f
            )
        }
    }
}
