package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ContributionRecord
import com.example.data.model.GroupSettings
import com.example.data.model.PayoutMonth
import com.example.domain.CycleProgress
import com.example.domain.MonthReport
import com.example.domain.ReportCalculator
import com.example.ui.ChipereganoUiState
import com.example.ui.components.AdminControlBar
import com.example.ui.components.AdminMonthEditorSection
import com.example.ui.components.AdminSettingsEditorCard
import com.example.ui.components.ChipereganoLogoCard
import com.example.ui.components.WelcomeBannerCard
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.GreenCompleted
import com.example.ui.theme.LiveMint
import com.example.ui.theme.MintSubtle
import com.example.ui.theme.MintText
import com.example.ui.theme.MutedIceBlue
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavySubCard
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealBright
import com.example.ui.theme.TealDark
import com.example.ui.theme.TealMint
import com.example.ui.theme.TealPrimary

@Composable
fun HomeScheduleScreen(
    state: ChipereganoUiState.Ready,
    onOpenReport: (String) -> Unit,
    onJoinWhatsAppGroup: () -> Unit,
    onViewReports: () -> Unit,
    onViewMember: () -> Unit,
    onTogglePreview: () -> Unit,
    onResetDefaults: () -> Unit,
    onSaveSettings: (GroupSettings, String) -> Unit,
    onUpdateMonthPot: (PayoutMonth, Long) -> Unit,
    onUpdateMonthStatus: (PayoutMonth, String) -> Unit,
    onTogglePaid: (ContributionRecord, Boolean) -> Unit,
    onSaveContribution: (ContributionRecord) -> Unit,
    onAddMember: (String, Int) -> Unit,
    onDeleteMember: (ContributionRecord) -> Unit,
    onClearMemberFilter: () -> Unit,
) {
    val settings = state.data.settings
    val months = state.data.payouts
    val progress = ReportCalculator.computeCycleProgress(settings, months)
    val rotationSummary = ReportCalculator.computeRotationSummary(months, state.data.contributionsByMonth)
    val selectedMember = state.data.selectedMemberName
    val welcomeName = selectedMember
        ?: state.currentUserDisplayName.ifBlank { "" }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 660.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "welcome_banner") {
                WelcomeBannerCard(
                    userName = welcomeName,
                    isAdminUser = state.isAdminUser,
                    onJoinWhatsAppGroup = onJoinWhatsAppGroup,
                    onViewReports = onViewReports,
                    onViewMember = onViewMember,
                    modifier = Modifier.widthIn(max = 960.dp),
                )
            }

            if (state.isAdminUser) {
                item(key = "admin_bar") {
                    AdminControlBar(
                        previewMemberView = state.previewMemberView,
                        adminEmail = state.currentUserEmail,
                        onTogglePreview = onTogglePreview,
                        onResetDefaults = onResetDefaults,
                        modifier = Modifier.widthIn(max = 960.dp),
                    )
                }
            } else if (!state.data.isSeededInCloud) {
                item(key = "awaiting_seed") {
                    SpecialArrangementBanner(
                        text = if (state.isCloudSession) {
                            "Showing the default Chiperegano schedule. Admin (${settings.adminEmail}) can sign in to initialize cloud sync."
                        } else {
                            "Viewing Member schedule as ${welcomeName.ifBlank { "Member" }}. Sign in with Google in Settings for live Cloud Firestore sync."
                        },
                        modifier = Modifier.widthIn(max = 960.dp),
                    )
                }
            }

            item(key = "hero_logo") {
                ChipereganoLogoCard(
                    settings = settings,
                    modifier = Modifier.widthIn(max = 960.dp),
                )
            }

            if (state.isEditingMode) {
                item(key = "admin_settings") {
                    AdminSettingsEditorCard(
                        settings = settings,
                        announcement = state.data.announcement,
                        onSaveSettings = onSaveSettings,
                        modifier = Modifier.widthIn(max = 960.dp),
                    )
                }
            }

            if (state.data.announcement.isNotBlank()) {
                item(key = "announcement_banner") {
                    AnnouncementBanner(
                        announcement = state.data.announcement,
                        modifier = Modifier.widthIn(max = 960.dp),
                    )
                }
            }

            item(key = "rule_banner") {
                RuleBanner(
                    dueDateRule = settings.dueDateRule,
                    modifier = Modifier.widthIn(max = 960.dp),
                )
            }

            if (selectedMember != null) {
                item(key = "member_personal_card") {
                    MemberHighlightBanner(
                        memberName = selectedMember,
                        months = months,
                        contributionsByMonth = state.data.contributionsByMonth,
                        onClear = onClearMemberFilter,
                        modifier = Modifier.widthIn(max = 960.dp),
                    )
                }
            }

            item(key = "summary_grid") {
                SummaryMetricsGrid(
                    settings = settings,
                    isWide = isWide,
                    modifier = Modifier.widthIn(max = 960.dp),
                )
            }

            item(key = "cycle_progress") {
                CycleProgressCard(
                    progress = progress,
                    modifier = Modifier.widthIn(max = 960.dp),
                )
            }

            item(key = "rotation_tracker") {
                RotationTrackerCard(
                    summary = rotationSummary,
                    onOpenMonthReport = onOpenReport,
                    modifier = Modifier.widthIn(max = 960.dp),
                )
            }

            item(key = "schedule_header") {
                Row(
                    modifier = Modifier
                        .widthIn(max = 960.dp)
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.payout_schedule_title).uppercase(),
                        color = GoldPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                    )
                    Text(
                        text = stringResource(R.string.payout_schedule_hint),
                        color = MutedIceBlue,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            items(items = months, key = { it.monthId }) { month ->
                val members = state.data.contributionsByMonth[month.monthId].orEmpty()
                val report = ReportCalculator.computeMonthReport(month, members)
                MonthScheduleCard(
                    month = month,
                    members = members,
                    report = report,
                    isEditingMode = state.isEditingMode,
                    isWide = isWide,
                    selectedMemberFilter = selectedMember,
                    onOpenReport = { onOpenReport(month.monthId) },
                    onUpdateMonthPot = { pot -> onUpdateMonthPot(month, pot) },
                    onUpdateMonthStatus = { status -> onUpdateMonthStatus(month, status) },
                    onTogglePaid = onTogglePaid,
                    onSaveContribution = onSaveContribution,
                    onAddMember = { onAddMember(month.monthId, members.size) },
                    onDeleteMember = onDeleteMember,
                    modifier = Modifier.widthIn(max = 960.dp),
                )
            }

            if (settings.specialArrangement.isNotBlank()) {
                item(key = "special_banner") {
                    SpecialArrangementBanner(
                        text = settings.specialArrangement,
                        modifier = Modifier.widthIn(max = 960.dp),
                    )
                }
            }

            item(key = "footer") {
                Column(
                    modifier = Modifier
                        .widthIn(max = 960.dp)
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "${settings.groupName} ${settings.groupSub} • ${settings.periodLabel}",
                        color = MutedIceBlue,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "\"${settings.slogan}\"",
                        color = GoldPrimary,
                        fontFamily = PlayfairDisplayFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

@Composable
fun AnnouncementBanner(
    announcement: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, TealBright),
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(TealPrimary.copy(alpha = 0.42f), NavyDark.copy(alpha = 0.92f)),
                    ),
                )
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.Campaign,
                contentDescription = null,
                tint = LiveMint,
                modifier = Modifier.size(24.dp),
            )
            Column {
                Text(
                    text = stringResource(R.string.announcement_title).uppercase(),
                    color = GoldPrimary,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.8.sp,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = announcement,
                    color = PureWhite,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
fun RuleBanner(
    dueDateRule: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = GoldPrimary.copy(alpha = 0.14f),
        border = BorderStroke(1.5.dp, GoldSoft),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.EventNote,
                contentDescription = null,
                tint = GoldPrimary,
                modifier = Modifier.size(22.dp),
            )
            Column {
                Text(
                    text = stringResource(R.string.rule_title).uppercase(),
                    color = GoldPrimary,
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 0.8.sp,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = dueDateRule,
                    color = PureWhite,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun MemberHighlightBanner(
    memberName: String,
    months: List<PayoutMonth>,
    contributionsByMonth: Map<String, List<ContributionRecord>>,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val payoutEntries = months.mapNotNull { month ->
        val match = contributionsByMonth[month.monthId].orEmpty()
            .firstOrNull { it.name.equals(memberName, ignoreCase = true) && it.beneficiary }
        match?.let { month to it }
    }
    val currentMonth = months.firstOrNull { it.status == "current" } ?: months.firstOrNull()
    val currentRecord = currentMonth?.let { cm ->
        contributionsByMonth[cm.monthId].orEmpty()
            .firstOrNull { it.name.equals(memberName, ignoreCase = true) }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = TealPrimary.copy(alpha = 0.25f),
        border = BorderStroke(1.5.dp, LiveMint),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = LiveMint,
                    modifier = Modifier.size(22.dp),
                )
                Column {
                    Text(
                        text = "MEMBER VIEW: ${memberName.uppercase()}",
                        color = LiveMint,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    if (payoutEntries.isNotEmpty()) {
                        val payoutSummary = payoutEntries.joinToString { (m, c) ->
                            "${m.label} (${ReportCalculator.formatKwacha(c.receiveAmount)})"
                        }
                        Text(
                            text = "Your payout turn: $payoutSummary",
                            color = PureWhite,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    if (currentMonth != null && currentRecord != null) {
                        val statusStr = if (currentRecord.paid) "Paid ✅" else "Pending (${ReportCalculator.formatKwacha(currentRecord.payAmount)})"
                        Text(
                            text = "${currentMonth.shortName}: $statusStr",
                            color = MintText,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            OutlinedButton(
                onClick = onClear,
                border = BorderStroke(1.dp, LiveMint),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LiveMint),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(48.dp).padding(vertical = 4.dp),
            ) {
                Text("Clear", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun SummaryMetricsGrid(
    settings: GroupSettings,
    isWide: Boolean,
    modifier: Modifier = Modifier,
) {
    val cards = listOf(
        Triple("MEMBERS", "${settings.totalMembers}", "Active contributors"),
        Triple("DURATION", settings.duration, settings.fullPeriodText),
        Triple("MONTHLY COLLECTION", ReportCalculator.formatKwacha(settings.monthlyCollection), "Monthly pot total"),
        Triple("TOTAL CYCLE PAYOUT", ReportCalculator.formatKwacha(settings.totalPaidOut), "Full 5-month payout"),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                cards.forEach { (label, value, sub) ->
                    SummaryMetricCard(
                        label = label,
                        value = value,
                        sub = sub,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SummaryMetricCard(cards[0].first, cards[0].second, cards[0].third, Modifier.weight(1f))
                SummaryMetricCard(cards[1].first, cards[1].second, cards[1].third, Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SummaryMetricCard(cards[2].first, cards[2].second, cards[2].third, Modifier.weight(1f))
                SummaryMetricCard(cards[3].first, cards[3].second, cards[3].third, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SummaryMetricCard(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = NavyCard,
        border = BorderStroke(1.5.dp, GoldBorder),
        shadowElevation = 4.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                color = MutedIceBlue,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = GoldPrimary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = sub,
                color = MutedIceBlue,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun CycleProgressCard(
    progress: CycleProgress,
    modifier: Modifier = Modifier,
) {
    val animatedPct by animateFloatAsState(
        targetValue = (progress.pct / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 450),
        label = "cycleProgress",
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = NavyCard,
        border = BorderStroke(1.5.dp, GoldBorder),
        shadowElevation = 4.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.payout_progress_title).uppercase(),
                    color = PureWhite,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "${ReportCalculator.formatKwacha(progress.paidAmount)} / ${ReportCalculator.formatKwacha(progress.totalTarget)} (${progress.pct}%)",
                    color = GoldPrimary,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(PureWhite.copy(alpha = 0.12f))
                    .border(1.dp, PureWhite.copy(alpha = 0.16f), RoundedCornerShape(999.dp)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedPct)
                        .height(14.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(TealBright, GoldPrimary),
                            ),
                        ),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "${progress.paidMonths} of ${progress.totalMonths} months paid out",
                    color = MutedIceBlue,
                    style = MaterialTheme.typography.bodySmall,
                )
                val remaining = (progress.totalTarget - progress.paidAmount).coerceAtLeast(0L)
                Text(
                    text = "Remaining: ${ReportCalculator.formatKwacha(remaining)}",
                    color = MutedIceBlue,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
fun RotationTrackerCard(
    summary: com.example.domain.RotationSummary,
    onOpenMonthReport: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = NavyCard,
        border = BorderStroke(1.5.dp, GoldPrimary),
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "ROTATION TRACKER",
                    color = GoldPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                )
                Text(
                    text = "${summary.completedRounds}/${summary.totalRounds} rounds served",
                    color = LiveMint,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = TealPrimary.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, TealBright),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TOTAL CONTRIBUTIONS THIS ROUND (${summary.currentRoundLabel.ifBlank { "Current" }})",
                            color = MintText,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                        )
                        Text(
                            text = "${ReportCalculator.formatKwacha(summary.currentRoundCollected)} / ${ReportCalculator.formatKwacha(summary.currentRoundExpected)}",
                            color = PureWhite,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Text(
                        text = "${summary.currentRoundPct}%",
                        color = LiveMint,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            RotationTrackerBucket(
                title = "WHO IS NEXT",
                accent = GoldPrimary,
                value = if (summary.whoIsNext.isEmpty()) {
                    "All rounds completed"
                } else {
                    summary.whoIsNext.joinToString { "${it.memberName} (${ReportCalculator.formatKwacha(it.amount)} • ${it.shortName})" }
                },
            )

            RotationTrackerBucket(
                title = "WHO ALREADY RECEIVED",
                accent = LiveMint,
                value = if (summary.whoAlreadyReceived.isEmpty()) {
                    "None yet"
                } else {
                    summary.whoAlreadyReceived.joinToString { "${it.memberName} (${it.shortName} • ${ReportCalculator.formatKwacha(it.amount)})" }
                },
            )

            RotationTrackerBucket(
                title = "WHO IS STILL WAITING",
                accent = MintText,
                value = if (summary.whoIsStillWaiting.isEmpty()) {
                    "No members waiting"
                } else {
                    summary.whoIsStillWaiting.joinToString { "${it.memberName} (${it.shortName})" }
                },
            )

            HorizontalDivider(color = PureWhite.copy(alpha = 0.14f))

            Text(
                text = "PAYOUT HISTORY",
                color = GoldPrimary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                summary.payoutHistory.forEach { round ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NavySubCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onOpenMonthReport(round.monthId) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${round.shortName}: ${round.beneficiaries.joinToString()}",
                                    color = PureWhite,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "${ReportCalculator.formatKwacha(round.collected)} / ${ReportCalculator.formatKwacha(round.expected)} (${round.pct}%)",
                                    color = MutedIceBlue,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                            StatusBadge(status = round.status)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RotationTrackerBucket(
    title: String,
    accent: Color,
    value: String,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = NavySubCard,
        border = BorderStroke(1.dp, GoldBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                color = accent,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = value,
                color = PureWhite,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun MonthScheduleCard(
    month: PayoutMonth,
    members: List<ContributionRecord>,
    report: MonthReport,
    isEditingMode: Boolean,
    isWide: Boolean,
    selectedMemberFilter: String?,
    onOpenReport: () -> Unit,
    onUpdateMonthPot: (Long) -> Unit,
    onUpdateMonthStatus: (String) -> Unit,
    onTogglePaid: (ContributionRecord, Boolean) -> Unit,
    onSaveContribution: (ContributionRecord) -> Unit,
    onAddMember: () -> Unit,
    onDeleteMember: (ContributionRecord) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCurrent = month.status == "current"
    val isCompleted = month.status == "completed" || month.status == "paid"

    val borderColor = when {
        isCurrent -> TealMint
        isCompleted -> GreenCompleted
        else -> GoldBorder
    }

    val cardBrush = if (isCurrent) {
        Brush.linearGradient(colors = listOf(TealPrimary, TealDark))
    } else {
        Brush.linearGradient(colors = listOf(NavyCard, NavyCard))
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .then(
                if (!isEditingMode) {
                    Modifier
                        .clickable(onClick = onOpenReport)
                        .testTag("month_card_${month.monthId}")
                } else {
                    Modifier.testTag("month_card_admin_${month.monthId}")
                },
            ),
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(if (isCurrent) 2.5.dp else 1.8.dp, borderColor),
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier
                .background(cardBrush)
                .padding(15.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isCurrent) PureWhite else GoldSoft,
                    ) {
                        Text(
                            text = month.shortName,
                            color = if (isCurrent) TealPrimary else NavyDark,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                    Column {
                        Text(
                            text = month.label,
                            color = PureWhite,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Pot ${ReportCalculator.formatKwacha(month.pot)}",
                            color = if (isCurrent) MintText else GoldPrimary,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                StatusBadge(status = month.status)
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = PureWhite.copy(alpha = 0.14f))
            Spacer(modifier = Modifier.height(12.dp))

            if (!isEditingMode) {
                val beneficiaries = report.beneficiaries
                if (isWide && beneficiaries.size >= 2) {
                    beneficiaries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { ben ->
                                BeneficiaryBox(
                                    beneficiary = ben,
                                    isCurrentMonth = isCurrent,
                                    isHighlighted = selectedMemberFilter != null &&
                                        ben.name.equals(selectedMemberFilter, ignoreCase = true),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        beneficiaries.forEach { ben ->
                            BeneficiaryBox(
                                beneficiary = ben,
                                isCurrentMonth = isCurrent,
                                isHighlighted = selectedMemberFilter != null &&
                                    ben.name.equals(selectedMemberFilter, ignoreCase = true),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                if (selectedMemberFilter != null) {
                    val memberRecord = members.firstOrNull {
                        it.name.equals(selectedMemberFilter, ignoreCase = true)
                    }
                    if (memberRecord != null && !memberRecord.beneficiary) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (memberRecord.paid) GreenCompleted.copy(alpha = 0.22f) else GoldPrimary.copy(alpha = 0.16f),
                            border = BorderStroke(
                                1.dp,
                                if (memberRecord.paid) LiveMint else GoldSoft,
                            ),
                        ) {
                            Text(
                                text = if (memberRecord.paid) {
                                    "${memberRecord.name}: Paid ${ReportCalculator.formatKwacha(memberRecord.payAmount)} to ${memberRecord.paidTo} ✅"
                                } else {
                                    "${memberRecord.name}: Due ${ReportCalculator.formatKwacha(memberRecord.payAmount)} to ${memberRecord.paidTo}"
                                },
                                color = PureWhite,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = PureWhite.copy(alpha = 0.16f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Collection: ${report.paidCount}/${report.totalMembers} paid (${report.pct}%)",
                        color = if (isCurrent) MintSubtle else MutedIceBlue,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Open ${report.monthPureName} Report",
                            color = if (isCurrent) PureWhite else GoldPrimary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            tint = if (isCurrent) PureWhite else GoldPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            } else {
                AdminMonthEditorSection(
                    month = month,
                    members = members,
                    report = report,
                    onUpdateMonthPot = onUpdateMonthPot,
                    onUpdateMonthStatus = onUpdateMonthStatus,
                    onOpenReport = onOpenReport,
                    onTogglePaid = onTogglePaid,
                    onSaveContribution = onSaveContribution,
                    onAddMember = onAddMember,
                    onDeleteMember = onDeleteMember,
                )
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (bg, fg, icon) = when (status) {
        "completed", "paid" -> Triple(GreenCompleted, PureWhite, Icons.Outlined.CheckCircle)
        "current" -> Triple(GoldPrimary, NavyDark, Icons.Outlined.Star)
        "pending" -> Triple(GoldPrimary.copy(alpha = 0.22f), GoldPrimary, Icons.Outlined.Schedule)
        else -> Triple(PureWhite.copy(alpha = 0.14f), MutedIceBlue, null)
    }

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = if (status == "pending") BorderStroke(1.dp, GoldSoft) else null,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = ReportCalculator.statusLabelFor(status),
                color = fg,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
            )
        }
    }
}

@Composable
fun BeneficiaryBox(
    beneficiary: ContributionRecord,
    isCurrentMonth: Boolean,
    isHighlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val bg = if (isCurrentMonth) {
        Color(0xFF063E30).copy(alpha = 0.65f)
    } else {
        NavySubCard.copy(alpha = 0.7f)
    }
    val border = when {
        isHighlighted -> LiveMint
        isCurrentMonth -> Color(0xFF99F6DC).copy(alpha = 0.55f)
        else -> GoldSoft.copy(alpha = 0.45f)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(if (isHighlighted) 2.dp else 1.3.dp, border),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = beneficiary.name,
                    color = PureWhite,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = "Pays ${ReportCalculator.formatKwacha(beneficiary.payAmount)} monthly",
                    color = if (isCurrentMonth) MintSubtle else MutedIceBlue,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "RECEIVES",
                    color = if (isCurrentMonth) MintSubtle else MutedIceBlue,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                )
                Text(
                    text = ReportCalculator.formatKwacha(beneficiary.receiveAmount),
                    color = if (isCurrentMonth) PureWhite else GoldPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
fun SpecialArrangementBanner(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = TealPrimary.copy(alpha = 0.28f),
        border = BorderStroke(1.5.dp, TealBright),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = GoldPrimary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = text,
                color = MintText,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
