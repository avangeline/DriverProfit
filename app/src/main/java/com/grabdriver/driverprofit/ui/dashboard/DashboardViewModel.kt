package com.grabdriver.driverprofit.ui.dashboard

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.grabdriver.driverprofit.data.local.entity.TripRecordEntity
import com.grabdriver.driverprofit.data.local.entity.VehicleProfileEntity
import com.grabdriver.driverprofit.data.repository.TripRepository
import com.grabdriver.driverprofit.domain.model.DailySummary
import com.grabdriver.driverprofit.domain.model.ThemeMode
import com.grabdriver.driverprofit.domain.model.TripFilter
import com.grabdriver.driverprofit.domain.usecase.CalculateTripUseCase
import com.grabdriver.driverprofit.domain.usecase.ExportTripsToCsvUseCase
import com.grabdriver.driverprofit.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Date
import java.util.Locale

data class SavedCsvResult(
    val fileName: String,
    val uri: Uri
)

class DashboardViewModel(
    private val repository: TripRepository
) : ViewModel() {

    private val calculateTripUseCase = CalculateTripUseCase()
    private val exportTripsToCsvUseCase = ExportTripsToCsvUseCase()

    val todayDateString: String = DateUtils.getTodayDateString()

    // วันที่กำลังเลือกดูอยู่บน Dashboard (เริ่มต้นเป็นวันนี้)
    private val _selectedDateString = MutableStateFlow(todayDateString)
    val selectedDateString: StateFlow<String> = _selectedDateString.asStateFlow()

    val selectedVehicle: StateFlow<VehicleProfileEntity?> = repository.getSelectedVehicle()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allVehicles: StateFlow<List<VehicleProfileEntity>> = repository.getAllVehicles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val dailySummary: StateFlow<DailySummary> = _selectedDateString
        .flatMapLatest { date -> repository.getDailySummary(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailySummary(todayDateString))

    @OptIn(ExperimentalCoroutinesApi::class)
    val trips: StateFlow<List<TripRecordEntity>> = _selectedDateString
        .flatMapLatest { date -> repository.getTripsForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ฟิลเตอร์แสดงรอบ: ทั้งหมด / เฉพาะรอบวิ่งที่ได้เงิน / รอบตีรถเปล่า (เริ่มต้นที่เฉพาะรอบที่ได้เงิน)
    private val _tripFilter = MutableStateFlow(TripFilter.PAID_ONLY)
    val tripFilter: StateFlow<TripFilter> = _tripFilter.asStateFlow()

    val filteredTrips: StateFlow<List<TripRecordEntity>> = combine(trips, _tripFilter) { list, filter ->
        when (filter) {
            TripFilter.PAID_ONLY -> list.filter { it.fare > 0.0 }
            TripFilter.ALL -> list
            TripFilter.DEADHEAD -> list.filter { it.fare == 0.0 }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setTripFilter(filter: TripFilter) {
        _tripFilter.value = filter
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val fuelPrice: StateFlow<Double> = _selectedDateString
        .flatMapLatest { date ->
            repository.getFuelSettingForDate(date).map { setting ->
                setting?.fuelPricePerLiter
                    ?: repository.getLatestFuelSetting()?.fuelPricePerLiter
                    ?: 38.50
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 38.50)

    val defaultDashKmL: StateFlow<Double> = combine(trips, selectedVehicle) { tripList, vehicle ->
        if (tripList.isNotEmpty()) {
            tripList.first().dashKmL
        } else {
            vehicle?.defaultKmL ?: 50.0
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 50.0)

    val isIdleCalculationEnabled: StateFlow<Boolean> = repository.isIdleCalculationEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun setIdleCalculationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setIdleCalculationEnabled(enabled)
        }
    }

    val themeMode: StateFlow<ThemeMode> = repository.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun selectDate(dateString: String) {
        _selectedDateString.value = dateString
    }

    fun selectPreviousDay() {
        _selectedDateString.value = DateUtils.addDays(_selectedDateString.value, -1)
    }

    fun selectNextDay() {
        val next = DateUtils.addDays(_selectedDateString.value, 1)
        if (DateUtils.isPastDate(next) || next == todayDateString) {
            _selectedDateString.value = next
        }
    }

    fun selectToday() {
        _selectedDateString.value = todayDateString
    }

    fun isSelectedDateToday(): Boolean {
        return _selectedDateString.value == todayDateString
    }

    fun saveTrip(
        fare: Double,
        tip: Double,
        distanceKm: Double,
        dashKmL: Double,
        durationMinutes: Int,
        targetDateString: String = _selectedDateString.value
    ) {
        viewModelScope.launch {
            val vehicle = selectedVehicle.value ?: repository.getSelectedVehicleDirect()

            // ดึงราคาน้ำมันของวันที่บันทึก (ถ้ายังไม่มีการตั้ง ให้ใช้ราคาปัจจุบัน/ล่าสุด)
            val fuelPriceForDate = repository.getFuelSettingForDateDirect(targetDateString)?.fuelPricePerLiter
                ?: repository.getLatestFuelSetting()?.fuelPricePerLiter
                ?: fuelPrice.value

            val vehicleType = vehicle?.vehicleType ?: "MOTORCYCLE"
            val idleRate = vehicle?.idleLiterPerHour ?: 0.15
            val isIdleEnabled = isIdleCalculationEnabled.value
            val effectiveDuration = if (isIdleEnabled) durationMinutes else 0

            val result = calculateTripUseCase(
                fare = fare,
                tip = tip,
                distanceKm = distanceKm,
                dashKmL = dashKmL,
                durationMinutes = effectiveDuration,
                fuelPricePerLiter = fuelPriceForDate,
                vehicleType = vehicleType,
                idleLiterPerHour = idleRate,
                isIdleCalculationEnabled = isIdleEnabled
            )

            val tripTimestamp = DateUtils.createTimestampForDate(targetDateString)

            val tripEntity = TripRecordEntity(
                timestamp = tripTimestamp,
                dateString = targetDateString,
                fare = fare,
                tip = tip,
                distanceKm = distanceKm,
                dashKmL = dashKmL,
                durationMinutes = effectiveDuration,
                fuelPricePerLiter = fuelPriceForDate,
                estimatedIdleMinutes = result.estimatedIdleMinutes,
                effectiveKmL = result.effectiveKmL,
                totalFuelUsedLiters = result.totalFuelLiters,
                fuelCost = result.totalFuelCost,
                netProfit = result.netProfit,
                vehicleId = vehicle?.id ?: 1
            )

            repository.insertTrip(tripEntity)

            // หากบันทึกรอบตีรถเปล่า แต่ตัวกรองอยู่ที่เฉพาะรอบได้เงิน ให้ปรับตัวกรอง เพื่อให้เห็นรอบที่เพิ่งบันทึก
            if (fare == 0.0 && _tripFilter.value == TripFilter.PAID_ONLY) {
                _tripFilter.value = TripFilter.DEADHEAD
            } else if (fare > 0.0 && _tripFilter.value == TripFilter.DEADHEAD) {
                _tripFilter.value = TripFilter.PAID_ONLY
            }

            // สลับมุมมองไปยังวันที่บันทึก เพื่อให้ผู้ใช้เห็นข้อมูลที่เพิ่งใส่ทันที
            _selectedDateString.value = targetDateString
        }
    }

    fun deleteTrip(trip: TripRecordEntity) {
        viewModelScope.launch {
            repository.deleteTrip(trip)
        }
    }

    fun updateTrip(
        original: TripRecordEntity,
        fare: Double,
        tip: Double,
        distanceKm: Double,
        dashKmL: Double,
        durationMinutes: Int,
        dateString: String = original.dateString
    ) {
        viewModelScope.launch {
            val vehicle = allVehicles.value.firstOrNull { it.id == original.vehicleId }
                ?: selectedVehicle.value
                ?: repository.getSelectedVehicleDirect()

            val vehicleType = vehicle?.vehicleType ?: "MOTORCYCLE"
            val idleRate = vehicle?.idleLiterPerHour ?: 0.15

            val fuelPriceForDate = repository.getFuelSettingForDateDirect(dateString)?.fuelPricePerLiter
                ?: repository.getLatestFuelSetting()?.fuelPricePerLiter
                ?: original.fuelPricePerLiter

            val isIdleEnabled = isIdleCalculationEnabled.value
            val effectiveDuration = if (isIdleEnabled) durationMinutes else 0

            val result = calculateTripUseCase(
                fare = fare,
                tip = tip,
                distanceKm = distanceKm,
                dashKmL = dashKmL,
                durationMinutes = effectiveDuration,
                fuelPricePerLiter = fuelPriceForDate,
                vehicleType = vehicleType,
                idleLiterPerHour = idleRate,
                isIdleCalculationEnabled = isIdleEnabled
            )

            val updatedTimestamp = if (dateString != original.dateString) {
                DateUtils.createTimestampForDate(dateString, original.timestamp)
            } else {
                original.timestamp
            }

            repository.updateTrip(
                original.copy(
                    timestamp = updatedTimestamp,
                    dateString = dateString,
                    fare = fare,
                    tip = tip,
                    distanceKm = distanceKm,
                    dashKmL = dashKmL,
                    durationMinutes = effectiveDuration,
                    fuelPricePerLiter = fuelPriceForDate,
                    estimatedIdleMinutes = result.estimatedIdleMinutes,
                    effectiveKmL = result.effectiveKmL,
                    totalFuelUsedLiters = result.totalFuelLiters,
                    fuelCost = result.totalFuelCost,
                    netProfit = result.netProfit
                )
            )

            if (dateString != _selectedDateString.value) {
                _selectedDateString.value = dateString
            }
        }
    }

    fun updateTripTip(tripId: Long, newTip: Double) {
        viewModelScope.launch {
            repository.updateTripTip(tripId, newTip)
        }
    }

    fun updateFuelPrice(price: Double) {
        viewModelScope.launch {
            repository.updateFuelPriceForDate(_selectedDateString.value, price)
        }
    }

    fun selectVehicle(vehicleId: Int) {
        viewModelScope.launch {
            repository.setSelectedVehicle(vehicleId)
        }
    }

    fun addNewVehicle(name: String, type: String, defaultKmL: Double, idleRate: Double) {
        viewModelScope.launch {
            val newId = repository.insertVehicle(
                VehicleProfileEntity(
                    name = name,
                    vehicleType = type,
                    defaultKmL = defaultKmL,
                    idleLiterPerHour = idleRate,
                    isSelected = true
                )
            )
            repository.setSelectedVehicle(newId.toInt())
        }
    }

    fun updateVehicle(id: Int, name: String, type: String, defaultKmL: Double, idleRate: Double) {
        viewModelScope.launch {
            val isCurrent = selectedVehicle.value?.id == id
            repository.updateVehicle(
                VehicleProfileEntity(
                    id = id,
                    name = name,
                    vehicleType = type,
                    defaultKmL = defaultKmL,
                    idleLiterPerHour = idleRate,
                    isSelected = isCurrent
                )
            )
        }
    }

    fun deleteVehicle(vehicle: VehicleProfileEntity) {
        viewModelScope.launch {
            repository.deleteVehicle(vehicle)
        }
    }

    fun exportFileNameForSelectedDate(): String {
        return "DriverProfit_Report_${_selectedDateString.value}.csv"
    }

    private suspend fun buildCsvReportForSelectedDate(): Pair<String, String>? {
        val date = _selectedDateString.value
        val allTrips = repository.getTripsForDateDirect(date)
        if (allTrips.isEmpty()) return null
        return exportFileNameForSelectedDate() to exportTripsToCsvUseCase(allTrips)
    }

    private fun resolveDisplayName(context: Context, uri: Uri, fallback: String): String {
        return try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }

    fun saveCsvToDownloads(context: Context, onResult: (Result<SavedCsvResult>) -> Unit) {
        viewModelScope.launch {
            val report = buildCsvReportForSelectedDate() ?: return@launch
            val (fileName, csvContent) = report

            val result = withContext(Dispatchers.IO) {
                runCatching {
                    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                        error("MediaStore.Downloads requires Android 10+")
                    }
                    val resolver = context.contentResolver
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "text/csv")
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                        put(MediaStore.Downloads.IS_PENDING, 1)
                    }

                    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: error("ไม่สามารถสร้างไฟล์ในโฟลเดอร์ Download ได้")

                    try {
                        val stream = resolver.openOutputStream(uri)
                            ?: error("ไม่สามารถเปิดไฟล์เพื่อบันทึกได้")
                        stream.use { output ->
                            output.write(csvContent.toByteArray(Charsets.UTF_8))
                            output.flush()
                        }
                        values.clear()
                        values.put(MediaStore.Downloads.IS_PENDING, 0)
                        resolver.update(uri, values, null, null)
                        SavedCsvResult(
                            fileName = resolveDisplayName(context, uri, fileName),
                            uri = uri
                        )
                    } catch (e: Exception) {
                        resolver.delete(uri, null, null)
                        throw e
                    }
                }
            }
            onResult(result)
        }
    }

    fun writeCsvToUri(context: Context, uri: Uri, onResult: (Result<SavedCsvResult>) -> Unit) {
        viewModelScope.launch {
            val report = buildCsvReportForSelectedDate() ?: return@launch
            val (fileName, csvContent) = report

            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val stream = context.contentResolver.openOutputStream(uri)
                        ?: error("ไม่สามารถเปิดไฟล์เพื่อบันทึกได้")
                    stream.use { output ->
                        output.write(csvContent.toByteArray(Charsets.UTF_8))
                        output.flush()
                    }
                    SavedCsvResult(
                        fileName = resolveDisplayName(context, uri, fileName),
                        uri = uri
                    )
                }
            }
            onResult(result)
        }
    }

    fun openCsvUri(context: Context, uri: Uri): Boolean {
        val mimeTypes = listOf("text/csv", "text/comma-separated-values", "text/plain")
        for (mime in mimeTypes) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try {
                context.startActivity(intent)
                return true
            } catch (_: ActivityNotFoundException) {
                // ลอง MIME ถัดไป
            }
        }
        return false
    }

    fun exportCsvAndShare(context: Context) {
        viewModelScope.launch {
            val date = _selectedDateString.value
            val report = buildCsvReportForSelectedDate() ?: return@launch
            val (fileName, csvContent) = report

            val file = withContext(Dispatchers.IO) {
                val target = File(context.cacheDir, fileName)
                FileOutputStream(target).use { fos ->
                    fos.write(csvContent.toByteArray(Charsets.UTF_8))
                }
                target
            }

            val fileUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, fileUri)
                putExtra(Intent.EXTRA_SUBJECT, "รายงานค่ารอบและค่าน้ำมัน วันที่ $date")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(shareIntent, "แชร์รายงานค่ารอบและค่าน้ำมัน"))
        }
    }
}

class DashboardViewModelFactory(
    private val repository: TripRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            return DashboardViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
