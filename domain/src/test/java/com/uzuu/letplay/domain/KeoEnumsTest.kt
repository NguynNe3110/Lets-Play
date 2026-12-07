package com.uzuu.letplay.domain

import com.uzuu.letplay.domain.model.AlbumPolicyMode
import com.uzuu.letplay.domain.model.AlbumWriteState
import com.uzuu.letplay.domain.model.AppLanguage
import com.uzuu.letplay.domain.model.AttendanceStatus
import com.uzuu.letplay.domain.model.Gender
import com.uzuu.letplay.domain.model.MessageState
import com.uzuu.letplay.domain.model.PersonalAudienceMode
import com.uzuu.letplay.domain.model.PhotoReaction
import com.uzuu.letplay.domain.model.PlacementKind
import com.uzuu.letplay.domain.model.RoomPhase
import com.uzuu.letplay.domain.model.RoomRole
import com.uzuu.letplay.domain.model.RoomSettlementStatus
import com.uzuu.letplay.domain.model.RoomStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KeoEnumsTest {

    @Test
    fun roomPhaseMapsServerValuesAndNormalizesIdeas() {
        assertEquals(RoomPhase.COLLECTING, RoomPhase.fromServerValue("collecting"))
        assertEquals(RoomPhase.IDEAS, RoomPhase.fromServerValue("IDEAS"))
        assertEquals(RoomPhase.COLLECTING, RoomPhase.IDEAS.normalizedForChange())
        assertEquals(RoomPhase.VOTING, RoomPhase.fromServerValue("VOTING").normalizedForChange())
        assertEquals(RoomPhase.FINALIZED, RoomPhase.fromServerValue("FINALIZED"))
        assertEquals(RoomPhase.UNKNOWN, RoomPhase.fromServerValue("other"))
    }

    @Test
    fun roomStatusAndRoleMapCorrectly() {
        assertEquals(RoomStatus.OPEN, RoomStatus.fromServerValue("OPEN"))
        assertEquals(RoomStatus.CANCELLED, RoomStatus.fromServerValue("cancelled"))
        assertEquals(RoomStatus.ENDED, RoomStatus.fromServerValue("ENDED"))
        assertEquals(RoomStatus.UNKNOWN, RoomStatus.fromServerValue(null))

        assertEquals(RoomRole.HOST, RoomRole.fromServerValue("HOST"))
        assertEquals(RoomRole.MEMBER, RoomRole.fromServerValue("member"))
        assertEquals(RoomRole.UNKNOWN, RoomRole.fromServerValue("guest"))
    }

    @Test
    fun attendanceStatusRestrictsSubmitValues() {
        assertFalse(AttendanceStatus.NO_RESPONSE.isSubmittable)
        assertFalse(AttendanceStatus.UNKNOWN.isSubmittable)
        assertTrue(AttendanceStatus.GOING.isSubmittable)
        assertTrue(AttendanceStatus.ON_THE_WAY.isSubmittable)
        assertEquals(AttendanceStatus.ARRIVED, AttendanceStatus.fromServerValue("arrived"))
    }

    @Test
    fun remainingKeoEnumsMapServerValues() {
        assertEquals(RoomSettlementStatus.PAID, RoomSettlementStatus.fromServerValue("paid"))
        assertEquals(RoomSettlementStatus.PENDING, RoomSettlementStatus.fromServerValue("PENDING"))
        assertEquals(RoomSettlementStatus.UNKNOWN, RoomSettlementStatus.fromServerValue("REJECTED"))

        assertEquals(PlacementKind.ROOM, PlacementKind.fromServerValue("ROOM"))
        assertEquals(PlacementKind.PERSONAL, PlacementKind.fromServerValue("personal"))
        assertEquals(PhotoReaction.FIRE, PhotoReaction.fromServerValue("fire"))
        assertEquals(AlbumPolicyMode.WINDOWED, AlbumPolicyMode.fromServerValue("windowed"))
        assertEquals(AlbumWriteState.READ_ONLY, AlbumWriteState.fromServerValue("read_only"))
        assertEquals(MessageState.RECALLED, MessageState.fromServerValue("recalled"))
        assertEquals(
            PersonalAudienceMode.ALL_FRIENDS_SNAPSHOT,
            PersonalAudienceMode.fromServerValue("all_friends_snapshot")
        )
        assertEquals(AppLanguage.VI, AppLanguage.fromCode("VI"))
        assertEquals(AppLanguage.EN, AppLanguage.fromCode("en"))
        assertEquals(Gender.FEMALE, Gender.fromValue(1))
        assertEquals(Gender.UNKNOWN, Gender.fromValue(99))
    }
}
