package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PayoutMonth
import com.example.domain.ReportCalculator
import com.example.ui.ChipereganoUiState
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.LiveMint
import com.example.ui.theme.MutedIceBlue
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavySubCard
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TealBright
import com.example.ui.theme.TealPrimary

@Composable
fun MonthlyReportScreen(
    state: ChipereganoUiState.Ready,
    month: PayoutMonth,
    onSelectMonth: (String) -> Unit,
    onBackHome: () -> Unit,
    onEditContributions: () -> Unit,
    onCopyReport: (String) -> Unit,
    onShareReport: (String) -> Unit,
) {
    BackHandler { onBackHome() }

    val members = state.data.contributionsByMonth[month.monthId].orEmpty()
    val report = ReportCalculator.computeMonthReport(month, members)
    val plainText = ReportCalculator.buildPlainTextReport(month, members)
    val animatedPct by animateFloatAsState(
        targetValue = (report.pct / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 400),
        label = "reportProgress",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 960.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (state.isAdminUser) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NavyCard,
                    border = BorderStroke(1.5.dp, GoldPrimary),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Admin: ${state.currentUserEmail}",
                            color = GoldPrimary,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = onEditContributions,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = NavyDark,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("edit_contributions_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Contributions", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onBackHome,
                    border = BorderStroke(1.dp, GoldSoft),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("back_to_home_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.back_to_home))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onCopyReport(plainText) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = NavyDark,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("copy_report_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.copy_report))
                    }
                    Button(
                        onClick = { onShareReport(plainText) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TealPrimary,
                            contentColor = PureWhite,
                        ),
                        border = BorderStroke(1.dp, TealBright),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("share_report_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.action_share))
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.data.payouts.forEach { tabMonth ->
                    val tabReport = ReportCalculator.computeMonthReport(
                        tabMonth,
                        state.data.contributionsByMonth[tabMonth.monthId].orEmpty(),
                    )
                    val selected = tabMonth.monthId == month.monthId
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectMonth(tabMonth.monthId) },
                        label = {
                            Text(
                                text = "${tabMonth.shortName} (${tabReport.pct}%)",
                                fontWeight = FontWeight.ExtraBold,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = NavyDark,
                            containerColor = PureWhite.copy(alpha = 0.08f),
                            labelColor = MutedIceBlue,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GoldSoft.copy(alpha = 0.45f),
                            selectedBorderColor = GoldPrimary,
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("report_tab_${tabMonth.monthId}"),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = NavyCard,
                border = BorderStroke(2.dp, GoldSoft),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = report.reportTitle,
                        color = GoldPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    HorizontalDivider(color = GoldSoft.copy(alpha = 0.45f), thickness = 1.5.dp)

                    ReportSectionCard(title = "1. MEMBERS WHO HAVE PAID AND WHOM THEY PAID") {
                        if (report.paidList.isEmpty()) {
                            Text(
                                text = "No contributions recorded yet.",
                                color = MutedIceBlue,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                report.paidList.forEach { member ->
                                    ReportListItem(
                                        text = ReportCalculator.formatSection1Line(member),
                                        accentColor = TealBright,
                                        bgColor = PureWhite.copy(alpha = 0.05f),
                                    )
                                }
                            }
                        }
                    }

                    ReportSectionCard(title = "2. BENEFICIARIES' REMAINING BALANCES") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            report.beneficiaryDetails.forEach { detail ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = PureWhite.copy(alpha = 0.05f),
                                    border = BorderStroke(1.dp, GoldBorder),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = detail.name,
                                            color = GoldPrimary,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = detail.lineText,
                                            color = PureWhite,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    ReportSectionCard(title = "3. MEMBERS YET TO CONTRIBUTE") {
                        if (report.unpaidList.isEmpty()) {
                            Text(
                                text = "None. All ${report.totalMembers} members have contributed. ✅",
                                color = LiveMint,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                report.unpaidList.forEach { member ->
                                    ReportListItem(
                                        text = "${member.name} — ${ReportCalculator.formatKwacha(member.payAmount)}",
                                        accentColor = GoldPrimary,
                                        bgColor = GoldPrimary.copy(alpha = 0.1f),
                                    )
                                }
                            }
                        }
                    }

                    ReportSectionCard(title = "4. OVERALL SUMMARY") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SummaryLine("Total members", "${report.totalMembers}")
                            SummaryLine("Members who have paid", "${report.paidCount}")
                            SummaryLine("Members yet to contribute", "${report.unpaidCount}")
                            SummaryLine("Total expected", ReportCalculator.formatKwacha(report.totalExpected))
                            SummaryLine("Total received", ReportCalculator.formatKwacha(report.totalReceived))
                            SummaryLine("Total outstanding", ReportCalculator.formatKwacha(report.totalOutstanding))
                            SummaryLine(
                                "Beneficiaries' total unpaid balance",
                                ReportCalculator.formatKwacha(report.totalBeneficiariesUnpaid),
                            )
                            SummaryLine("Progress", "${report.pct}% (${report.completionBadge})")
                            Text(
                                text = "Status: ${report.statusText}",
                                color = LiveMint,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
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
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = NavySubCard.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, GoldBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                color = GoldPrimary,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun ReportListItem(
    text: String,
    accentColor: androidx.compose.ui.graphics.Color,
    bgColor: androidx.compose.ui.graphics.Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .drawBehind {
                drawLine(
                    color = accentColor,
                    start = Offset(0f, 0f),
                    end = Offset(0f, size.height),
                    strokeWidth = 8f,
                )
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = text,
            color = PureWhite,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            color = MutedIceBlue,
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = value,
            color = GoldPrimary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}
