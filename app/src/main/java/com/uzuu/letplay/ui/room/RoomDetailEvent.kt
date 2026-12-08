package com.uzuu.letplay.ui.room

sealed interface RoomDetailEvent {
    data object Retry : RoomDetailEvent
}
