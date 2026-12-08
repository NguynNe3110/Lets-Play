package com.uzuu.letplay.ui.room

import androidx.lifecycle.SavedStateHandle
import com.uzuu.letplay.domain.usecase.room.GetRoomUseCase
import com.uzuu.letplay.shared.error.ErrorMapper
import com.uzuu.letplay.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class RoomDetailViewModel @Inject constructor(
    private val getRoomUseCase: GetRoomUseCase,
    savedStateHandle: SavedStateHandle,
    errorMapper: ErrorMapper,
) : BaseViewModel(errorMapper) {

    private val roomId = checkNotNull(
        savedStateHandle.get<String>("roomId")
    )

    private val _uiState = MutableStateFlow(RoomDetailUiState())
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadRoom()
    }

    fun onEvent(event: RoomDetailEvent) {
        when(event) {
            RoomDetailEvent.Retry -> loadRoom()
        }
    }
    private fun loadRoom() {
        if (loadJob?.isActive == true) return

        _uiState.update { currentState ->
            currentState.copy(
                isLoading = true,
                error = null
            )
        }

        loadJob = launchOperation(
            key = null,
            showError = false,
            action = {
                getRoomUseCase(roomId)
            },
            onSuccess = { output ->
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        room = output.room,
                        error = null
                    )
                }
            },
            onFailure = { exception ->
                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        error = exception
                    )
                }
            }
        )
    }
}
