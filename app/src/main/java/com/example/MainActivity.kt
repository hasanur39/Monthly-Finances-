package com.example

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.UserConfigEntity
import com.example.domain.model.MainTab
import com.example.ui.FinanceViewModel
import com.example.ui.UiEvent
import com.example.ui.screens.LoansScreen
import com.example.ui.screens.MonthDetailScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OtScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.strings.AppStrings
import com.example.ui.theme.BurgundyDeep
import com.example.ui.theme.BurgundyMid
import com.example.ui.theme.BurgundyRich
import com.example.ui.theme.ChampagneBright
import com.example.ui.theme.ChampagnePeach
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.MyFinancesTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : ComponentActivity() {

    private val viewModel: FinanceViewModel by viewModels {
        FinanceViewModel.Factory((application as MyFinancesApp).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val themePrefs = remember(context) {
                context.getSharedPreferences("ui_theme_prefs", Context.MODE_PRIVATE)
            }
            var isDarkTheme by remember {
                mutableStateOf(themePrefs.getBoolean("dark_mode", false))
            }

            DisposableEffect(isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (isDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
                onDispose {}
            }

            val state by viewModel.dashboardState.collectAsStateWithLifecycle()
            val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
            val selectedMonthId by viewModel.selectedMonthId.collectAsStateWithLifecycle()
            val isBn = state.config.languageCode == "bn"
            val strings = remember(isBn) { AppStrings(isBn) }

            MyFinancesTheme(darkTheme = isDarkTheme, isBengali = isBn) {
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                var showProfileDialog by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    viewModel.events.collect { event ->
                        when (event) {
                            is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                        }
                    }
                }

                // SAF Document Launchers (zero storage permissions required)
                val backupJsonLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("application/json")
                ) { uri: Uri? ->
                    if (uri != null) {
                        scope.launch {
                            try {
                                val json = viewModel.exportBackupJson()
                                withContext(Dispatchers.IO) {
                                    context.contentResolver.openOutputStream(uri)?.use { out ->
                                        out.write(json.toByteArray(Charsets.UTF_8))
                                    }
                                }
                                viewModel.emitMessage(strings.backupSavedMsg)
                            } catch (_: Exception) {
                                viewModel.emitMessage(strings.invalidBackupMsg)
                            }
                        }
                    }
                }

                val exportCsvLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("text/csv")
                ) { uri: Uri? ->
                    if (uri != null) {
                        scope.launch {
                            try {
                                val csv = viewModel.exportCsvContent()
                                withContext(Dispatchers.IO) {
                                    context.contentResolver.openOutputStream(uri)?.use { out ->
                                        out.write(csv.toByteArray(Charsets.UTF_8))
                                    }
                                }
                                viewModel.emitMessage(strings.csvSavedMsg)
                            } catch (_: Exception) {
                                viewModel.emitMessage(strings.invalidBackupMsg)
                            }
                        }
                    }
                }

                val restoreJsonLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument()
                ) { uri: Uri? ->
                    if (uri != null) {
                        scope.launch {
                            val raw = withContext(Dispatchers.IO) {
                                readBoundedTextFromUri(context, uri, maxBytes = 5 * 1024 * 1024)
                            }
                            if (raw == null) {
                                viewModel.emitMessage(strings.invalidBackupMsg)
                            } else {
                                viewModel.restoreFromBackup(
                                    rawJson = raw,
                                    invalidMessage = strings.invalidBackupMsg,
                                    successMessage = strings.restoreSuccessMsg
                                )
                            }
                        }
                    }
                }

                if (state.isLoaded && state.config.onboardingCompleted && activeTab != MainTab.OVERVIEW) {
                    BackHandler { viewModel.navigateBackToOverview() }
                }

                // Whole-app ambient #59171B <-> #FED7B8 silk gradient backdrop
                val bgColor = MaterialTheme.colorScheme.background
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(bgColor)
                        .drawBehind {
                            if (isDarkTheme) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(BurgundyDeep.copy(alpha = 0.72f), Color.Transparent),
                                        center = Offset(size.width * 0.12f, size.height * 0.08f),
                                        radius = size.width * 0.95f
                                    ),
                                    center = Offset(size.width * 0.12f, size.height * 0.08f),
                                    radius = size.width * 0.95f
                                )
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(ChampagnePeach.copy(alpha = 0.14f), Color.Transparent),
                                        center = Offset(size.width * 0.92f, size.height * 0.88f),
                                        radius = size.width * 0.85f
                                    ),
                                    center = Offset(size.width * 0.92f, size.height * 0.88f),
                                    radius = size.width * 0.85f
                                )
                            } else {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(ChampagnePeach.copy(alpha = 0.56f), Color.Transparent),
                                        center = Offset(size.width * 0.10f, size.height * 0.06f),
                                        radius = size.width * 0.95f
                                    ),
                                    center = Offset(size.width * 0.10f, size.height * 0.06f),
                                    radius = size.width * 0.95f
                                )
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(BurgundyMid.copy(alpha = 0.16f), Color.Transparent),
                                        center = Offset(size.width * 0.94f, size.height * 0.90f),
                                        radius = size.width * 0.90f
                                    ),
                                    center = Offset(size.width * 0.94f, size.height * 0.90f),
                                    radius = size.width * 0.90f
                                )
                            }
                        }
                ) {
                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            Surface(
                                color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .windowInsetsPadding(
                                            WindowInsets.statusBars
                                                .union(WindowInsets.displayCutout)
                                                .only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                                        )
                                ) {
                                    ScaffoldTopHeader(
                                        config = state.config,
                                        strings = strings,
                                        isDarkTheme = isDarkTheme,
                                        canOpenProfile = state.config.onboardingCompleted,
                                        onOpenProfile = { showProfileDialog = true },
                                        onToggleTheme = {
                                            val next = !isDarkTheme
                                            isDarkTheme = next
                                            themePrefs.edit().putBoolean("dark_mode", next).apply()
                                        },
                                        onToggleLanguage = { viewModel.toggleLanguage() }
                                    )
                                }
                            }
                        },
                        bottomBar = {
                            if (state.isLoaded && state.config.onboardingCompleted) {
                                BoxWithConstraints {
                                    if (maxWidth < 600.dp) {
                                        BottomNavBar(
                                            activeTab = activeTab,
                                            strings = strings,
                                            onSelectTab = { tab ->
                                                if (tab == MainTab.MONTH) {
                                                    val targetId = selectedMonthId.ifEmpty {
                                                        state.months.lastOrNull()?.record?.monthId ?: ""
                                                    }
                                                    if (targetId.isNotEmpty()) viewModel.openMonth(targetId)
                                                } else {
                                                    viewModel.selectTab(tab)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        if (!state.isLoaded) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        } else if (!state.config.onboardingCompleted) {
                            OnboardingScreen(
                                initialConfig = state.config,
                                strings = strings,
                                onComplete = { viewModel.completeOnboarding(it) },
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .consumeWindowInsets(innerPadding)
                            )
                        } else {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                                    .consumeWindowInsets(innerPadding)
                            ) {
                                val isWide = maxWidth >= 600.dp
                                Row(modifier = Modifier.fillMaxSize()) {
                                    if (isWide) {
                                        SideNavRail(
                                            activeTab = activeTab,
                                            strings = strings,
                                            onSelectTab = { tab ->
                                                if (tab == MainTab.MONTH) {
                                                    val targetId = selectedMonthId.ifEmpty {
                                                        state.months.lastOrNull()?.record?.monthId ?: ""
                                                    }
                                                    if (targetId.isNotEmpty()) viewModel.openMonth(targetId)
                                                } else {
                                                    viewModel.selectTab(tab)
                                                }
                                            }
                                        )
                                    }

                                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                         AnimatedContent(
                                             targetState = activeTab,
                                             transitionSpec = {
                                                 (fadeIn(animationSpec = tween(220)) +
                                                     slideInVertically(animationSpec = tween(220)) { it / 28 })
                                                     .togetherWith(fadeOut(animationSpec = tween(160)))
                                             },
                                             label = "main_tab_transition"
                                         ) { tab ->
                                             when (tab) {
                                                 MainTab.OVERVIEW -> OverviewScreen(
                                                     state = state,
                                                     strings = strings,
                                                     onOpenOt = { viewModel.selectTab(MainTab.OT) },
                                                     onOpenLoans = { viewModel.selectTab(MainTab.LOANS) },
                                                     onOpenMonth = { mId -> viewModel.openMonth(mId) },
                                                     onAddMonth = { mId -> viewModel.addOrOpenMonth(mId) },
                                                     onUpdateConfigField = { updater -> viewModel.updateConfigField(updater) },
                                                     onBackupClick = { backupJsonLauncher.launch("my-finances-backup.json") },
                                                     onRestoreFileClick = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                                                     onRestoreText = { txt ->
                                                         viewModel.restoreFromBackup(
                                                             rawJson = txt,
                                                             invalidMessage = strings.invalidBackupMsg,
                                                             successMessage = strings.restoreSuccessMsg
                                                         )
                                                     },
                                                     onExportCsvClick = { exportCsvLauncher.launch("my-finances.csv") },
                                                     onResetData = { viewModel.resetAllData() }
                                                 )

                                                 MainTab.OT -> OtScreen(
                                                     state = state,
                                                     strings = strings,
                                                     onSaveOt = { viewModel.saveOtEntry(it) },
                                                     onDeleteOt = { viewModel.deleteOtEntry(it) },
                                                     onShowMessage = { viewModel.emitMessage(it) }
                                                 )

                                                 MainTab.LOANS -> LoansScreen(
                                                     state = state,
                                                     strings = strings,
                                                     onSaveLoan = { viewModel.saveLoan(it) },
                                                     onDeleteLoan = { viewModel.deleteLoan(it) },
                                                     onAddPayment = { lId, amt, dt, nt ->
                                                         viewModel.addLoanPayment(lId, amt, dt, nt)
                                                     },
                                                     onDeletePayment = { pId -> viewModel.deleteLoanPayment(pId) },
                                                     onShowMessage = { viewModel.emitMessage(it) }
                                                 )

                                                 MainTab.MONTH -> MonthDetailScreen(
                                                     state = state,
                                                     selectedMonthId = selectedMonthId,
                                                     strings = strings,
                                                     onSelectMonth = { mId -> viewModel.openMonth(mId) },
                                                     onAddNextMonth = { viewModel.addNextMonth() },
                                                     onOpenOtTab = { viewModel.selectTab(MainTab.OT) },
                                                     onUpdateMonth = { m, updater -> viewModel.updateMonthField(m, updater) },
                                                     onUpdateFixed = { m, key, v -> viewModel.updateFixedExpense(m, key, v) },
                                                     onAddMisc = { mId -> viewModel.addMiscExpense(mId) },
                                                     onUpdateMisc = { item -> viewModel.updateMiscExpense(item) },
                                                     onDeleteMisc = { id -> viewModel.deleteMiscExpense(id) }
                                                 )
                                             }
                                         }
                                     }
                                }
                            }
                        }
                    }
                }

                if (showProfileDialog) {
                    EditProfileDialog(
                        config = state.config,
                        strings = strings,
                        onSave = { updated ->
                            viewModel.updateConfig(updated)
                            showProfileDialog = false
                        },
                        onDismiss = { showProfileDialog = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun ScaffoldTopHeader(
    config: UserConfigEntity,
    strings: AppStrings,
    isDarkTheme: Boolean,
    canOpenProfile: Boolean,
    onOpenProfile: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val ext = LocalFinanceColors.current
    val trimmedName = config.name.trim()
    val initials = if (trimmedName.isNotEmpty()) {
        trimmedName.split(Regex("\\s+")).take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
    } else "৳"
    val subtitle = listOfNotNull(
        config.employeeId.takeIf { it.isNotBlank() }?.let { "ID $it" },
        config.section.takeIf { it.isNotBlank() },
        config.company.takeIf { it.isNotBlank() }
    ).joinToString(" · ").ifEmpty { strings.appSubtitle }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .let { m -> if (canOpenProfile) m.clickable(onClick = onOpenProfile) else m },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Brush.linearGradient(listOf(BurgundyDeep, BurgundyRich, ChampagnePeach))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneBright,
                    fontWeight = FontWeight.Bold
                )
            }
            if (canOpenProfile) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(ChampagnePeach),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = strings.profile,
                        tint = BurgundyDeep,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = trimmedName.ifEmpty { strings.appTitle },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        IconButton(
            onClick = onToggleTheme,
            modifier = Modifier
                .size(48.dp)
                .testTag("theme_toggle_button")
        ) {
            Icon(
                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = if (isDarkTheme) "Light theme" else "Dark theme",
                tint = MaterialTheme.colorScheme.primary
            )
        }
        OutlinedButton(
            onClick = onToggleLanguage,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, ext.border),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier.testTag("language_toggle_button")
        ) {
            Text(
                text = strings.langToggleLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun BottomNavBar(
    activeTab: MainTab,
    strings: AppStrings,
    onSelectTab: (MainTab) -> Unit
) {
    val ext = LocalFinanceColors.current
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = if (ext.isDark) BurgundyDeep else ChampagnePeach.copy(alpha = 0.55f),
        unselectedIconColor = ext.mutedText,
        unselectedTextColor = ext.mutedText
    )
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 4.dp,
        windowInsets = NavigationBarDefaults.windowInsets
    ) {
        NavigationBarItem(
            selected = activeTab == MainTab.OVERVIEW,
            onClick = { onSelectTab(MainTab.OVERVIEW) },
            icon = { Icon(Icons.Rounded.BarChart, contentDescription = strings.navOverview) },
            label = { Text(strings.navOverview, maxLines = 1, fontSize = 11.sp) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = activeTab == MainTab.OT,
            onClick = { onSelectTab(MainTab.OT) },
            icon = { Icon(Icons.Rounded.Schedule, contentDescription = strings.navOt) },
            label = { Text(strings.navOt, maxLines = 1, fontSize = 11.sp) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = activeTab == MainTab.LOANS,
            onClick = { onSelectTab(MainTab.LOANS) },
            icon = { Icon(Icons.Rounded.Handshake, contentDescription = strings.navLoans) },
            label = { Text(strings.navLoans, maxLines = 1, fontSize = 11.sp) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = activeTab == MainTab.MONTH,
            onClick = { onSelectTab(MainTab.MONTH) },
            icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = strings.navMonths) },
            label = { Text(strings.navMonths, maxLines = 1, fontSize = 11.sp) },
            colors = itemColors
        )
    }
}

@Composable
private fun SideNavRail(
    activeTab: MainTab,
    strings: AppStrings,
    onSelectTab: (MainTab) -> Unit
) {
    val ext = LocalFinanceColors.current
    val railColors = NavigationRailItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = if (ext.isDark) BurgundyDeep else ChampagnePeach.copy(alpha = 0.55f),
        unselectedIconColor = ext.mutedText,
        unselectedTextColor = ext.mutedText
    )
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        modifier = Modifier.windowInsetsPadding(
            WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Bottom)
        )
    ) {
        NavigationRailItem(
            selected = activeTab == MainTab.OVERVIEW,
            onClick = { onSelectTab(MainTab.OVERVIEW) },
            icon = { Icon(Icons.Rounded.BarChart, contentDescription = strings.navOverview) },
            label = { Text(strings.navOverview) },
            colors = railColors
        )
        NavigationRailItem(
            selected = activeTab == MainTab.OT,
            onClick = { onSelectTab(MainTab.OT) },
            icon = { Icon(Icons.Rounded.Schedule, contentDescription = strings.navOt) },
            label = { Text(strings.navOt) },
            colors = railColors
        )
        NavigationRailItem(
            selected = activeTab == MainTab.LOANS,
            onClick = { onSelectTab(MainTab.LOANS) },
            icon = { Icon(Icons.Rounded.Handshake, contentDescription = strings.navLoans) },
            label = { Text(strings.navLoans) },
            colors = railColors
        )
        NavigationRailItem(
            selected = activeTab == MainTab.MONTH,
            onClick = { onSelectTab(MainTab.MONTH) },
            icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = strings.navMonths) },
            label = { Text(strings.navMonths) },
            colors = railColors
        )
    }
}

