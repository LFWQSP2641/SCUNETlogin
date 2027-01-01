package com.lfwqsp2641.scunet_login.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lfwqsp2641.scunet_login.R
import com.lfwqsp2641.scunet_login.ui.Routes
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem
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

data class SheetBridge(
    val show: Boolean,
    val backdrop: Backdrop,
    val onShow: () -> Unit,
    val onRequestDismiss: () -> Unit,
    val onDismissFinished: () -> Unit,
)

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
    val backgroundColor = MiuixTheme.colorScheme.background

    val barBackdrop = rememberLayerBackdrop(backgroundColor = backgroundColor)
    val pageBackdrop = rememberLayerBackdrop(backgroundColor = backgroundColor)
    val snackbarHostState = remember { SnackbarHostState() }

    var showAccountSheet by remember { mutableStateOf(false) }
    var sheetActive by remember { mutableStateOf(false) }

    val sheetBridge = remember(showAccountSheet, pageBackdrop) {
        SheetBridge(
            show = showAccountSheet,
            backdrop = pageBackdrop,
            onShow = {
                sheetActive = true
                showAccountSheet = true
            },
            onRequestDismiss = { showAccountSheet = false },
            onDismissFinished = { sheetActive = false },
        )
    }

    val navItems = AppTab.entries.map { tab ->
        GlassNavigationItem(
            icon = tab.icon.toImageVector(),
            label = stringResource(tab.label),
        )
    }

    BackHandler(enabled = pagerState.currentPage != 0) {
        coroutineScope.launch {
            pagerState.animateScrollToPage(0)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .then(if (sheetActive) Modifier.layerBackdrop(pageBackdrop) else Modifier),
        containerColor = backgroundColor,
        snackbarHost = {
            SnackbarHost(state = snackbarHostState)
        },
        bottomBar = {
            GlassNavigationBar(
                items = navItems,
                selectedIndex = pagerState.currentPage,
                onSelect = { index ->
                    if (index != pagerState.currentPage) {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    }
                },
                backdrop = barBackdrop,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            )
        }
    ) { outerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(barBackdrop)
                .background(backgroundColor)
        ) { page ->
            when (AppTab.entries[page]) {
                AppTab.HOME -> HomeScreen(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = outerPadding,
                    sheetBridge = sheetBridge,
                    snackbarHostState = snackbarHostState,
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
