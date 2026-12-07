package com.uzuu.letplay.domain.usecase.room

import com.uzuu.letplay.domain.model.AccountRoom
import com.uzuu.letplay.domain.model.CalendarLink
import com.uzuu.letplay.domain.model.MyRoom
import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.domain.model.RoomCollaboration
import com.uzuu.letplay.domain.model.RoomEvent
import com.uzuu.letplay.domain.model.RoomPreview
import com.uzuu.letplay.domain.usecase.base.BaseInput
import com.uzuu.letplay.domain.usecase.base.BaseOutput

data class RoomIdInput(val roomId: String) : BaseInput
data class RoomOutput(val room: Room) : BaseOutput
data class RoomPreviewOutput(val preview: RoomPreview) : BaseOutput
data class AccountRoomsOutput(val rooms: List<AccountRoom>) : BaseOutput
data class MyRoomsOutput(val rooms: List<MyRoom>) : BaseOutput
data class RoomCollaborationOutput(val collaboration: RoomCollaboration) : BaseOutput
data class CalendarLinkOutput(val calendarLink: CalendarLink?) : BaseOutput
data class RoomEventOutput(val event: RoomEvent) : BaseOutput
