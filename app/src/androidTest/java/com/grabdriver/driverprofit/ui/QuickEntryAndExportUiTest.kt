package com.grabdriver.driverprofit.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.grabdriver.driverprofit.ui.components.ExportOptionsDialog
import com.grabdriver.driverprofit.ui.components.QuickEntryBottomSheet
import com.grabdriver.driverprofit.ui.theme.DriverProfitTheme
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
}
