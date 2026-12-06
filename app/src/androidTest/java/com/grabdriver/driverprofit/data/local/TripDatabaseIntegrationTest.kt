package com.grabdriver.driverprofit.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.grabdriver.driverprofit.data.local.entity.TripRecordEntity
import com.grabdriver.driverprofit.data.local.entity.VehicleProfileEntity
import com.grabdriver.driverprofit.data.repository.TripRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TripDatabaseIntegrationTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: TripRepositoryImpl
    private val testDate = "2026-12-06"

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TripRepositoryImpl(database, context)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertTripsAndGetDailySummaryAggregatesPaidAndDeadheadCorrectly() = runTest {
        val paidTrip = TripRecordEntity(
            timestamp = 1000L,
            dateString = testDate,
            fare = 120.0,
            tip = 20.0,
            distanceKm = 6.0,
            dashKmL = 40.0,
            durationMinutes = 15,
            fuelPricePerLiter = 40.0,
            estimatedIdleMinutes = 3,
            effectiveKmL = 30.0,
            totalFuelUsedLiters = 0.20,
            fuelCost = 8.0,
            netProfit = 132.0,
            vehicleId = 1
        )
        val deadheadTrip = TripRecordEntity(
            timestamp = 2000L,
            dateString = testDate,
            fare = 0.0,
            tip = 0.0,
            distanceKm = 4.0,
            dashKmL = 40.0,
            durationMinutes = 10,
            fuelPricePerLiter = 40.0,
            estimatedIdleMinutes = 0,
            effectiveKmL = 40.0,
            totalFuelUsedLiters = 0.10,
            fuelCost = 4.0,
            netProfit = -4.0,
            vehicleId = 1
        )

        repository.insertTrip(paidTrip)
        repository.insertTrip(deadheadTrip)

        val summary = repository.getDailySummary(testDate).first()
        assertEquals(140.0, summary.totalIncome, 0.001)
        assertEquals(12.0, summary.totalFuelCost, 0.001)
        assertEquals(128.0, summary.totalNetProfit, 0.001)
        assertEquals(10.0, summary.totalDistanceKm, 0.001)
        assertEquals(1, summary.totalTripsCount) // Excludes deadhead trip
        assertEquals(3, summary.totalIdleMinutes)
    }

    @Test
    fun updateTripTipRecalculatesNetProfitInDatabase() = runTest {
        val id = repository.insertTrip(
            TripRecordEntity(
                timestamp = 1000L,
                dateString = testDate,
                fare = 100.0,
                tip = 0.0,
                distanceKm = 5.0,
                dashKmL = 50.0,
                durationMinutes = 10,
                fuelPricePerLiter = 40.0,
                estimatedIdleMinutes = 0,
                effectiveKmL = 50.0,
                totalFuelUsedLiters = 0.1,
                fuelCost = 4.0,
                netProfit = 96.0,
                vehicleId = 1
            )
        )

        repository.updateTripTip(id, 25.0)

        val stored = repository.getTripsForDateDirect(testDate).single()
        assertEquals(25.0, stored.tip, 0.001)
        assertEquals(121.0, stored.netProfit, 0.001)
    }

    @Test
    fun updateFuelPriceForDateRecalculatesAllTripsOnThatDate() = runTest {
        repository.insertTrip(
            TripRecordEntity(
                timestamp = 1000L,
                dateString = testDate,
                fare = 100.0,
                tip = 0.0,
                distanceKm = 10.0,
                dashKmL = 50.0,
                durationMinutes = 15,
                fuelPricePerLiter = 30.0,
                estimatedIdleMinutes = 0,
                effectiveKmL = 50.0,
                totalFuelUsedLiters = 0.2,
                fuelCost = 6.0,
                netProfit = 94.0,
                vehicleId = 1
            )
        )

        repository.updateFuelPriceForDate(testDate, 40.0)

        val fuelSetting = repository.getFuelSettingForDateDirect(testDate)
        assertNotNull(fuelSetting)
        assertEquals(40.0, fuelSetting!!.fuelPricePerLiter, 0.001)

        val updatedTrip = repository.getTripsForDateDirect(testDate).single()
        assertEquals(40.0, updatedTrip.fuelPricePerLiter, 0.001)
        assertEquals(8.0, updatedTrip.fuelCost, 0.001)
        assertEquals(92.0, updatedTrip.netProfit, 0.001)
    }

    @Test
    fun deletingSelectedVehicleSelectsRemainingVehicle() = runTest {
        val id1 = repository.insertVehicle(
            VehicleProfileEntity(
                name = "Wave 110i",
                vehicleType = "MOTORCYCLE",
                defaultKmL = 52.0,
                idleLiterPerHour = 0.12,
                isSelected = true
            )
        ).toInt()
        val id2 = repository.insertVehicle(
            VehicleProfileEntity(
                name = "PCX 160",
                vehicleType = "MOTORCYCLE",
                defaultKmL = 42.0,
                idleLiterPerHour = 0.16,
                isSelected = false
            )
        ).toInt()

        val firstVehicle = repository.getAllVehiclesDirect().first { it.id == id1 }
        repository.deleteVehicle(firstVehicle)

        val selected = repository.getSelectedVehicleDirect()
        assertNotNull(selected)
        assertEquals(id2, selected!!.id)
        assertTrue(selected.isSelected)
    }
}
