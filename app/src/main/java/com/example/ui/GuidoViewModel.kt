package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AuthPreferences
import com.example.data.AuthState
import com.example.data.BonItem
import com.example.data.DayData
import com.example.data.GuidoCalculations
import com.example.data.GuidoDatabase
import com.example.data.GuidoRepository
import com.example.data.MenuItemEntity
import com.example.data.PeriodRange
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GuidoUiState(
    val auth: AuthState = AuthState(),
    val loginError: String = "",
    val selectedDate: String = GuidoCalculations.getToday(),
    val menuItems: List<MenuItemEntity> = emptyList(),
    val daysMap: Map<String, DayData> = emptyMap(),
    val bons: List<BonItem> = emptyList(),
    val dashRange: PeriodRange = PeriodRange.SEVEN_DAYS,
    val inputQuery: String = "",
    val inputFilterCat: String = "SEMUA",
    val menuQuery: String = "",
    val menuFilterCat: String = "SEMUA",
    val onlineSearch: String = "",
    val onlineQty: Map<String, Int> = emptyMap(),
    val bonSearch: String = "",
    val bonQty: Map<String, Int> = emptyMap(),
    val diskonSavedMsg: String = "",
    val toastMsg: String = ""
) {
    val currentDay: DayData
        get() = daysMap[selectedDate] ?: DayData(selectedDate)

    val sortedMenuItems: List<MenuItemEntity>
        get() = menuItems.sortedWith(GuidoCalculations.itemComparator)
}

private data class LocalUiState(
    val auth: AuthState,
    val loginError: String = "",
    val selectedDate: String,
    val dashRange: PeriodRange = PeriodRange.SEVEN_DAYS,
    val inputQuery: String = "",
    val inputFilterCat: String = "SEMUA",
    val menuQuery: String = "",
    val menuFilterCat: String = "SEMUA",
    val onlineSearch: String = "",
    val onlineQty: Map<String, Int> = emptyMap(),
    val bonSearch: String = "",
    val bonQty: Map<String, Int> = emptyMap(),
    val diskonSavedMsg: String = "",
    val toastMsg: String = ""
)

class GuidoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GuidoRepository(
        dao = GuidoDatabase.getInstance(application).guidoDao(),
        authPrefs = AuthPreferences(application)
    )

    private val localState = MutableStateFlow(
        LocalUiState(
            auth = repository.readAuthState(),
            selectedDate = repository.getSelectedDate()
        )
    )

    val uiState: StateFlow<GuidoUiState> = combine(
        localState,
        repository.menuItems,
        repository.dayDataMap,
        repository.bons
    ) { local, menu, days, bons ->
        GuidoUiState(
            auth = local.auth,
            loginError = local.loginError,
            selectedDate = local.selectedDate,
            menuItems = menu,
            daysMap = days,
            bons = bons,
            dashRange = local.dashRange,
            inputQuery = local.inputQuery,
            inputFilterCat = local.inputFilterCat,
            menuQuery = local.menuQuery,
            menuFilterCat = local.menuFilterCat,
            onlineSearch = local.onlineSearch,
            onlineQty = local.onlineQty,
            bonSearch = local.bonSearch,
            bonQty = local.bonQty,
            diskonSavedMsg = local.diskonSavedMsg,
            toastMsg = local.toastMsg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GuidoUiState(
            auth = localState.value.auth,
            selectedDate = localState.value.selectedDate
        )
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun attemptLogin(username: String, password: String) {
        when (val res = repository.attemptLogin(username, password)) {
            is AuthPreferences.LoginResult.Success -> {
                localState.update { it.copy(auth = res.state, loginError = "") }
            }
            is AuthPreferences.LoginResult.Error -> {
                localState.update { it.copy(loginError = res.message) }
            }
        }
    }

    fun clearLoginError() {
        if (localState.value.loginError.isNotEmpty()) {
            localState.update { it.copy(loginError = "") }
        }
    }

    fun logout() {
        val nextAuth = repository.logout()
        localState.update { it.copy(auth = nextAuth, loginError = "") }
    }

    fun resetLogin() {
        val nextAuth = repository.resetLogin()
        localState.update { it.copy(auth = nextAuth, loginError = "") }
    }

    fun selectDate(dateStr: String) {
        if (dateStr.isBlank()) return
        repository.setSelectedDate(dateStr)
        localState.update {
            it.copy(
                selectedDate = dateStr,
                inputQuery = "",
                inputFilterCat = "SEMUA"
            )
        }
    }

    fun selectToday() {
        selectDate(GuidoCalculations.getToday())
    }

    fun setDashRange(range: PeriodRange) {
        localState.update { it.copy(dashRange = range) }
    }

    fun setInputQuery(q: String) {
        localState.update { it.copy(inputQuery = q) }
    }

    fun setInputFilterCat(cat: String) {
        localState.update { it.copy(inputFilterCat = cat) }
    }

    fun setMenuQuery(q: String) {
        localState.update { it.copy(menuQuery = q) }
    }

    fun setMenuFilterCat(cat: String) {
        localState.update { it.copy(menuFilterCat = cat) }
    }

    fun addSale(itemId: String) {
        val date = localState.value.selectedDate
        viewModelScope.launch { repository.deltaSales(date, itemId, +1) }
    }

    fun minSale(itemId: String) {
        val date = localState.value.selectedDate
        viewModelScope.launch { repository.deltaSales(date, itemId, -1) }
    }

    fun addTamu(itemId: String) {
        val date = localState.value.selectedDate
        viewModelScope.launch { repository.deltaTamu(date, itemId, +1) }
    }

    fun minTamu(itemId: String) {
        val date = localState.value.selectedDate
        viewModelScope.launch { repository.deltaTamu(date, itemId, -1) }
    }

    fun saveDiscountsAndQris(
        min: Long,
        mak: Long,
        rok: Long,
        qris: Long,
        showConfirmation: Boolean
    ) {
        val date = localState.value.selectedDate
        viewModelScope.launch {
            repository.updateDiscountsAndQris(date, min, mak, rok, qris)
            if (showConfirmation) {
                val msg = "Diskon & QRIS tersimpan untuk ${GuidoCalculations.fmtTgl(date)}"
                localState.update { it.copy(diskonSavedMsg = msg) }
                delay(2500)
                localState.update { cur ->
                    if (cur.diskonSavedMsg == msg) cur.copy(diskonSavedMsg = "") else cur
                }
            }
        }
    }

    fun setOnlineSearch(q: String) {
        localState.update { it.copy(onlineSearch = q) }
    }

    fun onlineInc(itemId: String) {
        localState.update { s ->
            val m = s.onlineQty.toMutableMap()
            m[itemId] = (m[itemId] ?: 0) + 1
            s.copy(onlineQty = m)
        }
    }

    fun onlineDec(itemId: String) {
        localState.update { s ->
            val cur = s.onlineQty[itemId] ?: 0
            if (cur <= 0) return@update s
            val m = s.onlineQty.toMutableMap()
            if (cur - 1 == 0) m.remove(itemId) else m[itemId] = cur - 1
            s.copy(onlineQty = m)
        }
    }

    fun addManualOnlineOrder(total: Long, note: String): Boolean {
        if (total <= 0L) {
            emitToast("Isi Total Checkout dulu")
            return false
        }
        val date = localState.value.selectedDate
        val items = localState.value.onlineQty.filterValues { it > 0 }
        viewModelScope.launch {
            repository.addManualOnlineOrder(date, total, note, items)
        }
        localState.update { it.copy(onlineQty = emptyMap(), onlineSearch = "") }
        return true
    }

    fun deleteManualOnlineOrder(orderId: String) {
        val date = localState.value.selectedDate
        viewModelScope.launch { repository.deleteManualOnlineOrder(date, orderId) }
    }

    fun setBonSearch(q: String) {
        localState.update { it.copy(bonSearch = q) }
    }

    fun bonInc(itemId: String) {
        localState.update { s ->
            val m = s.bonQty.toMutableMap()
            m[itemId] = (m[itemId] ?: 0) + 1
            s.copy(bonQty = m)
        }
    }

    fun bonDec(itemId: String) {
        localState.update { s ->
            val cur = s.bonQty[itemId] ?: 0
            if (cur <= 0) return@update s
            val m = s.bonQty.toMutableMap()
            if (cur - 1 == 0) m.remove(itemId) else m[itemId] = cur - 1
            s.copy(bonQty = m)
        }
    }

    fun addBon(nama: String, diskonInput: Long): Boolean {
        val trimmed = nama.trim()
        if (trimmed.isEmpty()) {
            emitToast("Isi nama yang bon dulu")
            return false
        }
        val qtyMap = localState.value.bonQty.filterValues { it > 0 }
        if (qtyMap.isEmpty()) {
            emitToast("Pilih item yang di-bon dulu, pencet +")
            return false
        }
        val itemMap = uiState.value.menuItems.associateBy { it.id }
        val gross = qtyMap.entries.sumOf { (id, qty) ->
            qty * (itemMap[id]?.price ?: 0L)
        }
        val diskon = diskonInput.coerceIn(0L, gross)
        val date = localState.value.selectedDate
        viewModelScope.launch {
            repository.addBon(date, trimmed, gross, diskon, qtyMap)
        }
        localState.update { it.copy(bonQty = emptyMap(), bonSearch = "") }
        return true
    }

    fun markBonLunas(bonId: String) {
        val date = localState.value.selectedDate
        viewModelScope.launch { repository.markBonLunas(bonId, date) }
    }

    fun deleteBon(bonId: String) {
        val date = localState.value.selectedDate
        viewModelScope.launch { repository.deleteBon(bonId, date) }
    }

    fun updateMenuItem(item: MenuItemEntity) {
        viewModelScope.launch { repository.updateMenuItem(item) }
    }

    fun deleteMenuItem(id: String) {
        viewModelScope.launch { repository.deleteMenuItem(id) }
    }

    fun addMenuItem(name: String, cat: String, price: Long): Boolean {
        if (name.trim().isEmpty()) {
            emitToast("Isi nama menu")
            return false
        }
        viewModelScope.launch {
            repository.addMenuItem(name.trim(), cat, price)
        }
        emitToast("Menu ditambah")
        return true
    }

    fun resetMenuToDefault() {
        viewModelScope.launch {
            repository.resetMenuToDefault()
        }
        emitToast("Menu dikembalikan ke 28 menu awal")
    }

    fun emitToast(msg: String) {
        localState.update { it.copy(toastMsg = msg) }
    }

    fun clearToast() {
        if (localState.value.toastMsg.isNotEmpty()) {
            localState.update { it.copy(toastMsg = "") }
        }
    }
}
