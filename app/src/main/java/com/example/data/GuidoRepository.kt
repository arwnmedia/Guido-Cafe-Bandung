package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlin.math.max

class GuidoRepository(
    private val dao: GuidoDao,
    private val authPrefs: AuthPreferences
) {
    private val json = Json { ignoreUnknownKeys = true }

    val menuItems: Flow<List<MenuItemEntity>> = dao.observeMenuItems()

    val dayDataMap: Flow<Map<String, DayData>> = dao.observeDayEntries().map { entries ->
        entries.associate { entity -> entity.date to entity.toDomain() }
    }

    val bons: Flow<List<BonItem>> = dao.observeBons().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun ensureSeeded() {
        if (dao.menuItemCount() == 0) {
            dao.insertMenuItems(GuidoDefaults.createSeedEntities())
        }
    }

    fun readAuthState(): AuthState = authPrefs.readAuthState()
    fun getSelectedDate(): String = authPrefs.getSelectedDate()
    fun setSelectedDate(date: String) = authPrefs.setSelectedDate(date)
    fun attemptLogin(u: String, p: String) = authPrefs.attemptLogin(u, p)
    fun logout() = authPrefs.logout()
    fun resetLogin() = authPrefs.resetLogin()

    suspend fun resetMenuToDefault() {
        dao.clearMenuItems()
        dao.insertMenuItems(GuidoDefaults.createSeedEntities())
    }

    suspend fun addMenuItem(name: String, cat: String, price: Long) {
        val id = "m${System.currentTimeMillis()}"
        val item = MenuItemEntity(
            id = id,
            cat = cat,
            name = name.trim(),
            price = price,
            priceOnline = price,
            stockAwal = 0,
            masuk = 0,
            ret = 0,
            sortIndex = Int.MAX_VALUE
        )
        dao.insertMenuItem(item)
    }

    suspend fun updateMenuItem(updated: MenuItemEntity) {
        dao.insertMenuItem(updated)
    }

    suspend fun deleteMenuItem(id: String) {
        dao.deleteMenuItemById(id)
        dao.getAllDayEntries().forEach { entry ->
            val d = entry.toDomain()
            val newSales = d.sales.toMutableMap().apply { remove(id) }
            val newSalesOnline = d.salesOnline.toMutableMap().apply { remove(id) }
            val newTamu = d.tamu.toMutableMap().apply { remove(id) }
            dao.upsertDayEntry(
                d.copy(sales = newSales, salesOnline = newSalesOnline, tamu = newTamu).toEntity()
            )
        }
    }

    suspend fun deltaSales(date: String, itemId: String, delta: Int) {
        val d = getOrCreateDay(date)
        val cur = d.sales[itemId] ?: 0
        val next = max(0, cur + delta)
        val updatedMap = d.sales.toMutableMap().apply {
            if (next == 0) remove(itemId) else put(itemId, next)
        }
        dao.upsertDayEntry(d.copy(sales = updatedMap).toEntity())
    }

    suspend fun deltaTamu(date: String, itemId: String, delta: Int) {
        val d = getOrCreateDay(date)
        val cur = d.tamu[itemId] ?: 0
        val next = max(0, cur + delta)
        val updatedMap = d.tamu.toMutableMap().apply {
            if (next == 0) remove(itemId) else put(itemId, next)
        }
        dao.upsertDayEntry(d.copy(tamu = updatedMap).toEntity())
    }

    suspend fun updateDiscountsAndQris(date: String, min: Long, mak: Long, rok: Long, qris: Long) {
        val d = getOrCreateDay(date)
        dao.upsertDayEntry(
            d.copy(
                disc = DiscountData(min = min, mak = mak, rok = rok),
                qris = qris
            ).toEntity()
        )
    }

    suspend fun addManualOnlineOrder(
        date: String,
        total: Long,
        note: String,
        items: Map<String, Int>
    ) {
        val d = getOrCreateDay(date)
        val order = ManualOnlineOrder(
            id = "mo${System.currentTimeMillis()}",
            total = total,
            note = note.trim().ifEmpty { "Order Online" },
            items = items
        )
        val newManualOnline = d.manualOnline + order
        val newManualStock = d.manualStock.toMutableMap()
        items.forEach { (k, qty) ->
            newManualStock[k] = (newManualStock[k] ?: 0) + qty
        }
        dao.upsertDayEntry(
            d.copy(
                manualOnline = newManualOnline,
                manualStock = newManualStock
            ).toEntity()
        )
    }

    suspend fun deleteManualOnlineOrder(date: String, orderId: String) {
        val d = getOrCreateDay(date)
        val target = d.manualOnline.find { it.id == orderId } ?: return
        val newManualStock = d.manualStock.toMutableMap()
        target.items.forEach { (k, qty) ->
            val rem = max(0, (newManualStock[k] ?: 0) - qty)
            if (rem == 0) newManualStock.remove(k) else newManualStock[k] = rem
        }
        val newOrders = d.manualOnline.filter { it.id != orderId }
        dao.upsertDayEntry(
            d.copy(
                manualOnline = newOrders,
                manualStock = newManualStock
            ).toEntity()
        )
    }

    suspend fun addBon(
        date: String,
        nama: String,
        gross: Long,
        diskon: Long,
        items: Map<String, Int>
    ) {
        val total = max(0L, gross - diskon)
        val bid = "bon${System.currentTimeMillis()}${(0..999).random()}"
        val bon = BonEntity(
            id = bid,
            nama = nama.trim(),
            gross = gross,
            diskon = diskon,
            itemsJson = json.encodeToString(items),
            total = total,
            paid = false,
            createdDate = date,
            paidDate = null
        )
        dao.upsertBon(bon)

        val d = getOrCreateDay(date)
        val newBon = d.bon.toMutableMap()
        val newSales = d.sales.toMutableMap()
        items.forEach { (k, qty) ->
            newBon[k] = (newBon[k] ?: 0) + qty
            newSales[k] = (newSales[k] ?: 0) + qty
        }
        dao.upsertDayEntry(d.copy(bon = newBon, sales = newSales).toEntity())
    }

    suspend fun markBonLunas(bonId: String, paidDate: String) {
        val entity = dao.getBonById(bonId) ?: return
        if (entity.paid) return
        val bon = entity.toDomain()
        dao.upsertBon(entity.copy(paid = true, paidDate = paidDate))

        val cd = getOrCreateDay(bon.createdDate.ifEmpty { paidDate })
        val newBon = cd.bon.toMutableMap()
        bon.items.forEach { (k, qty) ->
            val rem = max(0, (newBon[k] ?: 0) - qty)
            if (rem == 0) newBon.remove(k) else newBon[k] = rem
        }
        dao.upsertDayEntry(cd.copy(bon = newBon).toEntity())
    }

    suspend fun deleteBon(bonId: String, fallbackDate: String) {
        val entity = dao.getBonById(bonId) ?: return
        val bon = entity.toDomain()
        val cd = getOrCreateDay(bon.createdDate.ifEmpty { fallbackDate })
        val newSales = cd.sales.toMutableMap()
        val newBon = cd.bon.toMutableMap()
        bon.items.forEach { (k, qty) ->
            val remSales = max(0, (newSales[k] ?: 0) - qty)
            if (remSales == 0) newSales.remove(k) else newSales[k] = remSales
            if (!bon.paid) {
                val remBon = max(0, (newBon[k] ?: 0) - qty)
                if (remBon == 0) newBon.remove(k) else newBon[k] = remBon
            }
        }
        dao.upsertDayEntry(cd.copy(sales = newSales, bon = newBon).toEntity())
        dao.deleteBonById(bonId)
    }

    private suspend fun getOrCreateDay(date: String): DayData {
        return dao.getDayEntry(date)?.toDomain() ?: DayData(date)
    }

    private fun DayEntryEntity.toDomain(): DayData {
        return DayData(
            date = date,
            sales = decodeIntMap(salesJson),
            salesOnline = decodeIntMap(salesOnlineJson),
            tamu = decodeIntMap(tamuJson),
            bon = decodeIntMap(bonJson),
            manualOnline = decodeOnlineList(manualOnlineJson),
            manualStock = decodeIntMap(manualStockJson),
            disc = DiscountData(min = discMin, mak = discMak, rok = discRok),
            qris = qris
        )
    }

    private fun DayData.toEntity(): DayEntryEntity {
        return DayEntryEntity(
            date = date,
            salesJson = json.encodeToString(sales),
            salesOnlineJson = json.encodeToString(salesOnline),
            tamuJson = json.encodeToString(tamu),
            bonJson = json.encodeToString(bon),
            manualOnlineJson = json.encodeToString(manualOnline),
            manualStockJson = json.encodeToString(manualStock),
            discMin = disc.min,
            discMak = disc.mak,
            discRok = disc.rok,
            qris = qris
        )
    }

    private fun BonEntity.toDomain(): BonItem {
        return BonItem(
            id = id,
            nama = nama,
            gross = gross,
            diskon = diskon,
            items = decodeIntMap(itemsJson),
            total = total,
            paid = paid,
            createdDate = createdDate,
            paidDate = paidDate
        )
    }

    private fun decodeIntMap(raw: String): Map<String, Int> = try {
        json.decodeFromString<Map<String, Int>>(raw)
    } catch (_: Exception) {
        emptyMap()
    }

    private fun decodeOnlineList(raw: String): List<ManualOnlineOrder> = try {
        json.decodeFromString<List<ManualOnlineOrder>>(raw)
    } catch (_: Exception) {
        emptyList()
    }
}
