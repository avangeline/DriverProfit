package com.grabdriver.driverprofit.data.repository

import android.content.Context
import com.grabdriver.driverprofit.data.local.AppDatabase
import com.grabdriver.driverprofit.data.local.entity.DailyFuelSettingEntity
import com.grabdriver.driverprofit.data.local.entity.TripRecordEntity
import com.grabdriver.driverprofit.data.local.entity.VehicleProfileEntity
import com.grabdriver.driverprofit.domain.model.DailySummary
import com.grabdriver.driverprofit.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class TripRepositoryImpl(
    private val database: AppDatabase,
    private val context: Context
) : TripRepository {

    private val tripDao = database.tripDao()
    private val vehicleDao = database.vehicleDao()
    private val dailyFuelDao = database.dailyFuelDao()

    private val prefs = context.getSharedPreferences("driver_profit_prefs", Context.MODE_PRIVATE)
    private val _isIdleCalculationEnabled = MutableStateFlow(
        prefs.getBoolean("KEY_IDLE_CALCULATION_ENABLED", true)
    )
    override val isIdleCalculationEnabled: Flow<Boolean> = _isIdleCalculationEnabled.asStateFlow()

    override suspend fun setIdleCalculationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("KEY_IDLE_CALCULATION_ENABLED", enabled).apply()
        _isIdleCalculationEnabled.value = enabled
    }

    private val _themeMode = MutableStateFlow(
        ThemeMode.fromStorageKey(prefs.getString("KEY_THEME_MODE", ThemeMode.SYSTEM.storageKey))
    )
    override val themeMode: Flow<ThemeMode> = _themeMode.asStateFlow()

    override suspend fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString("KEY_THEME_MODE", mode.storageKey).apply()
        _themeMode.value = mode
    }

    override fun getTripsForDate(dateString: String): Flow<List<TripRecordEntity>> {
        return tripDao.getTripsForDate(dateString)
    }

    override suspend fun getTripsForDateDirect(dateString: String): List<TripRecordEntity> {
        return tripDao.getTripsForDateDirect(dateString)
    }

    override fun getAllTrips(): Flow<List<TripRecordEntity>> {
        return tripDao.getAllTrips()
    }

    override suspend fun getAllTripsDirect(): List<TripRecordEntity> {
        return tripDao.getAllTripsDirect()
    }

    override suspend fun insertTrip(trip: TripRecordEntity): Long {
        return tripDao.insertTrip(trip)
    }

    override suspend fun updateTrip(trip: TripRecordEntity) {
        tripDao.updateTrip(trip)
    }

    override suspend fun deleteTrip(trip: TripRecordEntity) {
        tripDao.deleteTrip(trip)
    }

    override suspend fun deleteTripById(tripId: Long) {
        tripDao.deleteTripById(tripId)
    }

    override suspend fun updateTripTip(tripId: Long, newTip: Double) {
        tripDao.updateTripTip(tripId, newTip)
    }

    override suspend fun getLatestTrip(): TripRecordEntity? {
        return tripDao.getLatestTrip()
    }

    override fun getSelectedVehicle(): Flow<VehicleProfileEntity?> {
        return vehicleDao.getSelectedVehicle()
    }

    override suspend fun getSelectedVehicleDirect(): VehicleProfileEntity? {
        return vehicleDao.getSelectedVehicleDirect()
    }

    override fun getAllVehicles(): Flow<List<VehicleProfileEntity>> {
        return vehicleDao.getAllVehicles()
    }

    override suspend fun getAllVehiclesDirect(): List<VehicleProfileEntity> {
        return vehicleDao.getAllVehiclesDirect()
    }

    override suspend fun setSelectedVehicle(vehicleId: Int) {
        vehicleDao.clearSelectedVehicles()
        vehicleDao.setSelectedVehicle(vehicleId)
    }

    override suspend fun insertVehicle(vehicle: VehicleProfileEntity): Long {
        return vehicleDao.insertVehicle(vehicle)
    }

    override suspend fun updateVehicle(vehicle: VehicleProfileEntity) {
        vehicleDao.updateVehicle(vehicle)
    }

    override suspend fun deleteVehicle(vehicle: VehicleProfileEntity) {
        val wasSelected = vehicle.isSelected || vehicleDao.getSelectedVehicleDirect()?.id == vehicle.id
        vehicleDao.deleteVehicle(vehicle)
        if (wasSelected) {
            val remaining = vehicleDao.getAllVehiclesDirect()
            if (remaining.isNotEmpty()) {
                vehicleDao.setSelectedVehicle(remaining.first().id)
            }
        }
    }

    override fun getFuelSettingForDate(dateString: String): Flow<DailyFuelSettingEntity?> {
        return dailyFuelDao.getFuelSettingForDate(dateString)
    }

    override suspend fun getFuelSettingForDateDirect(dateString: String): DailyFuelSettingEntity? {
        return dailyFuelDao.getFuelSettingForDateDirect(dateString)
    }

    override suspend fun getLatestFuelSetting(): DailyFuelSettingEntity? {
        return dailyFuelDao.getLatestFuelSetting()
    }

    override suspend fun updateFuelPriceForDate(dateString: String, price: Double) {
        val existing = dailyFuelDao.getFuelSettingForDateDirect(dateString)
        val updated = existing?.copy(
            fuelPricePerLiter = price,
            updatedAt = System.currentTimeMillis()
        ) ?: DailyFuelSettingEntity(
            dateString = dateString,
            fuelPricePerLiter = price,
            updatedAt = System.currentTimeMillis()
        )
        dailyFuelDao.insertOrUpdateFuelSetting(updated)

        // อัปเดตราคาน้ำมันและการคำนวณของรอบวิ่งทั้งหมดในวันที่เลือก
        val existingTrips = tripDao.getTripsForDateDirect(dateString)
        if (existingTrips.isNotEmpty()) {
            val updatedTrips = existingTrips.map { trip ->
                val newFuelCost = trip.totalFuelUsedLiters * price
                val newNetProfit = (trip.fare + trip.tip) - newFuelCost
                trip.copy(
                    fuelPricePerLiter = price,
                    fuelCost = newFuelCost,
                    netProfit = newNetProfit
                )
            }
            tripDao.updateTrips(updatedTrips)
        }
    }

    override fun getDailySummary(dateString: String): Flow<DailySummary> {
        return tripDao.getTripsForDate(dateString).map { trips ->
            var income = 0.0
            var fuelCost = 0.0
            var netProfit = 0.0
            var distance = 0.0
            var totalFuelUsed = 0.0
            var idleMinutes = 0

            trips.forEach { trip ->
                income += (trip.fare + trip.tip)
                fuelCost += trip.fuelCost
                netProfit += trip.netProfit
                distance += trip.distanceKm
                totalFuelUsed += trip.totalFuelUsedLiters
                idleMinutes += trip.estimatedIdleMinutes
            }

            val avgEffectiveKmL = if (totalFuelUsed > 0.0) distance / totalFuelUsed else 0.0
            val paidTripsCount = trips.count { it.fare > 0.0 }

            DailySummary(
                dateString = dateString,
                totalIncome = income,
                totalFuelCost = fuelCost,
                totalNetProfit = netProfit,
                totalDistanceKm = distance,
                totalTripsCount = paidTripsCount,
                averageEffectiveKmL = avgEffectiveKmL,
                totalIdleMinutes = idleMinutes
            )
        }
    }
}
