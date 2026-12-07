package com.pgconnect.app.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pgconnect.app.auth.data.AuthRepository
import com.pgconnect.app.caretaker.api.CaretakerApi
import com.pgconnect.app.caretaker.domain.CaretakerDashboardMetrics
import com.pgconnect.app.designsystem.components.EmptyState
import com.pgconnect.app.designsystem.components.ErrorState
import com.pgconnect.app.designsystem.components.LoadingSkeleton
import com.pgconnect.app.designsystem.components.NeuSurface
import com.pgconnect.app.designsystem.icons.PgIcons
import com.pgconnect.app.designsystem.theme.LocalRolePalette
import com.pgconnect.app.designsystem.theme.NeuDepth
import com.pgconnect.app.designsystem.theme.PgColor
import com.pgconnect.app.designsystem.theme.PgPalette
import com.pgconnect.app.designsystem.theme.PgSize
import com.pgconnect.app.designsystem.theme.PgSpacing
import com.pgconnect.app.designsystem.theme.PgType
import com.pgconnect.app.owner.api.OwnerApi
import com.pgconnect.app.owner.domain.OwnerDashboardMetrics
import com.pgconnect.app.resident.api.ResidentApi
import com.pgconnect.app.resident.domain.AllocationDto
import com.pgconnect.app.resident.domain.ComplaintResponse
import com.pgconnect.app.resident.domain.PgPaymentDto
import com.pgconnect.app.resident.domain.RoomDto
import com.pgconnect.app.resident.ui.complaints.isResolved
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Sections opened by the caretaker/owner key-metric cards. */
enum class PgSection(val route: String, val title: String, val subtitle: String) {
    ROOMS("rooms", "Rooms & beds", "Occupancy across every bed"),
    RESIDENTS("residents", "Residents", "Everyone staying in your PG"),
    PAYMENTS("payments", "Finance & rent", "Collected and pending payments"),
    COMPLAINTS("complaints", "Complaints", "Issues raised by residents"),
    STAFF("staff", "Caretaker overview", "How the PG is being run"),
    CLEANING("cleaning", "Cleaning tasks", "Hygiene checklist for today"),
    INSIGHTS("insights", "AI insights", "Quick reads on PG performance"),
    ;

    companion object {
        fun fromRoute(route: String?): PgSection =
            entries.firstOrNull { it.route == route } ?: ROOMS
    }
}

@Composable
fun PgDetailScreen(
    sectionRoute: String?,
    onBack: (() -> Unit)? = null,
    viewModel: PgDetailViewModel = hiltViewModel(),
) {
    val section = PgSection.fromRoute(sectionRoute)
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.load() }

    SheetScreenScaffold(
        title = section.title,
        subtitle = section.subtitle,
        onBack = onBack,
        modifier = Modifier.testTag("pg-detail-screen"),
    ) {
        when {
            uiState.isLoading -> LoadingSkeleton(rows = 4, label = "Loading ${section.title.lowercase()}")
            uiState.error != null && uiState.rooms.isEmpty() && uiState.allocations.isEmpty() &&
                uiState.payments.isEmpty() && uiState.complaints.isEmpty() ->
                ErrorState(
                    title = "Couldn't load this view",
                    message = uiState.error.orEmpty(),
                    onRetry = { viewModel.load() },
                )
            else -> {
                uiState.error?.let { message ->
                    Text(text = message, style = PgType.caption, color = PgPalette.Overdue.compose)
                }
                when (section) {
                    PgSection.ROOMS -> RoomsSection(uiState)
                    PgSection.RESIDENTS -> ResidentsSection(uiState)
                    PgSection.PAYMENTS -> PaymentsSection(uiState)
                    PgSection.COMPLAINTS -> ComplaintsSection(uiState)
                    PgSection.STAFF -> StaffSection(uiState)
                    PgSection.CLEANING -> CleaningSection()
                    PgSection.INSIGHTS -> InsightsSection(uiState)
                }
            }
        }
    }
}

