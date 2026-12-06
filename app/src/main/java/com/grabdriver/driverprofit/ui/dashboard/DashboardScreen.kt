package com.grabdriver.driverprofit.ui.dashboard

import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.grabdriver.driverprofit.data.local.entity.TripRecordEntity
import com.grabdriver.driverprofit.domain.model.TripFilter
import com.grabdriver.driverprofit.ui.components.*
import com.grabdriver.driverprofit.ui.settings.FuelPriceSettingsScreen
import com.grabdriver.driverprofit.ui.settings.SettingsScreen
import com.grabdriver.driverprofit.ui.settings.VehicleSettingsScreen
import com.grabdriver.driverprofit.ui.theme.AppMotion
import com.grabdriver.driverprofit.ui.theme.DriverTheme
import com.grabdriver.driverprofit.ui.theme.tabular
import com.grabdriver.driverprofit.ui.tripdetail.TripDetailScreen
import com.grabdriver.driverprofit.util.DateUtils
import kotlinx.coroutines.launch

private sealed interface DashboardRoute {
    data object Main : DashboardRoute
    data object Settings : DashboardRoute
    data class Vehicles(val returnToSettings: Boolean = false) : DashboardRoute
    data class FuelPrice(val returnToSettings: Boolean = false) : DashboardRoute
    data class TripDetail(val tripId: Long) : DashboardRoute
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    val colors = DriverTheme.colors
    val context = LocalContext.current
    val dailySummary by viewModel.dailySummary.collectAsState()
    val trips by viewModel.trips.collectAsState()
    val tripFilter by viewModel.tripFilter.collectAsState()
    val filteredTrips by viewModel.filteredTrips.collectAsState()
    val selectedVehicle by viewModel.selectedVehicle.collectAsState()
    val allVehicles by viewModel.allVehicles.collectAsState()
    val fuelPrice by viewModel.fuelPrice.collectAsState()
    val defaultDashKmL by viewModel.defaultDashKmL.collectAsState()
    val selectedDateString by viewModel.selectedDateString.collectAsState()
    val isIdleCalculationEnabled by viewModel.isIdleCalculationEnabled.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val isToday = selectedDateString == viewModel.todayDateString

