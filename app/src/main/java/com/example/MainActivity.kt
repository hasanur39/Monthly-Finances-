package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.theme.CoffeeBrown
import com.example.ui.theme.EspressoDark
import com.example.ui.theme.HeroText
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.MyFinancesTheme
import com.example.ui.theme.WarmGold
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
            val state by viewModel.dashboardState.collectAsStateWithLifecycle()
            val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
            val selectedMonthId by viewModel.selectedMonthId.collectAsStateWithLifecycle()
            val isBn = state.config.languageCode == "bn"
            val strings = remember(isBn) { AppStrings(isBn) }

            MyFinancesTheme(isBengali = isBn) {
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val context = LocalContext.current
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

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                ScaffoldTopHeader(
                                    config = state.config,
                                    strings = strings,
                                    canOpenProfile = state.config.onboardingCompleted,
                                    onOpenProfile = { showProfileDialog = true },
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
                            CircularProgressIndicator(color = EspressoDark)
                        }
                    } else if (!state.config.onboardingCompleted) {
                        OnboardingScreen(
                            initialConfig = state.config,
                            strings = strings,
                            onComplete = { viewModel.completeOnboarding(it) },
                            modifier = Modifier.padding(innerPadding)
                        )
                    } else {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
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
                                    when (activeTab) {
                                        MainTab.OVERVIEW -> OverviewScreen(
                                            state = state,
                                            strings = strings,
                                            onOpenOt = { viewModel.selectTab(MainTab.OT) },
                                            onOpenLoans = { viewModel.selectTab(MainTab.LOANS) },
                                            onOpenMonth = { mId -> viewModel.openMonth(mId) },
                                            onAddMonth = { mId -> viewModel.addOrOpenMonth(mId) },
                                            onUpdateConfig = { viewModel.updateConfig(it) },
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
    canOpenProfile: Boolean,
    onOpenProfile: () -> Unit,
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
                .size(46.dp)
                .let { m -> if (canOpenProfile) m.clickable(onClick = onOpenProfile) else m }
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Brush.linearGradient(listOf(EspressoDark, CoffeeBrown))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleMedium,
                    color = HeroText,
                    fontWeight = FontWeight.Bold
                )
            }
            if (canOpenProfile) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(WarmGold),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = strings.profile,
                        tint = EspressoDark,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = trimmedName.ifEmpty { strings.appTitle },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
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
        Spacer(modifier = Modifier.width(8.dp))
        OutlinedButton(
            onClick = onToggleLanguage,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, ext.border),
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
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        NavigationBarItem(
            selected = activeTab == MainTab.OVERVIEW,
            onClick = { onSelectTab(MainTab.OVERVIEW) },
            icon = { Icon(Icons.Rounded.BarChart, contentDescription = strings.navOverview) },
            label = { Text(strings.navOverview, maxLines = 1, fontSize = 11.sp) }
        )
        NavigationBarItem(
            selected = activeTab == MainTab.OT,
            onClick = { onSelectTab(MainTab.OT) },
            icon = { Icon(Icons.Rounded.Schedule, contentDescription = strings.navOt) },
            label = { Text(strings.navOt, maxLines = 1, fontSize = 11.sp) }
        )
        NavigationBarItem(
            selected = activeTab == MainTab.LOANS,
            onClick = { onSelectTab(MainTab.LOANS) },
            icon = { Icon(Icons.Rounded.Handshake, contentDescription = strings.navLoans) },
            label = { Text(strings.navLoans, maxLines = 1, fontSize = 11.sp) }
        )
        NavigationBarItem(
            selected = activeTab == MainTab.MONTH,
            onClick = { onSelectTab(MainTab.MONTH) },
            icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = strings.navMonths) },
            label = { Text(strings.navMonths, maxLines = 1, fontSize = 11.sp) }
        )
    }
}

@Composable
private fun SideNavRail(
    activeTab: MainTab,
    strings: AppStrings,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
        NavigationRailItem(
            selected = activeTab == MainTab.OVERVIEW,
            onClick = { onSelectTab(MainTab.OVERVIEW) },
            icon = { Icon(Icons.Rounded.BarChart, contentDescription = strings.navOverview) },
            label = { Text(strings.navOverview) }
        )
        NavigationRailItem(
            selected = activeTab == MainTab.OT,
            onClick = { onSelectTab(MainTab.OT) },
            icon = { Icon(Icons.Rounded.Schedule, contentDescription = strings.navOt) },
            label = { Text(strings.navOt) }
        )
        NavigationRailItem(
            selected = activeTab == MainTab.LOANS,
            onClick = { onSelectTab(MainTab.LOANS) },
            icon = { Icon(Icons.Rounded.Handshake, contentDescription = strings.navLoans) },
            label = { Text(strings.navLoans) }
        )
        NavigationRailItem(
            selected = activeTab == MainTab.MONTH,
            onClick = { onSelectTab(MainTab.MONTH) },
            icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = strings.navMonths) },
            label = { Text(strings.navMonths) }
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
                colors = ButtonDefaults.buttonColors(containerColor = EspressoDark, contentColor = HeroText)
            ) {
                Text(strings.done)
            }
        }
    )
}

private fun readBoundedTextFromUri(
    context: android.content.Context,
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
