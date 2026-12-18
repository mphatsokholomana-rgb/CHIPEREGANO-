package com.example.data

import com.example.data.model.Announcement
import com.example.data.model.CHIPEREGANO_GROUP_ID
import com.example.data.model.ContributionRecord
import com.example.data.model.GroupSettings
import com.example.data.model.MemberRecord
import com.example.data.model.PayoutMonth

object DefaultSeedData {
    val defaultMemberNames = listOf(
        "Malizani",
        "Nazombe",
        "Chitungu",
        "Kholomana",
        "Khawereya",
        "Sadick",
        "Alice",
        "Bakuwo",
        "Maumbo",
        "Matewere",
    )

    fun standardPayAmount(name: String): Long = when (name) {
        "Kholomana" -> 150_000L
        "Khawereya" -> 50_000L
        else -> 100_000L
    }

    fun defaultSettings(): GroupSettings = GroupSettings(id = "main")

    fun defaultAnnouncement(updatedByUid: String): Announcement = Announcement(
        id = "current",
        groupId = CHIPEREGANO_GROUP_ID,
        message = "",
        active = false,
        updatedBy = updatedByUid,
    )

    fun defaultMembers(): List<MemberRecord> = defaultMemberNames.mapIndexed { index, name ->
        MemberRecord(
            id = "member_$index",
            groupId = CHIPEREGANO_GROUP_ID,
            name = name,
            standardPayAmount = standardPayAmount(name),
            sortOrder = index.toLong(),
        )
    }

    fun defaultPayoutMonths(): List<PayoutMonth> = listOf(
        PayoutMonth("november", CHIPEREGANO_GROUP_ID, "november", 0L, "NOV", "November 2026", 1_000_000L, "completed"),
        PayoutMonth("december", CHIPEREGANO_GROUP_ID, "december", 1L, "DEC", "December 2026", 1_000_000L, "pending"),
        PayoutMonth("january", CHIPEREGANO_GROUP_ID, "january", 2L, "JAN", "January 2027", 1_000_000L, "current"),
        PayoutMonth("february", CHIPEREGANO_GROUP_ID, "february", 3L, "FEB", "February 2027", 1_000_000L, "upcoming"),
        PayoutMonth("march", CHIPEREGANO_GROUP_ID, "march", 4L, "MAR", "March 2027", 1_000_000L, "upcoming"),
    )

    fun defaultContributions(): List<ContributionRecord> {
        val list = mutableListOf<ContributionRecord>()
        list += buildNovemberMembers()
        list += buildMonthMembers("december", mapOf("Chitungu" to 500_000L, "Bakuwo" to 500_000L))
        list += buildMonthMembers("january", mapOf("Kholomana" to 750_000L, "Khawereya" to 250_000L))
        list += buildMonthMembers("february", mapOf("Matewere" to 500_000L, "Maumbo" to 500_000L))
        list += buildMonthMembers("march", mapOf("Sadick" to 500_000L, "Alice" to 500_000L))
        return list
    }

    private fun buildNovemberMembers(): List<ContributionRecord> = listOf(
        ContributionRecord("november_0", CHIPEREGANO_GROUP_ID, "november", 0L, "Malizani", 100_000L, 500_000L, true, "Own Contribution", "", true, false),
        ContributionRecord("november_1", CHIPEREGANO_GROUP_ID, "november", 1L, "Nazombe", 100_000L, 500_000L, true, "Own Contribution", "", true, false),
        ContributionRecord("november_2", CHIPEREGANO_GROUP_ID, "november", 2L, "Chitungu", 100_000L, 0L, true, "Nazombe", "", false, false),
        ContributionRecord("november_3", CHIPEREGANO_GROUP_ID, "november", 3L, "Kholomana", 150_000L, 0L, true, "Nazombe", "", false, false),
        ContributionRecord("november_4", CHIPEREGANO_GROUP_ID, "november", 4L, "Khawereya", 50_000L, 0L, true, "Nazombe", "", false, false),
        ContributionRecord("november_5", CHIPEREGANO_GROUP_ID, "november", 5L, "Sadick", 100_000L, 0L, true, "Nazombe", "through Taimu", false, false),
        ContributionRecord("november_6", CHIPEREGANO_GROUP_ID, "november", 6L, "Alice", 100_000L, 0L, true, "Malizani", "", false, false),
        ContributionRecord("november_7", CHIPEREGANO_GROUP_ID, "november", 7L, "Bakuwo", 100_000L, 0L, true, "Malizani", "", false, false),
        ContributionRecord("november_8", CHIPEREGANO_GROUP_ID, "november", 8L, "Maumbo", 100_000L, 0L, true, "Malizani", "", false, false),
        ContributionRecord("november_9", CHIPEREGANO_GROUP_ID, "november", 9L, "Matewere", 100_000L, 0L, true, "Malizani", "", false, true),
    )

    private fun buildMonthMembers(
        monthId: String,
        beneficiaryAllocations: Map<String, Long>,
    ): List<ContributionRecord> {
        val primaryBeneficiary = beneficiaryAllocations.keys.firstOrNull() ?: "Own Contribution"
        return defaultMemberNames.mapIndexed { index, name ->
            val isBen = beneficiaryAllocations.containsKey(name)
            ContributionRecord(
                id = "${monthId}_$index",
                groupId = CHIPEREGANO_GROUP_ID,
                monthId = monthId,
                sortOrder = index.toLong(),
                name = name,
                payAmount = standardPayAmount(name),
                receiveAmount = beneficiaryAllocations[name] ?: 0L,
                paid = false,
                paidTo = if (isBen) "Own Contribution" else primaryBeneficiary,
                through = "",
                beneficiary = isBen,
                remainingStyle = false,
            )
        }
    }
}
