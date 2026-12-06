package com.charan.officetracker.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.charan.officetracker.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

data class FriendDetail(
    val friend: FriendEntity,
    val month: YearMonth,
    val today: LocalDate,
    val theirDays: Map<LocalDate, DayEntity>,
    val myDays: Map<LocalDate, DayEntity>,
) {
    val theirStats = MonthStats.from(theirDays, null, today, month)
    val myStats = MonthStats.from(myDays, null, today, month)
    /** Days where you're both in office (marked, or planned and not yet marked). */
    val together: List<LocalDate> = theirDays.filter { (date, d) -> isOfficeDayOn(date, d) && isOfficeDayOn(date, myDays[date]) }.keys.sorted()
}

class FriendsViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = TrackerDatabase.get(app).dao()
    private val today = LocalDate.now()

    val friends: StateFlow<List<FriendEntity>> = dao.friends().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val settingsRepository = SettingsRepository(app)
    val settings: StateFlow<AppSettings> = settingsRepository.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    /** Share ids currently syncing (for spinners), plus "me" while uploading / setting up. */
    private val _busy = MutableStateFlow<Set<String>>(emptySet())
    val busy: StateFlow<Set<String>> = _busy

    private val selectedId = MutableStateFlow<String?>(null)
    private val month = MutableStateFlow(YearMonth.from(today))
    val selected: StateFlow<String?> = selectedId

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message
    fun clearMessage() { _message.value = null }

    @OptIn(ExperimentalCoroutinesApi::class)
    val detail: StateFlow<FriendDetail?> = combine(selectedId, month) { id, ym -> id to ym }
        .flatMapLatest { (id, ym) ->
            if (id == null) flowOf(null)
            else combine(dao.friend(id), dao.friendDays(id), dao.daysBetween(ym.atDay(1).toString(), ym.atEndOfMonth().toString())) { friend, theirs, mine ->
                friend?.let {
                    FriendDetail(
                        friend = it,
                        month = ym,
                        today = today,
                        theirDays = theirs.filter { d -> d.date.startsWith(ym.toString()) }.toDateMap { d -> d.toDay() },
                        myDays = mine.toDateMap { d -> d },
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun open(shareId: String) { selectedId.value = shareId; month.value = YearMonth.from(today) }
    fun close() { selectedId.value = null }
    fun previousMonth() = month.update { it.minusMonths(1) }
    fun nextMonth() = month.update { it.plusMonths(1) }

    suspend fun createShareFile(includeAttendance: Boolean): File = FriendShare.createShareFile(getApplication(), includeAttendance)

    fun importFile(uri: Uri) = viewModelScope.launch {
        _message.value = runCatching { FriendShare.import(getApplication(), uri) }
            .fold({ "Imported $it's calendar." }, { "Couldn't import: ${it.message}" })
    }

    /** First-time setup: creates our Drive folder and uploads our calendar into it. */
    fun setUpDrive(token: String) = drive(ME, "Drive folder ready. Open it and share it with your friends (Viewer).") {
        DriveSync.uploadMine(getApplication(), token)
        DriveSync.schedule(getApplication(), true)
        settingsRepository.setDriveAutoUpload(true)
        null
    }

    fun uploadNow(token: String) = drive(ME, "Your calendar was uploaded to Drive.") {
        DriveSync.uploadMine(getApplication(), token)
        null
    }

    fun setDriveAutoUpload(enabled: Boolean) = viewModelScope.launch {
        settingsRepository.setDriveAutoUpload(enabled)
        DriveSync.schedule(getApplication(), enabled)
    }

    fun setDriveIncludeAttendance(include: Boolean) = viewModelScope.launch { settingsRepository.setDriveIncludeAttendance(include) }

    /** Links friends from a Drive folder link they shared with us. */
    fun addFromDrive(token: String, link: String) {
        val folderId = DriveApi.parseFolderId(link)
        if (folderId == null) {
            _message.value = "That doesn't look like a Google Drive folder link."
            return
        }
        drive(ADDING, null) {
            val names = DriveSync.addFriendsFromFolder(getApplication(), token, folderId)
            "Added ${names.joinToString()}. Tap Sync any time to get their latest plan."
        }
    }

    /** Fetches the newest file from the friend's Drive folder. */
    fun syncFriend(token: String, shareId: String) = drive(shareId, null) {
        val friend = dao.friendOnce(shareId) ?: error("Friend not found")
        "${DriveSync.syncFriend(getApplication(), token, friend)}'s calendar is up to date."
    }

    private fun drive(key: String, successMessage: String?, block: suspend () -> String?) = viewModelScope.launch {
        _busy.update { it + key }
        _message.value = runCatching { block() }.fold(
            { it ?: successMessage },
            { e ->
                when ((e as? DriveApi.DriveException)?.code) {
                    401, 403 -> "Google Drive refused access. Make sure the folder is shared with your Google account."
                    404 -> "Folder not found, or it isn't shared with your Google account."
                    else -> e.message ?: "Drive sync failed."
                }
            },
        )
        _busy.update { it - key }
    }

    fun delete(shareId: String) = viewModelScope.launch {
        dao.deleteFriendDays(shareId)
        dao.deleteFriend(shareId)
        if (selectedId.value == shareId) selectedId.value = null
    }

    companion object {
        const val ME = "me"
        const val ADDING = "adding"
    }

    private fun <T> List<T>.toDateMap(map: (T) -> DayEntity): Map<LocalDate, DayEntity> =
        mapNotNull { item -> val d = map(item); runCatching { LocalDate.parse(d.date) }.getOrNull()?.let { it to d } }.toMap()
}
