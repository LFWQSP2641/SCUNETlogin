package com.lfwqsp2641.scunet_login.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lfwqsp2641.scunet_login.R
import com.lfwqsp2641.scunet_login.data.dto.Account
import com.lfwqsp2641.scunet_login.ui.model.ServiceDisplay
import com.lfwqsp2641.scunet_login.viewmodel.HomeViewModel
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.DropdownEntry
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.Backdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassBottomSheet
import top.yukonga.miuix.kmp.glass.GlassIconDropdownMenu
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.glass.rememberGlassPopupAnchor
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.CheckCircleFill
import top.yukonga.miuix.kmp.icon.symbol.ExpandMore
import top.yukonga.miuix.kmp.icon.symbol.File
import top.yukonga.miuix.kmp.icon.symbol.Folder
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.icon.symbol.Power
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.SecurityCheckFill
import top.yukonga.miuix.kmp.icon.symbol.Shield
import top.yukonga.miuix.kmp.icon.symbol.Wlan
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    sheetBridge: SheetBridge,
    snackbarHostState: SnackbarHostState,
    onOpenAccountEditor: (String?) -> Unit,
) {
    val viewModel: HomeViewModel = viewModel()
    val accounts by viewModel.accountsState.collectAsStateWithLifecycle()
    val activatedId by viewModel.activatedIdState.collectAsStateWithLifecycle()
    val activatedAccount = accounts.firstOrNull { it.id == activatedId } ?: accounts.firstOrNull()

    val backgroundColor = MiuixTheme.colorScheme.background
    val topBarBackdrop = rememberLayerBackdrop(backgroundColor = backgroundColor)

    val currentSsid by viewModel.currentSsid.collectAsStateWithLifecycle()
    val networkStatus = currentSsid ?: stringResource(R.string.network_fetching)

    val isShizukuEnabled by viewModel.isShizukuEnabled.collectAsStateWithLifecycle()
    var autoManageNetworkChecked by rememberSaveable { mutableStateOf(isShizukuEnabled) }

    // Update autoManageNetworkChecked when isShizukuEnabled changes
    LaunchedEffect(isShizukuEnabled) {
        autoManageNetworkChecked = isShizukuEnabled
    }

    // Collect toast messages and show them as snackbars
    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = backgroundColor,
        topBar = {
            GlassTopAppBar(
                title = stringResource(R.string.app_name),
                backdrop = topBarBackdrop,
                expandable = false,
            )
        },
    ) { innerPadding ->
        val mergedPadding = mergePadding(innerPadding, contentPadding)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(topBarBackdrop)
                .background(backgroundColor)
                .padding(mergedPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))
            HomeAccountSection(
                activatedAccount = activatedAccount,
                onOpenAccountEditor = onOpenAccountEditor,
                onSelectAccount = sheetBridge.onShow
            )
            HomeNetworkCard(
                networkStatus = networkStatus,
                isShizukuEnabled = isShizukuEnabled,
                autoManageNetworkChecked = autoManageNetworkChecked,
                onRefreshSsid = { viewModel.fetchSsid() },
                onAutoManageChange = { newValue ->
                    if (newValue) {
                        if (isShizukuEnabled) {
                            autoManageNetworkChecked = true
                        } else {
                            viewModel.requestShizukuPermission()
                        }
                    } else {
                        autoManageNetworkChecked = false
                    }
                },
            )
            Spacer(modifier = Modifier.weight(1f))
            HomeActionDock(
                viewModel = viewModel,
                autoManageNetworkChecked = autoManageNetworkChecked,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
        GlassBottomSheet(
            show = sheetBridge.show,
            onDismissRequest = sheetBridge.onRequestDismiss,
            onDismissFinished = sheetBridge.onDismissFinished,
            backdrop = sheetBridge.backdrop,
            title = stringResource(R.string.account),
        ) { sheetPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 100.dp, max = 400.dp)
                    .padding(sheetPadding)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(accounts, key = { account -> account.id }) { account ->
                    AccountListItem(
                        account = account,
                        isActivated = account.id == activatedAccount?.id,
                        backdrop = sheetBridge.backdrop,
                        onSelect = {
                            viewModel.activateAccount(account.id)
                            sheetBridge.onRequestDismiss()
                        },
                        onEdit = {
                            sheetBridge.onRequestDismiss()
                            onOpenAccountEditor(account.id)
                        },
                        onDelete = { viewModel.deleteAccount(account.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeAccountSection(
    activatedAccount: Account?,
    onOpenAccountEditor: (String?) -> Unit,
    onSelectAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HomeAccountHeader(
                onAddAccount = {
                    onOpenAccountEditor(null)
                }
            )

            if (activatedAccount == null) {
                NoAccountPlaceholder()
            } else {
                AccountContent(
                    activatedAccount = activatedAccount,
                    onSelectAccount = onSelectAccount
                )
            }
        }
    }
}

@Composable
private fun HomeAccountHeader(
    onAddAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = rememberSymbolPainter(MiuixIcons.Symbol.Folder),
            contentDescription = stringResource(R.string.account),
            tint = MiuixTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.account),
            color = MiuixTheme.colorScheme.onSurfaceContainer,
            fontWeight = FontWeight.Bold,
            style = MiuixTheme.textStyles.title2,
        )
        Spacer(modifier = Modifier.weight(1f))
        IconButton(
            onClick = onAddAccount,
            cornerRadius = 12.dp,
            backgroundColor = MiuixTheme.colorScheme.surfaceContainerHigh,
        ) {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.Add),
                contentDescription = stringResource(R.string.add_account),
                tint = MiuixTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun NoAccountPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            stringResource(R.string.no_account),
            color = MiuixTheme.colorScheme.onSurfaceSecondary
        )
    }
}