@Composable
private fun RoomsSection(uiState: PgDetailUiState) {
    val occupiedRooms = uiState.rooms.count { room -> room.beds.any { it.status == "occupied" } }
    val vacantBeds = uiState.rooms.sumOf { room -> room.beds.count { it.status == "available" } }
    val maintenanceBeds = uiState.rooms.sumOf { room ->
        room.beds.count { it.status.equals("maintenance", ignoreCase = true) }
    }
    SectionTitle("Occupancy")
    SummaryCard(
        listOf(
            "Rooms" to uiState.rooms.size.toString(),
            "Occupied rooms" to occupiedRooms.toString(),
            "Vacant beds" to vacantBeds.toString(),
            "Maintenance beds" to maintenanceBeds.toString(),
        ),
    )
    SectionTitle("Bed grid")
    if (uiState.rooms.isEmpty()) {
        EmptyState(
            icon = PgIcons.Bed,
            title = "No rooms yet",
            message = "Rooms created for this PG will appear here with their bed status.",
        )
    } else {
        uiState.rooms.forEach { room ->
            val occupants = uiState.allocations
                .filter { it.roomId == room.id && it.status.equals("active", ignoreCase = true) }
                .associate { it.bedLabel to it.residentId }
            RoomCard(room = room, occupants = occupants)
        }
    }
}

