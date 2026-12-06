package com.grabdriver.driverprofit.ui.dashboard

import com.grabdriver.driverprofit.data.local.entity.DailyFuelSettingEntity
import com.grabdriver.driverprofit.data.local.entity.TripRecordEntity
import com.grabdriver.driverprofit.data.local.entity.VehicleProfileEntity
import com.grabdriver.driverprofit.data.repository.TripRepository
import com.grabdriver.driverprofit.domain.model.DailySummary
import com.grabdriver.driverprofit.domain.model.ThemeMode
import com.grabdriver.driverprofit.domain.model.TripFilter
import com.grabdriver.driverprofit.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeTripRepository
    private lateinit var viewModel: DashboardViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeTripRepository()
        viewModel = DashboardViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `saveTrip stores trip and switches filter to DEADHEAD when fare is zero`() = runTest {
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.trips.collect()
        }
        val filterJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.tripFilter.collect()
        }

        assertEquals(TripFilter.PAID_ONLY, viewModel.tripFilter.value)

        viewModel.saveTrip(
            fare = 0.0,
            tip = 0.0,
            distanceKm = 4.0,
            dashKmL = 50.0,
            durationMinutes = 10
        )
        advanceUntilIdle()

        assertEquals(TripFilter.DEADHEAD, viewModel.tripFilter.value)
        assertEquals(1, viewModel.trips.value.size)
        assertTrue(viewModel.trips.value.first().netProfit < 0.0)

        job.cancel()
        filterJob.cancel()
    }

    @Test
    fun `saveTrip ignores duration when idle calculation is disabled`() = runTest {
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.trips.collect()
        }
        val idleJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.isIdleCalculationEnabled.collect()
        }

        viewModel.setIdleCalculationEnabled(false)
        advanceUntilIdle()
        assertFalse(viewModel.isIdleCalculationEnabled.value)

        viewModel.saveTrip(
            fare = 100.0,
            tip = 10.0,
            distanceKm = 5.0,
            dashKmL = 50.0,
            durationMinutes = 45
        )
        advanceUntilIdle()

        val saved = viewModel.trips.value.single()
        assertEquals(0, saved.durationMinutes)
        assertEquals(0, saved.estimatedIdleMinutes)
        assertEquals(50.0, saved.effectiveKmL, 0.001)

        job.cancel()
        idleJob.cancel()
    }

    @Test
    fun `date navigation moves backward and never advances past today`() = runTest {
        val today = viewModel.todayDateString
        val yesterday = DateUtils.addDays(today, -1)

        viewModel.selectPreviousDay()
        assertEquals(yesterday, viewModel.selectedDateString.value)
        assertFalse(viewModel.isSelectedDateToday())

        viewModel.selectNextDay()
        assertEquals(today, viewModel.selectedDateString.value)
        assertTrue(viewModel.isSelectedDateToday())

        viewModel.selectNextDay()
        assertEquals(today, viewModel.selectedDateString.value)
    }

    @Test
    fun `exportFileNameForSelectedDate reflects currently selected date`() {
        val targetDate = "2026-12-01"
        viewModel.selectDate(targetDate)
        assertEquals("DriverProfit_Report_2026-12-01.csv", viewModel.exportFileNameForSelectedDate())
    }
}

private class FakeTripRepository : TripRepository {
    private var nextTripId = 1L
    private var nextVehicleId = 2

    private val tripsFlow = MutableStateFlow<List<TripRecordEntity>>(emptyList())
    private val vehiclesFlow = MutableStateFlow(
        listOf(
            VehicleProfileEntity(
                id = 1,
                name = "Honda Wave 110i",
                vehicleType = "MOTORCYCLE",
                defaultKmL = 52.0,
                idleLiterPerHour = 0.12,
                isSelected = true
            )
        )
    )
    private val fuelSettingsFlow = MutableStateFlow<Map<String, DailyFuelSettingEntity>>(emptyMap())
    private val idleEnabledFlow = MutableStateFlow(true)
    private val themeModeFlow = MutableStateFlow(ThemeMode.SYSTEM)

    override fun getTripsForDate(dateString: String): Flow<List<TripRecordEntity>> =
        tripsFlow.map { list ->
            list.filter { it.dateString == dateString }
                .sortedWith(compareByDescending<TripRecordEntity> { it.timestamp }.thenByDescending { it.id })
        }