    var showQuickEntrySheet by remember { mutableStateOf(false) }
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var showExportOptionsDialog by remember { mutableStateOf(false) }
    var tripForAddTip by remember { mutableStateOf<TripRecordEntity?>(null) }
    var currentRoute by remember { mutableStateOf<DashboardRoute>(DashboardRoute.Main) }
    var lastDetailTrip by remember { mutableStateOf<TripRecordEntity?>(null) }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    fun handleCsvSaveResult(result: Result<SavedCsvResult>) {
        result.onSuccess { saved ->
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val action = snackbarHostState.showSnackbar(
                    message = "บันทึก ${saved.fileName} ลง Download แล้ว",
                    actionLabel = "เปิดไฟล์",
                    duration = SnackbarDuration.Long
                )
                if (action == SnackbarResult.ActionPerformed) {
                    val opened = viewModel.openCsvUri(context, saved.uri)
                    if (!opened) {
                        Toast.makeText(
                            context,
                            "ไม่พบแอปสำหรับเปิดไฟล์ .csv",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }.onFailure { error ->
            Toast.makeText(
                context,
                error.message ?: "บันทึกไฟล์ไม่สำเร็จ",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val createCsvDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.writeCsvToUri(context, uri, ::handleCsvSaveResult)
        }
    }

    val activeTripId = (currentRoute as? DashboardRoute.TripDetail)?.tripId
    val currentDetailTrip = trips.firstOrNull { it.id == activeTripId }
    LaunchedEffect(currentDetailTrip) {
        if (currentDetailTrip != null) {
            lastDetailTrip = currentDetailTrip
        }
    }

    LaunchedEffect(selectedDateString) {
        listState.scrollToItem(0)
    }

    AnimatedContent(
        targetState = currentRoute,
        transitionSpec = {
            val isBackward = targetState == DashboardRoute.Main ||
                (initialState is DashboardRoute.Vehicles && targetState == DashboardRoute.Settings) ||
                (initialState is DashboardRoute.FuelPrice && targetState == DashboardRoute.Settings)
            if (!isBackward) {
                (slideInHorizontally(tween(AppMotion.NavigationMs, easing = AppMotion.EaseOut)) { it } +
                    fadeIn(tween(AppMotion.MediumMs, easing = AppMotion.EaseOut))) togetherWith
                    (slideOutHorizontally(tween(AppMotion.MediumMs, easing = AppMotion.EaseOut)) { -it / 3 } +
                        fadeOut(tween(AppMotion.FastMs, easing = AppMotion.EaseOut)))
            } else {
                (slideInHorizontally(tween(AppMotion.MediumMs, easing = AppMotion.EaseOut)) { -it / 3 } +
                    fadeIn(tween(AppMotion.MediumMs, easing = AppMotion.EaseOut))) togetherWith
                    (slideOutHorizontally(tween(AppMotion.NavigationMs, easing = AppMotion.EaseOut)) { it } +
                        fadeOut(tween(AppMotion.FastMs, easing = AppMotion.EaseOut)))
            }
        },
        label = "DashboardScreenNavigationAnim"
    ) { route ->
        when (route) {
            is DashboardRoute.Settings -> {
                SettingsScreen(
                    selectedVehicleName = selectedVehicle?.name,
                    fuelPrice = fuelPrice,
                    themeMode = themeMode,
                    onSelectThemeMode = { mode -> viewModel.setThemeMode(mode) },
                    isIdleCalculationEnabled = isIdleCalculationEnabled,
                    onToggleIdleCalculation = { enabled -> viewModel.setIdleCalculationEnabled(enabled) },
                    onOpenVehicleSettings = {
                        currentRoute = DashboardRoute.Vehicles(returnToSettings = true)
                    },
                    onOpenFuelSettings = {
                        currentRoute = DashboardRoute.FuelPrice(returnToSettings = true)
                    },
                    onBack = { currentRoute = DashboardRoute.Main }
                )
            }

            is DashboardRoute.Vehicles -> {
                VehicleSettingsScreen(
                    vehicles = allVehicles,
                    selectedVehicleId = selectedVehicle?.id ?: 1,
                    onSelectVehicle = { id ->
                        viewModel.selectVehicle(id)
                        if (!route.returnToSettings) {
                            currentRoute = DashboardRoute.Main
                        }
                    },
                    onAddNewVehicle = { name, type, kmL, idle ->
                        viewModel.addNewVehicle(name, type, kmL, idle)
                        Toast.makeText(context, "เพิ่มรุ่นรถ $name แล้ว", Toast.LENGTH_SHORT).show()
                    },
                    onUpdateVehicle = { id, name, type, kmL, idle ->
                        viewModel.updateVehicle(id, name, type, kmL, idle)
                        Toast.makeText(context, "แก้ไขรุ่นรถ $name แล้ว", Toast.LENGTH_SHORT).show()
                    },
                    onDeleteVehicle = { vehicle ->
                        viewModel.deleteVehicle(vehicle)
                        Toast.makeText(context, "ลบรุ่นรถ ${vehicle.name} แล้ว", Toast.LENGTH_SHORT).show()
                    },
                    onBack = {
                        currentRoute = if (route.returnToSettings) {
                            DashboardRoute.Settings
                        } else {
                            DashboardRoute.Main
                        }
                    }
                )
            }

            is DashboardRoute.FuelPrice -> {
                FuelPriceSettingsScreen(
                    currentPrice = fuelPrice,
                    onSavePrice = { newPrice ->
                        viewModel.updateFuelPrice(newPrice)
                        Toast.makeText(context, "อัปเดตราคาน้ำมันแล้ว", Toast.LENGTH_SHORT).show()
                    },
                    onBack = {
                        currentRoute = if (route.returnToSettings) {
                            DashboardRoute.Settings
                        } else {
                            DashboardRoute.Main
                        }
                    }
                )
            }

            is DashboardRoute.TripDetail -> {
                val activeTrip = trips.firstOrNull { it.id == route.tripId } ?: lastDetailTrip
                if (activeTrip != null) {
                    val isDeadhead = activeTrip.fare == 0.0
                    val paidTripNumber = if (!isDeadhead) {
                        trips.filter {
                            it.fare > 0.0 && (it.timestamp < activeTrip.timestamp || (it.timestamp == activeTrip.timestamp && it.id <= activeTrip.id))
                        }.size
                    } else 0
                    val tripLabel = if (isDeadhead) "รอบตีรถเปล่า" else "รอบ #$paidTripNumber"

                    TripDetailScreen(
                        trip = activeTrip,
                        tripNumber = paidTripNumber,
                        isIdleCalculationEnabled = isIdleCalculationEnabled,
                        onBack = { currentRoute = DashboardRoute.Main },
                        onDeleteTrip = {
                            viewModel.deleteTrip(activeTrip)
                            Toast.makeText(context, "ลบ$tripLabel แล้ว", Toast.LENGTH_SHORT).show()
                            currentRoute = DashboardRoute.Main
                        },
                        onSaveEdit = { fare, tip, distanceKm, dashKmL, durationMinutes, dateString ->
                            viewModel.updateTrip(
                                original = activeTrip,
                                fare = fare,
                                tip = tip,
                                distanceKm = distanceKm,
                                dashKmL = dashKmL,
                                durationMinutes = durationMinutes,
                                dateString = dateString
                            )
                            Toast.makeText(context, "บันทึกการแก้ไข$tripLabel แล้ว", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            DashboardRoute.Main -> {
                BackHandler(enabled = drawerState.isOpen) {
                    coroutineScope.launch { drawerState.close() }
                }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    scrimColor = Color.Black.copy(alpha = 0.5f),
                    drawerContent = {
                        NavigationDrawerContent(
                            onOpenSettings = { currentRoute = DashboardRoute.Settings },
                            onCloseDrawer = { coroutineScope.launch { drawerState.close() } }
                        )
                    }
                ) {
                Scaffold(
                    modifier = modifier.fillMaxSize(),
                    containerColor = colors.background,
                    snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Surface(
                            modifier = Modifier
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceRaised,
                            border = BorderStroke(1.dp, colors.hairline),
                            shadowElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = data.visuals.message,
                                    style = MaterialTheme.typography.bodySmall.tabular,
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                data.visuals.actionLabel?.let { label ->
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.profit,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { data.performAction() }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                },
                bottomBar = {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.surface,
                        shadowElevation = 0.dp
                    ) {
                        Column {
                            HorizontalDivider(color = colors.hairline)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Button(
                                    onClick = { showQuickEntrySheet = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.profit,
                                        contentColor = colors.onProfit
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isToday) {
                                            "บันทึกรอบวิ่ง"
                                        } else {
                                            "บันทึกรอบ (${DateUtils.formatThaiDateShort(selectedDateString)})"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            ) { paddingValues ->
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // ── Header ─────────────────────────────────────────────────
                    item(key = "dashboard_header") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // App brand icon doubles as the navigation pane trigger
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .semantics {
                                            contentDescription = "เปิดเมนูหลัก"
                                            role = Role.Button
                                        }
                                        .clickable { coroutineScope.launch { drawerState.open() } }
                                ) {
                                    DriverBrandMark(size = 28.dp)
                                }

                                Column {
                                    Text(
                                        text = "DriverProfit",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "คำนวณรายรับ–ค่าน้ำมันคนขับแอป",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textMuted
                                    )
                                }
                            }

                            if (!isToday) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = colors.surfaceRaised,
                                    border = BorderStroke(1.dp, colors.hairline),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { viewModel.selectToday() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Today,
                                            contentDescription = "กลับไปวันนี้",
                                            tint = colors.profit,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "วันนี้",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.profit
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // ── แถบเลือกวันที่ ─────────────────────────────────────
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = colors.surface),
                            border = BorderStroke(1.dp, if (isToday) colors.hairline else colors.profit),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { viewModel.selectPreviousDay() },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                        contentDescription = "วันก่อนหน้า",
                                        tint = colors.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { showDatePickerDialog = true }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarMonth,
                                        contentDescription = "ปฏิทิน",
                                        tint = if (isToday) colors.textSecondary else colors.profit,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = DateUtils.formatThaiDateWithDay(selectedDateString) + if (isToday) " (วันนี้)" else "",
                                        style = MaterialTheme.typography.bodyMedium.tabular,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isToday) colors.textPrimary else colors.profit
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.selectNextDay() },
                                    enabled = !isToday,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                        contentDescription = "วันถัดไป",
                                        tint = if (!isToday) colors.textPrimary else colors.textMuted.copy(alpha = 0.35f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // ── แถบรุ่นรถ & ราคาน้ำมัน ─────────────────────────────────
                    item(key = "daily_fuel_banner") {
                        DailyFuelBanner(
                            selectedVehicle = selectedVehicle,
                            fuelPrice = fuelPrice,
                            hasTrips = trips.isNotEmpty(),
                            onVehicleClick = {
                                currentRoute = DashboardRoute.Vehicles(returnToSettings = false)
                            },
                            onFuelPriceClick = {
                                currentRoute = DashboardRoute.FuelPrice(returnToSettings = false)
                            },
                            onExportClick = {
                                if (trips.isEmpty()) {
                                    Toast.makeText(
                                        context,
                                        "ยังไม่มีข้อมูลรอบวิ่งของวันที่ ${DateUtils.formatThaiDateShort(selectedDateString)}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    showExportOptionsDialog = true
                                }
                            }
                        )
                    }

                    // ── การ์ดสรุปกำไรสุทธิ (Moment) ────────────────────────────
                    item(key = "summary_card") {
                        SummaryCard(summary = dailySummary)
                    }

                    // ── หัวข้อรายการรอบวิ่ง + ตัวกรอง ──────────────────────────
                    item(key = "trips_header") {
                        val paidCount = dailySummary.totalTripsCount
                        val deadheadCount = trips.count { it.fare == 0.0 }
                        val countSummary = if (deadheadCount > 0) {
                            "$paidCount รอบ • ตีรถเปล่า $deadheadCount"
                        } else {
                            "$paidCount รอบ"
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "รายการรอบวิ่ง",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = countSummary,
                                    style = MaterialTheme.typography.labelMedium.tabular,
                                    color = colors.textMuted
                                )
                            }

                            val totalCount = trips.size
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TripFilter.entries.forEach { filter ->
                                    val isSelected = tripFilter == filter
                                    val (filterTitle, count) = when (filter) {
                                        TripFilter.ALL -> "ทั้งหมด" to totalCount
                                        TripFilter.PAID_ONLY -> "รอบปกติ" to paidCount
                                        TripFilter.DEADHEAD -> "ตีรถเปล่า" to deadheadCount
                                    }
                                    val activeColor = if (filter == TripFilter.DEADHEAD) colors.cost else colors.profit

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isSelected) colors.surfaceRaised else colors.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) activeColor else colors.hairline
                                        ),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { viewModel.setTripFilter(filter) }
                                    ) {
                                        Text(
                                            text = "$filterTitle ($count)",
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            style = MaterialTheme.typography.labelMedium.tabular,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (isSelected) activeColor else colors.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ── รายการรอบวิ่ง / Empty State ─────────────────────────────
                    if (filteredTrips.isEmpty()) {
                        item(key = "empty_trips_state") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = colors.surface),
                                border = BorderStroke(1.dp, colors.hairline),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Route,
                                        contentDescription = null,
                                        tint = colors.textMuted,
                                        modifier = Modifier.size(24.dp)
                                    )

                                    if (trips.isEmpty()) {
                                        Text(
                                            text = if (isToday) {
                                                "ยังไม่มีรอบวิ่งวันนี้"
                                            } else {
                                                "ไม่มีรอบวิ่งวันที่ ${DateUtils.formatThaiDateShort(selectedDateString)}"
                                            },
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = "กด บันทึกรอบวิ่ง ด้านล่างเพื่อเริ่มคำนวณกำไรสุทธิ",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textMuted
                                        )
                                    } else {
                                        val totalCount = trips.size
                                        val paidCount = trips.count { it.fare > 0.0 }
                                        val deadheadCount = trips.count { it.fare == 0.0 }

                                        when (tripFilter) {
                                            TripFilter.PAID_ONLY -> {
                                                Text(
                                                    text = "ไม่มีรอบปกติ",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.Medium,
                                                    color = colors.textPrimary
                                                )
                                                Text(
                                                    text = "มีรอบตีรถเปล่าบันทึกไว้ $deadheadCount รอบ",
                                                    style = MaterialTheme.typography.bodySmall.tabular,
                                                    color = colors.textMuted
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    OutlinedButton(
                                                        onClick = { viewModel.setTripFilter(TripFilter.DEADHEAD) },
                                                        shape = RoundedCornerShape(10.dp),
                                                        border = BorderStroke(1.dp, colors.hairline)
                                                    ) {
                                                        Text("ดูรอบตีรถเปล่า ($deadheadCount)", color = colors.cost)
                                                    }
                                                    Button(
                                                        onClick = { viewModel.setTripFilter(TripFilter.ALL) },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = colors.profit,
                                                            contentColor = colors.onProfit
                                                        ),
                                                        shape = RoundedCornerShape(10.dp)
                                                    ) {
                                                        Text("ดูทั้งหมด ($totalCount)")
                                                    }
                                                }
                                            }
                                            TripFilter.DEADHEAD -> {
                                                Text(
                                                    text = "ไม่มีรอบตีรถเปล่า",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.Medium,
                                                    color = colors.textPrimary
                                                )
                                                Text(
                                                    text = "มีรอบปกติบันทึกไว้ $paidCount รอบ",
                                                    style = MaterialTheme.typography.bodySmall.tabular,
                                                    color = colors.textMuted
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Button(
                                                        onClick = { viewModel.setTripFilter(TripFilter.PAID_ONLY) },
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = colors.profit,
                                                            contentColor = colors.onProfit
                                                        ),
                                                        shape = RoundedCornerShape(10.dp)
                                                    ) {
                                                        Text("ดูรอบปกติ ($paidCount)")
                                                    }
                                                    OutlinedButton(
                                                        onClick = { viewModel.setTripFilter(TripFilter.ALL) },
                                                        shape = RoundedCornerShape(10.dp),
                                                        border = BorderStroke(1.dp, colors.hairline)
                                                    ) {
                                                        Text("ดูทั้งหมด ($totalCount)", color = colors.textPrimary)
                                                    }
                                                }
                                            }
                                            TripFilter.ALL -> {
                                                Text(
                                                    text = "ไม่มีข้อมูลรอบวิ่ง",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.Medium,
                                                    color = colors.textMuted
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(
                            items = filteredTrips,
                            key = { trip -> trip.id },
                            contentType = { "trip_card" }
                        ) { trip ->
                            val isDeadhead = trip.fare == 0.0
                            val paidTripNumber = if (!isDeadhead) {
                                trips.filter {
                                    it.fare > 0.0 && (it.timestamp < trip.timestamp || (it.timestamp == trip.timestamp && it.id <= trip.id))
                                }.size
                            } else 0

                            TripItemCard(
                                trip = trip,
                                tripNumber = paidTripNumber,
                                onAddOrEditTip = { tripForAddTip = trip },
                                onViewDetail = { currentRoute = DashboardRoute.TripDetail(trip.id) }
                            )
                        }
                    }

                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
                }
            }
            }
        }
    }

    if (showQuickEntrySheet) {
        QuickEntryBottomSheet(
            defaultDashKmL = defaultDashKmL,
            fuelPricePerLiter = fuelPrice,
            vehicleType = selectedVehicle?.vehicleType ?: "MOTORCYCLE",
            idleLiterPerHour = selectedVehicle?.idleLiterPerHour ?: 0.15,
            isIdleCalculationEnabled = isIdleCalculationEnabled,
            initialDateString = selectedDateString,
            onDismiss = { showQuickEntrySheet = false },
            onSaveTrip = { fare, tip, distance, dashKmL, duration, dateString ->
                viewModel.saveTrip(fare, tip, distance, dashKmL, duration, dateString)
                val msg = if (dateString == viewModel.todayDateString) {
                    "บันทึกรอบวิ่งแล้ว"
                } else {
                    "บันทึกรอบวันที่ ${DateUtils.formatThaiDateShort(dateString)} แล้ว"
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                if (dateString == selectedDateString) {
                    coroutineScope.launch {
                        listState.scrollToItem(0)
                    }
                }
            }
        )
    }

    tripForAddTip?.let { trip ->
        val isDeadhead = trip.fare == 0.0
        val paidTripNumber = if (!isDeadhead) {
            trips.filter {
                it.fare > 0.0 && (it.timestamp < trip.timestamp || (it.timestamp == trip.timestamp && it.id <= trip.id))
            }.size
        } else 0

        AddTipDialog(
            trip = trip,
            tripNumber = paidTripNumber,
            onDismiss = { tripForAddTip = null },
            onSaveTip = { newTip ->
                viewModel.updateTripTip(trip.id, newTip)
                val label = if (paidTripNumber > 0) "รอบ #$paidTripNumber" else "รอบนี้"
                Toast.makeText(context, "อัปเดตทิป$label แล้ว", Toast.LENGTH_SHORT).show()
                tripForAddTip = null
            }
        )
    }

    if (showDatePickerDialog) {
        DatePickerModal(
            initialDateString = selectedDateString,
            onDateSelected = { newDate -> viewModel.selectDate(newDate) },
            onDismiss = { showDatePickerDialog = false }
        )
    }

    if (showExportOptionsDialog) {
        ExportOptionsDialog(
            dateString = selectedDateString,
            tripsCount = trips.size,
            netProfit = dailySummary.totalNetProfit,
            onSaveToDownloads = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    viewModel.saveCsvToDownloads(context, ::handleCsvSaveResult)
                } else {
                    createCsvDocumentLauncher.launch(viewModel.exportFileNameForSelectedDate())
                }
            },
            onShareCsv = { viewModel.exportCsvAndShare(context) },
            onDismiss = { showExportOptionsDialog = false }
        )
    }
}
