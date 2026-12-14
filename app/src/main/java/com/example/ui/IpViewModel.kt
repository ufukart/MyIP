package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.IpLookupRepository
import com.example.data.IpLookupResult
import com.example.data.ZumboIpRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface IpUiState {
  data object Loading : IpUiState

  data class Success(
    val result: IpLookupResult,
    val previousIp: String? = null,
    val isRefreshing: Boolean = false
  ) : IpUiState

  data class Error(
    val technicalDetail: String?,
    val lastKnownResult: IpLookupResult? = null,
    val isRefreshing: Boolean = false
  ) : IpUiState
}

data class IpDashboardState(
  val uiState: IpUiState = IpUiState.Loading,
  val autoRefreshIntervalSeconds: Int? = null,
  val countdownSeconds: Int? = null
) {
  val isFetching: Boolean
    get() =
      when (uiState) {
        IpUiState.Loading -> true
        is IpUiState.Success -> uiState.isRefreshing
        is IpUiState.Error -> uiState.isRefreshing
      }
}

class IpViewModel(
  private val repository: IpLookupRepository = ZumboIpRepository()
) : ViewModel() {

  private val _state = MutableStateFlow(IpDashboardState())
  val state: StateFlow<IpDashboardState> = _state.asStateFlow()

  private var fetchJob: Job? = null
  private var autoRefreshJob: Job? = null

  init {
    refreshIp()
  }

  fun refreshIp() {
    if (fetchJob?.isActive == true) return

    fetchJob =
      viewModelScope.launch {
        val currentUi = _state.value.uiState
        val previousResult =
          when (currentUi) {
            is IpUiState.Success -> currentUi.result
            is IpUiState.Error -> currentUi.lastKnownResult
            IpUiState.Loading -> null
          }
        val existingPreviousIp = (currentUi as? IpUiState.Success)?.previousIp

        _state.update { current ->
          current.copy(
            uiState =
              when (current.uiState) {
                is IpUiState.Success -> current.uiState.copy(isRefreshing = true)
                is IpUiState.Error -> current.uiState.copy(isRefreshing = true)
                IpUiState.Loading -> IpUiState.Loading
              }
          )
        }

        val outcome = repository.fetchPublicIp()
        outcome
          .onSuccess { newResult ->
            val changedFrom =
              when {
                previousResult != null && previousResult.ipAddress != newResult.ipAddress ->
                  previousResult.ipAddress
                else -> existingPreviousIp
              }
            _state.update { current ->
              current.copy(
                uiState =
                  IpUiState.Success(
                    result = newResult,
                    previousIp = changedFrom,
                    isRefreshing = false
                  ),
                countdownSeconds = current.autoRefreshIntervalSeconds
              )
            }
          }
          .onFailure { error ->
            _state.update { current ->
              current.copy(
                uiState =
                  IpUiState.Error(
                    technicalDetail = error.message,
                    lastKnownResult = previousResult,
                    isRefreshing = false
                  ),
                countdownSeconds = current.autoRefreshIntervalSeconds
              )
            }
          }
      }
  }

  fun cycleAutoRefresh() {
    val nextInterval =
      when (_state.value.autoRefreshIntervalSeconds) {
        null -> 30
        30 -> 60
        else -> null
      }

    autoRefreshJob?.cancel()
    _state.update {
      it.copy(
        autoRefreshIntervalSeconds = nextInterval,
        countdownSeconds = nextInterval
      )
    }

    if (nextInterval != null) {
      autoRefreshJob =
        viewModelScope.launch {
          while (isActive) {
            delay(1_000L)
            val currentCountdown = _state.value.countdownSeconds ?: nextInterval
            if (currentCountdown <= 1) {
              _state.update { it.copy(countdownSeconds = nextInterval) }
              refreshIp()
            } else {
              _state.update { it.copy(countdownSeconds = currentCountdown - 1) }
            }
          }
        }
    }
  }

  companion object {
    fun factory(repository: IpLookupRepository = ZumboIpRepository()): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return IpViewModel(repository) as T
        }
      }
  }
}