@Composable
private fun EditProfileDialog(
    config: UserConfigEntity,
    strings: AppStrings,
    onSave: (UserConfigEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember(config) { mutableStateOf(config.name) }
    var company by remember(config) { mutableStateOf(config.company) }
    var section by remember(config) { mutableStateOf(config.section) }
    var empId by remember(config) { mutableStateOf(config.employeeId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.profile) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text(strings.yourName) },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    placeholder = { Text(strings.companyOptional) },
                    leadingIcon = { Icon(Icons.Rounded.Business, contentDescription = null) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = section,
                    onValueChange = { section = it },
                    placeholder = { Text(strings.sectionOptional) },
                    leadingIcon = { Icon(Icons.Rounded.WorkOutline, contentDescription = null) },
                    singleLine = true
                )
                OutlinedTextField(
                    value = empId,
                    onValueChange = { empId = it },
                    placeholder = { Text(strings.idOptional) },
                    leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        config.copy(
                            name = name.trim(),
                            company = company.trim(),
                            section = section.trim(),
                            employeeId = empId.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(strings.done)
            }
        }
    )
}

private fun readBoundedTextFromUri(
    context: Context,
    uri: Uri,
    maxBytes: Int
): String? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val sb = StringBuilder()
            val reader = BufferedReader(InputStreamReader(stream, Charsets.UTF_8))
            val buf = CharArray(4096)
            var total = 0
            while (true) {
                val read = reader.read(buf)
                if (read == -1) break
                total += read
                if (total > maxBytes) return null
                sb.append(buf, 0, read)
            }
            sb.toString()
        }
    } catch (_: Exception) {
        null
    }
}
