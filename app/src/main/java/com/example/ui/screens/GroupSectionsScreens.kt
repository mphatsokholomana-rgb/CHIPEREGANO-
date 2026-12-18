package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ContributionRecord
import com.example.data.model.PayoutMonth
import com.example.domain.ReportCalculator
import com.example.ui.ChipereganoUiState
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.GreenCompleted
import com.example.ui.theme.LiveMint
import com.example.ui.theme.MintText
import com.example.ui.theme.MutedIceBlue
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavySubCard
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealBright
import com.example.ui.theme.TealPrimary

@Composable
fun MembersDirectoryScreen(
    state: ChipereganoUiState.Ready,
    onSelectMemberFilter: (String?) -> Unit,
    onBackToDashboard: () -> Unit,
) {
    BackHandler { onBackToDashboard() }

    val members = state.data.members
    val months = state.data.payouts
    val currentMonth = months.firstOrNull { it.status == "current" } ?: months.firstOrNull()
    val selectedMember = state.data.selectedMemberName

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "members_header") {
            SectionHeaderCard(
                title = "GROUP MEMBERS (${members.size})",
                subtitle = "Tap any member to highlight their schedule across all 5 months.",
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        items(items = members, key = { it.id.ifEmpty { it.name } }) { member ->
            val payoutTurns = months.mapNotNull { month ->
                val contrib = state.data.contributionsByMonth[month.monthId].orEmpty()
                    .firstOrNull { it.name.equals(member.name, ignoreCase = true) && it.beneficiary }
                contrib?.let { "${month.shortName} (${ReportCalculator.formatKwacha(it.receiveAmount)})" }
            }
            val currentContrib = currentMonth?.let { cm ->
                state.data.contributionsByMonth[cm.monthId].orEmpty()
                    .firstOrNull { it.name.equals(member.name, ignoreCase = true) }
            }
            val isHighlighted = selectedMember.equals(member.name, ignoreCase = true)

            Surface(
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable {
                        onSelectMemberFilter(if (isHighlighted) null else member.name)
                    }
                    .testTag("directory_member_${member.name.lowercase()}"),
                shape = RoundedCornerShape(14.dp),
                color = if (isHighlighted) TealPrimary.copy(alpha = 0.28f) else NavyCard,
                border = BorderStroke(
                    if (isHighlighted) 2.dp else 1.2.dp,
                    if (isHighlighted) LiveMint else GoldBorder,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = if (isHighlighted) LiveMint else GoldPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = member.name,
                                color = PureWhite,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "Monthly: ${ReportCalculator.formatKwacha(member.standardPayAmount)}",
                                color = MutedIceBlue,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            if (payoutTurns.isNotEmpty()) {
                                Text(
                                    text = "Payout: ${payoutTurns.joinToString()}",
                                    color = GoldPrimary,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    if (currentContrib != null) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (currentContrib.paid) GreenCompleted else GoldPrimary.copy(alpha = 0.2f),
                            border = if (currentContrib.paid) null else BorderStroke(1.dp, GoldSoft),
                        ) {
                            Text(
                                text = if (currentContrib.paid) "${currentMonth.shortName}: Paid" else "${currentMonth.shortName}: Due",
                                color = if (currentContrib.paid) PureWhite else GoldPrimary,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }

        if (state.data.settings.specialArrangement.isNotBlank()) {
            item(key = "members_special") {
                SpecialArrangementBanner(
                    text = state.data.settings.specialArrangement,
                    modifier = Modifier.widthIn(max = 960.dp),
                )
            }
        }
    }
}

@Composable
fun ContributionsTrackerScreen(
    state: ChipereganoUiState.Ready,
    onOpenReport: (String) -> Unit,
    onCopyReport: (String) -> Unit,
    onShareWhatsApp: (String) -> Unit,
    onTogglePaid: (ContributionRecord, Boolean) -> Unit,
    onBackToDashboard: () -> Unit,
) {
    BackHandler { onBackToDashboard() }

    val months = state.data.payouts
    val defaultMonthId = remember(months) {
        (months.firstOrNull { it.status == "current" } ?: months.firstOrNull())?.monthId.orEmpty()
    }
    var selectedMonthId by remember(defaultMonthId) { mutableStateOf(defaultMonthId) }
    val activeMonth = months.firstOrNull { it.monthId == selectedMonthId } ?: months.firstOrNull()

    val contributions = activeMonth?.let { state.data.contributionsByMonth[it.monthId] }.orEmpty()
    val report = activeMonth?.let { ReportCalculator.computeMonthReport(it, contributions) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "contrib_header") {
            SectionHeaderCard(
                title = "MONTHLY CONTRIBUTIONS",
                subtitle = if (state.isEditingMode) {
                    "Admin can check off payments directly or open the full WhatsApp report."
                } else {
                    "Track who has paid, recipients, and remaining balances."
                },
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        item(key = "month_chips") {
            Row(
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                months.forEach { month ->
                    val selected = month.monthId == activeMonth?.monthId
                    FilterChip(
                        selected = selected,
                        onClick = { selectedMonthId = month.monthId },
                        label = { Text(month.shortName, fontWeight = FontWeight.ExtraBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = NavyDark,
                            containerColor = NavyCard,
                            labelColor = PureWhite,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GoldBorder,
                            selectedBorderColor = GoldPrimary,
                        ),
                        modifier = Modifier.height(48.dp),
                    )
                }
            }
        }

        if (activeMonth != null && report != null) {
            item(key = "contrib_summary") {
                val plainReport = ReportCalculator.buildPlainTextReport(activeMonth, contributions)
                Surface(
                    modifier = Modifier
                        .widthIn(max = 960.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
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
                            Column {
                                Text(
                                    text = activeMonth.label,
                                    color = GoldPrimary,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = "${report.paidCount}/${report.totalMembers} paid • ${ReportCalculator.formatKwacha(report.totalReceived)} / ${ReportCalculator.formatKwacha(report.totalExpected)} (${report.pct}%)",
                                    color = MintText,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            StatusBadge(status = activeMonth.status)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { onCopyReport(plainReport) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldPrimary,
                                    contentColor = NavyDark,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy Report", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { onShareWhatsApp(plainReport) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GreenCompleted,
                                    contentColor = PureWhite,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WhatsApp", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onOpenReport(activeMonth.monthId) },
                                border = BorderStroke(1.dp, GoldSoft),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldPrimary),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Report")
                            }
                        }
                    }
                }
            }

            items(items = contributions, key = { it.id.ifEmpty { "${it.monthId}_${it.name}" } }) { record ->
                val isSelf = state.data.selectedMemberName.equals(record.name, ignoreCase = true)
                Surface(
                    modifier = Modifier
                        .widthIn(max = 960.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = if (record.paid) TealPrimary.copy(alpha = 0.2f) else NavySubCard,
                    border = BorderStroke(
                        if (isSelf) 2.dp else 1.2.dp,
                        if (isSelf) LiveMint else if (record.paid) GreenCompleted.copy(alpha = 0.7f) else GoldBorder,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (state.isEditingMode) {
                                Checkbox(
                                    checked = record.paid,
                                    onCheckedChange = { checked -> onTogglePaid(record, checked) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = GreenCompleted,
                                        uncheckedColor = GoldSoft,
                                        checkmarkColor = PureWhite,
                                    ),
                                )
                            } else {
                                Icon(
                                    imageVector = if (record.paid) Icons.Outlined.CheckCircle else Icons.Outlined.Schedule,
                                    contentDescription = if (record.paid) "Paid" else "Pending",
                                    tint = if (record.paid) LiveMint else GoldPrimary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = buildString {
                                        append(record.name)
                                        if (record.beneficiary) append(" ★ Beneficiary")
                                    },
                                    color = PureWhite,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = buildString {
                                        append("To ${record.paidTo}")
                                        if (record.through.isNotBlank()) {
                                            append(" (${ReportCalculator.formatThrough(record.through)})")
                                        }
                                    },
                                    color = MutedIceBlue,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = ReportCalculator.formatKwacha(record.payAmount),
                                color = if (record.paid) LiveMint else GoldPrimary,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = if (record.paid) "Paid" else "Due",
                                color = if (record.paid) LiveMint else MutedIceBlue,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PayoutsRotationScreen(
    state: ChipereganoUiState.Ready,
    onOpenReport: (String) -> Unit,
    onShareWhatsApp: () -> Unit,
    onBackToDashboard: () -> Unit,
) {
    BackHandler { onBackToDashboard() }

    val settings = state.data.settings
    val months = state.data.payouts
    val progress = ReportCalculator.computeCycleProgress(settings, months)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "rotation_header") {
            SectionHeaderCard(
                title = "PAYOUTS & ROTATION TRACKER",
                subtitle = "${settings.periodLabel} • Tap any month to view full payout breakdown.",
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        item(key = "rotation_progress") {
            CycleProgressCard(
                progress = progress,
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        item(key = "rotation_whatsapp") {
            Button(
                onClick = onShareWhatsApp,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GreenCompleted,
                    contentColor = PureWhite,
                ),
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share Full Rotation on WhatsApp", fontWeight = FontWeight.Bold)
            }
        }

        items(items = months, key = { it.monthId }) { month ->
            val members = state.data.contributionsByMonth[month.monthId].orEmpty()
            val report = ReportCalculator.computeMonthReport(month, members)
            val isCurrent = month.status == "current"

            Surface(
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxWidth()
                    .clickable { onOpenReport(month.monthId) },
                shape = RoundedCornerShape(16.dp),
                color = if (isCurrent) TealPrimary.copy(alpha = 0.3f) else NavyCard,
                border = BorderStroke(if (isCurrent) 2.dp else 1.5.dp, if (isCurrent) TealBright else GoldBorder),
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
                        Column {
                            Text(
                                text = "${month.shortName} • ${month.label}",
                                color = PureWhite,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            Text(
                                text = "Pot ${ReportCalculator.formatKwacha(month.pot)} • ${report.pct}% collected",
                                color = GoldPrimary,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        StatusBadge(status = month.status)
                    }

                    HorizontalDivider(color = PureWhite.copy(alpha = 0.14f))

                    report.beneficiaries.forEach { ben ->
                        BeneficiaryBox(
                            beneficiary = ben,
                            isCurrentMonth = isCurrent,
                            isHighlighted = state.data.selectedMemberName.equals(ben.name, ignoreCase = true),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeaderCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = NavyDark.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, GoldBorder),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                color = GoldPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = subtitle,
                color = MutedIceBlue,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
