package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val CHIPEREGANO_GROUP_ID = "chiperegano_2026_2027"
const val ADMIN_EMAIL = "mphatsokholomana@gmail.com"

@Keep
@IgnoreExtraProperties
data class GroupSettings(
    @DocumentId val id: String = "",
    val groupId: String = CHIPEREGANO_GROUP_ID,
    val totalMembers: Long = 10L,
    val duration: String = "5 months",
    val monthlyCollection: Long = 1_000_000L,
    val totalPaidOut: Long = 5_000_000L,
    val dueDateRule: String = "Contributions are due 3 days after receiving salary, every month.",
    val groupName: String = "CHIPEREGANO",
    val groupSub: String = "GROUP",
    val periodLabel: String = "NOV 2026 - MAR 2027",
    val fullPeriodText: String = "November 2026 - March 2027",
    val slogan: String = "Together We Achieve",
    val specialArrangement: String = "Special arrangement: Kholomana contributes K150,000 monthly and receives K750,000. Khawereya contributes K50,000 monthly and receives K250,000.",
    val adminEmail: String = ADMIN_EMAIL,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val groupId: String = CHIPEREGANO_GROUP_ID,
    val message: String = "",
    val active: Boolean = false,
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class MemberRecord(
    @DocumentId val id: String = "",
    val groupId: String = CHIPEREGANO_GROUP_ID,
    val name: String = "",
    val standardPayAmount: Long = 100_000L,
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PayoutMonth(
    @DocumentId val id: String = "",
    val groupId: String = CHIPEREGANO_GROUP_ID,
    val monthId: String = "",
    val sortOrder: Long = 0L,
    val shortName: String = "",
    val label: String = "",
    val pot: Long = 1_000_000L,
    val status: String = "upcoming",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ContributionRecord(
    @DocumentId val id: String = "",
    val groupId: String = CHIPEREGANO_GROUP_ID,
    val monthId: String = "",
    val sortOrder: Long = 0L,
    val name: String = "",
    val payAmount: Long = 100_000L,
    val receiveAmount: Long = 0L,
    val paid: Boolean = false,
    val paidTo: String = "Own Contribution",
    val through: String = "",
    val beneficiary: Boolean = false,
    val remainingStyle: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserPreference(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val selectedMemberName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
