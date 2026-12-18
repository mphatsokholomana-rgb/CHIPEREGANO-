package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutGoogle
import com.example.data.ChipereganoData
import com.example.data.ChipereganoFirestoreRepository
import com.example.data.DefaultSeedData
import com.example.data.model.ContributionRecord
import com.example.data.model.GroupSettings
import com.example.data.model.PayoutMonth
import com.example.domain.ReportCalculator
import com.example.ui.ChipereganoUiState
import com.example.ui.ChipereganoViewModel
import com.example.ui.components.ChipereganoDrawerContent
import com.example.ui.components.ChipereganoTopBar
import com.example.ui.components.HorizontalTopNavBar
import com.example.ui.components.MarqueeBanner
import com.example.ui.components.MemberSelectDialog
import com.example.ui.components.ResetDefaultsConfirmDialog
import com.example.ui.navigation.DrawerSection
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AnnouncementsScreen
import com.example.ui.screens.AutoReportsScreen
import com.example.ui.screens.ChipereganoAuthScreen
import com.example.ui.screens.ContributionsTrackerScreen
import com.example.ui.screens.HomeScheduleScreen
import com.example.ui.screens.MembersDirectoryScreen
import com.example.ui.screens.MonthlyReportScreen
import com.example.ui.screens.PayoutsRotationScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ViewMemberScreen
import com.example.ui.theme.ChipereganoTheme
import com.example.ui.theme.DangerLight
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MutedIceBlue
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.NavyGlowTop
import com.example.ui.theme.PureWhite
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }
        val darkScrim = NavyDark.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkScrim),
            navigationBarStyle = SystemBarStyle.dark(darkScrim),
        )
        setContent {
            ChipereganoTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var memberSessionName by rememberSaveable { mutableStateOf<String?>(null) }

    val user = currentUser
    when {
        user != null -> {
            key(user.uid) {
                ChipereganoAuthenticatedApp(
                    user = user,
                    onSignedOut = { memberSessionName = null },
                )
            }
        }

        memberSessionName != null -> {
            key(memberSessionName) {
                ChipereganoMemberSessionApp(
                    initialMemberName = memberSessionName!!,
                    onLogout = { memberSessionName = null },
                )
            }
        }

        else -> {
            ChipereganoAuthScreen(
                onAuthSuccess = {},
                onMemberLogin = { name -> memberSessionName = name },
            )
        }
    }
}

@Composable
fun ChipereganoAuthenticatedApp(
    user: FirebaseUser,
    onSignedOut: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: ChipereganoViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                ChipereganoViewModel(
                    repository = ChipereganoFirestoreRepository(db),
                    currentUserId = user.uid,
                    currentUserEmail = user.email.orEmpty(),
                    currentUserDisplayName = user.displayName.orEmpty(),
                    isEmailVerified = user.isEmailVerified,
                )
            }
        },
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val showMemberDialog by viewModel.showMemberSelectDialog.collectAsStateWithLifecycle()
    var showResetConfirm by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.toastMessages.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val performSignOut: () -> Unit = {
        signOutGoogle(
            credentialManager = credentialManager,
            scope = scope,
            onSignOutComplete = onSignedOut,
        )
    }

    ChipereganoAppShell(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        showMemberDialog = showMemberDialog,
        showResetConfirm = showResetConfirm,
        onSelectSection = viewModel::selectSection,
        onOpenReport = viewModel::openReport,
        onBackFromReport = viewModel::backFromReport,
        onBackToDashboard = viewModel::backToHome,
        onOpenMemberSelector = viewModel::openMemberSelector,
        onDismissMemberSelector = viewModel::dismissMemberSelector,
        onSelectMemberFilter = viewModel::selectMemberFilter,
        onTogglePreview = viewModel::togglePreviewMemberView,
        onEnterEditFromReport = viewModel::enterEditContributionsFromReport,
        onRequestResetDefaults = { showResetConfirm = true },
        onConfirmResetDefaults = {
            showResetConfirm = false
            viewModel.resetDefaults()
        },
        onDismissResetDefaults = { showResetConfirm = false },
        onSaveSettings = viewModel::saveSettings,
        onUpdateMonthPot = viewModel::updateMonthPot,
        onUpdateMonthStatus = viewModel::updateMonthStatus,
        onTogglePaid = viewModel::toggleContributionPaid,
        onSaveContribution = viewModel::saveContribution,
        onAddMember = viewModel::addMember,
        onDeleteMember = viewModel::deleteMember,
        onNotifyMessage = viewModel::notifyMessage,
        onSignInWithGoogle = {},
        onSignOut = performSignOut,
    )
}

