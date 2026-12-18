package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ViewMemberScreen(
    state: ChipereganoUiState.Ready,
    onSelectMemberHighlight: (String?) -> Unit,
    onOpenMonthReport: (String) -> Unit,
    onBackToDashboard: () -> Unit,
) {
    BackHandler { onBackToDashboard() }

    val initialName = remember(state.data.selectedMemberName, state.currentUserDisplayName) {
        state.data.selectedMemberName
            ?: state.currentUserDisplayName.takeIf { !state.isAdminUser && it.isNotBlank() }
            ?: state.data.members.firstOrNull()?.name
            ?: "Chitungu"
    }

    var searchInput by rememberSaveable { mutableStateOf(initialName) }
    var submittedQuery by rememberSaveable { mutableStateOf(initialName) }

    val memberNames = remember(state.data.members, state.data.contributionsByMonth) {
        val fromMembers = state.data.members.map { it.name.trim() }.filter { it.isNotEmpty() }
        val fromContribs = state.data.contributionsByMonth.values.flatten().map { it.name.trim() }.filter { it.isNotEmpty() }
        (fromMembers + fromContribs).distinct()
    }

    val profileReport = remember(submittedQuery, state.data.payouts, state.data.contributionsByMonth) {
        ReportCalculator.computeMemberProfileReport(
            queryName = submittedQuery,
            months = state.data.payouts,
            contributionsByMonth = state.data.contributionsByMonth,
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "vm_header") {
            SectionHeaderCard(
                title = "VIEW MEMBER PROFILE",
                subtitle = "Type any member name (e.g. Chitungu) and tap Search to view contributions, remaining balance, payout turn, and payment history.",
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        item(key = "vm_search_box") {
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = searchInput,
                            onValueChange = { searchInput = it },
                            label = { Text("Member Name (e.g. Chitungu)") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.PersonSearch,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = { submittedQuery = searchInput.trim() },
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = PureWhite,
                                unfocusedTextColor = PureWhite,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = GoldSoft.copy(alpha = 0.55f),
                                focusedLabelColor = GoldPrimary,
                                unfocusedLabelColor = MutedIceBlue,
                                cursorColor = GoldPrimary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("view_member_search_input"),
                        )

                        Button(
                            onClick = { submittedQuery = searchInput.trim() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = NavyDark,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("view_member_search_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search member",
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Search", fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        memberNames.forEach { name ->
                            val selected = submittedQuery.equals(name, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    searchInput = name
                                    submittedQuery = name
                                },
                                label = {
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = TealPrimary,
                                    selectedLabelColor = PureWhite,
                                    containerColor = NavyDark.copy(alpha = 0.7f),
                                    labelColor = MutedIceBlue,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = GoldBorder,
                                    selectedBorderColor = TealBright,
                                ),
                                modifier = Modifier.height(48.dp),
                            )
                        }
                    }
                }
            }
        }

        if (!profileReport.found) {
            item(key = "vm_not_found") {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 960.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NavyCard,
                    border = BorderStroke(1.5.dp, GoldBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (submittedQuery.isBlank()) {
                                "Enter a member name above and tap Search."
                            } else {
                                "No records found for \"$submittedQuery\"."
                            },
                            color = GoldPrimary,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "Try tapping one of the group member names above (e.g. Chitungu, Malizani, Kholomana).",
                            color = MutedIceBlue,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        } else {
            item(key = "vm_summary_card") {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 960.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = NavyCard,
                    border = BorderStroke(1.5.dp, LiveMint),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profileReport.memberName.uppercase(),
                                    color = GoldPrimary,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                Text(
                                    text = "Payout Turn: ${profileReport.payoutWhen}",
                                    color = LiveMint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            OutlinedButton(
                                onClick = { onSelectMemberHighlight(profileReport.memberName) },
                                border = BorderStroke(1.dp, TealBright),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = LiveMint),
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Pin on Dashboard", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        HorizontalDivider(color = PureWhite.copy(alpha = 0.14f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MemberProfileStatTile(
                                label = "CONTRIBUTED SO FAR",
                                value = ReportCalculator.formatKwacha(profileReport.contributedSoFar),
                                accent = LiveMint,
                                modifier = Modifier.weight(1f),
                            )
                            MemberProfileStatTile(
                                label = "REMAINING TO PAY",
                                value = ReportCalculator.formatKwacha(profileReport.remainingToPay),
                                accent = GoldPrimary,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MemberProfileStatTile(
                                label = "CYCLE COMMITMENT",
                                value = ReportCalculator.formatKwacha(profileReport.cycleCommitment),
                                accent = PureWhite,
                                modifier = Modifier.weight(1f),
                            )
                            MemberProfileStatTile(
                                label = "PAYOUT AMOUNT",
                                value = ReportCalculator.formatKwacha(profileReport.payoutAmount),
                                accent = GoldPrimary,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NavySubCard,
                            border = BorderStroke(1.dp, GoldBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "WHEN THEY WILL GET THEIR SHARE",
                                    color = MutedIceBlue,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                )
                                Text(
                                    text = profileReport.payoutWhen,
                                    color = PureWhite,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "vm_history_header") {
                Row(
                    modifier = Modifier
                        .widthIn(max = 960.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "PAYMENT HISTORY (${profileReport.paymentHistory.size} ROUNDS)",
                        color = GoldPrimary,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            items(
                items = profileReport.paymentHistory,
                key = { "${profileReport.memberName}_${it.monthId}" },
            ) { item ->
                Surface(
                    modifier = Modifier
                        .widthIn(max = 960.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenMonthReport(item.monthId) },
                    shape = RoundedCornerShape(14.dp),
                    color = NavyCard,
                    border = BorderStroke(
                        1.5.dp,
                        if (item.paid) GreenCompleted else GoldBorder,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = item.label,
                                    color = PureWhite,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                                if (item.beneficiary) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = GoldPrimary.copy(alpha = 0.2f),
                                        border = BorderStroke(1.dp, GoldPrimary),
                                    ) {
                                        Text(
                                            text = "RECEIVES ${ReportCalculator.formatKwacha(item.receiveAmount)}",
                                            color = GoldPrimary,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                            }

                            val throughSuffix = if (item.through.isNotBlank()) " via ${item.through}" else ""
                            Text(
                                text = "Contribution: ${ReportCalculator.formatKwacha(item.payAmount)} • To: ${item.paidTo}$throughSuffix",
                                color = MutedIceBlue,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (item.paid) GreenCompleted else GoldPrimary.copy(alpha = 0.2f),
                        ) {
                            Text(
                                text = if (item.paid) "PAID ✅" else "PENDING",
                                color = if (item.paid) PureWhite else GoldPrimary,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MemberProfileStatTile(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = NavySubCard,
        border = BorderStroke(1.dp, GoldBorder),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                color = MutedIceBlue,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = accent,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
fun AutoReportsScreen(
    state: ChipereganoUiState.Ready,
    onOpenMonthReport: (String) -> Unit,
    onBackToDashboard: () -> Unit,
) {
    BackHandler { onBackToDashboard() }

    val summary = remember(state.data.payouts, state.data.contributionsByMonth) {
        ReportCalculator.computeRotationSummary(state.data.payouts, state.data.contributionsByMonth)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "ar_header") {
            SectionHeaderCard(
                title = "AUTO-GENERATED GROUP REPORTS",
                subtitle = if (state.isCloudSession) {
                    "Synced automatically with Firestore (chiperegano & chiperegano_months) whenever Admin updates info."
                } else {
                    "Live cycle summary: total collected, who received, who is next, who is waiting, and full payout history."
                },
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        item(key = "ar_totals") {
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Assessment,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = "TOTAL COLLECTED SUMMARY",
                            color = GoldPrimary,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MemberProfileStatTile(
                            label = "CYCLE COLLECTED",
                            value = ReportCalculator.formatKwacha(summary.totalCollectedCycle),
                            accent = LiveMint,
                            modifier = Modifier.weight(1f),
                        )
                        MemberProfileStatTile(
                            label = "TOTAL EXPECTED",
                            value = ReportCalculator.formatKwacha(summary.totalExpectedCycle),
                            accent = GoldPrimary,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MemberProfileStatTile(
                            label = "THIS ROUND (${summary.currentRoundLabel})",
                            value = ReportCalculator.formatKwacha(summary.currentRoundCollected),
                            accent = PureWhite,
                            modifier = Modifier.weight(1f),
                        )
                        MemberProfileStatTile(
                            label = "ROUNDS PAID OUT",
                            value = "${summary.completedRounds} / ${summary.totalRounds}",
                            accent = LiveMint,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        item(key = "ar_next") {
            RotationSectionListCard(
                title = "WHO IS NEXT (${summary.currentRoundLabel.ifBlank { "Next Round" }})",
                accent = GoldPrimary,
                emptyText = "All beneficiaries in this cycle have been served.",
                lines = summary.whoIsNext.map {
                    "${it.memberName} — ${ReportCalculator.formatKwacha(it.amount)} (${it.monthLabel})"
                },
                leadingIcon = {
                    Icon(Icons.Outlined.Star, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                },
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        item(key = "ar_received") {
            RotationSectionListCard(
                title = "WHO ALREADY RECEIVED",
                accent = LiveMint,
                emptyText = "No round has been completed yet.",
                lines = summary.whoAlreadyReceived.map {
                    "${it.memberName} — ${ReportCalculator.formatKwacha(it.amount)} (${it.monthLabel}) ✅"
                },
                leadingIcon = {
                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = LiveMint, modifier = Modifier.size(18.dp))
                },
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        item(key = "ar_waiting") {
            RotationSectionListCard(
                title = "WHO IS STILL WAITING",
                accent = MintText,
                emptyText = "Everyone has already received their payout.",
                lines = summary.whoIsStillWaiting.map {
                    "${it.memberName} — ${it.monthLabel} (${ReportCalculator.formatKwacha(it.amount)})"
                },
                leadingIcon = {
                    Icon(Icons.Outlined.Schedule, contentDescription = null, tint = GoldSoft, modifier = Modifier.size(18.dp))
                },
                modifier = Modifier.widthIn(max = 960.dp),
            )
        }

        item(key = "ar_history_header") {
            Text(
                text = "PAYOUT HISTORY BY ROUND (TAP TO OPEN REPORT)",
                color = GoldPrimary,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxWidth(),
            )
        }

        items(items = summary.payoutHistory, key = { it.monthId }) { item ->
            Surface(
                modifier = Modifier
                    .widthIn(max = 960.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onOpenMonthReport(item.monthId) }
                    .testTag("auto_report_month_${item.monthId}"),
                shape = RoundedCornerShape(14.dp),
                color = NavyCard,
                border = BorderStroke(
                    1.5.dp,
                    when (item.status) {
                        "completed", "paid" -> GreenCompleted
                        "current" -> TealBright
                        else -> GoldBorder
                    },
                ),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${item.shortName} • ${item.label}",
                            color = PureWhite,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        StatusBadge(status = item.status)
                    }
                    Text(
                        text = "Recipients: ${item.beneficiaries.joinToString()}",
                        color = GoldPrimary,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Collected ${ReportCalculator.formatKwacha(item.collected)} / ${ReportCalculator.formatKwacha(item.expected)} (${item.pct}%)",
                            color = MutedIceBlue,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Open Report",
                                color = LiveMint,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = null,
                                tint = LiveMint,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RotationSectionListCard(
    title: String,
    accent: androidx.compose.ui.graphics.Color,
    emptyText: String,
    lines: List<String>,
    leadingIcon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = NavyCard,
        border = BorderStroke(1.5.dp, GoldBorder),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                leadingIcon()
                Text(
                    text = title,
                    color = accent,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            if (lines.isEmpty()) {
                Text(
                    text = emptyText,
                    color = MutedIceBlue,
                    style = MaterialTheme.typography.bodySmall,
                )
            } else {
                lines.forEach { line ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NavySubCard,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = line,
                            color = PureWhite,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}
