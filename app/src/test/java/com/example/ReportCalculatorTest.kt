package com.example

import com.example.data.DefaultSeedData
import com.example.domain.ReportCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportCalculatorTest {

    @Test
    fun `cycle progress matches initial november payout`() {
        val settings = DefaultSeedData.defaultSettings()
        val months = DefaultSeedData.defaultPayoutMonths()
        val progress = ReportCalculator.computeCycleProgress(settings, months)
        assertEquals(1_000_000L, progress.paidAmount)
        assertEquals(1, progress.paidMonths)
        assertEquals(5, progress.totalMonths)
        assertEquals(20, progress.pct)
    }

    @Test
    fun `november report calculates full completion and beneficiary balances`() {
        val nov = DefaultSeedData.defaultPayoutMonths().first { it.monthId == "november" }
        val novMembers = DefaultSeedData.defaultContributions().filter { it.monthId == "november" }
        val report = ReportCalculator.computeMonthReport(nov, novMembers)

        assertEquals(10, report.totalMembers)
        assertEquals(10, report.paidCount)
        assertEquals(0, report.unpaidCount)
        assertEquals(1_000_000L, report.totalReceived)
        assertEquals(0L, report.totalOutstanding)
        assertEquals(100, report.pct)
        assertEquals("100% COMPLETED", report.completionBadge)

        val nazombe = report.beneficiaryDetails.first { it.name == "NAZOMBE" }
        assertEquals(500_000L, nazombe.received)
        assertEquals(0L, nazombe.remaining)

        val text = ReportCalculator.buildPlainTextReport(nov, novMembers)
        assertTrue(text.contains("Sadick — K100,000 (Paid to Nazombe through Taimu)"))
    }

    @Test
    fun `rotation summary tracks received, next, waiting, and round collections`() {
        val months = DefaultSeedData.defaultPayoutMonths()
        val contribsByMonth = DefaultSeedData.defaultContributions().groupBy { it.monthId }
        val summary = ReportCalculator.computeRotationSummary(months, contribsByMonth)

        assertEquals("January 2027", summary.currentRoundLabel)
        assertEquals(1, summary.completedRounds)
        assertEquals(5, summary.totalRounds)
        assertTrue(summary.whoAlreadyReceived.any { it.memberName == "Nazombe" })
        assertTrue(summary.whoIsNext.isNotEmpty())
        assertTrue(summary.whoIsStillWaiting.isNotEmpty())
        assertEquals(5, summary.payoutHistory.size)
    }

    @Test
    fun `member profile report computes Chitungu contributions, remaining balance, and payout turns`() {
        val months = DefaultSeedData.defaultPayoutMonths()
        val contribsByMonth = DefaultSeedData.defaultContributions().groupBy { it.monthId }
        val profile = ReportCalculator.computeMemberProfileReport("Chitungu", months, contribsByMonth)

        assertTrue(profile.found)
        assertEquals("Chitungu", profile.memberName)
        assertEquals(5, profile.paymentHistory.size)
        assertTrue(profile.cycleCommitment > 0L)
        assertTrue(profile.contributedSoFar >= 100_000L)
        assertEquals(profile.cycleCommitment - profile.contributedSoFar, profile.remainingToPay)
        assertTrue(profile.payoutAmount > 0L)
    }
}

