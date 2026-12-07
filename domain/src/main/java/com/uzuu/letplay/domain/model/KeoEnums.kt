package com.uzuu.letplay.domain.model

enum class RoomPhase(val serverValue: String) {
    COLLECTING("COLLECTING"),
    IDEAS("IDEAS"),
    VOTING("VOTING"),
    FINALIZED("FINALIZED"),
    UNKNOWN("UNKNOWN");

    fun normalizedForChange(): RoomPhase = if (this == IDEAS) COLLECTING else this

    companion object {
        fun fromServerValue(value: String?): RoomPhase = when (value?.trim()?.uppercase()) {
            "COLLECTING" -> COLLECTING
            "IDEAS" -> IDEAS
            "VOTING" -> VOTING
            "FINALIZED" -> FINALIZED
            else -> UNKNOWN
        }
    }
}

enum class RoomStatus(val serverValue: String) {
    OPEN("OPEN"),
    CANCELLED("CANCELLED"),
    ENDED("ENDED"),
    UNKNOWN("UNKNOWN");

    companion object {
        fun fromServerValue(value: String?): RoomStatus = when (value?.trim()?.uppercase()) {
            "OPEN" -> OPEN
            "CANCELLED" -> CANCELLED
            "ENDED" -> ENDED
            else -> UNKNOWN
        }
    }
}

enum class RoomRole(val serverValue: String) {
    HOST("HOST"),
    MEMBER("MEMBER"),
    UNKNOWN("UNKNOWN");

    companion object {
        fun fromServerValue(value: String?): RoomRole = when (value?.trim()?.uppercase()) {
            "HOST" -> HOST
            "MEMBER" -> MEMBER
            else -> UNKNOWN
        }
    }
}

enum class AttendanceStatus(val serverValue: String) {
    NO_RESPONSE("NO_RESPONSE"),
    GOING("GOING"),
    MAYBE("MAYBE"),
    NOT_GOING("NOT_GOING"),
    ON_THE_WAY("ON_THE_WAY"),
    LATE("LATE"),
    ARRIVED("ARRIVED"),
    UNKNOWN("UNKNOWN");

    val isSubmittable: Boolean get() = this != NO_RESPONSE && this != UNKNOWN

    companion object {
        fun fromServerValue(value: String?): AttendanceStatus = when (value?.trim()?.uppercase()) {
            "NO_RESPONSE" -> NO_RESPONSE
            "GOING" -> GOING
            "MAYBE" -> MAYBE
            "NOT_GOING" -> NOT_GOING
            "ON_THE_WAY" -> ON_THE_WAY
            "LATE" -> LATE
            "ARRIVED" -> ARRIVED
            else -> UNKNOWN
        }
    }
}

enum class RoomSettlementStatus(val serverValue: String) {
    PAID("PAID"),
    PENDING("PENDING"),
    UNKNOWN("UNKNOWN");

    companion object {
        fun fromServerValue(value: String?): RoomSettlementStatus = when (value?.trim()?.uppercase()) {
            "PAID" -> PAID
            "PENDING" -> PENDING
            else -> UNKNOWN
        }
    }
}

enum class PlacementKind(val serverValue: String) {
    ROOM("ROOM"),
    PERSONAL("PERSONAL"),
    UNKNOWN("UNKNOWN");

    companion object {
        fun fromServerValue(value: String?): PlacementKind = when (value?.trim()?.uppercase()) {
            "ROOM" -> ROOM
            "PERSONAL" -> PERSONAL
            else -> UNKNOWN
        }
    }
}

enum class PhotoReaction(val serverValue: String) {
    HEART("HEART"),
    LAUGH("LAUGH"),
    WOW("WOW"),
    FIRE("FIRE"),
    SAD("SAD"),
    UNKNOWN("UNKNOWN");

    companion object {
        fun fromServerValue(value: String?): PhotoReaction = when (value?.trim()?.uppercase()) {
            "HEART" -> HEART
            "LAUGH" -> LAUGH
            "WOW" -> WOW
            "FIRE" -> FIRE
            "SAD" -> SAD
            else -> UNKNOWN
        }
    }
}

enum class AlbumPolicyMode(val serverValue: String) {
    OPEN("OPEN"),
    WINDOWED("WINDOWED"),
    VIEW_ONLY("VIEW_ONLY"),
    UNKNOWN("UNKNOWN");

    companion object {
        fun fromServerValue(value: String?): AlbumPolicyMode = when (value?.trim()?.uppercase()) {
            "OPEN" -> OPEN
            "WINDOWED" -> WINDOWED
            "VIEW_ONLY" -> VIEW_ONLY
            else -> UNKNOWN
        }
    }
}

enum class AlbumWriteState(val serverValue: String) {
    OPEN("OPEN"),
    READ_ONLY("READ_ONLY"),
    UNKNOWN("UNKNOWN");

    companion object {
        fun fromServerValue(value: String?): AlbumWriteState = when (value?.trim()?.uppercase()) {
            "OPEN" -> OPEN
            "READ_ONLY" -> READ_ONLY
            else -> UNKNOWN
        }
    }
}

enum class MessageState(val serverValue: String) {
    SENT("SENT"),
    RECALLED("RECALLED"),
    UNKNOWN("UNKNOWN");

    companion object {
        fun fromServerValue(value: String?): MessageState = when (value?.trim()?.uppercase()) {
            "SENT" -> SENT
            "RECALLED" -> RECALLED
            else -> UNKNOWN
        }
    }
}

enum class PersonalAudienceMode(val serverValue: String) {
    OWNER("OWNER"),
    ALL_FRIENDS_SNAPSHOT("ALL_FRIENDS_SNAPSHOT"),
    SELECTED_FRIENDS("SELECTED_FRIENDS"),
    UNKNOWN("UNKNOWN");

    companion object {
        fun fromServerValue(value: String?): PersonalAudienceMode = when (value?.trim()?.uppercase()) {
            "OWNER" -> OWNER
            "ALL_FRIENDS_SNAPSHOT" -> ALL_FRIENDS_SNAPSHOT
            "SELECTED_FRIENDS" -> SELECTED_FRIENDS
            else -> UNKNOWN
        }
    }
}

enum class AppLanguage(val localeCode: String, val serverValue: String) {
    EN("en", "EN"),
    VI("vi", "VI");

    companion object {
        fun fromCode(value: String?): AppLanguage = when (value?.trim()?.lowercase()) {
            "vi" -> VI
            else -> EN
        }
    }
}

enum class InitialAppRoute {
    ONBOARDING,
    LOGIN,
    MAIN
}

enum class Gender(val value: Int) {
    MALE(0),
    FEMALE(1),
    OTHER(2),
    UNKNOWN(-1);

    companion object {
        fun fromValue(value: Int?): Gender = entries.firstOrNull { it.value == value } ?: UNKNOWN
    }
}
