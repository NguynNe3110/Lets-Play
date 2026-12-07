package com.uzuu.letplay.domain.model

data class RoomMember(val id: String = "", val displayName: String = "", val role: RoomRole = RoomRole.UNKNOWN, val online: Boolean = false)

data class ProposalVoter(val displayName: String = "")

data class RoomComment(
    val id: String = "",
    val displayName: String = "",
    val content: String = "",
    val createdAt: String? = null,
    val writtenByMe: Boolean = false
)

data class RoomProposal(
    val id: String = "",
    val createdByMe: Boolean = false,
    val title: String = "",
    val description: String? = null,
    val scheduledTime: String? = null,
    val createdAt: String? = null,
    val voteCount: Long = 0L,
    val voters: List<ProposalVoter> = emptyList(),
    val votedByMe: Boolean = false,
    val completed: Boolean = false,
    val comments: List<RoomComment> = emptyList(),
    val location: String? = null,
    val estimatedCostPerPerson: Long? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val bordaScore: Long = 0L,
    val myVoteValue: Int? = null,
    val skipped: Boolean = false
)

data class AvailabilitySlot(
    val id: String = "",
    val startsAt: String? = null,
    val availableCount: Long = 0L,
    val availableByMe: Boolean = false,
    val selected: Boolean = false,
    val comments: List<RoomComment> = emptyList()
)

data class Room(
    val id: String = "",
    val name: String = "",
    val inviteCode: String = "",
    val phase: RoomPhase = RoomPhase.UNKNOWN,
    val status: RoomStatus = RoomStatus.UNKNOWN,
    val eventDate: String? = null,
    val eventTime: String? = null,
    val region: String? = null,
    val createdAt: String? = null,
    val endedAt: String? = null,
    val revision: Long = 0L,
    val memberCount: Long = 0L,
    val member: RoomMember? = null,
    val members: List<RoomMember> = emptyList(),
    val accessToken: String? = null,
    val selectedProposalId: String? = null,
    val selectedProposalIds: List<String> = emptyList(),
    val proposals: List<RoomProposal> = emptyList(),
    val availabilitySlots: List<AvailabilitySlot> = emptyList(),
    val availabilityTitle: String? = null,
    val planNotes: String? = null,
    val eventLatitude: Double? = null,
    val eventLongitude: Double? = null,
    val meetupLatitude: Double? = null,
    val meetupLongitude: Double? = null,
    val weatherFallback: String? = null
) {
    override fun toString(): String =
        "Room(id=$id, name=$name, inviteCode=$inviteCode, phase=$phase, status=$status, revision=$revision, memberCount=$memberCount)"
}

data class RoomPreview(
    val id: String = "",
    val name: String = "",
    val inviteCode: String = "",
    val status: RoomStatus = RoomStatus.UNKNOWN,
    val phase: RoomPhase = RoomPhase.UNKNOWN,
    val memberCount: Long = 0L,
    val eventDate: String? = null,
    val eventTime: String? = null,
    val region: String? = null
)

data class AccountRoom(
    val id: String = "",
    val name: String = "",
    val inviteCode: String = "",
    val phase: RoomPhase = RoomPhase.UNKNOWN,
    val status: RoomStatus = RoomStatus.UNKNOWN,
    val eventDate: String? = null,
    val eventTime: String? = null,
    val region: String? = null,
    val createdAt: String? = null,
    val revision: Long = 0L,
    val memberCount: Long = 0L,
    val role: RoomRole = RoomRole.UNKNOWN
)

data class MyRoom(
    val roomId: String = "",
    val name: String = "",
    val inviteCode: String = "",
    val phase: RoomPhase = RoomPhase.UNKNOWN,
    val viewerRole: RoomRole = RoomRole.UNKNOWN,
    val memberCount: Int = 0,
    val revision: Long = 0L,
    val updatedAt: String? = null
)

data class MemberAttendance(
    val membershipId: String = "",
    val displayName: String = "",
    val status: AttendanceStatus = AttendanceStatus.NO_RESPONSE
)

data class MemberPreference(
    val membershipId: String = "",
    val preferences: String? = null,
    val budgetMin: Long? = null,
    val budgetMax: Long? = null
)

data class MemberRide(
    val membershipId: String = "",
    val displayName: String = "",
    val registered: Boolean = false,
    val hasVehicle: Boolean = false,
    val seatsAvailable: Int = 0,
    val pickupArea: String? = null,
    val note: String? = null
)

data class RoomNotification(
    val id: String = "",
    val type: String = "",
    val title: String = "",
    val body: String = "",
    val createdAt: String? = null,
    val read: Boolean = false
)

data class AggregatedNotification(
    val id: String = "",
    val roomId: String = "",
    val roomName: String = "",
    val type: String = "",
    val title: String = "",
    val body: String = "",
    val createdAt: String? = null,
    val read: Boolean = false
)

data class PlanHistoryEntry(val id: String = "", val actor: String = "", val summary: String = "", val createdAt: String? = null)

data class RoomCollaboration(
    val attendance: List<MemberAttendance> = emptyList(),
    val preferences: List<MemberPreference> = emptyList(),
    val rides: List<MemberRide> = emptyList(),
    val notifications: List<RoomNotification> = emptyList(),
    val planHistory: List<PlanHistoryEntry> = emptyList()
)

data class CalendarLink(val eventId: String? = null)

sealed class RoomEvent {
    abstract val roomId: String

    data class Ready(override val roomId: String = "", val revision: Long = 0L) : RoomEvent()

    data class Updated(override val roomId: String = "", val revision: Long = 0L, val changedAt: String? = null) : RoomEvent()

    data class Presence(
        override val roomId: String = "",
        val membershipId: String = "",
        val online: Boolean = false,
        val onlineMembershipIds: List<String> = emptyList(),
        val revision: Long = 0L,
        val changedAt: String? = null
    ) : RoomEvent()

    data class ProposalCreated(
        override val roomId: String = "",
        val proposalId: String = "",
        val title: String = "",
        val createdAt: String? = null
    ) : RoomEvent()
}
