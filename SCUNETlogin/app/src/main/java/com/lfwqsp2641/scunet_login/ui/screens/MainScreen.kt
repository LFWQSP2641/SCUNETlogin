package com.lfwqsp2641.scunet_login.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lfwqsp2641.scunet_login.R
import com.lfwqsp2641.scunet_login.ui.Routes
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Home
import top.yukonga.miuix.kmp.icon.symbol.Log
import top.yukonga.miuix.kmp.nav.core.NavController
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack
import top.yukonga.miuix.kmp.nav.transition.NavSwipeDirection
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.toImageVector
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun RootScreen() {
    val backStack = rememberNavBackStack<Routes>(Routes.MainShell)
    val navController = NavController(backStack)

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0)
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            modifier = Modifier
                .fillMaxSize()
                .background(MiuixTheme.colorScheme.background)
        ) {
            entry<Routes.MainShell>(swipeDismiss = NavSwipeDirection.None) {
                MainShell(
                    onOpenAccountEditor = { id ->
                        val target = Routes.AccountEditor(id = id)
                        if (target !in backStack) {
                            navController.push(target)
                        }
                    }
                )
            }

            entry<Routes.AccountEditor> { route ->
                AccountEditorScreen(
                    accountId = route.id,
                    navController = navController
                )
            }
        }
    }
}

@Composable
fun MainShell(onOpenAccountEditor: (String?) -> Unit) {
    val pagerState = rememberPagerState(pageCount = { AppTab.entries.size })
    val coroutineScope = rememberCoroutineScope()

    BackHandler(enabled = pagerState.currentPage != 0) {
        coroutineScope.launch {
            pagerState.animateScrollToPage(0)
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEachIndexed { index, tab ->
                    val selected = pagerState.currentPage == index
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (!selected) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
                        },
                        icon = tab.icon.toImageVector(),
                        label = stringResource(tab.label),
                    )
                }
            }
        }
    ) { outerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            when (AppTab.entries[page]) {
                AppTab.HOME -> HomeScreen(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = outerPadding,
                    onOpenAccountEditor = onOpenAccountEditor
                )

                AppTab.LOG -> LogScreen(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = outerPadding
                )
            }
        }
    }
}

@Composable
internal fun mergePadding(
    inner: PaddingValues,
    outer: PaddingValues,
): PaddingValues {
    val layoutDirection = LocalLayoutDirection.current
    return PaddingValues(
        start = maxOf(
            inner.calculateStartPadding(layoutDirection),
            outer.calculateStartPadding(layoutDirection)
        ),
        top = maxOf(
            inner.calculateTopPadding(),
            outer.calculateTopPadding()
        ),
        end = maxOf(
            inner.calculateEndPadding(layoutDirection),
            outer.calculateEndPadding(layoutDirection)
        ),
        bottom = maxOf(
            inner.calculateBottomPadding(),
            outer.calculateBottomPadding()
        ),
    )
}

enum class AppTab(
    @field:StringRes val label: Int,
    val icon: VariableSymbol,
) {
    HOME(R.string.home, MiuixIcons.Symbol.Home),
    LOG(R.string.log, MiuixIcons.Symbol.Log),
}