    override suspend fun getTripsForDateDirect(dateString: String): List<TripRecordEntity> =
        tripsFlow.value.filter { it.dateString == dateString }

    override fun getAllTrips(): Flow<List<TripRecordEntity>> = tripsFlow

    override suspend fun getAllTripsDirect(): List<TripRecordEntity> = tripsFlow.value

    override suspend fun insertTrip(trip: TripRecordEntity): Long {
        val id = if (trip.id == 0L) nextTripId++ else trip.id
        tripsFlow.value = tripsFlow.value + trip.copy(id = id)
        return id
    }

    override suspend fun updateTrip(trip: TripRecordEntity) {
        tripsFlow.value = tripsFlow.value.map { if (it.id == trip.id) trip else it }
    }

    override suspend fun deleteTrip(trip: TripRecordEntity) {
        tripsFlow.value = tripsFlow.value.filterNot { it.id == trip.id }
    }

    override suspend fun deleteTripById(tripId: Long) {
        tripsFlow.value = tripsFlow.value.filterNot { it.id == tripId }
    }

    override suspend fun updateTripTip(tripId: Long, newTip: Double) {
        tripsFlow.value = tripsFlow.value.map {
            if (it.id == tripId) it.copy(tip = newTip, netProfit = (it.fare + newTip) - it.fuelCost) else it
        }
    }

    override suspend fun getLatestTrip(): TripRecordEntity? = tripsFlow.value.maxByOrNull { it.timestamp }

    override fun getSelectedVehicle(): Flow<VehicleProfileEntity?> =
        vehiclesFlow.map { list -> list.firstOrNull { it.isSelected } }

    override suspend fun getSelectedVehicleDirect(): VehicleProfileEntity? =
        vehiclesFlow.value.firstOrNull { it.isSelected }

    override fun getAllVehicles(): Flow<List<VehicleProfileEntity>> = vehiclesFlow

    override suspend fun getAllVehiclesDirect(): List<VehicleProfileEntity> = vehiclesFlow.value

    override suspend fun setSelectedVehicle(vehicleId: Int) {
        vehiclesFlow.value = vehiclesFlow.value.map { it.copy(isSelected = it.id == vehicleId) }
    }

    override suspend fun insertVehicle(vehicle: VehicleProfileEntity): Long {
        val id = nextVehicleId++
        vehiclesFlow.value = vehiclesFlow.value + vehicle.copy(id = id)
        return id.toLong()
    }

    override suspend fun updateVehicle(vehicle: VehicleProfileEntity) {
        vehiclesFlow.value = vehiclesFlow.value.map { if (it.id == vehicle.id) vehicle else it }
    }

    override suspend fun deleteVehicle(vehicle: VehicleProfileEntity) {
        vehiclesFlow.value = vehiclesFlow.value.filterNot { it.id == vehicle.id }
    }

    override fun getFuelSettingForDate(dateString: String): Flow<DailyFuelSettingEntity?> =
        fuelSettingsFlow.map { it[dateString] }

    override suspend fun getFuelSettingForDateDirect(dateString: String): DailyFuelSettingEntity? =
        fuelSettingsFlow.value[dateString]

    override suspend fun getLatestFuelSetting(): DailyFuelSettingEntity? =
        fuelSettingsFlow.value.values.maxByOrNull { it.updatedAt }

    override suspend fun updateFuelPriceForDate(dateString: String, price: Double) {
        fuelSettingsFlow.value = fuelSettingsFlow.value + (dateString to DailyFuelSettingEntity(dateString, price))
    }

    override fun getDailySummary(dateString: String): Flow<DailySummary> =
        getTripsForDate(dateString).map { list ->
            DailySummary(
                dateString = dateString,
                totalIncome = list.sumOf { it.fare + it.tip },
                totalFuelCost = list.sumOf { it.fuelCost },
                totalNetProfit = list.sumOf { it.netProfit },
                totalDistanceKm = list.sumOf { it.distanceKm },
                totalTripsCount = list.count { it.fare > 0.0 }
            )
        }

    override val isIdleCalculationEnabled: Flow<Boolean> = idleEnabledFlow

    override suspend fun setIdleCalculationEnabled(enabled: Boolean) {
        idleEnabledFlow.value = enabled
    }

    override val themeMode: Flow<ThemeMode> = themeModeFlow

    override suspend fun setThemeMode(mode: ThemeMode) {
        themeModeFlow.value = mode
    }
}
