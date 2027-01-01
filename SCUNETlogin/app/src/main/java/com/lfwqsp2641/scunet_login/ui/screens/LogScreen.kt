package com.lfwqsp2641.scunet_login.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lfwqsp2641.scunet_login.R
import com.lfwqsp2641.scunet_login.data.model.TaskLog
import com.lfwqsp2641.scunet_login.viewmodel.LogViewModel
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.PageDown
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun LogScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val viewModel: LogViewModel = viewModel()
    val logs by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val scrollBehavior = MiuixScrollBehavior()
    val backgroundColor = MiuixTheme.colorScheme.background
    val logBackdrop = rememberLayerBackdrop(backgroundColor = backgroundColor)

    Scaffold(
        modifier = modifier,
        containerColor = backgroundColor,
        topBar = {
            GlassTopAppBar(
                title = stringResource(R.string.log),
                backdrop = logBackdrop,
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(
                        onClick = {
                            if (logs.isNotEmpty()) {
                                coroutineScope.launch {
                                    listState.animateScrollToItem(logs.lastIndex)
                                }
                            }
                        }
                    ) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.PageDown),
                            contentDescription = stringResource(R.string.scroll_to_bottom),
                            tint = MiuixTheme.colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = { viewModel.clearLogs() }
                    ) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Delete),
                            contentDescription = stringResource(R.string.clear),
                            tint = MiuixTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val mergedPadding = mergePadding(innerPadding, contentPadding)
        LogContent(
            logs = logs,
            listState = listState,
            contentPadding = mergedPadding,
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(logBackdrop)
                .background(backgroundColor)
                .nestedScroll(scrollBehavior.nestedScrollConnection)
        )
    }
}

@Composable
private fun LogContent(
    logs: List<TaskLog>,
    listState: LazyListState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        contentPadding = contentPadding,
        modifier = modifier
    ) {
        itemsIndexed(logs) { index, log ->
            val backgroundColor = if (index % 2 == 0) {
                Color.Transparent
            } else {
                MiuixTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f)
            }

            LogItem(
                log = log,
                modifier = Modifier.background(backgroundColor)
            )
        }
    }
}

@Composable
fun LogItem(log: TaskLog, modifier: Modifier = Modifier) {
    val isDark = isSystemInDarkTheme()
    val contentColor = when (log.level) {
        TaskLog.LogLevel.ERROR -> MiuixTheme.colorScheme.error
        TaskLog.LogLevel.SUCCESS -> if (isDark) Color(0xFF81C784) else Color(0xFF2E7D32)
        TaskLog.LogLevel.WARN -> if (isDark) Color(0xFFFFB74D) else Color(0xFFE65100)
        else -> MiuixTheme.colorScheme.onSurface
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = log.timestamp,
            style = MiuixTheme.textStyles.footnote2.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Normal
            ),
            color = MiuixTheme.colorScheme.onSurfaceSecondary,
            modifier = Modifier.width(75.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = log.message,
            style = MiuixTheme.textStyles.footnote1.copy(
                fontFamily = FontFamily.Monospace,
                lineHeight = 16.sp
            ),
            color = contentColor,
            modifier = Modifier.weight(1f)
        )
    }
}
