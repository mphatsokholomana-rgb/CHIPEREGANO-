package com.example.data

import android.content.Context
import com.example.R
import com.example.data.model.Announcement
import com.example.data.model.CHIPEREGANO_GROUP_ID
import com.example.data.model.ContributionRecord
import com.example.data.model.GroupSettings
import com.example.data.model.MemberRecord
import com.example.data.model.PayoutMonth
import com.example.data.model.UserPreference
import com.example.domain.ReportCalculator
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.WriteBatch
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class ChipereganoData(
    val settings: GroupSettings,
    val announcement: String,
    val members: List<MemberRecord>,
    val payouts: List<PayoutMonth>,
    val contributionsByMonth: Map<String, List<ContributionRecord>>,
    val selectedMemberName: String?,
    val isSeededInCloud: Boolean,
)

class ChipereganoFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun unwrapAndLogError(error: Throwable, operationType: OperationType, path: String, expectedUid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val toLog = firestoreError ?: (error as? Exception)
        if (toLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(toLog, operationType, path)
        }
    }

    fun observeDashboardData(userId: String): Flow<ChipereganoData> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }

        val settingsFlow = db.collection("group_settings")
            .whereEqualTo("groupId", CHIPEREGANO_GROUP_ID)
            .snapshots()
            .map { snap ->
                snap.toObjects(GroupSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .firstOrNull()
            }
            .catch { error ->
                unwrapAndLogError(error, OperationType.LIST, "group_settings", uid)
                throw error
            }

        val announcementFlow = db.collection("announcements")
            .whereEqualTo("groupId", CHIPEREGANO_GROUP_ID)
            .snapshots()
            .map { snap ->
                snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .firstOrNull()
            }
            .catch { error ->
                unwrapAndLogError(error, OperationType.LIST, "announcements", uid)
                throw error
            }

        val membersFlow = db.collection("members")
            .whereEqualTo("groupId", CHIPEREGANO_GROUP_ID)
            .snapshots()
            .map { snap ->
                snap.toObjects(MemberRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .catch { error ->
                unwrapAndLogError(error, OperationType.LIST, "members", uid)
                throw error
            }

        val payoutsFlow = db.collection("payouts")
            .whereEqualTo("groupId", CHIPEREGANO_GROUP_ID)
            .snapshots()
            .map { snap ->
                snap.toObjects(PayoutMonth::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .catch { error ->
                unwrapAndLogError(error, OperationType.LIST, "payouts", uid)
                throw error
            }

        val contributionsFlow = db.collection("contributions")
            .whereEqualTo("groupId", CHIPEREGANO_GROUP_ID)
            .snapshots()
            .map { snap ->
                snap.toObjects(ContributionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedWith(compareBy<ContributionRecord> { it.sortOrder }.thenBy { it.id })
            }
            .catch { error ->
                unwrapAndLogError(error, OperationType.LIST, "contributions", uid)
                throw error
            }

        val userPrefFlow = db.collection("users").document(uid)
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(UserPreference::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
            }
            .catch { error ->
                unwrapAndLogError(error, OperationType.GET, "users/$uid", uid)
                throw error
            }

        val groupFlow = combine(
            settingsFlow,
            announcementFlow,
            membersFlow,
            payoutsFlow,
            contributionsFlow,
        ) { settings, announcement, members, payouts, contributions ->
            val seeded = payouts.isNotEmpty()
            val resolvedSettings = settings ?: DefaultSeedData.defaultSettings()
            val resolvedMembers = if (members.isNotEmpty()) members else DefaultSeedData.defaultMembers()
            val resolvedPayouts = if (payouts.isNotEmpty()) payouts else DefaultSeedData.defaultPayoutMonths()
            val resolvedContributions = if (contributions.isNotEmpty()) contributions else DefaultSeedData.defaultContributions()
            val activeAnnouncement = if (announcement != null && announcement.active) announcement.message else ""

            ChipereganoData(
                settings = resolvedSettings,
                announcement = activeAnnouncement,
                members = resolvedMembers,
                payouts = resolvedPayouts,
                contributionsByMonth = resolvedContributions.groupBy { it.monthId },
                selectedMemberName = null,
                isSeededInCloud = seeded,
            )
        }

        emitAll(
            combine(groupFlow, userPrefFlow) { groupData, userPref ->
                groupData.copy(
                    selectedMemberName = userPref?.selectedMemberName?.takeIf { it.isNotBlank() },
                )
            },
        )
    }

    suspend fun ensureSeededIfAdmin(isAdmin: Boolean): Result<Boolean> {
        val path = "payouts"
        return try {
            val uid = requireUserId()
            if (!isAdmin) return Result.success(false)
            val existingPayouts = db.collection("payouts")
                .whereEqualTo("groupId", CHIPEREGANO_GROUP_ID)
                .limit(1)
                .get()
                .await()
            if (!existingPayouts.isEmpty) {
                val summaryDoc = db.collection("chiperegano").document("summary").get().await()
                if (!summaryDoc.exists()) {
                    syncAutoGeneratedReports()
                }
                return Result.success(false)
            }
            deleteGroupDocuments()
            seedDefaultsBatch(uid)
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun resetToDefaults(): Result<Unit> {
        return try {
            val uid = requireUserId()
            deleteGroupDocuments()
            seedDefaultsBatch(uid)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "payouts")
            Result.failure(e)
        }
    }

    private suspend fun deleteGroupDocuments() {
        val collections = listOf(
            "contributions",
            "members",
            "payouts",
            "group_settings",
            "announcements",
            "chiperegano",
            "chiperegano_months",
        )
        val refs = collections.flatMap { collectionName ->
            db.collection(collectionName)
                .whereEqualTo("groupId", CHIPEREGANO_GROUP_ID)
                .get()
                .await()
                .documents
                .map { it.reference }
        }
        if (refs.isEmpty()) return
        refs.chunked(400).forEach { chunk ->
            val deleteBatch = db.batch()
            chunk.forEach { deleteBatch.delete(it) }
            deleteBatch.commit().await()
        }
    }

    private suspend fun seedDefaultsBatch(uid: String) {
        val batch = db.batch()
        val settings = DefaultSeedData.defaultSettings()
        batch.set(
            db.collection("group_settings").document("main"),
            settingsToCreateMap(settings),
        )

        val announcement = DefaultSeedData.defaultAnnouncement(uid)
        batch.set(
            db.collection("announcements").document("current"),
            announcementToCreateMap(announcement, uid),
        )

        val defaultPayouts = DefaultSeedData.defaultPayoutMonths()
        val defaultContribs = DefaultSeedData.defaultContributions()

        DefaultSeedData.defaultMembers().forEach { member ->
            batch.set(
                db.collection("members").document(member.id),
                memberToCreateMap(member),
            )
        }

        defaultPayouts.forEach { month ->
            batch.set(
                db.collection("payouts").document(month.monthId),
                payoutToCreateMap(month),
            )
        }

        defaultContribs.forEach { contrib ->
            batch.set(
                db.collection("contributions").document(contrib.id),
                contributionToCreateMap(contrib),
            )
        }

        writeAutoReportsToBatch(
            batch = batch,
            months = defaultPayouts,
            contributionsByMonth = defaultContribs.groupBy { it.monthId },
        )

        batch.commit().await()
    }

    suspend fun saveSettingsAndAnnouncement(
        settings: GroupSettings,
        announcementMessage: String,
    ): Result<Unit> {
        val settingsPath = "group_settings/main"
        return try {
            val uid = requireUserId()
            val sanitizedTotalMembers = settings.totalMembers.coerceIn(1L, 200L)
            val sanitizedDuration = settings.duration.trim().ifEmpty { "5 months" }.take(40)
            val sanitizedMonthly = settings.monthlyCollection.coerceAtLeast(0L)
            val sanitizedTotalPaid = settings.totalPaidOut.coerceAtLeast(0L)
            val sanitizedRule = settings.dueDateRule.trim().ifEmpty { "Monthly contribution due." }.take(300)
            val sanitizedAnnouncement = announcementMessage.trim().take(500)

            val settingsRef = db.collection("group_settings").document("main")
            val settingsSnap = settingsRef.get().await()
            if (settingsSnap.exists()) {
                settingsRef.update(
                    mapOf(
                        "totalMembers" to sanitizedTotalMembers,
                        "duration" to sanitizedDuration,
                        "monthlyCollection" to sanitizedMonthly,
                        "totalPaidOut" to sanitizedTotalPaid,
                        "dueDateRule" to sanitizedRule,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                settingsRef.set(
                    settingsToCreateMap(
                        settings.copy(
                            totalMembers = sanitizedTotalMembers,
                            duration = sanitizedDuration,
                            monthlyCollection = sanitizedMonthly,
                            totalPaidOut = sanitizedTotalPaid,
                            dueDateRule = sanitizedRule,
                        ),
                    ),
                ).await()
            }

            val annRef = db.collection("announcements").document("current")
            val annSnap = annRef.get().await()
            val isActive = sanitizedAnnouncement.isNotEmpty()
            if (annSnap.exists()) {
                annRef.update(
                    mapOf(
                        "message" to sanitizedAnnouncement,
                        "active" to isActive,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                annRef.set(
                    announcementToCreateMap(
                        Announcement(
                            id = "current",
                            groupId = CHIPEREGANO_GROUP_ID,
                            message = sanitizedAnnouncement,
                            active = isActive,
                            updatedBy = uid,
                        ),
                        uid,
                    ),
                ).await()
            }
            syncAutoGeneratedReports()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, settingsPath)
            Result.failure(e)
        }
    }

    suspend fun updatePayoutMonth(monthId: String, pot: Long? = null, status: String? = null): Result<Unit> {
        val path = "payouts/$monthId"
        return try {
            requireUserId()
            require(monthId.isNotBlank()) { "monthId cannot be blank" }
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (pot != null) updates["pot"] = pot.coerceAtLeast(0L)
            if (status != null) updates["status"] = status
            db.collection("payouts").document(monthId).update(updates).await()
            syncAutoGeneratedReports()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateContribution(contribution: ContributionRecord): Result<Unit> {
        val path = "contributions/${contribution.id}"
        return try {
            requireUserId()
            require(contribution.id.isNotBlank()) { "Contribution ID cannot be blank" }
            val safeName = contribution.name.trim().ifEmpty { "Member" }.take(60)
            val safePaidTo = contribution.paidTo.trim().ifEmpty { "Own Contribution" }.take(60)
            val safeThrough = contribution.through.trim().take(80)

            db.collection("contributions").document(contribution.id).update(
                mapOf(
                    "sortOrder" to contribution.sortOrder.coerceIn(0L, 500L),
                    "name" to safeName,
                    "payAmount" to contribution.payAmount.coerceAtLeast(0L),
                    "receiveAmount" to contribution.receiveAmount.coerceAtLeast(0L),
                    "paid" to contribution.paid,
                    "paidTo" to safePaidTo,
                    "through" to safeThrough,
                    "beneficiary" to contribution.beneficiary,
                    "remainingStyle" to contribution.remainingStyle,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            syncAutoGeneratedReports()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addContributionMember(monthId: String, nextSortOrder: Int): Result<Unit> {
        val docRef = db.collection("contributions").document()
        val path = docRef.path
        return try {
            requireUserId()
            require(monthId.isNotBlank()) { "monthId cannot be blank" }
            val newRecord = ContributionRecord(
                id = docRef.id,
                groupId = CHIPEREGANO_GROUP_ID,
                monthId = monthId,
                sortOrder = nextSortOrder.toLong().coerceIn(0L, 500L),
                name = "New Member",
                payAmount = 100_000L,
                receiveAmount = 0L,
                paid = false,
                paidTo = "Own Contribution",
                through = "",
                beneficiary = false,
                remainingStyle = false,
            )
            docRef.set(contributionToCreateMap(newRecord)).await()
            syncAutoGeneratedReports()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteContribution(contributionId: String): Result<Unit> {
        val path = "contributions/$contributionId"
        return try {
            requireUserId()
            require(contributionId.isNotBlank()) { "contributionId cannot be blank" }
            db.collection("contributions").document(contributionId).delete().await()
            syncAutoGeneratedReports()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveSelectedMemberName(displayName: String, selectedMemberName: String): Result<Unit> {
        val uidPreview = auth.currentUser?.uid ?: "unauthenticated"
        val path = "users/$uidPreview"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            val snap = ref.get().await()
            val safeDisplay = displayName.trim().take(80)
            val safeMember = selectedMemberName.trim().take(60)
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "displayName" to safeDisplay,
                        "selectedMemberName" to safeMember,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeDisplay,
                        "selectedMemberName" to safeMember,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun settingsToCreateMap(s: GroupSettings): Map<String, Any> = mapOf(
        "groupId" to s.groupId,
        "totalMembers" to s.totalMembers,
        "duration" to s.duration,
        "monthlyCollection" to s.monthlyCollection,
        "totalPaidOut" to s.totalPaidOut,
        "dueDateRule" to s.dueDateRule,
        "groupName" to s.groupName,
        "groupSub" to s.groupSub,
        "periodLabel" to s.periodLabel,
        "fullPeriodText" to s.fullPeriodText,
        "slogan" to s.slogan,
        "specialArrangement" to s.specialArrangement,
        "adminEmail" to s.adminEmail,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    private fun announcementToCreateMap(a: Announcement, uid: String): Map<String, Any> = mapOf(
        "groupId" to a.groupId,
        "message" to a.message,
        "active" to a.active,
        "updatedBy" to uid,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    private fun memberToCreateMap(m: MemberRecord): Map<String, Any> = mapOf(
        "groupId" to m.groupId,
        "name" to m.name,
        "standardPayAmount" to m.standardPayAmount,
        "sortOrder" to m.sortOrder,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    private fun payoutToCreateMap(p: PayoutMonth): Map<String, Any> = mapOf(
        "groupId" to p.groupId,
        "monthId" to p.monthId,
        "sortOrder" to p.sortOrder,
        "shortName" to p.shortName,
        "label" to p.label,
        "pot" to p.pot,
        "status" to p.status,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    private fun contributionToCreateMap(c: ContributionRecord): Map<String, Any> = mapOf(
        "groupId" to c.groupId,
        "monthId" to c.monthId,
        "sortOrder" to c.sortOrder,
        "name" to c.name,
        "payAmount" to c.payAmount,
        "receiveAmount" to c.receiveAmount,
        "paid" to c.paid,
        "paidTo" to c.paidTo,
        "through" to c.through,
        "beneficiary" to c.beneficiary,
        "remainingStyle" to c.remainingStyle,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    private suspend fun syncAutoGeneratedReports() {
        val payouts = db.collection("payouts")
            .whereEqualTo("groupId", CHIPEREGANO_GROUP_ID)
            .get()
            .await()
            .toObjects(PayoutMonth::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedBy { it.sortOrder }

        val contributions = db.collection("contributions")
            .whereEqualTo("groupId", CHIPEREGANO_GROUP_ID)
            .get()
            .await()
            .toObjects(ContributionRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedWith(compareBy<ContributionRecord> { it.sortOrder }.thenBy { it.id })

        if (payouts.isEmpty()) return

        val batch = db.batch()
        writeAutoReportsToBatch(
            batch = batch,
            months = payouts,
            contributionsByMonth = contributions.groupBy { it.monthId },
        )
        batch.commit().await()
    }

    private fun writeAutoReportsToBatch(
        batch: WriteBatch,
        months: List<PayoutMonth>,
        contributionsByMonth: Map<String, List<ContributionRecord>>,
    ) {
        val rotation = ReportCalculator.computeRotationSummary(months, contributionsByMonth)
        val summaryPayload = mapOf(
            "groupId" to CHIPEREGANO_GROUP_ID,
            "totalCollected" to rotation.totalCollectedCycle.coerceAtLeast(0L),
            "totalExpected" to rotation.totalExpectedCycle.coerceAtLeast(0L),
            "completedRounds" to rotation.completedRounds.toLong().coerceAtLeast(0L),
            "totalRounds" to rotation.totalRounds.toLong().coerceAtLeast(0L),
            "currentRoundLabel" to rotation.currentRoundLabel.take(60),
            "nextBeneficiaries" to rotation.whoIsNext.joinToString { "${it.memberName} (${ReportCalculator.formatKwacha(it.amount)})" }.take(300),
            "receivedBeneficiaries" to rotation.whoAlreadyReceived.joinToString { "${it.memberName} - ${it.shortName}" }.take(500),
            "waitingBeneficiaries" to rotation.whoIsStillWaiting.joinToString { "${it.memberName} (${it.shortName})" }.take(500),
            "generatedAt" to FieldValue.serverTimestamp(),
        )
        batch.set(db.collection("chiperegano").document("summary"), summaryPayload)

        months.forEach { month ->
            val monthContribs = contributionsByMonth[month.monthId].orEmpty()
            val rep = ReportCalculator.computeMonthReport(month, monthContribs)
            val plainReport = ReportCalculator.buildPlainTextReport(month, monthContribs)
            val monthPayload = mapOf(
                "groupId" to CHIPEREGANO_GROUP_ID,
                "monthId" to month.monthId.take(30),
                "label" to month.label.ifBlank { month.monthId }.take(60),
                "status" to month.status.ifBlank { "upcoming" }.take(30),
                "pot" to month.pot.coerceAtLeast(0L),
                "totalExpected" to rep.totalExpected.coerceAtLeast(0L),
                "totalReceived" to rep.totalReceived.coerceAtLeast(0L),
                "totalOutstanding" to rep.totalOutstanding.coerceAtLeast(0L),
                "paidCount" to rep.paidCount.toLong().coerceAtLeast(0L),
                "unpaidCount" to rep.unpaidCount.toLong().coerceAtLeast(0L),
                "pct" to rep.pct.toLong().coerceIn(0L, 100L),
                "beneficiariesSummary" to rep.beneficiaries.joinToString { "${it.name} (${ReportCalculator.formatKwacha(it.receiveAmount)})" }.take(500),
                "reportText" to plainReport.take(5000),
                "generatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(db.collection("chiperegano_months").document(month.monthId), monthPayload)
        }
    }
}
