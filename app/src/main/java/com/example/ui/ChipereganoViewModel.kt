package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChipereganoData
import com.example.data.ChipereganoFirestoreRepository
import com.example.data.model.ADMIN_EMAIL
import com.example.data.model.ContributionRecord
import com.example.data.model.GroupSettings
import com.example.data.model.PayoutMonth
import com.example.domain.ReportCalculator
import com.example.ui.navigation.DrawerSection
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ChipereganoUiState {
    data object Loading : ChipereganoUiState
    data class Error(val message: String) : ChipereganoUiState
    data class Ready(
        val data: ChipereganoData,
        val activeReportMonthId: String? = null,
        val activeSection: DrawerSection = DrawerSection.DASHBOARD,
        val isAdminUser: Boolean = false,
        val isCloudSession: Boolean = true,
        val previewMemberView: Boolean = false,
        val currentUserEmail: String = "",
        val currentUserDisplayName: String = "",
    ) : ChipereganoUiState {
        val isEditingMode: Boolean get() = isAdminUser && !previewMemberView
    }
}

class ChipereganoViewModel(
    private val repository: ChipereganoFirestoreRepository,
    private val currentUserId: String,
    private val currentUserEmail: String,
    private val currentUserDisplayName: String,
    isEmailVerified: Boolean,
) : ViewModel() {

    private val isAdminUser = currentUserEmail.equals(ADMIN_EMAIL, ignoreCase = true) && isEmailVerified
    private val activeReportMonthId = MutableStateFlow<String?>(null)
    private val activeSection = MutableStateFlow(DrawerSection.DASHBOARD)
    private val previewMemberView = MutableStateFlow(false)

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    private val _showMemberSelectDialog = MutableStateFlow(false)
    val showMemberSelectDialog: StateFlow<Boolean> = _showMemberSelectDialog.asStateFlow()

    init {
        if (isAdminUser) {
            viewModelScope.launch {
                val res = repository.ensureSeededIfAdmin(isAdmin = true)
                res.onSuccess { seeded ->
                    if (seeded) _toastMessages.tryEmit("Initialized Chiperegano data in Firestore!")
                }.onFailure { err ->
                    _toastMessages.tryEmit(err.localizedMessage ?: "Failed to initialize Firestore data")
                }
            }
        }
    }

    val uiState: StateFlow<ChipereganoUiState> = combine(
        repository.observeDashboardData(currentUserId),
        activeReportMonthId,
        activeSection,
        previewMemberView,
    ) { data, reportMonthId, section, preview ->
        val validReportId = reportMonthId?.takeIf { id -> data.payouts.any { it.monthId == id } }
        val resolvedSection = if (section == DrawerSection.ADMIN_PANEL && !isAdminUser) {
            DrawerSection.DASHBOARD
        } else {
            section
        }
        ChipereganoUiState.Ready(
            data = data,
            activeReportMonthId = validReportId,
            activeSection = resolvedSection,
            isAdminUser = isAdminUser,
            isCloudSession = true,
            previewMemberView = preview,
            currentUserEmail = currentUserEmail,
            currentUserDisplayName = currentUserDisplayName,
        ) as ChipereganoUiState
    }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing Chiperegano Firestore data", rootError)
            emit(ChipereganoUiState.Error(rootError.localizedMessage ?: "Failed to load Chiperegano data"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ChipereganoUiState.Loading,
        )

    fun openReport(monthId: String) {
        activeReportMonthId.value = monthId
    }

    fun backFromReport() {
        activeReportMonthId.value = null
    }

    fun backToHome() {
        activeReportMonthId.value = null
        activeSection.value = DrawerSection.DASHBOARD
    }

    fun selectSection(section: DrawerSection) {
        activeReportMonthId.value = null
        activeSection.value = if (section == DrawerSection.ADMIN_PANEL && !isAdminUser) {
            DrawerSection.DASHBOARD
        } else {
            section
        }
    }

    fun togglePreviewMemberView() {
        previewMemberView.value = !previewMemberView.value
    }

    fun enterEditContributionsFromReport() {
        activeReportMonthId.value = null
        previewMemberView.value = false
        activeSection.value = DrawerSection.ADMIN_PANEL
    }

    fun openMemberSelector() {
        _showMemberSelectDialog.value = true
    }

    fun dismissMemberSelector() {
        _showMemberSelectDialog.value = false
    }

    fun selectMemberFilter(memberName: String?) {
        _showMemberSelectDialog.value = false
        viewModelScope.launch {
            val cleaned = memberName?.trim().orEmpty()
            val result = repository.saveSelectedMemberName(currentUserDisplayName, cleaned)
            result.onSuccess {
                if (cleaned.isNotEmpty()) {
                    _toastMessages.tryEmit("Highlighting schedule for $cleaned")
                } else {
                    _toastMessages.tryEmit("Showing all members")
                }
            }.onFailure { err ->
                _toastMessages.tryEmit(err.localizedMessage ?: "Failed to save member preference")
            }
        }
    }

    fun saveSettings(updated: GroupSettings, announcement: String) {
        viewModelScope.launch {
            repository.saveSettingsAndAnnouncement(updated, announcement)
                .onSuccess { _toastMessages.tryEmit("Saved & synced live to Firestore!") }
                .onFailure { err -> _toastMessages.tryEmit(err.localizedMessage ?: "Failed to save settings") }
        }
    }

    fun updateMonthPot(month: PayoutMonth, pot: Long) {
        viewModelScope.launch {
            repository.updatePayoutMonth(month.monthId, pot = pot)
                .onFailure { err -> _toastMessages.tryEmit(err.localizedMessage ?: "Failed to update pot") }
        }
    }

    fun updateMonthStatus(month: PayoutMonth, status: String) {
        viewModelScope.launch {
            repository.updatePayoutMonth(month.monthId, status = status)
                .onSuccess {
                    _toastMessages.tryEmit("${month.label} marked as ${ReportCalculator.statusLabelFor(status)}")
                }
                .onFailure { err -> _toastMessages.tryEmit(err.localizedMessage ?: "Failed to update status") }
        }
    }

    fun saveContribution(contribution: ContributionRecord) {
        viewModelScope.launch {
            repository.updateContribution(contribution)
                .onSuccess { _toastMessages.tryEmit("Saved ${contribution.name} to Firestore!") }
                .onFailure { err -> _toastMessages.tryEmit(err.localizedMessage ?: "Failed to save member") }
        }
    }

    fun toggleContributionPaid(contribution: ContributionRecord, paid: Boolean) {
        viewModelScope.launch {
            repository.updateContribution(
                contribution.copy(paid = paid, remainingStyle = false),
            ).onSuccess {
                _toastMessages.tryEmit(
                    if (paid) "${contribution.name} marked paid ✅" else "${contribution.name} marked unpaid",
                )
            }.onFailure { err ->
                _toastMessages.tryEmit(err.localizedMessage ?: "Failed to update payment status")
            }
        }
    }

    fun addMember(monthId: String, currentCount: Int) {
        viewModelScope.launch {
            repository.addContributionMember(monthId, currentCount)
                .onSuccess { _toastMessages.tryEmit("Member added to Firestore!") }
                .onFailure { err -> _toastMessages.tryEmit(err.localizedMessage ?: "Failed to add member") }
        }
    }

    fun deleteMember(contribution: ContributionRecord) {
        viewModelScope.launch {
            repository.deleteContribution(contribution.id)
                .onSuccess { _toastMessages.tryEmit("${contribution.name} removed from Firestore") }
                .onFailure { err -> _toastMessages.tryEmit(err.localizedMessage ?: "Failed to remove member") }
        }
    }

    fun resetDefaults() {
        viewModelScope.launch {
            repository.resetToDefaults()
                .onSuccess { _toastMessages.tryEmit("Reset all months & settings in Firestore") }
                .onFailure { err -> _toastMessages.tryEmit(err.localizedMessage ?: "Failed to reset defaults") }
        }
    }

    fun notifyMessage(message: String) {
        _toastMessages.tryEmit(message)
    }

    private companion object {
        const val TAG = "ChipereganoVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