@Composable
private fun AccountContent(
    activatedAccount: Account,
    onSelectAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AccountSelectionButton(
            account = activatedAccount,
            onSelect = onSelectAccount
        )
        AccountDetailsCard(
            account = activatedAccount
        )
    }
}

@Composable
private fun AccountSelectionButton(
    account: Account,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MiuixTheme.colorScheme.surfaceContainerHigh,
        contentColor = MiuixTheme.colorScheme.onSurfaceContainerHigh,
        shape = RoundedCornerShape(12.dp),
        onClick = onSelect,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.CheckCircleFill),
                contentDescription = null,
                tint = MiuixTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = account.remark,
                style = MiuixTheme.textStyles.body1,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.ExpandMore),
                contentDescription = stringResource(R.string.toggle_account),
                tint = MiuixTheme.colorScheme.onSurfaceSecondary
            )
        }
    }
}

@Composable
private fun AccountDetailsCard(
    account: Account,
    modifier: Modifier = Modifier
) {
    val selectedOptionText =
        ServiceDisplay.entries.find { it.serviceType.code == account.service }
            ?: ServiceDisplay.EduNet

    Surface(
        color = MiuixTheme.colorScheme.surfaceContainerHigh,
        contentColor = MiuixTheme.colorScheme.onSurfaceContainerHigh,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AccountDetailRow(
                label = stringResource(R.string.student_id_label),
                value = account.username
            )
            AccountDetailRow(
                label = stringResource(R.string.service_label),
                value = stringResource(selectedOptionText.label)
            )
        }
    }
}

@Composable
private fun AccountDetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.footnote1,
            color = MiuixTheme.colorScheme.onSurfaceSecondary
        )
        Text(
            text = value,
            style = MiuixTheme.textStyles.body2,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurfaceContainerHigh
        )
    }
}

