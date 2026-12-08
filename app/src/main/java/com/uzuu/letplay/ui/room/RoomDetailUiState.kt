package com.uzuu.letplay.ui.room

import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.shared.error.AppException

data class RoomDetailUiState(
    val isLoading: Boolean = true,
    val room: Room? = null,
    val error: AppException? = null
)
