package com.nxt.fieldsync.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.util.Log
import com.nxt.fieldsync.R
import com.nxt.fieldsync.domain.model.Visit
import com.nxt.fieldsync.domain.model.VisitOutcome
import com.nxt.fieldsync.domain.repository.VisitRepository
import com.nxt.fieldsync.domain.repository.VisitSyncScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

data class AddVisitState(
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null,
    val syncWarning: String? = null
)

@HiltViewModel
class VisitsViewModel @Inject constructor(
    private val visitRepository: VisitRepository,
    private val syncScheduler: VisitSyncScheduler,
    @param:ApplicationContext private val context: Context
) : ViewModel() {
    val visits: StateFlow<List<Visit>> = visitRepository.observeVisitsForToday()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _addVisitState = MutableStateFlow(AddVisitState())
    val addVisitState: StateFlow<AddVisitState> = _addVisitState.asStateFlow()
    private val saveInProgress = AtomicBoolean(false)
    private var saveJob: Job? = null

    fun saveVisit(shopName: String, outcome: VisitOutcome, note: String) {
        if (shopName.isBlank() || !saveInProgress.compareAndSet(false, true)) return

        _addVisitState.value = AddVisitState(isSaving = true)
        saveJob = viewModelScope.launch {
            try {
                visitRepository.addVisit(shopName, outcome, note)
            } catch (error: CancellationException) {
                saveInProgress.set(false)
                throw error
            } catch (error: Exception) {
                saveInProgress.set(false)
                _addVisitState.value = AddVisitState(
                    error = error.localizedMessage ?: context.getString(R.string.visit_save_error)
                )
                return@launch
            }

            _addVisitState.value = AddVisitState(saved = true)
            try {
                syncScheduler.enqueue()
            } catch (error: Exception) {
                Log.e(TAG, "Visit was saved, but sync work could not be scheduled.", error)
                _addVisitState.value = AddVisitState(
                    saved = true,
                    syncWarning = context.getString(R.string.visit_sync_schedule_error)
                )
            }
        }
    }

    fun cancelSaveAndClearState() {
        saveJob?.cancel()
        saveJob = null
        saveInProgress.set(false)
        _addVisitState.value = AddVisitState()
    }

    fun clearSaveState() {
        saveInProgress.set(false)
        saveJob = null
        _addVisitState.value = AddVisitState()
    }

    private companion object {
        const val TAG = "VisitsViewModel"
    }
}