@Composable
private fun HomeNetworkCard(
    networkStatus: String,
    isShizukuEnabled: Boolean,
    autoManageNetworkChecked: Boolean,
    onRefreshSsid: () -> Unit,
    onAutoManageChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MiuixTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Wlan),
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Text(
                    text = stringResource(R.string.current_network, networkStatus),
                    style = MiuixTheme.textStyles.body1,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurfaceContainer,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onRefreshSsid)
                )
                IconButton(
                    onClick = onRefreshSsid,
                    cornerRadius = 12.dp,
                    backgroundColor = MiuixTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Refresh),
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.onSurfaceContainerHigh,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Surface(
                color = MiuixTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .toggleable(
                            value = autoManageNetworkChecked,
                            role = Role.Checkbox,
                            onValueChange = onAutoManageChange
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        painter = rememberSymbolPainter(
                            if (isShizukuEnabled) MiuixIcons.Symbol.SecurityCheckFill
                            else MiuixIcons.Symbol.Shield
                        ),
                        contentDescription = null,
                        tint = if (isShizukuEnabled) MiuixTheme.colorScheme.primary
                        else MiuixTheme.colorScheme.onSurfaceSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.auto_manage_network_shizuku),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerHigh,
                        modifier = Modifier.weight(1f),
                    )
                    Checkbox(
                        state = ToggleableState(autoManageNetworkChecked),
                        onClick = null
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeActionDock(
    viewModel: HomeViewModel,
    autoManageNetworkChecked: Boolean,
    modifier: Modifier = Modifier
) {
    val isAccessLocalNetworkGranted by viewModel.isAccessLocalNetworkPermissionGrantedFlow.collectAsStateWithLifecycle()
    val isShizukuEnabled by viewModel.isShizukuEnabled.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsMap ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN) {
            permissionsMap[Manifest.permission.ACCESS_LOCAL_NETWORK]
        } else {
            true
        }?.let { viewModel.setAccessLocalNetworkPermissionGranted(it) }
    }

    val runWithPermission: (() -> Unit) -> Unit = { action ->
        if (!isAccessLocalNetworkGranted
            && Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN
        ) {
            val permissions = listOf(Manifest.permission.ACCESS_LOCAL_NETWORK)
            if (isShizukuEnabled) {
                viewModel.grantPermissionsByShizuku(permissions)
            } else {
                permissionLauncher.launch(permissions.toTypedArray())
            }
        } else {
            action()
        }
    }

    LifecycleResumeEffect(Unit) {
        viewModel.checkAccessLocalNetworkPermission()
        viewModel.fetchShizukuStatus()
        onPauseOrDispose {}
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Button(
            onClick = {
                runWithPermission {
                    viewModel.startLogin(autoManageNetworkChecked)
                }
            },
            modifier = Modifier
                .weight(1f)
                .height(54.dp),
            cornerRadius = 27.dp,
            colors = ButtonDefaults.buttonColorsPrimary(),
        ) {
            Text(
                text = stringResource(R.string.login),
                style = MiuixTheme.textStyles.button,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Surface(
            color = MiuixTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(27.dp),
            onClick = {
                runWithPermission {
                    viewModel.startLogout(autoManageNetworkChecked)
                }
            },
            modifier = Modifier.size(54.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Power),
                    contentDescription = stringResource(R.string.logout),
                    tint = MiuixTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun AccountListItem(
    account: Account,
    isActivated: Boolean,
    backdrop: Backdrop,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onSelect,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = rememberSymbolPainter(
                    if (isActivated) MiuixIcons.Symbol.CheckCircleFill
                    else MiuixIcons.Symbol.File
                ),
                contentDescription = stringResource(R.string.configuration),
                tint = if (isActivated) MiuixTheme.colorScheme.primary
                else MiuixTheme.colorScheme.onSurfaceSecondary
            )
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = account.remark,
                    style = MiuixTheme.textStyles.body2,
                    fontWeight = if (isActivated) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isActivated) MiuixTheme.colorScheme.primary
                    else MiuixTheme.colorScheme.onSurface
                )
                Text(
                    text = "${account.service} - ${account.username}",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onSurfaceSecondary
                )
            }
            AccountListItemMenu(
                backdrop = backdrop,
                onEdit = onEdit,
                onDelete = onDelete
            )
        }
    }
}

@Composable
private fun AccountListItemMenu(
    backdrop: Backdrop,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val anchor = rememberGlassPopupAnchor()
    val entry = DropdownEntry(
        items = listOf(
            DropdownItem(
                text = stringResource(R.string.edit_action),
                onClick = {
                    expanded = false
                    onEdit()
                }
            ),
            DropdownItem(
                text = stringResource(R.string.delete),
                onClick = {
                    expanded = false
                    onDelete()
                }
            )
        )
    )

    Box(modifier = modifier) {
        GlassIconDropdownMenu(
            show = expanded,
            onDismissRequest = { expanded = false },
            anchor = anchor,
            entry = entry,
            backdrop = backdrop,
            anchorContent = {
                IconButton(
                    onClick = { expanded = true },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.More),
                        contentDescription = stringResource(R.string.more_action),
                        tint = MiuixTheme.colorScheme.onSurfaceSecondary
                    )
                }
            },
        )
    }
}