@Composable
private fun RoomCard(room: RoomDto, occupants: Map<String, String>) {
    val palette = LocalRolePalette.current
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Room ${room.roomNumber.ifBlank { "—" }}",
                    style = PgType.bodyStrong,
                    color = PgPalette.TextPrimary.compose,
                )
                Text(
                    text = listOf(room.type, room.floor.takeIf { it.isNotBlank() }?.let { "Floor $it" })
                        .filterNotNull().filter { it.isNotBlank() }.joinToString(" · "),
                    style = PgType.caption,
                    color = PgPalette.TextSecondary.compose,
                )
            }
            if (room.beds.isEmpty()) {
                Text("No beds configured", style = PgType.caption, color = PgPalette.TextSecondary.compose)
            } else {
                room.beds.forEach { bed ->
                    val status = bed.status.lowercase()
                    val occupied = status == "occupied"
                    val maintenance = status == "maintenance"
                    val tint = when {
                        maintenance -> PgPalette.Overdue
                        occupied -> palette.fill
                        else -> PgPalette.Paid
                    }
                    val icon = when {
                        maintenance -> PgIcons.Wrench
                        occupied -> PgIcons.Users
                        else -> PgIcons.Check
                    }
                    val statusLabel = when {
                        maintenance -> "Maintenance"
                        occupied -> "Occupied"
                        else -> "Available"
                    }
                    val resident = occupants[bed.label] ?: bed.residentId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CircleShape)
                            .background(tint.compose.copy(alpha = 0.14f))
                            .padding(horizontal = PgSpacing.sm, vertical = PgSpacing.xxs),
                        horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(icon),
                            contentDescription = null,
                            tint = tint.compose,
                            modifier = Modifier.size(PgSize.iconSm),
                        )
                        Text(
                            text = bed.label.ifBlank { "Bed" },
                            style = PgType.caption,
                            color = PgPalette.TextPrimary.compose,
                            modifier = Modifier.weight(1f),
                        )
                        if (occupied && !resident.isNullOrBlank()) {
                            Text(
                                text = "Resident ${resident.take(8)}",
                                style = PgType.caption,
                                color = PgPalette.TextSecondary.compose,
                            )
                        }
                        Text(
                            text = statusLabel,
                            style = PgType.caption,
                            color = tint.compose,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResidentsSection(uiState: PgDetailUiState) {
    val active = uiState.allocations.filter { it.status.equals("active", ignoreCase = true) }
    SectionTitle("Staying now")
    SummaryCard(
        listOf(
            "Residents" to active.size.toString(),
            "With rent recorded" to active.count { it.rentPaise > 0 }.toString(),
            "Deposits" to active.count { it.depositPaise > 0 }.toString(),
        ),
    )
    if (active.isEmpty()) {
        EmptyState(
            icon = PgIcons.Users,
            title = "No residents yet",
            message = "Active allocations will appear here as residents check in.",
        )
    } else {
        active.forEach { allocation ->
            val room = uiState.rooms.firstOrNull { it.id == allocation.roomId }?.roomNumber.orEmpty()
            NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
                Column(
                    modifier = Modifier.padding(PgSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(PgSpacing.xxs),
                ) {
                    Text(
                        text = "Resident ${allocation.residentId.take(8).ifBlank { "—" }}",
                        style = PgType.bodyStrong,
                        color = PgPalette.TextPrimary.compose,
                    )
                    Text(
                        text = listOf(
                            if (room.isNotBlank()) "Room $room" else "",
                            allocation.bedLabel,
                            "₹${allocation.rentPaise / 100}/mo",
                        ).filter { it.isNotBlank() }.joinToString(" · "),
                        style = PgType.caption,
                        color = PgPalette.TextSecondary.compose,
                    )
                    if (allocation.startDate.isNotBlank()) {
                        Text(
                            text = "Since ${allocation.startDate}",
                            style = PgType.caption,
                            color = PgPalette.TextSecondary.compose,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentsSection(uiState: PgDetailUiState) {
    val collected = uiState.payments.filter { it.status.equals("paid", true) }.sumOf { it.totalPaise }
    val pending = uiState.payments.filter { !it.status.equals("paid", true) }.sumOf { it.totalPaise }
    SectionTitle("Summary")
    SummaryCard(
        listOf(
            "Collected" to "₹${collected / 100}",
            "Pending" to "₹${pending / 100}",
            "Bills" to uiState.payments.size.toString(),
        ),
    )
    SectionTitle("Bills & payments")
    if (uiState.payments.isEmpty()) {
        EmptyState(
            icon = PgIcons.Wallet,
            title = "No payments yet",
            message = "Bills generated for this PG will be listed here.",
        )
    } else {
        uiState.payments.forEach { payment -> PaymentRow(payment) }
    }
}

@Composable
private fun PaymentRow(payment: PgPaymentDto) {
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(PgSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = payment.period.ifBlank { "Rent" },
                    style = PgType.bodyStrong,
                    color = PgPalette.TextPrimary.compose,
                )
                Text(
                    text = "Resident ${payment.residentId.take(8).ifBlank { "—" }}",
                    style = PgType.caption,
                    color = PgPalette.TextSecondary.compose,
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "₹${payment.totalPaise / 100}",
                    style = PgType.bodyStrong,
                    color = PgPalette.TextPrimary.compose,
                )
                StatusPill(
                    label = payment.status.replaceFirstChar { it.uppercase() },
                    tint = if (payment.status.equals("paid", true)) PgPalette.Paid else PgPalette.Pending,
                    icon = if (payment.status.equals("paid", true)) PgIcons.Check else PgIcons.Alert,
                )
            }
        }
    }
}

@Composable
private fun ComplaintsSection(uiState: PgDetailUiState) {
    val active = uiState.complaints.filter { !isResolved(it.status) }
    SectionTitle("Open issues")
    SummaryCard(
        listOf(
            "Active" to active.size.toString(),
            "Resolved" to (uiState.complaints.size - active.size).toString(),
            "Total" to uiState.complaints.size.toString(),
        ),
    )
    if (uiState.complaints.isEmpty()) {
        EmptyState(
            icon = PgIcons.Wrench,
            title = "No complaints",
            message = "Resident complaints for this PG will appear here.",
        )
    } else {
        uiState.complaints.forEach { complaint -> ComplaintRow(complaint) }
    }
}

@Composable
private fun ComplaintRow(complaint: ComplaintResponse) {
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.xxs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PgSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusPill(
                    label = complaint.status.replace('_', ' ').replaceFirstChar { it.uppercase() },
                    tint = if (isResolved(complaint.status)) PgPalette.Paid else PgPalette.Pending,
                    icon = if (isResolved(complaint.status)) PgIcons.Check else PgIcons.Wrench,
                )
                StatusPill(
                    label = complaint.priority.replaceFirstChar { it.uppercase() } + " priority",
                    tint = priorityTint(complaint.priority),
                )
            }
            Text(
                text = complaint.description,
                style = PgType.body,
                color = PgPalette.TextPrimary.compose,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            val dates = buildString {
                if (complaint.createdAt.isNotBlank()) append("Raised ${complaint.createdAt}")
                val solved = complaint.resolvedAt ?: complaint.updatedAt.takeIf { isResolved(complaint.status) }
                if (!solved.isNullOrBlank()) {
                    if (isNotEmpty()) append(" · ")
                    append("Solved $solved")
                }
            }
            if (dates.isNotBlank()) {
                Text(text = dates, style = PgType.caption, color = PgPalette.TextSecondary.compose)
            }
        }
    }
}

@Composable
private fun StaffSection(uiState: PgDetailUiState) {
    SectionTitle("Caretaker activity")
    val score = uiState.owner?.caretakerActivityScore ?: 0L
    val response = uiState.owner?.avgResponseTimeHours ?: 0L
    SummaryCard(
        listOf(
            "Activity" to "$score%",
            "Avg response" to "${response}h",
            "Open complaints" to (uiState.caretaker?.pendingComplaints ?: 0).toString(),
        ),
    )
    if (score >= 70) {
        Text(
            text = "The PG is being run actively: most complaints are picked up quickly.",
            style = PgType.body,
            color = PgPalette.TextSecondary.compose,
        )
    } else {
        Text(
            text = "Activity is below target. Review open complaints and cleaning tasks with the caretaker.",
            style = PgType.body,
            color = PgPalette.TextSecondary.compose,
        )
    }
    uiState.caretaker?.let { metrics ->
        SectionTitle("Today's workload")
        SummaryCard(
            listOf(
                "Residents" to metrics.residentsCount.toString(),
                "Rooms occupied" to metrics.occupiedRooms.toString(),
                "Vacant beds" to metrics.vacantBeds.toString(),
            ),
        )
        metrics.todayPriority.forEach { item ->
            NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
                Column(modifier = Modifier.padding(PgSpacing.md), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.title.ifBlank { "Task" },
                        style = PgType.bodyStrong,
                        color = PgPalette.TextPrimary.compose,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(text = item.reason, style = PgType.caption, color = PgPalette.TextSecondary.compose)
                }
            }
        }
    }
}

private data class CleaningTask(val title: String, val area: String)

private val CLEANING_TASKS = listOf(
    CleaningTask("Sweep and mop rooms", "All occupied rooms"),
    CleaningTask("Sanitise bathrooms", "Every attached and common bathroom"),
    CleaningTask("Clean common areas", "Corridors, stairs and lounge"),
    CleaningTask("Check RO drinking water", "Filter pressure and tank level"),
    CleaningTask("Clear waste bins", "Rooms, kitchen and common areas"),
    CleaningTask("Pest control check", "Report sightings in the app"),
)

@Composable
private fun CleaningSection() {
    val palette = LocalRolePalette.current
    var done by remember { mutableStateOf(setOf<Int>()) }
    SectionTitle("Today's hygiene tasks")
    Text(
        text = "${done.size} of ${CLEANING_TASKS.size} marked complete",
        style = PgType.caption,
        color = PgPalette.TextSecondary.compose,
    )
    CLEANING_TASKS.forEachIndexed { index, task ->
        val complete = index in done
        NeuSurface(
            modifier = Modifier.fillMaxWidth().clickable(role = Role.Checkbox) {
                done = if (complete) done - index else done + index
            },
            depth = NeuDepth.Light,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(PgSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(PgSize.avatar)
                        .clip(CircleShape)
                        .background(
                            (if (complete) PgPalette.Paid else palette.fill).compose.copy(alpha = 0.16f),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(if (complete) PgIcons.Check else PgIcons.Wrench),
                        contentDescription = null,
                        tint = (if (complete) PgPalette.Paid else palette.strong).compose,
                        modifier = Modifier.size(PgSize.iconMd),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(text = task.title, style = PgType.bodyStrong, color = PgPalette.TextPrimary.compose)
                    Text(text = task.area, style = PgType.caption, color = PgPalette.TextSecondary.compose)
                }
                Text(
                    text = if (complete) "Done" else "Tap",
                    style = PgType.caption,
                    color = if (complete) PgPalette.Paid.compose else PgPalette.TextSecondary.compose,
                )
            }
        }
    }
}

@Composable
private fun InsightsSection(uiState: PgDetailUiState) {
    val occupancy = uiState.owner?.occupancyPct ?: 0.0
    val open = uiState.owner?.openComplaints ?: uiState.complaints.count { !isResolved(it.status) }.toLong()
    val pendingRent = uiState.payments.filter { !it.status.equals("paid", true) }.sumOf { it.totalPaise }

    val insights = buildList {
        if (occupancy < 70) {
            add(
                "Occupancy is ${"%.0f".format(occupancy)}%. Focus on filling vacant beds before the next cycle." to
                    PgIcons.Bed,
            )
        } else {
            add("Occupancy is healthy at ${"%.0f".format(occupancy)}%." to PgIcons.Bed)
        }
        if (open > 0) {
            add("$open open complaints need assignment. Use Complaints to set priority." to PgIcons.Wrench)
        } else {
            add("No open complaints right now — keep the hygiene checklist on track." to PgIcons.Check)
        }
        if (pendingRent > 0) {
            add("₹${pendingRent / 100} rent is still pending across bills." to PgIcons.Wallet)
        } else {
            add("All generated bills are paid up." to PgIcons.Wallet)
        }
        add(
            "Cleaning review: mark today's hygiene tasks done to keep the PG score high." to PgIcons.Sparkle,
        )
    }

    SectionTitle("AI insights")
    insights.forEach { (text, icon) ->
        val palette = LocalRolePalette.current
        NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Light) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(PgSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(PgSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(PgSize.avatar)
                        .clip(CircleShape)
                        .background(palette.fill.compose.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        tint = palette.strong.compose,
                        modifier = Modifier.size(PgSize.iconMd),
                    )
                }
                Text(text = text, style = PgType.body, color = PgPalette.TextPrimary.compose)
            }
        }
    }
}

