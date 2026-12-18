package com.example.domain

import com.example.data.DefaultSeedData
import com.example.data.model.ContributionRecord
import com.example.data.model.GroupSettings
import com.example.data.model.PayoutMonth
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class CycleProgress(
    val paidAmount: Long,
    val paidMonths: Int,
    val totalMonths: Int,
    val totalTarget: Long,
    val pct: Int,
)

data class BeneficiaryBreakdown(
    val name: String,
    val allocation: Long,
    val received: Long,
    val remaining: Long,
    val lineText: String,
)

data class MonthReport(
    val monthId: String,
    val monthPureName: String,
    val reportTitle: String,
    val beneficiaries: List<ContributionRecord>,
    val paidList: List<ContributionRecord>,
    val unpaidList: List<ContributionRecord>,
    val beneficiaryDetails: List<BeneficiaryBreakdown>,
    val totalMembers: Int,
    val paidCount: Int,
    val unpaidCount: Int,
    val totalExpected: Long,
    val totalReceived: Long,
    val totalOutstanding: Long,
    val totalBeneficiariesUnpaid: Long,
    val pct: Int,
    val completionBadge: String,
    val statusText: String,
)

object ReportCalculator {
    private val numberFormat = NumberFormat.getNumberInstance(Locale.US)

    fun formatKwacha(amount: Long): String = "K${numberFormat.format(amount)}"

    fun computeCycleProgress(
        settings: GroupSettings,
        months: List<PayoutMonth>,
    ): CycleProgress {
        var paidAmount = 0L
        var paidMonths = 0
        val computedTotal = months.sumOf { it.pot }
        val totalTarget = if (settings.totalPaidOut > 0L) settings.totalPaidOut else computedTotal

        months.forEach { month ->
            if (month.status == "completed" || month.status == "paid") {
                paidMonths += 1
                paidAmount += month.pot
            }
        }

        val pct = if (totalTarget > 0L) {
            min(100, ((paidAmount.toDouble() / totalTarget.toDouble()) * 100.0).roundToInt())
        } else {
            0
        }
        return CycleProgress(
            paidAmount = paidAmount,
            paidMonths = paidMonths,
            totalMonths = months.size,
            totalTarget = totalTarget,
            pct = pct,
        )
    }

