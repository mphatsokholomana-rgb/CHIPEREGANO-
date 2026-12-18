package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ContributionRecord
import com.example.data.model.GroupSettings
import com.example.data.model.PayoutMonth
import com.example.domain.ReportCalculator
import com.example.ui.ChipereganoUiState
import com.example.ui.components.AdminControlBar
import com.example.ui.components.AdminMonthEditorSection
import com.example.ui.components.AdminSettingsEditorCard
import com.example.ui.theme.DangerLight
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.LiveMint
import com.example.ui.theme.MutedIceBlue
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDark
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealBright
import com.example.ui.theme.TealPrimary

@Composable
fun AnnouncementsScreen(
    state: ChipereganoUiState.Ready,
    onSaveSettings: (GroupSettings, String) -> Unit,
    onBackToDashboard: () -> Unit,
) {
    BackHandler { onBackToDashboard() }

    var draftAnnouncement by remember(state.data.announcement) { mutableStateOf(state.data.announcement) }
    var draftRule by remember(state.data.settings.dueDateRule) { mutableStateOf(state.data.settings.dueDateRule) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "ann_header") {
            SectionHeaderCard(
                title = "ANNOUNCEMENTS & GROUP RULES",
                subtitle = "Monthly payment deadline, special arrangements, and latest updates.",
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        item(key = "ann_live") {
            AnnouncementBanner(
                announcement = state.data.announcement.ifBlank { "No active group announcement right now." },
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        item(key = "ann_rule") {
            RuleBanner(
                dueDateRule = state.data.settings.dueDateRule,
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        if (state.data.settings.specialArrangement.isNotBlank()) {
            item(key = "ann_special") {
                SpecialArrangementBanner(
                    text = state.data.settings.specialArrangement,
                    modifier = Modifier.widthIn(max = 960.dp),
                )
            }
        }

        if (state.isEditingMode) {
            item(key = "ann_editor") {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 960.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NavyCard,
                    border = BorderStroke(1.5.dp, GoldPrimary),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "UPDATE ANNOUNCEMENT & RULE",
                            color = GoldPrimary,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        OutlinedTextField(
                            value = draftAnnouncement,
                            onValueChange = { draftAnnouncement = it },
                            label = { Text("Announcement (leave blank to clear)") },
                            minLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PureWhite,
                                unfocusedTextColor = PureWhite,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = GoldSoft.copy(alpha = 0.55f),
                                focusedLabelColor = GoldPrimary,
                                unfocusedLabelColor = MutedIceBlue,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = draftRule,
                            onValueChange = { draftRule = it },
                            label = { Text("Monthly Due Date Rule") },
                            minLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PureWhite,
                                unfocusedTextColor = PureWhite,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = GoldSoft.copy(alpha = 0.55f),
                                focusedLabelColor = GoldPrimary,
                                unfocusedLabelColor = MutedIceBlue,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                onSaveSettings(
                                    state.data.settings.copy(dueDateRule = draftRule),
                                    draftAnnouncement,
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = NavyDark,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text("Publish to Cloud Firestore", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPanelScreen(
    state: ChipereganoUiState.Ready,
    onTogglePreview: () -> Unit,
    onResetDefaults: () -> Unit,
    onSaveSettings: (GroupSettings, String) -> Unit,
    onUpdateMonthPot: (PayoutMonth, Long) -> Unit,
    onUpdateMonthStatus: (PayoutMonth, String) -> Unit,
    onOpenReport: (String) -> Unit,
    onTogglePaid: (ContributionRecord, Boolean) -> Unit,
    onSaveContribution: (ContributionRecord) -> Unit,
    onAddMember: (String, Int) -> Unit,
    onDeleteMember: (ContributionRecord) -> Unit,
    onSignInWithGoogle: () -> Unit,
    onBackToDashboard: () -> Unit,
) {
    BackHandler { onBackToDashboard() }

    if (!state.isAdminUser) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "admin_locked_card") {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NavyCard,
                    border = BorderStroke(1.5.dp, GoldPrimary),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(24.dp),
                            )
                            Text(
                                text = "ADMIN PANEL ACCESS",
                                color = GoldPrimary,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                        Text(
                            text = "Only the group Admin (${state.data.settings.adminEmail}) can update group settings, contributions, payouts, and auto-generated reports.",
                            color = PureWhite,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (!state.isCloudSession) {
                            Button(
                                onClick = onSignInWithGoogle,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldPrimary,
                                    contentColor = NavyDark,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                            ) {
                                Text("Sign in with Google as Admin", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        OutlinedButton(
                            onClick = onBackToDashboard,
                            border = BorderStroke(1.dp, TealBright),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = LiveMint),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text("Back to Dashboard", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "admin_panel_bar") {
            AdminControlBar(
                previewMemberView = state.previewMemberView,
                adminEmail = state.currentUserEmail,
                onTogglePreview = onTogglePreview,
                onResetDefaults = onResetDefaults,
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        item(key = "admin_panel_settings") {
            AdminSettingsEditorCard(
                settings = state.data.settings,
                announcement = state.data.announcement,
                onSaveSettings = onSaveSettings,
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        items(items = state.data.payouts, key = { it.monthId }) { month ->
            val members = state.data.contributionsByMonth[month.monthId].orEmpty()
            val report = ReportCalculator.computeMonthReport(month, members)
            Surface(
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NavyCard,
                border = BorderStroke(1.5.dp, GoldBorder),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${month.shortName} • ${month.label}",
                            color = GoldPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        StatusBadge(status = month.status)
                    }
                    AdminMonthEditorSection(
                        month = month,
                        members = members,
                        report = report,
                        onUpdateMonthPot = { pot -> onUpdateMonthPot(month, pot) },
                        onUpdateMonthStatus = { status -> onUpdateMonthStatus(month, status) },
                        onOpenReport = { onOpenReport(month.monthId) },
                        onTogglePaid = onTogglePaid,
                        onSaveContribution = onSaveContribution,
                        onAddMember = { onAddMember(month.monthId, members.size) },
                        onDeleteMember = onDeleteMember,
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    state: ChipereganoUiState.Ready,
    onOpenMemberSelector: () -> Unit,
    onSignInWithGoogle: () -> Unit,
    onLogout: () -> Unit,
    onBackToDashboard: () -> Unit,
) {
    BackHandler { onBackToDashboard() }

    val settings = state.data.settings

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "settings_header") {
            SectionHeaderCard(
                title = "SETTINGS & ACCOUNT",
                subtitle = "Manage your member highlight profile and cloud sync session.",
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        item(key = "settings_account") {
            Surface(
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NavyCard,
                border = BorderStroke(1.5.dp, GoldBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "SESSION STATUS",
                        color = GoldPrimary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = if (state.isCloudSession) {
                            "Signed in with Google (${state.currentUserEmail})"
                        } else {
                            "Logged in as Member: ${state.data.selectedMemberName ?: state.currentUserDisplayName}"
                        },
                        color = PureWhite,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (state.isAdminUser) {
                            "Role: Group Admin • Live Firestore Read & Write"
                        } else if (state.isCloudSession) {
                            "Role: Verified Member • Live Cloud Firestore Sync"
                        } else {
                            "Role: Member Mode • Using offline group schedule. Sign in with Google for live Cloud Firestore sync."
                        },
                        color = MutedIceBlue,
                        style = MaterialTheme.typography.bodySmall,
                    )

                    if (!state.isCloudSession) {
                        Button(
                            onClick = onSignInWithGoogle,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = NavyDark,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sign in with Google for Live Sync", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        item(key = "settings_member_filter") {
            Surface(
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NavyCard,
                border = BorderStroke(1.5.dp, TealBright),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "MEMBER SCHEDULE HIGHLIGHT",
                        color = LiveMint,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = state.data.selectedMemberName?.let {
                            "Currently highlighting: $it"
                        } ?: "No member highlighted (showing full group).",
                        color = PureWhite,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(
                        onClick = onOpenMemberSelector,
                        border = BorderStroke(1.dp, LiveMint),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = LiveMint),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Choose / Change Member Name", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item(key = "settings_group_info") {
            Surface(
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NavyCard,
                border = BorderStroke(1.dp, GoldBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "${settings.groupName} ${settings.groupSub}",
                        color = GoldPrimary,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text("Cycle: ${settings.fullPeriodText}", color = PureWhite, style = MaterialTheme.typography.bodySmall)
                    Text("Admin Email: ${settings.adminEmail}", color = MutedIceBlue, style = MaterialTheme.typography.bodySmall)
                    Text("Motto: \"${settings.slogan}\"", color = GoldSoft, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item(key = "settings_logout") {
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DangerRed,
                    contentColor = PureWhite,
                ),
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout", fontWeight = FontWeight.ExtraBold, color = PureWhite)
            }
        }
    }
}
