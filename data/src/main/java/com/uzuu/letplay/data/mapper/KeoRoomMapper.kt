package com.uzuu.letplay.data.mapper

import com.uzuu.letplay.data.dto.AccountRoomDto
import com.uzuu.letplay.data.dto.AvailabilitySlotDto
import com.uzuu.letplay.data.dto.CalendarLinkDto
import com.uzuu.letplay.data.dto.MemberAttendanceDto
import com.uzuu.letplay.data.dto.MemberPreferenceDto
import com.uzuu.letplay.data.dto.MemberRideDto
import com.uzuu.letplay.data.dto.MyRoomDto
import com.uzuu.letplay.data.dto.PlanHistoryEntryDto
import com.uzuu.letplay.data.dto.ProposalVoterDto
import com.uzuu.letplay.data.dto.RoomCollaborationDto
import com.uzuu.letplay.data.dto.RoomCommentDto
import com.uzuu.letplay.data.dto.RoomMemberDto
import com.uzuu.letplay.data.dto.RoomNotificationDto
import com.uzuu.letplay.data.dto.RoomPreviewDto
import com.uzuu.letplay.data.dto.RoomProposalDto
import com.uzuu.letplay.data.dto.RoomResponseDto
import com.uzuu.letplay.domain.model.AccountRoom
import com.uzuu.letplay.domain.model.AttendanceStatus
import com.uzuu.letplay.domain.model.AvailabilitySlot
import com.uzuu.letplay.domain.model.CalendarLink
import com.uzuu.letplay.domain.model.MemberAttendance
import com.uzuu.letplay.domain.model.MemberPreference
import com.uzuu.letplay.domain.model.MemberRide
import com.uzuu.letplay.domain.model.MyRoom
import com.uzuu.letplay.domain.model.PlanHistoryEntry
import com.uzuu.letplay.domain.model.ProposalVoter
import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.domain.model.RoomCollaboration
import com.uzuu.letplay.domain.model.RoomComment
import com.uzuu.letplay.domain.model.RoomMember
import com.uzuu.letplay.domain.model.RoomNotification
import com.uzuu.letplay.domain.model.RoomPhase
import com.uzuu.letplay.domain.model.RoomPreview
import com.uzuu.letplay.domain.model.RoomProposal
import com.uzuu.letplay.domain.model.RoomRole
import com.uzuu.letplay.domain.model.RoomStatus

object KeoRoomMapper {
    fun mapRoom(
        dto: RoomResponseDto?,
        stripAccessToken: Boolean = true,
    ) : Room = Room(
        id = dto?.id.orEmpty(),
        name = dto?.name.orEmpty(),
        inviteCode = dto?.inviteCode.orEmpty(),
        phase = RoomPhase.fromServerValue(dto?.phase),
        status = RoomStatus.fromServerValue(dto?.status),
        eventDate = dto?.eventDate,
        eventTime = dto?.eventTime,
        region = dto?.region,
        createdAt = dto?.createdAt,
        endedAt = dto?.endedAt,
        revision = dto?.revision ?: 0L,
        memberCount = dto?.memberCount ?: 0L,
        member = dto?.member?.let(::mapMember), // gọi là tham chiếu hàm, đầy đủ sẽ là {item -> mapMember(item)}
        members = dto?.members.orEmpty().map(::mapMember),
        accessToken = if(stripAccessToken) null else dto?.accessToken,
        selectedProposalId = dto?.selectedProposalId,
        selectedProposalIds = dto?.selectedProposalIds.orEmpty(),
        proposals = dto?.proposals.orEmpty().map(::mapProposal),
        availabilitySlots = dto?.availabilitySlots.orEmpty().map(::mapAvailabilitySlot),
        availabilityTitle = dto?.availabilityTitle,
        planNotes = dto?.planNotes,
        eventLatitude = dto?.eventLatitude,
        eventLongitude = dto?.eventLongitude,
        meetupLatitude = dto?.meetupLatitude,
        meetupLongitude = dto?.meetupLongitude,
        weatherFallback = dto?.weatherFallback

    )

    fun mapMember(dto: RoomMemberDto?): RoomMember = RoomMember(
        id = dto?.id.orEmpty(),
        displayName = dto?.displayName.orEmpty(),
        role = RoomRole.fromServerValue(dto?.role),
        online = dto?.online ?: false
    )

//fun RoomMemberDto.toDomain(): RoomMember {
//    return RoomMember(
//
//    )
//}
    fun mapProposal(dto: RoomProposalDto?): RoomProposal = RoomProposal(
        id = dto?.id.orEmpty(),
        createdByMe = dto?.createByMe ?: false,
        title = dto?.title.orEmpty(),
        description = dto?.description,
        scheduledTime = dto?.scheduledTime,
        createdAt = dto?.createAt,
        voteCount = dto?.voteCount ?: 0L,
        voters = dto?.voters.orEmpty().map(::mapVoter),
        votedByMe = dto?.votedByMe ?: false,
        completed = dto?.completed ?: false,
        comments = dto?.comments.orEmpty().map(::mapComment),
        location = dto?.location,
        estimatedCostPerPerson = dto?.estimatedCostPerPerson,
        latitude = dto?.latitude,
        longitude = dto?.longitude,
        bordaScore = dto?.bordaScore ?: 0L,
        myVoteValue = dto?.myVoteValue,
        skipped = dto?.skipped ?: false
    )