@Composable
private fun SummaryCard(rows: List<Pair<String, String>>) {
    NeuSurface(modifier = Modifier.fillMaxWidth(), depth = NeuDepth.Normal) {
        Column(
            modifier = Modifier.padding(PgSpacing.md),
            verticalArrangement = Arrangement.spacedBy(PgSpacing.xs),
        ) {
            rows.forEach { (label, value) -> ValueRow(label = label, value = value) }
        }
    }
}

private fun priorityTint(priority: String): PgColor =
    when (priority.lowercase()) {
        "high" -> PgPalette.PriorityHigh
        "low" -> PgPalette.PriorityLow
        else -> PgPalette.PriorityMedium
    }

data class PgDetailUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val role: String = "",
    val rooms: List<RoomDto> = emptyList(),
    val allocations: List<AllocationDto> = emptyList(),
    val payments: List<PgPaymentDto> = emptyList(),
    val complaints: List<ComplaintResponse> = emptyList(),
    val owner: OwnerDashboardMetrics? = null,
    val caretaker: CaretakerDashboardMetrics? = null,
)

@HiltViewModel
class PgDetailViewModel
    @Inject
    constructor(
        private val authRepository: AuthRepository,
        private val residentApi: ResidentApi,
        private val ownerApi: OwnerApi,
        private val caretakerApi: CaretakerApi,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(PgDetailUiState())
        val uiState: StateFlow<PgDetailUiState> = _uiState.asStateFlow()

        fun load() {
            viewModelScope.launch {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                val meResult = authRepository.getMe()
                val me = meResult.getOrNull()
                val role = me?.role.orEmpty()
                val pgId = me?.pgId?.takeIf { it.isNotBlank() }
                    ?: me?.pgIds?.firstOrNull().orEmpty()

                val roomsResult = if (pgId.isBlank()) {
                    Result.success(emptyList<RoomDto>())
                } else {
                    runCatching { residentApi.getRooms(pgId) }
                }
                val allocationsResult = if (pgId.isBlank()) {
                    Result.success(emptyList<AllocationDto>())
                } else {
                    runCatching { residentApi.getAllocations(pgId) }
                }
                val paymentsResult = if (pgId.isBlank()) {
                    Result.success(emptyList<PgPaymentDto>())
                } else {
                    runCatching { residentApi.getPgPayments(pgId) }
                }
                val complaintsResult = runCatching { residentApi.getManagedComplaints() }
                val owner = if (role.equals("OWNER", true)) {
                    runCatching { ownerApi.getDashboard() }.getOrNull()
                } else {
                    null
                }
                val caretaker = if (role.equals("CARETAKER", true) || owner == null) {
                    runCatching { caretakerApi.getDashboard() }.getOrNull()
                } else {
                    null
                }

                val error = listOfNotNull(
                    meResult.exceptionOrNull(),
                    roomsResult.exceptionOrNull(),
                    allocationsResult.exceptionOrNull(),
                    paymentsResult.exceptionOrNull(),
                    complaintsResult.exceptionOrNull(),
                ).firstOrNull()?.message

                _uiState.value = PgDetailUiState(
                    isLoading = false,
                    error = error,
                    role = role,
                    rooms = roomsResult.getOrElse { emptyList() },
                    allocations = allocationsResult.getOrElse { emptyList() },
                    payments = paymentsResult.getOrElse { emptyList() },
                    complaints = complaintsResult.getOrElse { emptyList() },
                    owner = owner,
                    caretaker = caretaker,
                )
            }
        }
    }