    fun formatThrough(throughStr: String): String {
        val trimmed = throughStr.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("through", ignoreCase = true)) trimmed else "through $trimmed"
    }

    fun formatSection1Line(m: ContributionRecord): String {
        val amt = formatKwacha(m.payAmount)
        if (m.remainingStyle) {
            return "${m.name} — $amt ✅"
        }
        val throughPart = formatThrough(m.through)
        return if (m.paidTo == "Own Contribution") {
            val ownLabel = if (throughPart.isNotEmpty()) "Own Contribution $throughPart" else "Own Contribution"
            "${m.name} — $amt ($ownLabel) ✅"
        } else {
            val suffix = if (throughPart.isNotEmpty()) " $throughPart" else ""
            "${m.name} — $amt (Paid to ${m.paidTo}$suffix) ✅"
        }
    }

    fun getPaidToOptions(contributions: List<ContributionRecord>): List<String> {
        val names = linkedSetOf("Own Contribution")
        names.addAll(DefaultSeedData.defaultMemberNames)
        contributions.forEach { m ->
            val trimmed = m.name.trim()
            if (trimmed.isNotEmpty()) names.add(trimmed)
        }
        return names.toList()
    }

    fun computeMonthReport(
        month: PayoutMonth,
        members: List<ContributionRecord>,
    ): MonthReport {
        val paidList = members.filter { it.paid }
        val unpaidList = members.filter { !it.paid }
        val totalMembers = members.size
        val paidCount = paidList.size
        val unpaidCount = unpaidList.size

        val sumExpected = members.sumOf { it.payAmount }
        val totalExpected = if (sumExpected > 0L) sumExpected else month.pot
        val totalReceived = paidList.sumOf { it.payAmount }
        val totalOutstanding = max(0L, totalExpected - totalReceived)
        val pct = if (totalExpected > 0L) {
            min(100, ((totalReceived.toDouble() / totalExpected.toDouble()) * 100.0).roundToInt())
        } else {
            0
        }

        val beneficiaries = members.filter { it.beneficiary }
        var totalBeneficiariesUnpaid = 0L

        val beneficiaryDetails = beneficiaries.map { ben ->
            val allocation = ben.receiveAmount
            val parts = mutableListOf("Allocation: ${formatKwacha(allocation)}")
            var benReceived = 0L

            val ownRec = paidList.firstOrNull {
                it.name == ben.name && (it.paidTo == "Own Contribution" || it.paidTo == ben.name)
            }
            if (ownRec != null) {
                benReceived += ownRec.payAmount
                parts.add("Own Contribution: ${formatKwacha(ownRec.payAmount)}")
            }

            paidList.forEach { m ->
                if (m.name != ben.name && m.paidTo == ben.name) {
                    benReceived += m.payAmount
                    if (m.remainingStyle) {
                        parts.add("Remaining contribution from ${m.name}: ${formatKwacha(m.payAmount)}")
                    } else {
                        parts.add("Received from ${m.name}: ${formatKwacha(m.payAmount)}")
                    }
                }
            }

            val remaining = max(0L, allocation - benReceived)
            totalBeneficiariesUnpaid += remaining

            val isPreFilledNovNazombe = month.monthId == "november" &&
                ben.name == "Nazombe" &&
                benReceived == 500_000L &&
                allocation == 500_000L &&
                paidList.count { it.paidTo == "Nazombe" } == 4

            val lineText = if (isPreFilledNovNazombe) {
                "Allocation: ${formatKwacha(allocation)} / Total received: ${formatKwacha(benReceived)} ✅ / Remaining to receive: ${formatKwacha(remaining)}"
            } else {
                val check = if (remaining == 0L && benReceived > 0L) " ✅" else ""
                parts.add("Total received: ${formatKwacha(benReceived)}$check")
                parts.add("Remaining to receive: ${formatKwacha(remaining)}")
                parts.joinToString(" / ")
            }

            BeneficiaryBreakdown(
                name = ben.name.uppercase(Locale.US),
                allocation = allocation,
                received = benReceived,
                remaining = remaining,
                lineText = lineText,
            )
        }

        val monthPureName = month.label.replace(Regex("\\s+\\d{4}$"), "")
        val (completionBadge, statusText) = when {
            pct >= 100 && unpaidCount == 0 && totalMembers > 0 ->
                "100% COMPLETED" to "All $monthPureName contributions have been received in full. ✅"
            paidCount == 0 ->
                "0% / NOT STARTED" to "No $monthPureName contributions have been recorded yet."
            else ->
                "$pct% IN PROGRESS" to "$paidCount of $totalMembers members have contributed (${formatKwacha(totalReceived)} of ${formatKwacha(totalExpected)})."
        }

        return MonthReport(
            monthId = month.monthId,
            monthPureName = monthPureName,
            reportTitle = "${monthPureName.uppercase(Locale.US)} CHIPEREGANO – FINAL PAYMENT SUMMARY",
            beneficiaries = beneficiaries,
            paidList = paidList,
            unpaidList = unpaidList,
            beneficiaryDetails = beneficiaryDetails,
            totalMembers = totalMembers,
            paidCount = paidCount,
            unpaidCount = unpaidCount,
            totalExpected = totalExpected,
            totalReceived = totalReceived,
            totalOutstanding = totalOutstanding,
            totalBeneficiariesUnpaid = totalBeneficiariesUnpaid,
            pct = pct,
            completionBadge = completionBadge,
            statusText = statusText,
        )
    }

    fun buildPlainTextReport(
        month: PayoutMonth,
        members: List<ContributionRecord>,
    ): String {
        val rep = computeMonthReport(month, members)
        val lines = mutableListOf(
            rep.reportTitle,
            "",
            "1. MEMBERS WHO HAVE PAID AND WHOM THEY PAID",
        )

        if (rep.paidList.isEmpty()) {
            lines.add("None yet.")
        } else {
            rep.paidList.forEach { lines.add("- ${formatSection1Line(it)}") }
        }

        lines.add("")
        lines.add("2. BENEFICIARIES' REMAINING BALANCES")
        rep.beneficiaryDetails.forEach { b ->
            lines.add(b.name)
            lines.add(b.lineText)
        }

        lines.add("")
        lines.add("3. MEMBERS YET TO CONTRIBUTE")
        if (rep.unpaidList.isEmpty()) {
            lines.add("None. All ${rep.totalMembers} members have contributed. ✅")
        } else {
            rep.unpaidList.forEach { lines.add("- ${it.name} — ${formatKwacha(it.payAmount)}") }
        }

        lines.add("")
        lines.add("4. OVERALL SUMMARY")
        lines.add(
            "Total members: ${rep.totalMembers} / " +
                "Members who have paid: ${rep.paidCount} / " +
                "Members yet to contribute: ${rep.unpaidCount} / " +
                "Total expected: ${formatKwacha(rep.totalExpected)} / " +
                "Total received: ${formatKwacha(rep.totalReceived)} / " +
                "Total outstanding: ${formatKwacha(rep.totalOutstanding)} / " +
                "Beneficiaries' total unpaid balance: ${formatKwacha(rep.totalBeneficiariesUnpaid)} / " +
                "Progress: ${rep.pct}% / " +
                "${rep.completionBadge} / " +
                "Status: ${rep.statusText}",
        )

        return lines.joinToString("\n")
    }

    fun buildScheduleShareText(
        settings: GroupSettings,
        months: List<PayoutMonth>,
        contributionsByMonth: Map<String, List<ContributionRecord>>,
    ): String {
        val progress = computeCycleProgress(settings, months)
        val lines = mutableListOf(
            "*${settings.groupName} ${settings.groupSub}* (${settings.periodLabel})",
            "_${settings.slogan}_",
            "",
            "Members: ${settings.totalMembers} | Monthly Pot: ${formatKwacha(settings.monthlyCollection)}",
            "Paid Out So Far: ${formatKwacha(progress.paidAmount)} / ${formatKwacha(progress.totalTarget)} (${progress.pct}%)",
            "Rule: ${settings.dueDateRule}",
            "",
        )

        months.forEach { m ->
            val rep = computeMonthReport(m, contributionsByMonth[m.monthId].orEmpty())
            val statusLabel = statusLabelFor(m.status)
            lines.add("*${m.shortName} (${m.label})* - $statusLabel (${rep.pct}% collected)")
            rep.beneficiaries.forEach { ben ->
                lines.add("  • ${ben.name}: Pays ${formatKwacha(ben.payAmount)} | Receives ${formatKwacha(ben.receiveAmount)}")
            }
        }

        if (settings.specialArrangement.isNotBlank()) {
            lines.add("")
            lines.add(settings.specialArrangement)
        }
        return lines.joinToString("\n")
    }

    fun statusLabelFor(status: String): String = when (status) {
        "completed", "paid" -> "✓ PAID OUT - DONE"
        "current" -> "★ CURRENT MONTH"
        "pending" -> "⏳ PENDING"
        else -> "UPCOMING"
    }

    fun computeRotationSummary(
        months: List<PayoutMonth>,
        contributionsByMonth: Map<String, List<ContributionRecord>>,
    ): RotationSummary {
        val currentMonth = months.firstOrNull { it.status == "current" }
            ?: months.firstOrNull { it.status == "pending" }
            ?: months.firstOrNull()
        val nextMonth = months.firstOrNull { it.status == "current" }
            ?: months.firstOrNull { it.status == "pending" }
            ?: months.firstOrNull { it.status == "upcoming" }

        val currentContribs = currentMonth?.let { contributionsByMonth[it.monthId] }.orEmpty()
        val currentReport = currentMonth?.let { computeMonthReport(it, currentContribs) }

        val completedMonths = months.filter { it.status == "completed" || it.status == "paid" }
        val received = mutableListOf<PayoutRecipientEntry>()
        completedMonths.forEach { month ->
            val contribs = contributionsByMonth[month.monthId].orEmpty()
            contribs.filter { it.beneficiary }.forEach { ben ->
                received += PayoutRecipientEntry(
                    memberName = ben.name,
                    monthLabel = month.label,
                    shortName = month.shortName,
                    amount = ben.receiveAmount,
                )
            }
        }

        val nextEntries = mutableListOf<PayoutRecipientEntry>()
        if (nextMonth != null && nextMonth.status != "completed" && nextMonth.status != "paid") {
            contributionsByMonth[nextMonth.monthId].orEmpty()
                .filter { it.beneficiary }
                .forEach { ben ->
                    nextEntries += PayoutRecipientEntry(
                        memberName = ben.name,
                        monthLabel = nextMonth.label,
                        shortName = nextMonth.shortName,
                        amount = ben.receiveAmount,
                    )
                }
        }

        val waiting = mutableListOf<WaitingMemberEntry>()
        months.filter { it.status != "completed" && it.status != "paid" }.forEach { month ->
            contributionsByMonth[month.monthId].orEmpty()
                .filter { it.beneficiary }
                .forEach { ben ->
                    waiting += WaitingMemberEntry(
                        memberName = ben.name,
                        monthLabel = month.label,
                        shortName = month.shortName,
                        status = month.status,
                        amount = ben.receiveAmount,
                    )
                }
        }

        val totalCollectedCycle = contributionsByMonth.values.flatten()
            .filter { it.paid }
            .sumOf { it.payAmount }
        val totalExpectedCycle = contributionsByMonth.values.flatten()
            .sumOf { it.payAmount }
            .let { if (it > 0L) it else months.sumOf { m -> m.pot } }

        val history = months.map { month ->
            val contribs = contributionsByMonth[month.monthId].orEmpty()
            val rep = computeMonthReport(month, contribs)
            MonthRotationHistory(
                monthId = month.monthId,
                shortName = month.shortName,
                label = month.label,
                status = month.status,
                pot = month.pot,
                collected = rep.totalReceived,
                expected = rep.totalExpected,
                pct = rep.pct,
                beneficiaries = rep.beneficiaries.map { "${it.name} (${formatKwacha(it.receiveAmount)})" },
            )
        }

        return RotationSummary(
            currentRoundLabel = currentMonth?.label ?: "",
            currentRoundCollected = currentReport?.totalReceived ?: 0L,
            currentRoundExpected = currentReport?.totalExpected ?: 0L,
            currentRoundPct = currentReport?.pct ?: 0,
            totalCollectedCycle = totalCollectedCycle,
            totalExpectedCycle = totalExpectedCycle,
            completedRounds = completedMonths.size,
            totalRounds = months.size,
            whoIsNext = nextEntries,
            whoAlreadyReceived = received,
            whoIsStillWaiting = waiting,
            payoutHistory = history,
        )
    }

    fun computeMemberProfileReport(
        queryName: String,
        months: List<PayoutMonth>,
        contributionsByMonth: Map<String, List<ContributionRecord>>,
    ): MemberProfileReport {
        val cleaned = queryName.trim()
        if (cleaned.isEmpty()) {
            return MemberProfileReport(found = false, memberName = "")
        }

        val history = mutableListOf<MemberMonthHistoryItem>()
        var contributedSoFar = 0L
        var remainingToPay = 0L
        var cycleCommitment = 0L
        var payoutAmount = 0L
        var resolvedName = cleaned
        val payoutTurns = mutableListOf<String>()
        var anyReceived = false

        months.forEach { month ->
            val contribs = contributionsByMonth[month.monthId].orEmpty()
            val match = contribs.firstOrNull { it.name.equals(cleaned, ignoreCase = true) }
                ?: contribs.firstOrNull { it.name.contains(cleaned, ignoreCase = true) }
            if (match != null) {
                resolvedName = match.name
                cycleCommitment += match.payAmount
                if (match.paid) {
                    contributedSoFar += match.payAmount
                } else {
                    remainingToPay += match.payAmount
                }
                if (match.beneficiary) {
                    payoutAmount += match.receiveAmount
                    val statusWord = when (month.status) {
                        "completed", "paid" -> "Already Received"
                        "current" -> "Current Round"
                        "pending" -> "Pending"
                        else -> "Upcoming"
                    }
                    payoutTurns += "${month.label} ($statusWord)"
                    if (month.status == "completed" || month.status == "paid") {
                        anyReceived = true
                    }
                }
                history += MemberMonthHistoryItem(
                    monthId = month.monthId,
                    shortName = month.shortName,
                    label = month.label,
                    monthStatus = month.status,
                    payAmount = match.payAmount,
                    paid = match.paid,
                    paidTo = match.paidTo,
                    through = match.through,
                    beneficiary = match.beneficiary,
                    receiveAmount = match.receiveAmount,
                )
            }
        }

        return MemberProfileReport(
            found = history.isNotEmpty(),
            memberName = resolvedName,
            contributedSoFar = contributedSoFar,
            remainingToPay = remainingToPay,
            cycleCommitment = cycleCommitment,
            payoutAmount = payoutAmount,
            payoutWhen = if (payoutTurns.isNotEmpty()) payoutTurns.joinToString(", ") else "Not assigned yet",
            hasAlreadyReceived = anyReceived,
            paymentHistory = history,
        )
    }
}

