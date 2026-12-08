package com.uzuu.letplay.data.dto

import com.google.gson.annotations.SerializedName
import java.util.Date

data class CreateRoomRequestDto(
    @SerializedName("requestId") val requestId: String,
    @SerializedName("guestId") val guestId: String,
    @SerializedName("displayName") val displayName: String,
    @SerializedName("roomName") val roomName: String,
    @SerializedName("eventDate") val eventDate: String? = null,
    @SerializedName("eventTime") val eventTime: String? = null,
    @SerializedName("region") val region: String? = null,
)

data class PreviewRoomRequestDto(
    @SerializedName("inviteCode") val invite: String,
)

data class JoinRoomRequestDto(
    @SerializedName("guestId") val guestId: String,
    @SerializedName("displayName") val displayName: String,
    @SerializedName("inviteCode") val inviteCode: String,
)

data class RoomMemberDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("displayName") val displayName: String? = null,
    @SerializedName("role") val role: String? = null,
    @SerializedName("online") val online: Boolean? = null
)

data class ProposalVoterDto(@SerializedName("displayName") val displayName: String? = null)

data class RoomCommentDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("displayName") val displayName: String? = null,
    @SerializedName("content") val content: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("writtenByMe") val writtenByMe: Boolean? = null
)

data class RoomProposalDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("createdByMe") val createByMe: Boolean? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("scheduledTime") val scheduledTime: String? = null,
    @SerializedName("createdAt") val createAt: String? = null,
    @SerializedName("voteCount") val voteCount: Long? = null,
    @SerializedName("voters") val voters: List<ProposalVoterDto>? = null,
    @SerializedName("votedByMe") val votedByMe: Boolean? = null,
    @SerializedName("completed") val completed: Boolean? = null,
    @SerializedName("comments") val comments: List<RoomCommentDto>? = null,
    @SerializedName("location") val location: String? = null,
    @SerializedName("estimatedCostPerPerson") val estimatedCostPerPerson: Long? = null,
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null,
    @SerializedName("bordaScore") val bordaScore: Long? = null,
    @SerializedName("myVoteValue") val myVoteValue: Int? = null,
    @SerializedName("skipped") val skipped: Boolean? = null

    )

data class AvailabilitySlotDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("startsAt") val startsAt: String? = null,
    @SerializedName("availableCount") val availableCount: Long? = null,
    @SerializedName("availableByMe") val availableByMe: Boolean? = null,
    @SerializedName("selected") val selected: Boolean? = null,
    @SerializedName("comments") val comments: List<RoomCommentDto>? = null
)

data class RoomResponseDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("inviteCode") val inviteCode: String? = null,
    @SerializedName("phase") val phase: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("eventDate") val eventDate: String? = null,
    @SerializedName("eventTime") val eventTime: String? = null,
    @SerializedName("region") val region: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("endedAt") val endedAt: String? = null,
    @SerializedName("revision") val revision: Long? = null,
    @SerializedName("memberCount") val memberCount: Long? = null,
    @SerializedName("member") val member: RoomMemberDto? = null,
    @SerializedName("members") val members: List<RoomMemberDto>? = null,
    @SerializedName("accessToken") val accessToken: String? = null,
    @SerializedName("selectedProposalId") val selectedProposalId: String? = null,
    @SerializedName("selectedProposalIds") val selectedProposalIds: List<String>? = null,
    @SerializedName("proposals") val proposals: List<RoomProposalDto>? = null,
    @SerializedName("availabilitySlots") val availabilitySlots: List<AvailabilitySlotDto>? = null,
    @SerializedName("availabilityTitle") val availabilityTitle: String? = null,
    @SerializedName("planNotes") val planNotes: String? = null,
    @SerializedName("eventLatitude") val eventLatitude: Double? = null,
    @SerializedName("eventLongitude") val eventLongitude: Double? = null,
    @SerializedName("meetupLatitude") val meetupLatitude: Double? = null,
    @SerializedName("meetupLongitude") val meetupLongitude: Double? = null,
    @SerializedName("weatherFallback") val weatherFallback: String? = null
) {
    override fun toString(): String = "RoomResponseDto(id=$id, name=$name, phase=$phase, status=$status, revision=$revision)"
}

data class RoomPreviewDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("inviteCode") val inviteCode: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("phase") val phase: String? = null,
    @SerializedName("memberCount") val memberCount: Long? = null,
    @SerializedName("eventDate") val eventDate: String? = null,
    @SerializedName("eventTime") val eventTime: String? = null,
    @SerializedName("region") val region: String? = null
)

data class AccountRoomDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("inviteCode") val inviteCode: String? = null,
    @SerializedName("phase") val phase: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("eventDate") val eventDate: String? = null,
    @SerializedName("eventTime") val eventTime: String? = null,
    @SerializedName("region") val region: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("revision") val revision: Long? = null,
    @SerializedName("memberCount") val memberCount: Long? = null,
    @SerializedName("role") val role: String? = null
)

data class MyRoomDto(
    @SerializedName("roomId") val roomId: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("inviteCode") val inviteCode: String? = null,
    @SerializedName("phase") val phase: String? = null,
    @SerializedName("viewerRole") val viewerRole: String? = null,
    @SerializedName("memberCount") val memberCount: Int? = null,
    @SerializedName("revision") val revision: Long? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null
)

