package com.uzuu.letplay.ui.room

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.uzuu.letplay.domain.model.Room
import com.uzuu.letplay.domain.model.RoomPhase
import com.uzuu.letplay.domain.model.RoomProposal
import com.uzuu.letplay.domain.model.RoomStatus
import com.uzuu.letplay.navigation.AppNavigator
import com.uzuu.letplay.resources.R
import com.uzuu.letplay.resources.theme.BaseTheme
import com.uzuu.letplay.resources.theme.LetsPlayThemeTokens
import com.uzuu.letplay.ui.base.BaseScreen
import com.uzuu.letplay.ui.base.DefaultUiErrorMessageMapper


@Composable
fun RoomDetailRoute(
    viewModel: RoomDetailViewModel,
    navigator: AppNavigator
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BaseScreen(
        viewModel = viewModel,
        navigator = navigator,
    ) {
        RoomDetailScreen(
            state = state,
            onBack = { navigator.pop() },
            onRetry = {
                viewModel.onEvent(RoomDetailEvent.Retry)
            }
        )
    }
}
@Composable
fun RoomDetailScreen(
    state: RoomDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit
) {
    val room = state.room
    val context = LocalContext.current
    val errorMapper = remember(context) {
        DefaultUiErrorMessageMapper(context)
    }

    var selectedTab by rememberSaveable(room?.id) {
        mutableStateOf(0)
    }

    var dialog by rememberSaveable(room?.id) {
        mutableStateOf<String?>(null)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )

                    Text(
                        text = stringResource(R.string.nav_rooms),
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }

                Box(Modifier.weight(1f))

                OutlinedButton(
                    onClick = { dialog = "members" },
                    enabled = room != null,
                    shape = CircleShape,
                    contentPadding = PaddingValues(
                        horizontal = 12.dp,
                        vertical = 8.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )

                    Text(
                        text = stringResource(
                            R.string.room_detail_members_button,
                            room?.memberCount ?: 0L
                        ),
                        modifier = Modifier.padding(start = 6.dp),
                        fontSize = 12.sp
                    )
                }

                IconButton(
                    onClick = { dialog = "invite" },
                    enabled = !room?.inviteCode.isNullOrBlank()
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = stringResource(
                            R.string.room_detail_invite_friends
                        )
                    )
                }
            }
        }

        if (state.isLoading) {
            item {
                if (room == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        state.error?.let { exception ->
            item {
                RoomNotice(
                    title = stringResource(
                        R.string.room_detail_load_failed
                    ),
                    message = errorMapper.map(context, exception),
                    actionLabel = stringResource(R.string.button_retry),
                    onAction = onRetry
                )
            }
        }

        if (room != null) {
            item {
                RoomSummary(room)
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoomQuickAction(
                        icon = Icons.Default.DateRange,
                        title = stringResource(
                            R.string.room_detail_quick_schedule
                        ),
                        onClick = { dialog = "schedule" },
                        modifier = Modifier.weight(1f)
                    )

                    RoomQuickAction(
                        icon = Icons.Default.Info,
                        title = stringResource(
                            R.string.room_detail_quick_notes
                        ),
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                val labels = listOf(
                    stringResource(R.string.room_detail_tab_plan),
                    stringResource(R.string.room_detail_tab_ideas),
                    stringResource(R.string.room_detail_tab_money),
                    stringResource(R.string.room_detail_tab_album)
                )

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    labels.forEachIndexed { index, label ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            enabled = index < 2,
                            text = {
                                Text(
                                    text = label,
                                    fontSize = 12.sp
                                )
                            }
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                // Đọc danh sách lịch hiện tại.
                // Nếu backend chỉ trả field legacy thì hiển thị một chặng.
                val selectedIds = room.selectedProposalIds.ifEmpty {
                    listOfNotNull(
                        room.selectedProposalId
                            ?.takeIf { it.isNotBlank() }
                    )
                }

                val itinerary = selectedIds.mapNotNull { id ->
                    room.proposals.firstOrNull { it.id == id }
                }

                item {
                    Text(
                        text = stringResource(R.string.plan_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                when {
                    selectedIds.isEmpty() -> {
                        item {
                            RoomNotice(
                                title = stringResource(
                                    R.string.plan_empty_title
                                ),
                                message = stringResource(
                                    R.string.plan_empty_desc
                                ),
                                actionLabel = stringResource(
                                    R.string.room_detail_tab_ideas
                                ),
                                onAction = { selectedTab = 1 }
                            )
                        }
                    }

                    itinerary.size != selectedIds.size -> {
                        item {
                            RoomNotice(
                                title = stringResource(
                                    R.string.room_detail_load_failed
                                ),
                                message = stringResource(
                                    R.string.error_parse
                                ),
                                actionLabel = stringResource(
                                    R.string.button_retry
                                ),
                                onAction = onRetry
                            )
                        }
                    }

                    else -> {
                        itemsIndexed(itinerary) { index, proposal ->
                            RoomActivity(
                                proposal = proposal,
                                number = index + 1
                            )
                        }
                    }
                }
            } else {
                item {
                    Text(
                        text = stringResource(R.string.plan_ideas_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (room.proposals.isEmpty()) {
                    item {
                        RoomNotice(
                            title = stringResource(
                                R.string.plan_ideas_empty_title
                            ),
                            message = stringResource(
                                R.string.plan_ideas_empty_desc
                            )
                        )
                    }
                } else {
                    items(room.proposals) { proposal ->
                        RoomActivity(proposal = proposal)
                    }
                }
            }
        }
    }

    if (room != null && dialog != null) {
        RoomInfoDialog(
            room = room,
            kind = checkNotNull(dialog),
            onDismiss = { dialog = null }
        )
    }
}




@Composable
private fun RoomSummary(room: Room) {
    val statusRes = when (room.status) {
        RoomStatus.ENDED -> R.string.rooms_status_ended
        RoomStatus.CANCELLED -> R.string.rooms_status_cancelled

        RoomStatus.OPEN -> when (room.phase) {
            RoomPhase.FINALIZED -> R.string.rooms_status_finalized
            RoomPhase.VOTING -> R.string.rooms_status_voting
            RoomPhase.COLLECTING,
            RoomPhase.IDEAS -> R.string.rooms_status_collecting
            RoomPhase.UNKNOWN -> null
        }

        RoomStatus.UNKNOWN -> null
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = room.name.ifBlank {
                    stringResource(R.string.rooms_unnamed)
                },
                modifier = Modifier.weight(1f),
                fontSize = 24.sp,
                lineHeight = 29.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            if (statusRes != null) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Text(
                        text = stringResource(statusRes),
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        RoomMeta(
            icon = Icons.Default.Place,
            text = room.region?.takeIf { it.isNotBlank() }
                ?: stringResource(R.string.room_detail_no_location)
        )

        val dateTime = listOfNotNull(
            room.eventDate?.takeIf { it.isNotBlank() },
            room.eventTime?.takeIf { it.isNotBlank() }
        ).joinToString(" · ")

        RoomMeta(
            icon = Icons.Default.DateRange,
            text = dateTime.ifBlank {
                stringResource(R.string.rooms_no_time)
            }
        )
    }
}

@Composable
private fun RoomMeta(
    icon: ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RoomQuickAction(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 56.dp),
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )

        Text(
            text = title,
            modifier = Modifier.padding(start = 8.dp),
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun RoomActivity(
    proposal: RoomProposal,
    number: Int? = null
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (number != null) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = CircleShape,
                color = if (proposal.completed) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                contentColor = if (proposal.completed) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = number.toString(),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
            color = LetsPlayThemeTokens.colors.paper,
            border = BorderStroke(
                1.dp,
                LetsPlayThemeTokens.colors.line
            )
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = proposal.title,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (proposal.completed) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    }
                )

                proposal.scheduledTime
                    ?.takeIf { it.isNotBlank() }
                    ?.let { time ->
                        RoomMeta(
                            icon = Icons.Default.DateRange,
                            text = time
                        )
                    }

                proposal.description
                    ?.takeIf { it.isNotBlank() }
                    ?.let { description ->
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                proposal.location
                    ?.takeIf { it.isNotBlank() }
                    ?.let { location ->
                        RoomMeta(
                            icon = Icons.Default.Place,
                            text = location
                        )
                    }
            }
        }
    }
}

@Composable
private fun RoomNotice(
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (actionLabel != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun RoomInfoDialog(
    room: Room,
    kind: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val copyLabel = stringResource(R.string.room_detail_copy_invite)

    val title = when (kind) {
        "members" -> stringResource(R.string.members_section_title)
        "schedule" -> stringResource(R.string.schedule_sheet_title)
        else -> stringResource(R.string.room_detail_invite_friends)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (kind) {
                    "members" -> {
                        items(room.members) { member ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null
                                )

                                Text(
                                    text = member.displayName.ifBlank {
                                        stringResource(
                                            R.string.members_role_member
                                        )
                                    }
                                )
                            }
                        }
                    }

                    "schedule" -> {
                        if (room.availabilitySlots.isEmpty()) {
                            item {
                                Text(
                                    stringResource(
                                        R.string.schedule_empty_title
                                    )
                                )
                            }
                        } else {
                            items(room.availabilitySlots) { slot ->
                                Column {
                                    Text(
                                        text = slot.startsAt
                                            ?: stringResource(
                                                R.string.schedule_slot_default
                                            )
                                    )

                                    Text(
                                        text = stringResource(
                                            R.string.schedule_slot_count,
                                            slot.availableCount
                                        ),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        item {
                            Text(
                                text = room.inviteCode,
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (kind == "invite") {
                        val clipboard = context.getSystemService(
                            Context.CLIPBOARD_SERVICE
                        ) as ClipboardManager

                        clipboard.setPrimaryClip(
                            ClipData.newPlainText(
                                copyLabel,
                                room.inviteCode
                            )
                        )
                    }

                    onDismiss()
                }
            ) {
                Text(
                    text = if (kind == "invite") {
                        copyLabel
                    } else {
                        stringResource(R.string.button_dismiss)
                    }
                )
            }
        }
    )
}

@Preview(
    showBackground = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
private fun RoomDetailScreenPreview() {
    BaseTheme(darkTheme = false) {
        RoomDetailScreen(
            state = RoomDetailUiState(
                isLoading = false,
                room = Room(
                    id = "preview-room",
                    name = "Đà Lạt cuối tuần",
                    region = "Đà Lạt",
                    eventDate = "2026-12-12",
                    eventTime = "08:00",
                    status = RoomStatus.OPEN,
                    phase = RoomPhase.COLLECTING,
                    memberCount = 4
                )
            ),
            onBack = {},
            onRetry = {}
        )
    }
}