    fun mapVoter(dto: ProposalVoterDto?): ProposalVoter = ProposalVoter(
        displayName = dto?.displayName.orEmpty()
    )

    fun mapComment(dto: RoomCommentDto?): RoomComment = RoomComment(
        id = dto?.id.orEmpty(),
        displayName = dto?.displayName.orEmpty(),
        content = dto?.content.orEmpty(),
        createdAt = dto?.createdAt,
        writtenByMe = dto?.writtenByMe ?: false
    )

    fun mapAvailabilitySlot(dto: AvailabilitySlotDto?): AvailabilitySlot = AvailabilitySlot(
        id = dto?.id.orEmpty(),
        startsAt = dto?.startsAt,
        availableCount = dto?.availableCount ?: 0L,
        availableByMe = dto?.availableByMe ?: false,
        selected = dto?.selected ?: false,
        comments = dto?.comments.orEmpty().map(::mapComment)
    )

    fun mapRoomPreview(dto: RoomPreviewDto?): RoomPreview = RoomPreview(
        id = dto?.id.orEmpty(),
        name = dto?.name.orEmpty(),
        inviteCode = dto?.inviteCode.orEmpty(),
        status = RoomStatus.fromServerValue(dto?.status),
        phase = RoomPhase.fromServerValue(dto?.phase),
        memberCount = dto?.memberCount ?: 0L,
        eventDate = dto?.eventDate,
        eventTime = dto?.eventTime,
        region = dto?.region
    )

    fun mapAccountRoom(dto: AccountRoomDto?): AccountRoom = AccountRoom(
        id = dto?.id.orEmpty(),
        name = dto?.name.orEmpty(),
        inviteCode = dto?.inviteCode.orEmpty(),
        phase = RoomPhase.fromServerValue(dto?.phase),
        status = RoomStatus.fromServerValue(dto?.status),
        eventDate = dto?.eventDate,
        eventTime = dto?.eventTime,
        region = dto?.region,
        createdAt = dto?.createdAt,
        revision = dto?.revision ?: 0L,
        memberCount = dto?.memberCount ?: 0L,
        role = RoomRole.fromServerValue(dto?.role)
    )

    fun mapMyRoom(dto: MyRoomDto?): MyRoom = MyRoom(
        roomId = dto?.roomId.orEmpty(),
        name = dto?.name.orEmpty(),
        inviteCode = dto?.inviteCode.orEmpty(),
        phase = RoomPhase.fromServerValue(dto?.phase),
        viewerRole = RoomRole.fromServerValue(dto?.viewerRole),
        memberCount = dto?.memberCount ?: 0,
        revision = dto?.revision ?: 0L,
        updatedAt = dto?.updatedAt
    )
}

object KeoRoomCollaborationMapper {

    fun mapCollaboration(dto: RoomCollaborationDto?): RoomCollaboration = RoomCollaboration(
        attendance = dto?.attendance.orEmpty().map(::mapAttendance),
        preferences = dto?.preferences.orEmpty().map(::mapPreference),
        rides = dto?.rides.orEmpty().map(::mapRide),
        notifications = dto?.notifications.orEmpty().map(::mapNotification),
        planHistory = dto?.planHistory.orEmpty().map(::mapPlanHistory)
    )

    fun mapAttendance(dto: MemberAttendanceDto?): MemberAttendance = MemberAttendance(
        membershipId = dto?.membershipId.orEmpty(),
        displayName = dto?.displayName.orEmpty(),
        status = AttendanceStatus.fromServerValue(dto?.status)
    )

    fun mapPreference(dto: MemberPreferenceDto?): MemberPreference = MemberPreference(
        membershipId = dto?.membershipId.orEmpty(),
        preferences = dto?.preferences,
        budgetMin = dto?.budgetMin,
        budgetMax = dto?.budgetMax
    )

    fun mapRide(dto: MemberRideDto?): MemberRide = MemberRide(
        membershipId = dto?.membershipId.orEmpty(),
        displayName = dto?.displayName.orEmpty(),
        registered = dto?.registered ?: false,
        hasVehicle = dto?.hasVehicle ?: false,
        seatsAvailable = dto?.seatsAvailable ?: 0,
        pickupArea = dto?.pickupArea,
        note = dto?.note
    )

    fun mapNotification(dto: RoomNotificationDto?): RoomNotification = RoomNotification(
        id = dto?.id.orEmpty(),
        type = dto?.type.orEmpty(),
        title = dto?.title.orEmpty(),
        body = dto?.body.orEmpty(),
        createdAt = dto?.createdAt,
        read = dto?.read ?: false
    )

    fun mapPlanHistory(dto: PlanHistoryEntryDto?): PlanHistoryEntry = PlanHistoryEntry(
        id = dto?.id.orEmpty(),
        actor = dto?.actor.orEmpty(),
        summary = dto?.summary.orEmpty(),
        createdAt = dto?.createdAt
    )

    fun mapCalendarLink(dto: CalendarLinkDto?): CalendarLink =
        CalendarLink(eventId = dto?.eventId)
}