data class ProposalRequestDto(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("scheduledTime") val scheduledTime: String? = null,
    @SerializedName("location") val location: String? = null,
    @SerializedName("estimatedCostPerPerson") val estimatedCostPerPerson: Long? = null,
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null
)

data class VoteProposalRequestDto(@SerializedName("value") val value: Int)

data class RoomCommentRequestDto(@SerializedName("content") val content: String)

data class ChangePhaseRequestDto(
    @SerializedName("phase") val phase: String,
    @SerializedName("selectedProposalId") val selectedProposalId: String? = null
)

data class UpdateItineraryRequestDto(@SerializedName("selectedProposalIds") val selectedProposalIds: List<String>)

data class ProposalCompletionRequestDto(
    @SerializedName("completed") val completed: Boolean? = null,
    @SerializedName("skipped") val skipped: Boolean? = null
)

data class AvailabilityOptionsRequestDto(
    @SerializedName("startsAt") val startsAt: List<String>,
    @SerializedName("title") val title: String? = null
)

data class AddAvailabilitySlotsRequestDto(@SerializedName("startsAt") val startsAt: List<String>)

data class AvailabilityVotesRequestDto(@SerializedName("slotIds") val slotIds: List<String>)

data class RoomPlanRequestDto(
    @SerializedName("name") val name: String? = null,
    @SerializedName("eventDate") val eventDate: String? = null,
    @SerializedName("eventTime") val eventTime: String? = null,
    @SerializedName("region") val region: String? = null,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null,
    @SerializedName("weatherFallback") val weatherFallback: String? = null,
    @SerializedName("cancelled") val cancelled: Boolean? = null
)

data class AttendanceRequestDto(@SerializedName("status") val status: String)

data class MeetupPointRequestDto(@SerializedName("latitude") val latitude: Double, @SerializedName("longitude") val longitude: Double)

data class PreferencesRequestDto(
    @SerializedName("preferences") val preferences: String? = null,
    @SerializedName("budgetMin") val budgetMin: Long? = null,
    @SerializedName("budgetMax") val budgetMax: Long? = null
)

data class RideRequestDto(
    @SerializedName("hasVehicle") val hasVehicle: Boolean,
    @SerializedName("seatsAvailable") val seatsAvailable: Int,
    @SerializedName("pickupArea") val pickupArea: String? = null,
    @SerializedName("note") val note: String? = null
)

data class MemberAttendanceDto(
    @SerializedName("membershipId") val membershipId: String? = null,
    @SerializedName("displayName") val displayName: String? = null,
    @SerializedName("status") val status: String? = null
)

data class MemberPreferenceDto(
    @SerializedName("membershipId") val membershipId: String? = null,
    @SerializedName("preferences") val preferences: String? = null,
    @SerializedName("budgetMin") val budgetMin: Long? = null,
    @SerializedName("budgetMax") val budgetMax: Long? = null
)

data class MemberRideDto(
    @SerializedName("membershipId") val membershipId: String? = null,
    @SerializedName("displayName") val displayName: String? = null,
    @SerializedName("registered") val registered: Boolean? = null,
    @SerializedName("hasVehicle") val hasVehicle: Boolean? = null,
    @SerializedName("seatsAvailable") val seatsAvailable: Int? = null,
    @SerializedName("pickupArea") val pickupArea: String? = null,
    @SerializedName("note") val note: String? = null
)

data class RoomNotificationDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("body") val body: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("read") val read: Boolean? = null
)

data class PlanHistoryEntryDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("actor") val actor: String? = null,
    @SerializedName("summary") val summary: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
)

data class RoomCollaborationDto(
    @SerializedName("attendance") val attendance: List<MemberAttendanceDto>? = null,
    @SerializedName("preferences") val preferences: List<MemberPreferenceDto>? = null,
    @SerializedName("rides") val rides: List<MemberRideDto>? = null,
    @SerializedName("notifications") val notifications: List<RoomNotificationDto>? = null,
    @SerializedName("planHistory") val planHistory: List<PlanHistoryEntryDto>? = null
)

data class PushSubscriptionKeysDto(@SerializedName("p256dh") val p256dh: String, @SerializedName("auth") val auth: String)

data class PushSubscriptionRequestDto(
    @SerializedName("endpoint") val endpoint: String,
    @SerializedName("keys") val keys: PushSubscriptionKeysDto
)

data class CalendarLinkDto(@SerializedName("eventId") val eventId: String? = null)

data class CalendarLinkRequestDto(@SerializedName("eventId") val eventId: String)

data class RoomReadyEventDto(@SerializedName("roomId") val roomId: String? = null, @SerializedName("revision") val revision: Long? = null)

data class RoomUpdatedEventDto(
    @SerializedName("roomId") val roomId: String? = null,
    @SerializedName("revision") val revision: Long? = null,
    @SerializedName("changedAt") val changedAt: String? = null
)

data class RoomPresenceEventDto(
    @SerializedName("roomId") val roomId: String? = null,
    @SerializedName("membershipId") val membershipId: String? = null,
    @SerializedName("online") val online: Boolean? = null,
    @SerializedName("onlineMembershipIds") val onlineMembershipIds: List<String>? = null,
    @SerializedName("revision") val revision: Long? = null,
    @SerializedName("changedAt") val changedAt: String? = null
)

data class RoomProposalCreatedEventDto(
    @SerializedName("roomId") val roomId: String? = null,
    @SerializedName("proposalId") val proposalId: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
)
