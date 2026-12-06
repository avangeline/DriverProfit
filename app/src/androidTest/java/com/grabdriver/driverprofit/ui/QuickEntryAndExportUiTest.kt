package com.grabdriver.driverprofit.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.grabdriver.driverprofit.data.local.entity.TripRecordEntity
import com.grabdriver.driverprofit.data.local.entity.VehicleProfileEntity
import com.grabdriver.driverprofit.domain.model.DailySummary
import com.grabdriver.driverprofit.domain.model.ThemeMode
import com.grabdriver.driverprofit.ui.components.ExportOptionsDialog
import com.grabdriver.driverprofit.ui.components.NavigationDrawerContent
import com.grabdriver.driverprofit.ui.components.QuickEntryBottomSheet
import com.grabdriver.driverprofit.ui.components.SummaryCard
import com.grabdriver.driverprofit.ui.settings.FuelPriceSettingsScreen
import com.grabdriver.driverprofit.ui.settings.SettingsScreen
import com.grabdriver.driverprofit.ui.settings.VehicleSettingsScreen
import com.grabdriver.driverprofit.ui.theme.DriverProfitTheme
import com.grabdriver.driverprofit.ui.tripdetail.TripDetailScreen
import com.grabdriver.driverprofit.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class QuickEntryAndExportUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun quickEntryNextImeActionMovesFocusThroughFieldsAndSaves() {
        var savedFare = 0.0
        var savedDistance = 0.0
        var savedDuration = -1

        composeTestRule.setContent {
            DriverProfitTheme {
                QuickEntryBottomSheet(
                    defaultDashKmL = 50.0,
                    fuelPricePerLiter = 38.5,
                    vehicleType = "MOTORCYCLE",
                    idleLiterPerHour = 0.12,
                    isIdleCalculationEnabled = true,
                    initialDateString = DateUtils.getTodayDateString(),
                    onDismiss = {},
                    onSaveTrip = { fare, _, distance, _, duration, _ ->
                        savedFare = fare
                        savedDistance = distance
                        savedDuration = duration
                    }
                )
            }
        }

        val fareNode = composeTestRule.onNodeWithText("ค่ารอบ (บาท)")
        val distanceNode = composeTestRule.onNodeWithText("ระยะทาง (กม.)")
        val dashNode = composeTestRule.onNodeWithText("หน้าปัด (km/L)")
        val durationNode = composeTestRule.onNodeWithText("เวลารวม (นาที)")

        fareNode.performClick()
        fareNode.performTextInput("120")
        fareNode.performImeAction()

        distanceNode.assertIsFocused()
        distanceNode.performTextInput("6.5")
        distanceNode.performImeAction()

        dashNode.assertIsFocused()
        dashNode.performImeAction()

        durationNode.assertIsFocused()
        durationNode.performTextInput("20")

        // Tap the primary save button inside QuickEntryBottomSheet
        composeTestRule.onNode(hasText("บันทึกรอบวิ่ง") and hasClickAction())
            .performScrollTo()
            .performClick()

        assertEquals(120.0, savedFare, 0.001)
        assertEquals(6.5, savedDistance, 0.001)
        assertEquals(20, savedDuration)
    }

    @Test
    fun exportOptionsDialogInvokesSaveToDownloadsAndShareCallbacks() {
        var saveClicked = false
        var shareClicked = false
        var mode = 0 // 0 = show, test save, then test share

        composeTestRule.setContent {
            DriverProfitTheme {
                ExportOptionsDialog(
                    dateString = "2026-12-06",
                    tripsCount = 5,
                    netProfit = 420.50,
                    onSaveToDownloads = { saveClicked = true },
                    onShareCsv = { shareClicked = true },
                    onDismiss = { mode++ }
                )
            }
        }

        composeTestRule.onNodeWithText("ส่งออกบันทึกการวิ่ง").assertIsDisplayed()
        composeTestRule.onNodeWithText("DriverProfit_Report_2026-12-06.csv").assertIsDisplayed()

        composeTestRule.onNodeWithText("ดาวน์โหลด").performClick()
        assertTrue(saveClicked)

        composeTestRule.onNodeWithText("แชร์").performClick()
        assertTrue(shareClicked)
    }

    @Test
    fun navigationDrawerContentTriggersSettingsAndClose() {
        var settingsClicked = false
        var closedCount = 0

        composeTestRule.setContent {
            DriverProfitTheme {
                NavigationDrawerContent(
                    onOpenSettings = { settingsClicked = true },
                    onCloseDrawer = { closedCount++ }
                )
            }
        }

        composeTestRule.onNodeWithText("DriverProfit").assertIsDisplayed()
        composeTestRule.onNodeWithText("หน้าแรก").assertDoesNotExist()
        composeTestRule.onNodeWithText("ส่งออกข้อมูล CSV").assertDoesNotExist()

        composeTestRule.onNodeWithText("การตั้งค่า").performClick()
        assertTrue(settingsClicked)

        composeTestRule.onNodeWithContentDescription("ปิดเมนู").performClick()
        assertTrue(closedCount >= 2)
    }

    @Test
    fun settingsScreenTriggersNavigationAndPreferences() {
        var selectedTheme: ThemeMode? = null
        var idleToggledTo: Boolean? = null
        var vehicleOpened = false
        var fuelOpened = false
        var backClicked = false

        composeTestRule.setContent {
            DriverProfitTheme {
                SettingsScreen(
                    selectedVehicleName = "Toyota Ativ 2022",
                    fuelPrice = 30.35,
                    themeMode = ThemeMode.DARK,
                    onSelectThemeMode = { selectedTheme = it },
                    isIdleCalculationEnabled = true,
                    onToggleIdleCalculation = { idleToggledTo = it },
                    onOpenVehicleSettings = { vehicleOpened = true },
                    onOpenFuelSettings = { fuelOpened = true },
                    onBack = { backClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("การตั้งค่า").assertIsDisplayed()
        composeTestRule.onNodeWithText("Toyota Ativ 2022").assertIsDisplayed()
        composeTestRule.onNodeWithText("฿30.35/L").assertIsDisplayed()

        composeTestRule.onNodeWithText("รุ่นรถและอัตราสิ้นเปลือง").performClick()
        assertTrue(vehicleOpened)

        composeTestRule.onNodeWithText("ราคาน้ำมันวันนี้").performClick()
        assertTrue(fuelOpened)

        composeTestRule.onNodeWithText("คำนวณน้ำมันเดินเบา (Idle)").performClick()
        assertEquals(false, idleToggledTo)

        composeTestRule.onNodeWithText("สว่าง").performClick()
        assertEquals(ThemeMode.LIGHT, selectedTheme)

        composeTestRule.onNodeWithContentDescription("กลับ").performClick()
        assertTrue(backClicked)
    }

    @Test
    fun vehicleSettingsScreenAllowsSelectingAndAddingVehicle() {
        var selectedId = -1
        var addedName = ""
        var backClicked = false

        val vehicles = listOf(
            VehicleProfileEntity(
                id = 1,
                name = "Honda Wave 110i",
                vehicleType = "MOTORCYCLE",
                defaultKmL = 52.0,
                idleLiterPerHour = 0.12,
                isSelected = true
            ),
            VehicleProfileEntity(
                id = 2,
                name = "Toyota Ativ 2022",
                vehicleType = "CAR",
                defaultKmL = 18.0,
                idleLiterPerHour = 0.65,
                isSelected = false
            )
        )

        composeTestRule.setContent {
            DriverProfitTheme {
                VehicleSettingsScreen(
                    vehicles = vehicles,
                    selectedVehicleId = 1,
                    onSelectVehicle = { selectedId = it },
                    onAddNewVehicle = { name, _, _, _ -> addedName = name },
                    onUpdateVehicle = { _, _, _, _, _ -> },
                    onDeleteVehicle = {},
                    onBack = { backClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("รุ่นรถและอัตราสิ้นเปลือง").assertIsDisplayed()
        composeTestRule.onNodeWithText("Toyota Ativ 2022").performClick()
        assertEquals(2, selectedId)

        composeTestRule.onNodeWithText("เพิ่มรุ่นรถใหม่").performClick()
        composeTestRule.onNodeWithText("ชื่อรุ่นรถ (เช่น Wave 125i)").performTextInput("Honda PCX 160")
        composeTestRule.onNodeWithText("บันทึกรุ่นรถ").performClick()
        assertEquals("Honda PCX 160", addedName)

        composeTestRule.onNodeWithContentDescription("กลับ").performClick()
        assertTrue(backClicked)
    }

    @Test
    fun fuelPriceSettingsScreenUpdatesPriceAndNavigatesBack() {
        var savedPrice = 0.0
        var backCount = 0

        composeTestRule.setContent {
            DriverProfitTheme {
                FuelPriceSettingsScreen(
                    currentPrice = 30.35,
                    onSavePrice = { savedPrice = it },
                    onBack = { backCount++ }
                )
            }
        }

        composeTestRule.onNodeWithText("ราคาน้ำมันวันนี้").assertIsDisplayed()
        composeTestRule.onNodeWithText("฿30.35/L").assertIsDisplayed()

        composeTestRule.onNodeWithText("ราคาน้ำมัน (บาท/ลิตร)").performTextReplacement("35.50")
        composeTestRule.onNodeWithText("บันทึกราคา").performClick()

        assertEquals(35.50, savedPrice, 0.001)
        assertEquals(1, backCount)
    }

    @Test
    fun summaryCardAnimatesToExpectedDailyTotalsAndUpdatesAcrossDays() {
        var summaryState by mutableStateOf(
            DailySummary(
                dateString = DateUtils.getTodayDateString(),
                totalIncome = 500.0,
                totalFuelCost = 80.0,
                totalNetProfit = 420.0,
                totalDistanceKm = 42.5,
                totalTripsCount = 6,
                averageEffectiveKmL = 18.4,
                totalIdleMinutes = 15
            )
        )

        composeTestRule.setContent {
            DriverProfitTheme {
                SummaryCard(summary = summaryState)
            }
        }

        composeTestRule.onNodeWithText("+฿420.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("฿500.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("฿80.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("42.5 กม.").assertIsDisplayed()
        composeTestRule.onNodeWithText("18.4 km/L").assertIsDisplayed()

        summaryState = DailySummary(
            dateString = "2026-12-05",
            totalIncome = 750.0,
            totalFuelCost = 100.0,
            totalNetProfit = 650.0,
            totalDistanceKm = 61.0,
            totalTripsCount = 9,
            averageEffectiveKmL = 19.2,
            totalIdleMinutes = 20
        )

        composeTestRule.onNodeWithText("+฿650.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("฿750.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("฿100.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("61.0 กม.").assertIsDisplayed()
        composeTestRule.onNodeWithText("19.2 km/L").assertIsDisplayed()
    }

    @Test
    fun tripDetailScreenAnimatesToExpectedTripFigures() {
        val trip = TripRecordEntity(
            id = 10L,
            timestamp = 1765017600000L,
            dateString = "2026-12-06",
            fare = 180.0,
            tip = 20.0,
            distanceKm = 12.5,
            dashKmL = 20.0,
            durationMinutes = 28,
            fuelPricePerLiter = 35.0,
            estimatedIdleMinutes = 8,
            effectiveKmL = 17.5,
            totalFuelUsedLiters = 0.714,
            fuelCost = 25.0,
            netProfit = 175.0,
            vehicleId = 1
        )

        composeTestRule.setContent {
            DriverProfitTheme {
                TripDetailScreen(
                    trip = trip,
                    tripNumber = 3,
                    isIdleCalculationEnabled = true,
                    onBack = {},
                    onDeleteTrip = {},
                    onSaveEdit = { _, _, _, _, _, _ -> }
                )
            }
        }

        assertEquals(2, composeTestRule.onAllNodesWithText("+฿175.00").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithText("7.0×").assertIsDisplayed()
        composeTestRule.onNodeWithText("+700.0%").assertIsDisplayed()
        composeTestRule.onNodeWithText("฿180.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("฿200.00").assertIsDisplayed()
        composeTestRule.onNodeWithText("12.50 กม.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("0.714 ลิตร").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("฿25.00").performScrollTo().assertIsDisplayed()
    }
}