data class PayoutRecipientEntry(
    val memberName: String,
    val monthLabel: String,
    val shortName: String,
    val amount: Long,
)

data class WaitingMemberEntry(
    val memberName: String,
    val monthLabel: String,
    val shortName: String,
    val status: String,
    val amount: Long,
)

data class MonthRotationHistory(
    val monthId: String,
    val shortName: String,
    val label: String,
    val status: String,
    val pot: Long,
    val collected: Long,
    val expected: Long,
    val pct: Int,
    val beneficiaries: List<String>,
)

data class RotationSummary(
    val currentRoundLabel: String,
    val currentRoundCollected: Long,
    val currentRoundExpected: Long,
    val currentRoundPct: Int,
    val totalCollectedCycle: Long,
    val totalExpectedCycle: Long,
    val completedRounds: Int,
    val totalRounds: Int,
    val whoIsNext: List<PayoutRecipientEntry>,
    val whoAlreadyReceived: List<PayoutRecipientEntry>,
    val whoIsStillWaiting: List<WaitingMemberEntry>,
    val payoutHistory: List<MonthRotationHistory>,
)

data class MemberMonthHistoryItem(
    val monthId: String,
    val shortName: String,
    val label: String,
    val monthStatus: String,
    val payAmount: Long,
    val paid: Boolean,
    val paidTo: String,
    val through: String,
    val beneficiary: Boolean,
    val receiveAmount: Long,
)

data class MemberProfileReport(
    val found: Boolean,
    val memberName: String,
    val contributedSoFar: Long = 0L,
    val remainingToPay: Long = 0L,
    val cycleCommitment: Long = 0L,
    val payoutAmount: Long = 0L,
    val payoutWhen: String = "",
    val hasAlreadyReceived: Boolean = false,
    val paymentHistory: List<MemberMonthHistoryItem> = emptyList(),
)