@Composable
fun ChipereganoMemberSessionApp(
    initialMemberName: String,
    onLogout: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedMemberName by rememberSaveable { mutableStateOf<String?>(initialMemberName) }
    var activeSection by remember { mutableStateOf(DrawerSection.DASHBOARD) }
    var activeReportMonthId by remember { mutableStateOf<String?>(null) }
    var showMemberDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val memberData = remember(selectedMemberName) {
        ChipereganoData(
            settings = DefaultSeedData.defaultSettings(),
            announcement = "",
            members = DefaultSeedData.defaultMembers(),
            payouts = DefaultSeedData.defaultPayoutMonths(),
            contributionsByMonth = DefaultSeedData.defaultContributions().groupBy { it.monthId },
            selectedMemberName = selectedMemberName,
            isSeededInCloud = false,
        )
    }

    val readyState = ChipereganoUiState.Ready(
        data = memberData,
        activeReportMonthId = activeReportMonthId,
        activeSection = activeSection,
        isAdminUser = false,
        isCloudSession = false,
        previewMemberView = false,
        currentUserEmail = "",
        currentUserDisplayName = selectedMemberName ?: initialMemberName,
    )

    val notify: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    ChipereganoAppShell(
        uiState = readyState,
        snackbarHostState = snackbarHostState,
        showMemberDialog = showMemberDialog,
        showResetConfirm = false,
        onSelectSection = { section ->
            activeReportMonthId = null
            activeSection = section
        },
        onOpenReport = { monthId -> activeReportMonthId = monthId },
        onBackFromReport = { activeReportMonthId = null },
        onBackToDashboard = {
            activeReportMonthId = null
            activeSection = DrawerSection.DASHBOARD
        },
        onOpenMemberSelector = { showMemberDialog = true },
        onDismissMemberSelector = { showMemberDialog = false },
        onSelectMemberFilter = { name ->
            showMemberDialog = false
            selectedMemberName = name?.trim()?.takeIf { it.isNotEmpty() }
            notify(
                if (selectedMemberName != null) {
                    "Highlighting schedule for $selectedMemberName"
                } else {
                    "Showing all members"
                },
            )
        },
        onTogglePreview = {},
        onEnterEditFromReport = {},
        onRequestResetDefaults = {},
        onConfirmResetDefaults = {},
        onDismissResetDefaults = {},
        onSaveSettings = { _, _ -> },
        onUpdateMonthPot = { _, _ -> },
        onUpdateMonthStatus = { _, _ -> },
        onTogglePaid = { _, _ -> },
        onSaveContribution = {},
        onAddMember = { _, _ -> },
        onDeleteMember = {},
        onNotifyMessage = notify,
        onSignInWithGoogle = {
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { notify("Signed in with Google! Live sync enabled.") },
                onAuthError = { err -> notify(err) },
                scope = scope,
            )
        },
        onSignOut = onLogout,
    )
}

