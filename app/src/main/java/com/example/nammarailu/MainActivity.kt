@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.nammarailu

import android.Manifest
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Location
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Commute
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsRailway
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import coil.compose.AsyncImage
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

private val RailGreen = Color(0xFF1B5E20)
private val RailBlue = Color(0xFF0D47A1)
private val RailOrange = Color(0xFFE65100)
private val LadiesPink = Color(0xFF880E4F)
private val RailGold = Color(0xFFFFD700)
private val PlatformGrey = Color(0xFF424242)

// Language Support
enum class Language(val code: String, val label: String) {
    ENGLISH("en", "English"),
    KANNADA("kn", "ಕನ್ನಡ")
}

val LocalLanguage = androidx.compose.runtime.staticCompositionLocalOf { Language.ENGLISH }

@Composable
fun stringResource(en: String, kn: String): String {
    return if (LocalLanguage.current == Language.KANNADA) kn else en
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NammaRailuApp() }
    }
}

@Entity(tableName = "stations")
data class Station(
    @PrimaryKey(autoGenerate = true) val stationId: Long = 0,
    @ColumnInfo(name = "station_name") val stationName: String,
    @ColumnInfo(name = "station_code") val stationCode: String,
    val latitude: Double,
    val longitude: Double,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "trains")
data class Train(
    @PrimaryKey(autoGenerate = true) val trainId: Long = 0,
    @ColumnInfo(name = "train_number") val trainNumber: String,
    @ColumnInfo(name = "train_name") val trainName: String,
    @ColumnInfo(name = "train_type") val trainType: String,
    @ColumnInfo(name = "general_coach_position") val generalCoachPosition: String,
    @ColumnInfo(name = "ladies_coach_position") val ladiesCoachPosition: String,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "platform_updates",
    foreignKeys = [
        ForeignKey(Station::class, ["stationId"], ["stationId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(Train::class, ["trainId"], ["trainId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("stationId"), Index("trainId")]
)
data class PlatformUpdate(
    @PrimaryKey(autoGenerate = true) val updateId: Long = 0,
    val stationId: Long,
    val trainId: Long,
    @ColumnInfo(name = "platform_number") val platformNumber: Int,
    @ColumnInfo(name = "confidence_score") val confidenceScore: Int = 1,
    @ColumnInfo(name = "reported_by_user_id") val reportedByUserId: String,
    @ColumnInfo(name = "is_verified") val isVerified: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "delay_updates",
    foreignKeys = [ForeignKey(Train::class, ["trainId"], ["trainId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("trainId")]
)
data class DelayUpdate(
    @PrimaryKey(autoGenerate = true) val delayId: Long = 0,
    val trainId: Long,
    @ColumnInfo(name = "delay_minutes") val delayMinutes: Int,
    @ColumnInfo(name = "delay_reason") val delayReason: String?,
    @ColumnInfo(name = "reported_by_user_id") val reportedByUserId: String,
    val upvotes: Int = 0,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "journeys",
    foreignKeys = [
        ForeignKey(Station::class, ["stationId"], ["fromStationId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(Station::class, ["stationId"], ["toStationId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("fromStationId"), Index("toStationId")]
)
data class Journey(
    @PrimaryKey(autoGenerate = true) val journeyId: Long = 0,
    val fromStationId: Long,
    val toStationId: Long,
    @ColumnInfo(name = "journey_date") val journeyDate: Long,
    @ColumnInfo(name = "alarm_enabled") val alarmEnabled: Boolean = false,
    @ColumnInfo(name = "alarm_distance_km") val alarmDistanceKm: Int = 5,
    @ColumnInfo(name = "journey_status") val journeyStatus: String,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_contributions")
data class UserContribution(
    @PrimaryKey(autoGenerate = true) val contributionId: Long = 0,
    @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "contribution_type") val contributionType: String,
    @ColumnInfo(name = "reference_id") val referenceId: Long,
    @ColumnInfo(name = "points_earned") val pointsEarned: Int = 1,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "community_updates")
data class CommunityUpdate(
    @PrimaryKey(autoGenerate = true) val communityId: Long = 0,
    val type: String,
    val content: String,
    @ColumnInfo(name = "image_path") val imagePath: String? = null,
    val confirmations: Int = 0,
    val verified: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface StationDao {
    @Query("SELECT * FROM stations ORDER BY station_name ASC")
    fun getAllStations(): Flow<List<Station>>

    @Query("SELECT * FROM stations WHERE is_favorite = 1 ORDER BY station_name ASC")
    fun getFavoriteStations(): Flow<List<Station>>

    @Query("SELECT * FROM stations WHERE stationId = :id")
    suspend fun getStationById(id: Long): Station?

    @Query("SELECT * FROM stations WHERE station_name LIKE '%' || :query || '%' OR station_code LIKE '%' || :query || '%' ORDER BY station_name")
    fun searchStations(query: String): Flow<List<Station>>

    @Query("SELECT COUNT(*) FROM stations")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStation(station: Station): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stations: List<Station>)

    @Update
    suspend fun updateStation(station: Station)

    @Delete
    suspend fun deleteStation(station: Station)

    @Query("UPDATE stations SET is_favorite = CASE WHEN is_favorite = 1 THEN 0 ELSE 1 END WHERE stationId = :stationId")
    suspend fun toggleFavorite(stationId: Long)
}

@Dao
interface TrainDao {
    @Query("SELECT * FROM trains ORDER BY train_number ASC")
    fun getAllTrains(): Flow<List<Train>>

    @Query("SELECT * FROM trains WHERE trainId = :id")
    suspend fun getTrainById(id: Long): Train?

    @Query("SELECT COUNT(*) FROM trains")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(trains: List<Train>)
}

@Dao
interface PlatformUpdateDao {
    @Query("SELECT * FROM platform_updates ORDER BY updated_at DESC")
    fun getAllUpdates(): Flow<List<PlatformUpdate>>

    @Query("SELECT * FROM platform_updates WHERE stationId = :stationId AND trainId = :trainId ORDER BY confidence_score DESC, updated_at DESC LIMIT 1")
    fun getLatestPlatformUpdate(stationId: Long, trainId: Long): Flow<PlatformUpdate?>

    @Query("SELECT * FROM platform_updates WHERE stationId = :stationId AND trainId = :trainId AND updated_at >= :timestamp ORDER BY updated_at DESC LIMIT 1")
    suspend fun getRecentUpdate(stationId: Long, trainId: Long, timestamp: Long): PlatformUpdate?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlatformUpdate(update: PlatformUpdate): Long

    @Query("UPDATE platform_updates SET confidence_score = confidence_score + 1, updated_at = :timestamp, is_verified = CASE WHEN confidence_score + 1 >= 3 THEN 1 ELSE is_verified END WHERE updateId = :updateId")
    suspend fun incrementConfidence(updateId: Long, timestamp: Long = System.currentTimeMillis())

    @Delete
    suspend fun delete(update: PlatformUpdate)
}

@Dao
interface JourneyDao {
    @Query("SELECT * FROM journeys ORDER BY created_at DESC")
    fun getAllJourneys(): Flow<List<Journey>>

    @Query("SELECT * FROM journeys WHERE journey_status = 'ACTIVE' ORDER BY created_at DESC LIMIT 1")
    fun getActiveJourney(): Flow<Journey?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJourney(journey: Journey): Long

    @Query("UPDATE journeys SET journey_status = :status WHERE journeyId = :journeyId")
    suspend fun updateStatus(journeyId: Long, status: String)
}

@Dao
interface ContributionDao {
    @Query("SELECT * FROM user_contributions ORDER BY created_at DESC")
    fun getContributions(): Flow<List<UserContribution>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contribution: UserContribution)
}

@Dao
interface CommunityDao {
    @Query("SELECT * FROM community_updates ORDER BY created_at DESC")
    fun getUpdates(): Flow<List<CommunityUpdate>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(update: CommunityUpdate): Long

    @Query("UPDATE community_updates SET confirmations = confirmations + 1, verified = CASE WHEN confirmations + 1 >= 3 THEN 1 ELSE verified END WHERE communityId = :id")
    suspend fun confirm(id: Long)

    @Delete
    suspend fun delete(update: CommunityUpdate)
}

@Database(
    entities = [Station::class, Train::class, PlatformUpdate::class, DelayUpdate::class, Journey::class, UserContribution::class, CommunityUpdate::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun stationDao(): StationDao
    abstract fun trainDao(): TrainDao
    abstract fun platformUpdateDao(): PlatformUpdateDao
    abstract fun journeyDao(): JourneyDao
    abstract fun contributionDao(): ContributionDao
    abstract fun communityDao(): CommunityDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "namma-railu.db")
                .fallbackToDestructiveMigration()
                .build().also {
                instance = it
            }
        }
    }
}

data class UiState(
    val stations: List<Station> = emptyList(),
    val favorites: List<Station> = emptyList(),
    val trains: List<Train> = emptyList(),
    val platformUpdates: List<PlatformUpdate> = emptyList(),
    val journeys: List<Journey> = emptyList(),
    val activeJourney: Journey? = null,
    val contributions: List<UserContribution> = emptyList(),
    val community: List<CommunityUpdate> = emptyList()
)

class RailuViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.get(application)
    private val userId = "ramnagar-passenger-${UUID.randomUUID().toString().take(5)}"
    private val _message = MutableStateFlow("Ready")
    val message: StateFlow<String> = _message

    val uiState: StateFlow<UiState> = combine(
        db.stationDao().getAllStations(),
        db.stationDao().getFavoriteStations(),
        db.trainDao().getAllTrains(),
        db.platformUpdateDao().getAllUpdates(),
        db.journeyDao().getAllJourneys(),
        db.journeyDao().getActiveJourney(),
        db.contributionDao().getContributions(),
        db.communityDao().getUpdates()
    ) { values ->
        UiState(
            stations = values[0] as List<Station>,
            favorites = values[1] as List<Station>,
            trains = values[2] as List<Train>,
            platformUpdates = values[3] as List<PlatformUpdate>,
            journeys = values[4] as List<Journey>,
            activeJourney = values[5] as Journey?,
            contributions = values[6] as List<UserContribution>,
            community = values[7] as List<CommunityUpdate>
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState())

    init {
        viewModelScope.launch(Dispatchers.IO) { seedIfNeeded() }
    }

    private suspend fun seedIfNeeded() {
        if (db.stationDao().count() == 0) {
            db.stationDao().insertAll(
                listOf(
                    Station(stationName = "Ramanagara", stationCode = "RMGM", latitude = 12.7218, longitude = 77.2815, isFavorite = true),
                    Station(stationName = "Bidadi", stationCode = "BID", latitude = 12.7987, longitude = 77.3849, isFavorite = true),
                    Station(stationName = "Channapatna", stationCode = "CPT", latitude = 12.6518, longitude = 77.2067),
                    Station(stationName = "Kengeri", stationCode = "KGI", latitude = 12.9175, longitude = 77.4838),
                    Station(stationName = "Hejjala", stationCode = "HJL", latitude = 12.8213, longitude = 77.3655),
                    Station(stationName = "Nayandahalli", stationCode = "NYH", latitude = 12.9415, longitude = 77.5251),
                    Station(stationName = "KSR Bengaluru", stationCode = "SBC", latitude = 12.9784, longitude = 77.5696),
                    Station(stationName = "Maddur", stationCode = "MAD", latitude = 12.5840, longitude = 77.0460),
                    Station(stationName = "Mandya", stationCode = "MYA", latitude = 12.5219, longitude = 76.8951),
                    Station(stationName = "Mysuru Junction", stationCode = "MYS", latitude = 12.3076, longitude = 76.6421)
                )
            )
        }
        if (db.trainDao().count() == 0) {
            db.trainDao().insertAll(
                listOf(
                    Train(trainNumber = "06559", trainName = "KSR Bengaluru - Mysuru MEMU", trainType = "MEMU", generalCoachPosition = "FRONT & REAR", ladiesCoachPosition = "MIDDLE"),
                    Train(trainNumber = "06233", trainName = "Bengaluru - Ramanagara Passenger", trainType = "PASSENGER", generalCoachPosition = "REAR", ladiesCoachPosition = "FRONT"),
                    Train(trainNumber = "16220", trainName = "Tirupati - Chamarajanagar Express", trainType = "EXPRESS", generalCoachPosition = "FRONT", ladiesCoachPosition = "MIDDLE"),
                    Train(trainNumber = "16535", trainName = "Gol Gumbaz Express", trainType = "EXPRESS", generalCoachPosition = "REAR", ladiesCoachPosition = "MIDDLE")
                )
            )
        }
    }

    fun toggleFavorite(stationId: Long) = viewModelScope.launch(Dispatchers.IO) {
        db.stationDao().toggleFavorite(stationId)
    }

    fun submitPlatform(stationId: Long, trainId: Long, platform: Int) = viewModelScope.launch(Dispatchers.IO) {
        val existing = db.platformUpdateDao().getRecentUpdate(stationId, trainId, System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(30))
        val id = if (existing != null && existing.platformNumber == platform) {
            db.platformUpdateDao().incrementConfidence(existing.updateId)
            existing.updateId
        } else {
            db.platformUpdateDao().insertPlatformUpdate(PlatformUpdate(stationId = stationId, trainId = trainId, platformNumber = platform, reportedByUserId = userId))
        }
        db.contributionDao().insert(UserContribution(userId = userId, contributionType = "PLATFORM_UPDATE", referenceId = id, pointsEarned = 2))
        _message.value = "Platform update saved"
    }

    fun confirmPlatform(update: PlatformUpdate) = viewModelScope.launch(Dispatchers.IO) {
        db.platformUpdateDao().incrementConfidence(update.updateId)
        db.contributionDao().insert(UserContribution(userId = userId, contributionType = "PLATFORM_CONFIRM", referenceId = update.updateId, pointsEarned = 1))
    }

    fun deletePlatform(update: PlatformUpdate) = viewModelScope.launch(Dispatchers.IO) {
        db.platformUpdateDao().delete(update)
    }

    fun startJourney(from: Station, to: Station, alarmEnabled: Boolean, distanceKm: Int) = viewModelScope.launch(Dispatchers.IO) {
        val journeyId = db.journeyDao().insertJourney(
            Journey(fromStationId = from.stationId, toStationId = to.stationId, journeyDate = System.currentTimeMillis(), alarmEnabled = alarmEnabled, alarmDistanceKm = distanceKm, journeyStatus = "ACTIVE")
        )
        if (alarmEnabled) scheduleAlarm(journeyId, to, distanceKm)
        _message.value = "Journey started: ${from.stationCode} to ${to.stationCode}"
    }

    private fun scheduleAlarm(journeyId: Long, destination: Station, distanceKm: Int) {
        val request = PeriodicWorkRequestBuilder<AlarmWorker>(15, TimeUnit.MINUTES)
            .setInputData(
                workDataOf(
                    "journey_id" to journeyId,
                    "destination_lat" to destination.latitude,
                    "destination_lng" to destination.longitude,
                    "trigger_distance_km" to distanceKm
                )
            )
            .build()
        WorkManager.getInstance(getApplication()).enqueueUniquePeriodicWork("journey_alarm_$journeyId", ExistingPeriodicWorkPolicy.REPLACE, request)
    }

    fun endJourney(journey: Journey) = viewModelScope.launch(Dispatchers.IO) {
        db.journeyDao().updateStatus(journey.journeyId, "COMPLETED")
        WorkManager.getInstance(getApplication()).cancelUniqueWork("journey_alarm_${journey.journeyId}")
    }

    fun addCommunity(type: String, content: String, imageUri: Uri?) = viewModelScope.launch(Dispatchers.IO) {
        val imagePath = imageUri?.let { compressImageToInternalStorage(it) }
        val id = db.communityDao().insert(CommunityUpdate(type = type, content = content, imagePath = imagePath))
        db.contributionDao().insert(UserContribution(userId = userId, contributionType = type.uppercase(), referenceId = id, pointsEarned = if (imagePath != null) 3 else 2))
        _message.value = "Community update added"
    }

    fun confirmCommunity(update: CommunityUpdate) = viewModelScope.launch(Dispatchers.IO) {
        db.communityDao().confirm(update.communityId)
    }

    fun deleteCommunity(update: CommunityUpdate) = viewModelScope.launch(Dispatchers.IO) {
        update.imagePath?.let { runCatching { File(it).delete() } }
        db.communityDao().delete(update)
    }

    private suspend fun compressImageToInternalStorage(uri: Uri): String = withContext(Dispatchers.IO) {
        val resolver = getApplication<Application>().contentResolver
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = android.graphics.ImageDecoder.createSource(resolver, uri)
            android.graphics.ImageDecoder.decodeBitmap(source)
        } else {
            resolver.openInputStream(uri).use { BitmapFactory.decodeStream(it) }
        }
        val scale = (1280f / maxOf(bitmap.width, bitmap.height)).coerceAtMost(1f)
        val outputBitmap = if (scale < 1f) {
            Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).roundToInt(), (bitmap.height * scale).roundToInt(), true)
        } else {
            bitmap
        }
        val dir = File(getApplication<Application>().filesDir, "community_images").apply { mkdirs() }
        val file = File(dir, "update_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { outputBitmap.compress(Bitmap.CompressFormat.JPEG, 72, it) }
        if (outputBitmap != bitmap) outputBitmap.recycle()
        bitmap.recycle()
        file.absolutePath
    }
}

class AlarmWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val destinationLat = inputData.getDouble("destination_lat", 0.0)
        val destinationLng = inputData.getDouble("destination_lng", 0.0)
        val triggerDistance = inputData.getInt("trigger_distance_km", 5)
        if (ActivityCompat.checkSelfPermission(applicationContext, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return Result.retry()
        val location = LocationServices.getFusedLocationProviderClient(applicationContext).lastLocation.await() ?: return Result.retry()
        val results = FloatArray(1)
        Location.distanceBetween(location.latitude, location.longitude, destinationLat, destinationLng, results)
        val distanceKm = results[0] / 1000f
        if (distanceKm <= triggerDistance) {
            showAlarmNotification(distanceKm)
            return Result.success()
        }
        return Result.retry()
    }

    private fun showAlarmNotification(distanceKm: Float) {
        val channelId = "journey_alarm"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Journey Alarms", NotificationManager.IMPORTANCE_HIGH)
            applicationContext.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        if (Build.VERSION.SDK_INT < 33 || ActivityCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(applicationContext).notify(
                1001,
                NotificationCompat.Builder(applicationContext, channelId)
                    .setSmallIcon(android.R.drawable.ic_dialog_map)
                    .setContentTitle("Approaching destination")
                    .setContentText("You are ${distanceKm.roundToInt()} km from your stop.")
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .build()
            )
        }
    }
}

@Composable
fun NammaRailuApp() {
    val context = LocalContext.current
    val vm: RailuViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T = RailuViewModel(context.applicationContext as Application) as T
    })
    val ui by vm.uiState.collectAsState()
    val message by vm.message.collectAsState()
    var screen by remember { mutableStateOf(Screen.Home) }
    var language by remember { mutableStateOf(Language.ENGLISH) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {}

    LaunchedEffect(Unit) {
        val permissions = buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalLanguage provides language) {
        MaterialTheme(
            colorScheme = lightColorScheme(
                primary = RailGreen,
                secondary = RailBlue,
                tertiary = RailOrange,
                surfaceVariant = Color(0xFFF1F8E9),
                onSurfaceVariant = RailGreen
            )
        ) {
            Scaffold(
                topBar = {
                    RailuTopBar(
                        message = message,
                        currentLanguage = language,
                        onLanguageChange = { language = it }
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                        Screen.bottom.forEach { item ->
                            NavigationBarItem(
                                selected = screen == item,
                                onClick = { screen = item },
                                icon = { Icon(item.icon, null) },
                                label = {
                                    Text(
                                        stringResource(item.titleEn, item.titleKn),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                    selectedIconColor = RailGreen,
                                    selectedTextColor = RailGreen,
                                    indicatorColor = Color(0xFFE8F5E9)
                                )
                            )
                        }
                    }
                },
                floatingActionButton = {
                    if (screen == Screen.Community) ExtendedFloatingActionButton(
                        onClick = { screen = Screen.AddCommunity },
                        icon = { Icon(Icons.Default.Add, null) },
                        text = { Text(stringResource("Post", "ಪೋಸ್ಟ್ ಮಾಡಿ")) },
                        containerColor = RailGreen,
                        contentColor = Color.White
                    )
                }
            ) { padding ->
                Surface(
                    Modifier
                        .padding(padding)
                        .fillMaxSize(),
                    color = Color(0xFFF5F5F5)
                ) {
                    when (screen) {
                        Screen.Home -> HomeScreen(ui, vm, onScreen = { screen = it })
                        Screen.Journey -> JourneyScreen(ui, vm)
                        Screen.Platform -> PlatformPingScreen(ui, vm)
                        Screen.Coach -> CoachLayoutScreen(ui, vm)
                        Screen.Community -> CommunityScreen(ui, vm)
                        Screen.Profile -> ProfileScreen(ui, vm, language, onLanguageChange = { language = it })
                        Screen.AddCommunity -> AddCommunityScreen(vm, onDone = { screen = Screen.Community })
                    }
                }
            }
        }
    }
}

enum class Screen(val titleEn: String, val titleKn: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Home("Home", "ಮನೆ", Icons.Default.Home),
    Journey("Journey", "ಪ್ರಯಾಣ", Icons.Default.Commute),
    Platform("Platform", "ಪ್ಲಾಟ್‌ಫಾರ್ಮ್", Icons.Default.Place),
    Coach("Coach", "ಕೋಚ್", Icons.Default.Train),
    Community("Community", "ಸಮುದಾಯ", Icons.Default.Group),
    Profile("Profile", "ಪ್ರೊಫೈಲ್", Icons.Default.Person),
    AddCommunity("Add", "ಸೇರಿಸಿ", Icons.Default.Add);

    companion object {
        val bottom = listOf(Home, Journey, Platform, Coach, Community, Profile)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RailuTopBar(message: String, currentLanguage: Language, onLanguageChange: (Language) -> Unit) {
    TopAppBar(
        title = {
            Column {
                Text(
                    stringResource("Namma-Railu Buddy", "ನಮ್ಮ ರೈಲು ಬಡ್ಡಿ"),
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleLarge
                )
                if (message.isNotBlank() && message != "Ready") {
                    Text(
                        message,
                        style = MaterialTheme.typography.labelSmall,
                        color = RailOrange,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            Icon(
                Icons.Default.DirectionsRailway,
                null,
                Modifier.padding(start = 12.dp, end = 8.dp),
                tint = RailGreen
            )
        },
        actions = {
            TextButton(onClick = {
                onLanguageChange(if (currentLanguage == Language.ENGLISH) Language.KANNADA else Language.ENGLISH)
            }) {
                Text(
                    if (currentLanguage == Language.ENGLISH) "ಕನ್ನಡ" else "EN",
                    color = RailGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White,
            titleContentColor = RailGreen
        )
    )
}

@Composable
fun HomeScreen(ui: UiState, vm: RailuViewModel, onScreen: (Screen) -> Unit) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(Modifier.height(8.dp)) }

        // Live Station Status Announcement
        item {
            StationAnnouncementCard(ui)
        }

        item {
            SectionTitle(stringResource("Quick Actions", "ತ್ವರಿತ ಕ್ರಮಗಳು"))
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                QuickAction(
                    stringResource("Start Journey", "ಪ್ರಯಾಣ ಪ್ರಾರಂಭಿಸಿ"),
                    Icons.Default.Commute,
                    Modifier.weight(1f)
                ) { onScreen(Screen.Journey) }
                QuickAction(
                    stringResource("Platform Ping", "ಪ್ಲಾಟ್‌ಫಾರ್ಮ್ ಪಿಂಗ್"),
                    Icons.Default.Place,
                    Modifier.weight(1f)
                ) { onScreen(Screen.Platform) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                QuickAction(
                    stringResource("Coach Position", "ಕೋಚ್ ಸ್ಥಾನ"),
                    Icons.Default.Train,
                    Modifier.weight(1f)
                ) { onScreen(Screen.Coach) }
                QuickAction(
                    stringResource("Community", "ಸಮುದಾಯ"),
                    Icons.Default.Group,
                    Modifier.weight(1f)
                ) { onScreen(Screen.Community) }
            }
        }

        item {
            SectionTitle(stringResource("Favorite Stations", "ನೆಚ್ಚಿನ ನಿಲ್ದಾಣಗಳು"))
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(if (ui.favorites.isEmpty()) ui.stations.take(5) else ui.favorites) { station ->
                    AssistChip(
                        onClick = { vm.toggleFavorite(station.stationId) },
                        label = { Text("${station.stationName} (${station.stationCode})") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(18.dp)) },
                        colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
                            containerColor = Color.White,
                            labelColor = RailGreen
                        )
                    )
                }
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionTitle(stringResource("Community Updates", "ಸಮುದಾಯ ನವೀಕರಣಗಳು"))
                TextButton(onClick = { onScreen(Screen.Community) }) {
                    Text(stringResource("View All", "ಎಲ್ಲವನ್ನೂ ನೋಡಿ"), color = RailBlue)
                }
            }
        }
        items(ui.community.take(3)) { update ->
            CommunityCard(
                update,
                onConfirm = { vm.confirmCommunity(update) },
                onDelete = { vm.deleteCommunity(update) }
            )
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun StationAnnouncementCard(ui: UiState) {
    // We can simulate "Live" data by picking a station and a train
    val featuredStation = ui.stations.firstOrNull { it.stationCode == "RMGM" }
    val nextTrain = ui.trains.firstOrNull()
    val platformUpdate = if (featuredStation != null && nextTrain != null) {
        ui.platformUpdates.find { it.stationId == featuredStation.stationId && it.trainId == nextTrain.trainId }
    } else null

    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(containerColor = RailGreen),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = RailGold,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        stringResource(" LIVE ", " ಲೈವ್ "),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
                Text(
                    stringResource("Station Announcement", "ನಿಲ್ದಾಣದ ಪ್ರಕಟಣೆ"),
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.DirectionsRailway, null, tint = RailGold, modifier = Modifier.size(20.dp))
            }

            Spacer(Modifier.height(12.dp))

            Text(
                featuredStation?.stationName ?: stringResource("Searching...", "ಹುಡುಕಲಾಗುತ್ತಿದೆ..."),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Train, null, tint = RailGold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    nextTrain?.let { "${it.trainNumber} ${it.trainName}" } ?: "-",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Platform Info
                Surface(
                    modifier = Modifier.weight(1f),
                    color = Color.White.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            stringResource("PLATFORM", "ಪ್ಲಾಟ್‌ಫಾರ್ಮ್"),
                            style = MaterialTheme.typography.labelSmall,
                            color = RailGold
                        )
                        Text(
                            platformUpdate?.platformNumber?.toString() ?: "TBA",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            if (platformUpdate?.isVerified == true) stringResource("Verified", "ದೃಢೀಕರಿಸಲಾಗಿದೆ")
                            else stringResource("Est. Time: 5m", "ಅಂದಾಜು ಸಮಯ: 5 ನಿ"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }

                // Coach Info
                Surface(
                    modifier = Modifier.weight(1f),
                    color = Color.White.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            stringResource("COACH POS.", "ಕೋಚ್ ಸ್ಥಾನ"),
                            style = MaterialTheme.typography.labelSmall,
                            color = RailGold
                        )
                        Text(
                            nextTrain?.generalCoachPosition?.split(" ")?.firstOrNull() ?: "-",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            stringResource("Ladies: Middle", "ಮಹಿಳೆಯರ: ಮಧ್ಯೆ"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickAction(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                color = Color(0xFFE8F5E9),
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, text, tint = RailGreen, modifier = Modifier.size(26.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge,
                color = RailGreen,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
fun JourneyScreen(ui: UiState, vm: RailuViewModel) {
    var fromId by remember(ui.stations) { mutableStateOf(ui.stations.firstOrNull { it.stationCode == "RMGM" }?.stationId ?: 0L) }
    var toId by remember(ui.stations) { mutableStateOf(ui.stations.firstOrNull { it.stationCode == "SBC" }?.stationId ?: 0L) }
    var alarm by remember { mutableStateOf(true) }
    var distance by remember { mutableFloatStateOf(5f) }
    val from = ui.stations.firstOrNull { it.stationId == fromId }
    val to = ui.stations.firstOrNull { it.stationId == toId }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SectionTitle(stringResource("Plan Your Journey", "ನಿಮ್ಮ ಪ್ರಯಾಣವನ್ನು ಯೋಜಿಸಿ")) }
        item {
            StationPicker(stringResource("From", "ಇಂದ"), ui.stations, fromId, onPick = { fromId = it })
        }
        item {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                IconButton(
                    onClick = { val old = fromId; fromId = toId; toId = old },
                    modifier = Modifier.background(RailGreen, CircleShape)
                ) {
                    Icon(Icons.Default.SwapVert, "Swap", tint = Color.White)
                }
            }
        }
        item {
            StationPicker(stringResource("To", "ಗೆ"), ui.stations, toId, onPick = { toId = it })
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = if (alarm) RailOrange.copy(alpha = 0.1f) else Color.LightGray.copy(alpha = 0.1f),
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Alarm, null, tint = if (alarm) RailOrange else Color.Gray)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource("Destination Alarm", "ಗಮ್ಯಸ್ಥಾನದ ಅಲಾರಾಂ"),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                stringResource("Notify when approaching", "ಹತ್ತಿರ ಬಂದಾಗ ಸೂಚಿಸಿ"),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(
                            alarm,
                            onCheckedChange = { alarm = it },
                            colors = androidx.compose.material3.SwitchDefaults.colors(checkedThumbColor = RailOrange)
                        )
                    }
                    if (alarm) {
                        Divider()
                        Text(
                            stringResource(
                                "Trigger at ${distance.roundToInt()} km before destination",
                                "ಗಮ್ಯಸ್ಥಾನಕ್ಕೆ ${distance.roundToInt()} ಕಿಮೀ ಮೊದಲು ಎಚ್ಚರಿಸಿ"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Slider(
                            value = distance,
                            onValueChange = { distance = it },
                            valueRange = 1f..15f,
                            steps = 13,
                            colors = androidx.compose.material3.SliderDefaults.colors(
                                thumbColor = RailOrange,
                                activeTrackColor = RailOrange
                            )
                        )
                    }
                }
            }
        }
        item {
            Button(
                enabled = from != null && to != null && fromId != toId,
                onClick = { vm.startJourney(from!!, to!!, alarm, distance.roundToInt()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = RailGreen)
            ) {
                Icon(Icons.Default.Commute, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource("START JOURNEY", "ಪ್ರಯಾಣ ಪ್ರಾರಂಭಿಸಿ"),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        if (ui.activeJourney != null) {
            item { SectionTitle(stringResource("Active Journey", "ಸಕ್ರಿಯ ಪ್ರಯಾಣ")) }
            item {
                val journey = ui.activeJourney!!
                val a = ui.stations.find { it.stationId == journey.fromStationId }
                val b = ui.stations.find { it.stationId == journey.toStationId }
                InfoCard(
                    "${a?.stationName} → ${b?.stationName}",
                    "${stringResource("Status: Active", "ಸ್ಥಿತಿ: ಸಕ್ರಿಯ")} • ${if (journey.alarmEnabled) "${journey.alarmDistanceKm}km alarm" else "alarm off"}"
                ) {
                    TextButton(onClick = { vm.endJourney(journey) }) {
                        Text(stringResource("END", "ಮುಗಿಸಿ"), color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun Divider(modifier: Modifier = Modifier, color: Color = Color(0xFFEEEEEE)) {
    Box(modifier.background(color))
}

@Composable
fun StationPicker(label: String, stations: List<Station>, selected: Long, onPick: (Long) -> Unit) {
    var query by remember { mutableStateOf("") }
    val visible = stations.filter {
        query.isBlank() || it.stationName.contains(query, true) || it.stationCode.contains(query, true)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = RailGreen, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(label, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium, color = RailGreen)
            }
            OutlinedTextField(
                query,
                { query = it },
                label = { Text(stringResource("Search stations", "ನಿಲ್ದಾಣಗಳನ್ನು ಹುಡುಕಿ")) },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RailGreen,
                    unfocusedBorderColor = Color(0xFFE0E0E0)
                )
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                visible.take(6).forEach { station ->
                    FilterChip(
                        selected = selected == station.stationId,
                        onClick = { onPick(station.stationId) },
                        label = { Text(station.stationCode) },
                        leadingIcon = {
                            if (selected == station.stationId) Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                        },
                        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RailGreen,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun PlatformPingScreen(ui: UiState, vm: RailuViewModel) {
    var stationId by remember(ui.stations) { mutableStateOf(ui.stations.firstOrNull()?.stationId ?: 0L) }
    var trainId by remember(ui.trains) { mutableStateOf(ui.trains.firstOrNull()?.trainId ?: 0L) }
    var platform by remember { mutableIntStateOf(1) }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SectionTitle(stringResource("Platform Ping", "ಪ್ಲಾಟ್‌ಫಾರ್ಮ್ ಪಿಂಗ್")) }
        item {
            StationPicker(stringResource("Select Station", "ನಿಲ್ದಾಣವನ್ನು ಆರಿಸಿ"), ui.stations, stationId, onPick = { stationId = it })
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stringResource("Select Train", "ರೈಲನ್ನು ಆರಿಸಿ"),
                        fontWeight = FontWeight.Bold,
                        color = RailGreen
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ui.trains.forEach { train ->
                            FilterChip(
                                selected = trainId == train.trainId,
                                onClick = { trainId = train.trainId },
                                label = { Text(train.trainNumber) },
                                colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RailBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        stringResource("Current Platform Number", "ಪ್ರಸ್ತುತ ಪ್ಲಾಟ್‌ಫಾರ್ಮ್ ಸಂಖ್ಯೆ"),
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleMedium,
                        color = RailBlue
                    )
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (1..6).forEach { number ->
                            FilterChip(
                                selected = platform == number,
                                onClick = { platform = number },
                                label = { Text("P$number") },
                                modifier = Modifier.padding(horizontal = 4.dp),
                                shape = CircleShape
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        platform.toString(),
                        { platform = it.toIntOrNull()?.coerceIn(1, 20) ?: platform },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text(stringResource("Other platform", "ಇತರ ಪ್ಲಾಟ್‌ಫಾರ್ಮ್")) },
                        modifier = Modifier.width(150.dp),
                        singleLine = true
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { vm.submitPlatform(stationId, trainId, platform) },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = RailBlue)
                    ) {
                        Icon(Icons.Default.Upload, null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource("UPDATE PLATFORM", "ಪ್ಲಾಟ್‌ಫಾರ್ಮ್ ನವೀಕರಿಸಿ"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { SectionTitle(stringResource("Community Updates", "ಸಮುದಾಯದ ನವೀಕರಣಗಳು")) }
        items(ui.platformUpdates) { update ->
            val station = ui.stations.find { it.stationId == update.stationId }
            val train = ui.trains.find { it.trainId == update.trainId }
            PlatformCard(update, station, train, onConfirm = { vm.confirmPlatform(update) }, onDelete = { vm.deletePlatform(update) })
        }
    }
}

@Composable
fun PlatformCard(update: PlatformUpdate, station: Station?, train: Train?, onConfirm: () -> Unit, onDelete: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = RailBlue,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        update.platformNumber.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "${train?.trainNumber} - ${station?.stationName}",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${update.confidenceScore} ${stringResource("Confirmations", "ದೃಢೀಕರಣಗಳು")}${if (update.isVerified) " • ✓" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (update.isVerified) RailGreen else Color.Gray
                )
            }
            IconButton(onClick = onConfirm) {
                Icon(Icons.Default.ThumbUp, null, tint = RailBlue)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, null, tint = Color.Gray)
            }
        }
    }
}

@Composable
fun CoachLayoutScreen(ui: UiState, vm: RailuViewModel) {
    var selectedTrain by remember(ui.trains) { mutableStateOf(ui.trains.firstOrNull()?.trainId ?: 0L) }
    val train = ui.trains.find { it.trainId == selectedTrain }
    val coaches = remember(train) { buildCoachList(train) }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SectionTitle(stringResource("Coach Position", "ಕೋಚ್ ಸ್ಥಾನ")) }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stringResource("Select Train", "ರೈಲನ್ನು ಆರಿಸಿ"),
                        fontWeight = FontWeight.Bold,
                        color = RailGreen
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ui.trains.forEach { item ->
                            FilterChip(
                                selected = selectedTrain == item.trainId,
                                onClick = { selectedTrain = item.trainId },
                                label = { Text(item.trainNumber) },
                                colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = RailGreen,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = PlatformGrey),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DirectionsRailway, null, tint = RailGold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource("Train: ", "ರೈಲು: ") + (train?.trainNumber ?: "-"),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            stringResource("Platform Side", "ಪ್ಲಾಟ್‌ಫಾರ್ಮ್ ಕಡೆಗೆ"),
                            color = Color.White.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(coaches) { coach -> CoachBox(coach) }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stringResource(
                            "Engine side is shown first. General: ${train?.generalCoachPosition ?: "-"} • Ladies: ${train?.ladiesCoachPosition ?: "-"}",
                            "ಇಂಜಿನ್ ಭಾಗವನ್ನು ಮೊದಲು ತೋರಿಸಲಾಗಿದೆ. ಜನರಲ್: ${train?.generalCoachPosition ?: "-"} • ಮಹಿಳೆಯರ: ${train?.ladiesCoachPosition ?: "-"}"
                        ),
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource("Legend", "ಸೂಚನೆ"), fontWeight = FontWeight.ExtraBold, color = RailGreen)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LegendRow(RailGreen, stringResource("General", "ಸಾಮಾನ್ಯ"))
                            LegendRow(LadiesPink, stringResource("Ladies", "ಮಹಿಳೆಯರ"))
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LegendRow(RailBlue, stringResource("Reserved", "ಕಾಯ್ದಿರಿಸಿದ"))
                            LegendRow(RailOrange, stringResource("Engine", "ಇಂಜಿನ್"))
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        train?.let { vm.addCommunity("COACH_POSITION", "Confirmed ${it.trainNumber} coach layout", null) }
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = RailGreen)
                ) {
                    Icon(Icons.Default.Check, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource("CORRECT", "ಸರಿಯಾಗಿದೆ"))
                }
                OutlinedButton(
                    onClick = {
                        train?.let { vm.addCommunity("COACH_POSITION", "Coach position needs update for ${it.trainNumber}", null) }
                    },
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = RailOrange)
                ) {
                    Icon(Icons.Default.Edit, null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource("UPDATE", "ನವೀಕರಿಸಿ"))
                }
            }
        }
    }
}

data class CoachUi(val label: String, val number: String, val color: Color)

fun buildCoachList(train: Train?): List<CoachUi> {
    val base = mutableListOf(CoachUi("ENG", "Front", RailOrange))
    val generalFront = train?.generalCoachPosition?.contains("FRONT", true) == true
    val generalRear = train?.generalCoachPosition?.contains("REAR", true) == true
    if (generalFront) base += CoachUi("GEN", "G1", RailGreen)
    base += listOf(CoachUi("RES", "S1", RailBlue), CoachUi("RES", "S2", RailBlue))
    base += CoachUi("LADIES", "L1", LadiesPink)
    base += listOf(CoachUi("RES", "S3", RailBlue), CoachUi("RES", "S4", RailBlue))
    if (generalRear || !generalFront) base += CoachUi("GEN", "G2", RailGreen)
    return base
}

@Composable
fun CoachBox(coach: CoachUi) {
    Card(
        Modifier.width(70.dp).height(120.dp),
        colors = CardDefaults.cardColors(containerColor = coach.color),
        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
    ) {
        Column(
            Modifier.fillMaxSize().padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                Modifier.fillMaxWidth().height(15.dp).background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(2.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Windows simulation
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) { Box(Modifier.size(4.dp).background(Color.White.copy(alpha = 0.5f))) }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    coach.label,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    coach.number,
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(Icons.Default.DirectionsRailway, null, tint = Color.White.copy(alpha = 0.3f), modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
fun LegendRow(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(18.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(label)
    }
}

@Composable
fun CommunityScreen(ui: UiState, vm: RailuViewModel) {
    var filter by remember { mutableStateOf("ALL") }
    val updates = ui.community.filter { filter == "ALL" || it.type == filter }

    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(Modifier.height(8.dp)) }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Group, null, tint = RailGreen, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                SectionTitle(stringResource("Community Feed", "ಸಮುದಾಯ ಫೀಡ್"))
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("ALL", "PLATFORM", "DELAY", "COACH_POSITION")) { item ->
                    FilterChip(
                        selected = filter == item,
                        onClick = { filter = item },
                        label = { Text(stringResource(item.replace('_', ' '), translateType(item))) },
                        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RailGreen,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        item {
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Stat("${ui.community.size}", stringResource("Updates", "ನವೀಕರಣಗಳು"))
                    Divider(Modifier.width(1.dp).height(30.dp), Color.LightGray)
                    Stat("${ui.contributions.sumOf { it.pointsEarned }}", stringResource("Points", "ಅಂಕಗಳು"))
                    Divider(Modifier.width(1.dp).height(30.dp), Color.LightGray)
                    Stat("${ui.community.count { it.verified }}", stringResource("Verified", "ದೃಢೀಕರಿಸಲಾಗಿದೆ"))
                }
            }
        }

        if (updates.isEmpty()) {
            item {
                Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    Text(
                        stringResource("No updates found in this category", "ಈ ವರ್ಗದಲ್ಲಿ ಯಾವುದೇ ನವೀಕರಣಗಳು ಕಂಡುಬಂದಿಲ್ಲ"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            }
        }

        items(updates) { update ->
            CommunityCard(
                update,
                onConfirm = { vm.confirmCommunity(update) },
                onDelete = { vm.deleteCommunity(update) }
            )
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun translateType(type: String): String {
    return when (type) {
        "ALL" -> "ಎಲ್ಲವೂ"
        "PLATFORM" -> "ಪ್ಲಾಟ್‌ಫಾರ್ಮ್"
        "DELAY" -> "ವಿಳಂಬ"
        "COACH_POSITION" -> "ಕೋಚ್ ಸ್ಥಾನ"
        else -> type
    }
}

@Composable
fun AddCommunityScreen(vm: RailuViewModel, onDone: () -> Unit) {
    var type by remember { mutableStateOf("PLATFORM") }
    var content by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { imageUri = it }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionTitle(stringResource("Add Community Update", "ಸಮುದಾಯದ ನವೀಕರಣವನ್ನು ಸೇರಿಸಿ"))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource("Update Category", "ನವೀಕರಣ ವರ್ಗ"), fontWeight = FontWeight.Bold, color = RailGreen)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("PLATFORM", "DELAY", "COACH_POSITION").forEach { item ->
                        FilterChip(
                            selected = type == item,
                            onClick = { type = item },
                            label = { Text(stringResource(item.replace('_', ' '), translateType(item))) },
                            colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RailGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text(stringResource("Describe the update...", "ನವೀಕರಣವನ್ನು ವಿವರಿಸಿ...")) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            shape = RoundedCornerShape(12.dp),
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RailGreen
            )
        )

        imageUri?.let {
            AsyncImage(
                model = it,
                contentDescription = "Selected image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { launcher.launch("image/*") },
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Image, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (imageUri == null) stringResource("Add Photo", "ಫೋಟೋ ಸೇರಿಸಿ")
                    else stringResource("Change Photo", "ಫೋಟೋ ಬದಲಿಸಿ")
                )
            }
            if (imageUri != null) {
                IconButton(onClick = { imageUri = null }) {
                    Icon(Icons.Default.Delete, null, tint = Color.Red)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Button(
            enabled = content.isNotBlank(),
            onClick = { vm.addCommunity(type, content.trim(), imageUri); onDone() },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = RailGreen)
        ) {
            Icon(Icons.Default.Upload, null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource("POST UPDATE", "ನವೀಕರಣವನ್ನು ಪೋಸ್ಟ್ ಮಾಡಿ"), fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource("CANCEL", "ರದ್ದುಗೊಳಿಸಿ"), color = Color.Gray)
        }
    }
}

@Composable
fun CommunityCard(update: CommunityUpdate, onConfirm: () -> Unit, onDelete: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Surface(
                    color = when (update.type) {
                        "COACH_POSITION" -> RailGreen.copy(alpha = 0.1f)
                        "DELAY" -> RailOrange.copy(alpha = 0.1f)
                        else -> RailBlue.copy(alpha = 0.1f)
                    },
                    shape = CircleShape,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when (update.type) {
                                "COACH_POSITION" -> Icons.Default.Train
                                "DELAY" -> Icons.Default.Alarm
                                else -> Icons.Default.Place
                            },
                            contentDescription = null,
                            tint = when (update.type) {
                                "COACH_POSITION" -> RailGreen
                                "DELAY" -> RailOrange
                                else -> RailBlue
                            }
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(update.type.replace('_', ' '), translateType(update.type)),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black
                    )
                    Text(
                        "${update.confirmations} ${stringResource("confirmations", "ದೃಢೀಕರಣಗಳು")}${if (update.verified) " • " + stringResource("Verified", "ದೃಢೀಕರಿಸಲಾಗಿದೆ") else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (update.verified) RailGreen else Color.Gray
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Delete", tint = Color.Gray.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
                }
            }

            Text(
                update.content,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF333333)
            )

            update.imagePath?.let { path ->
                AsyncImage(
                    model = File(path),
                    contentDescription = "Update image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource("Was this helpful?", "ಇದು ಸಹಾಯಕವಾಗಿದೆಯೇ?"),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    modifier = Modifier.padding(end = 8.dp)
                )
                TextButton(
                    onClick = onConfirm,
                    colors = androidx.compose.material3.ButtonDefaults.textButtonColors(contentColor = RailBlue),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.background(RailBlue.copy(alpha = 0.05f))
                ) {
                    Icon(Icons.Default.ThumbUp, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource("CONFIRM", "ದೃಢೀಕರಿಸಿ"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(ui: UiState, vm: RailuViewModel, currentLanguage: Language, onLanguageChange: (Language) -> Unit) {
    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = RailGreen),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box {
                        Surface(
                            modifier = Modifier.size(90.dp),
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(50.dp))
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(28.dp),
                            shape = CircleShape,
                            color = RailGold
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Edit, null, tint = RailGreen, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        stringResource("Passenger: Ramnagar", "ಪ್ರಯಾಣಿಕರು: ರಾಮನಗರ"),
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        stringResource("Elite Community Contributor", "ಗಣ್ಯ ಸಮುದಾಯ ಕೊಡುಗೆದಾರ"),
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, tint = RailGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            stringResource("Current: Near Ramanagara", "ಪ್ರಸ್ತುತ: ರಾಮನಗರ ಹತ್ತಿರ"),
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        item { SectionTitle(stringResource("Contribution Statistics", "ಕೊಡುಗೆ ಅಂಕಿಅಂಶಗಳು")) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    "${ui.contributions.count { it.contributionType.contains("PLATFORM") }}",
                    stringResource("Platforms", "ಪ್ಲಾಟ್‌ಫಾರ್ಮ್‌ಗಳು"),
                    Modifier.weight(1f)
                )
                StatCard(
                    "${ui.contributions.count { it.contributionType.contains("COACH") }}",
                    stringResource("Coach Pos.", "ಕೋಚ್ ಸ್ಥಾನ"),
                    Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    "${ui.community.count { it.type == "DELAY" }}",
                    stringResource("Delay Info", "ವಿಳಂಬ ಮಾಹಿತಿ"),
                    Modifier.weight(1f)
                )
                StatCard(
                    "${ui.contributions.sumOf { it.pointsEarned }}",
                    stringResource("Total Points", "ಒಟ್ಟು ಅಂಕಗಳು"),
                    Modifier.weight(1f),
                    highlight = true
                )
            }
        }

        item { SectionTitle(stringResource("Preferences", "ಆದ್ಯತೆಗಳು")) }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
            ) {
                Column {
                    PreferenceItem(
                        icon = Icons.Default.SwapVert,
                        title = stringResource("App Language", "ಅಪ್ಲಿಕೇಶನ್ ಭಾಷೆ"),
                        subtitle = if (currentLanguage == Language.ENGLISH) "English" else "ಕನ್ನಡ",
                        onClick = {
                            onLanguageChange(if (currentLanguage == Language.ENGLISH) Language.KANNADA else Language.ENGLISH)
                        }
                    )
                    Divider()
                    PreferenceItem(
                        icon = Icons.Default.Alarm,
                        title = stringResource("Notification Alerts", "ಅಧಿಸೂಚನೆ ಎಚ್ಚರಿಕೆಗಳು"),
                        subtitle = stringResource("Enabled", "ಸಕ್ರಿಯಗೊಳಿಸಲಾಗಿದೆ"),
                        showToggle = true
                    )
                    Divider()
                    PreferenceItem(
                        icon = Icons.Default.Place,
                        title = stringResource("Location History", "ಸ್ಥಳದ ಇತಿಹಾಸ"),
                        subtitle = stringResource("Only for journey alarms", "ಪ್ರಯಾಣದ ಅಲಾರಾಂಗಾಗಿ ಮಾತ್ರ"),
                        showToggle = true
                    )
                }
            }
        }

        item {
            Text(
                "Namma-Railu Buddy v1.0.0-Stable",
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun PreferenceItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit = {},
    showToggle: Boolean = false
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = RailGreen, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
        if (showToggle) {
            Switch(checked = true, onCheckedChange = {}, colors = androidx.compose.material3.SwitchDefaults.colors(checkedThumbColor = RailGreen))
        } else {
            Icon(Icons.Default.SwapVert, null, tint = Color.LightGray, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        color = RailGreen,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
fun InfoCard(title: String, subtitle: String, trailing: @Composable RowScope.() -> Unit) {
    ElevatedCard {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium)
            }
            trailing()
        }
    }
}

@Composable
fun Stat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun StatCard(value: String, label: String, modifier: Modifier = Modifier, highlight: Boolean = false) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) RailGold.copy(alpha = 0.1f) else Color.White
        ),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (highlight) RailGold else Color(0xFFEEEEEE))
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (highlight) RailOrange else RailGreen
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
        }
    }
}