@Composable
private fun ChipereganoAppShell(
    uiState: ChipereganoUiState,
    snackbarHostState: SnackbarHostState,
    showMemberDialog: Boolean,
    showResetConfirm: Boolean,
    onSelectSection: (DrawerSection) -> Unit,
    onOpenReport: (String) -> Unit,
    onBackFromReport: () -> Unit,
    onBackToDashboard: () -> Unit,
    onOpenMemberSelector: () -> Unit,
    onDismissMemberSelector: () -> Unit,
    onSelectMemberFilter: (String?) -> Unit,
    onTogglePreview: () -> Unit,
    onEnterEditFromReport: () -> Unit,
    onRequestResetDefaults: () -> Unit,
    onConfirmResetDefaults: () -> Unit,
    onDismissResetDefaults: () -> Unit,
    onSaveSettings: (GroupSettings, String) -> Unit,
    onUpdateMonthPot: (PayoutMonth, Long) -> Unit,
    onUpdateMonthStatus: (PayoutMonth, String) -> Unit,
    onTogglePaid: (ContributionRecord, Boolean) -> Unit,
    onSaveContribution: (ContributionRecord) -> Unit,
    onAddMember: (String, Int) -> Unit,
    onDeleteMember: (ContributionRecord) -> Unit,
    onNotifyMessage: (String) -> Unit,
    onSignInWithGoogle: () -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val readyState = uiState as? ChipereganoUiState.Ready
    val activeReportMonth = readyState?.let { ready ->
        ready.activeReportMonthId?.let { id ->
            ready.data.payouts.firstOrNull { it.monthId == id }
        }
    }

    val shareScheduleText: () -> Unit = {
        if (readyState != null) {
            val shareText = if (activeReportMonth != null) {
                ReportCalculator.buildPlainTextReport(
                    activeReportMonth,
                    readyState.data.contributionsByMonth[activeReportMonth.monthId].orEmpty(),
                )
            } else {
                ReportCalculator.buildScheduleShareText(
                    readyState.data.settings,
                    readyState.data.payouts,
                    readyState.data.contributionsByMonth,
                )
            }
            sharePlainText(
                context = context,
                title = "${readyState.data.settings.groupName} ${readyState.data.settings.groupSub}",
                text = shareText,
            )
        }
    }

    val userDisplayLabel = readyState?.let {
        it.data.selectedMemberName
            ?: it.currentUserDisplayName.ifBlank { it.currentUserEmail.ifBlank { "Member" } }
    } ?: "Chiperegano"

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = readyState != null,
        drawerContent = {
            ChipereganoDrawerContent(
                activeSection = readyState?.activeSection ?: DrawerSection.DASHBOARD,
                isAdminUser = readyState?.isAdminUser == true,
                isCloudSynced = readyState?.isCloudSession == true,
                userDisplayLabel = userDisplayLabel,
                settings = readyState?.data?.settings ?: DefaultSeedData.defaultSettings(),
                onSelectSection = { section ->
                    scope.launch { drawerState.close() }
                    onSelectSection(section)
                },
                onLogoutClick = {
                    scope.launch { drawerState.close() }
                    onSignOut()
                },
            )
        },
    ) {
        Scaffold(
            containerColor = NavyBackground,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Column {
                    ChipereganoTopBar(
                        isAdminUser = readyState?.isAdminUser == true,
                        isCloudSynced = readyState?.isCloudSession == true,
                        selectedMemberFilter = readyState?.data?.selectedMemberName,
                        onMenuClick = {
                            scope.launch { drawerState.open() }
                        },
                        onBrandClick = onBackToDashboard,
                        onMemberClick = onOpenMemberSelector,
                        onShareClick = shareScheduleText,
                        onSignOutClick = onSignOut,
                    )
                    if (readyState != null) {
                        HorizontalTopNavBar(
                            activeSection = readyState.activeSection,
                            onSelectSection = onSelectSection,
                        )
                    }
                    MarqueeBanner()
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(NavyGlowTop, NavyBackground, NavyDeepest),
                        ),
                    )
                    .padding(innerPadding),
            ) {
                when (val state = uiState) {
                    ChipereganoUiState.Loading -> {
                        CircularProgressIndicator(
                            color = GoldPrimary,
                            modifier = Modifier.align(Alignment.Center),
                        )
                    }

                    is ChipereganoUiState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = NavyCard,
                            border = BorderStroke(1.5.dp, DangerRed),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .widthIn(max = 420.dp)
                                .padding(20.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Unable to Sync Firestore",
                                    color = DangerLight,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = state.message,
                                    color = MutedIceBlue,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onSignOut,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldPrimary,
                                        contentColor = NavyDark,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                ) {
                                    Text("Sign Out & Retry", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }

                    is ChipereganoUiState.Ready -> {
                        if (activeReportMonth != null) {
                            MonthlyReportScreen(
                                state = state,
                                month = activeReportMonth,
                                onSelectMonth = onOpenReport,
                                onBackHome = onBackFromReport,
                                onEditContributions = onEnterEditFromReport,
                                onCopyReport = { reportText ->
                                    copyToClipboard(context, reportText)
                                    onNotifyMessage("Report copied! Ready to paste in WhatsApp.")
                                },
                                onShareReport = { reportText ->
                                    sharePlainText(
                                        context = context,
                                        title = "${activeReportMonth.label} Report",
                                        text = reportText,
                                    )
                                },
                            )
                        } else {
                            when (state.activeSection) {
                                DrawerSection.DASHBOARD -> {
                                    HomeScheduleScreen(
                                        state = state,
                                        onOpenReport = onOpenReport,
                                        onJoinWhatsAppGroup = {
                                            openWhatsAppGroup(context, onNotifyMessage)
                                        },
                                        onViewReports = {
                                            onSelectSection(DrawerSection.AUTO_REPORTS)
                                        },
                                        onViewMember = {
                                            onSelectSection(DrawerSection.VIEW_MEMBER)
                                        },
                                        onTogglePreview = onTogglePreview,
                                        onResetDefaults = onRequestResetDefaults,
                                        onSaveSettings = onSaveSettings,
                                        onUpdateMonthPot = onUpdateMonthPot,
                                        onUpdateMonthStatus = onUpdateMonthStatus,
                                        onTogglePaid = onTogglePaid,
                                        onSaveContribution = onSaveContribution,
                                        onAddMember = onAddMember,
                                        onDeleteMember = onDeleteMember,
                                        onClearMemberFilter = { onSelectMemberFilter(null) },
                                    )
                                }

                                DrawerSection.MEMBERS -> {
                                    MembersDirectoryScreen(
                                        state = state,
                                        onSelectMemberFilter = onSelectMemberFilter,
                                        onBackToDashboard = onBackToDashboard,
                                    )
                                }

                                DrawerSection.CONTRIBUTIONS -> {
                                    ContributionsTrackerScreen(
                                        state = state,
                                        onOpenReport = onOpenReport,
                                        onCopyReport = { reportText ->
                                            copyToClipboard(context, reportText)
                                            onNotifyMessage("Report copied! Ready to paste in WhatsApp.")
                                        },
                                        onShareWhatsApp = { reportText ->
                                            sharePlainText(
                                                context = context,
                                                title = "Chiperegano Monthly Report",
                                                text = reportText,
                                            )
                                        },
                                        onTogglePaid = onTogglePaid,
                                        onBackToDashboard = onBackToDashboard,
                                    )
                                }

                                DrawerSection.PAYOUTS -> {
                                    PayoutsRotationScreen(
                                        state = state,
                                        onOpenReport = onOpenReport,
                                        onShareWhatsApp = shareScheduleText,
                                        onBackToDashboard = onBackToDashboard,
                                    )
                                }

                                DrawerSection.ANNOUNCEMENTS -> {
                                    AnnouncementsScreen(
                                        state = state,
                                        onSaveSettings = onSaveSettings,
                                        onBackToDashboard = onBackToDashboard,
                                    )
                                }

                                DrawerSection.VIEW_MEMBER -> {
                                    ViewMemberScreen(
                                        state = state,
                                        onSelectMemberHighlight = onSelectMemberFilter,
                                        onOpenMonthReport = onOpenReport,
                                        onBackToDashboard = onBackToDashboard,
                                    )
                                }

                                DrawerSection.AUTO_REPORTS -> {
                                    AutoReportsScreen(
                                        state = state,
                                        onOpenMonthReport = onOpenReport,
                                        onBackToDashboard = onBackToDashboard,
                                    )
                                }

                                DrawerSection.ADMIN_PANEL -> {
                                    AdminPanelScreen(
                                        state = state,
                                        onTogglePreview = onTogglePreview,
                                        onResetDefaults = onRequestResetDefaults,
                                        onSaveSettings = onSaveSettings,
                                        onUpdateMonthPot = onUpdateMonthPot,
                                        onUpdateMonthStatus = onUpdateMonthStatus,
                                        onOpenReport = onOpenReport,
                                        onTogglePaid = onTogglePaid,
                                        onSaveContribution = onSaveContribution,
                                        onAddMember = onAddMember,
                                        onDeleteMember = onDeleteMember,
                                        onSignInWithGoogle = onSignInWithGoogle,
                                        onBackToDashboard = onBackToDashboard,
                                    )
                                }

                                DrawerSection.SETTINGS -> {
                                    SettingsScreen(
                                        state = state,
                                        onOpenMemberSelector = onOpenMemberSelector,
                                        onSignInWithGoogle = onSignInWithGoogle,
                                        onLogout = onSignOut,
                                        onBackToDashboard = onBackToDashboard,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMemberDialog && readyState != null) {
        val uniqueNames = remember(readyState.data.members, readyState.data.contributionsByMonth) {
            val fromMembers = readyState.data.members.map { it.name.trim() }.filter { it.isNotEmpty() }
            if (fromMembers.isNotEmpty()) {
                fromMembers.distinct()
            } else {
                readyState.data.contributionsByMonth.values
                    .flatten()
                    .map { it.name.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
            }
        }
        MemberSelectDialog(
            selectedMember = readyState.data.selectedMemberName,
            availableMembers = uniqueNames,
            onSelectMember = onSelectMemberFilter,
            onDismiss = onDismissMemberSelector,
        )
    }

    if (showResetConfirm) {
        ResetDefaultsConfirmDialog(
            onConfirm = onConfirmResetDefaults,
            onDismiss = onDismissResetDefaults,
        )
    }
}

private const val WHATSAPP_GROUP_INVITE_URL =
    "https://chat.whatsapp.com/I4Z4eRxhi9vEZ4WyttOc0x?s=cl&p=a&iam=2"

private fun openWhatsAppGroup(context: Context, onError: (String) -> Unit) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(WHATSAPP_GROUP_INVITE_URL))
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        onError("Unable to open WhatsApp link on this device.")
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("Chiperegano Report", text))
}

private fun sharePlainText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share $title"))
}
