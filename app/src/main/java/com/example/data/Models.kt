package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToLong

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey val id: String,
    val cat: String,
    val name: String,
    val price: Long,
    val priceOnline: Long,
    val stockAwal: Int,
    val masuk: Int,
    val ret: Int,
    val sortIndex: Int = 0
)

@Entity(tableName = "day_entries")
data class DayEntryEntity(
    @PrimaryKey val date: String,
    val salesJson: String = "{}",
    val salesOnlineJson: String = "{}",
    val tamuJson: String = "{}",
    val bonJson: String = "{}",
    val manualOnlineJson: String = "[]",
    val manualStockJson: String = "{}",
    val discMin: Long = 0L,
    val discMak: Long = 0L,
    val discRok: Long = 0L,
    val qris: Long = 0L
)

@Entity(tableName = "bons")
data class BonEntity(
    @PrimaryKey val id: String,
    val nama: String,
    val gross: Long,
    val diskon: Long,
    val itemsJson: String,
    val total: Long,
    val paid: Boolean,
    val createdDate: String,
    val paidDate: String? = null
)

@Serializable
data class ManualOnlineOrder(
    val id: String,
    val total: Long,
    val note: String,
    val items: Map<String, Int> = emptyMap()
)

data class DiscountData(
    val min: Long = 0L,
    val mak: Long = 0L,
    val rok: Long = 0L
)

data class DayData(
    val date: String,
    val sales: Map<String, Int> = emptyMap(),
    val salesOnline: Map<String, Int> = emptyMap(),
    val tamu: Map<String, Int> = emptyMap(),
    val bon: Map<String, Int> = emptyMap(),
    val manualOnline: List<ManualOnlineOrder> = emptyList(),
    val manualStock: Map<String, Int> = emptyMap(),
    val disc: DiscountData = DiscountData(),
    val qris: Long = 0L
)

data class BonItem(
    val id: String,
    val nama: String,
    val gross: Long,
    val diskon: Long,
    val items: Map<String, Int>,
    val total: Long,
    val paid: Boolean,
    val createdDate: String,
    val paidDate: String? = null
)

enum class PeriodRange(val code: String, val label: String, val shortLabel: String) {
    ONE_DAY("1H", "Penjualan Hari Ini", "1 Hari"),
    SEVEN_DAYS("7H", "Penjualan 7 Hari", "7 Hari"),
    THIRTY_DAYS("30H", "Penjualan 30 Hari", "30 Hari"),
    THIS_MONTH("1B", "Penjualan Bulan Ini", "1 Bulan"),
    ALL("Semua", "Penjualan Semua", "Semua")
}

data class DayStats(
    val date: String,
    val off: Long,
    val on: Long,
    val tot: Long,
    val disc: Long,
    val qris: Long,
    val sub: Long,
    val itemsSold: Int
)

data class TopSellingItem(
    val item: MenuItemEntity,
    val qty: Int
)

data class OnlineNoteTotal(
    val label: String,
    val total: Long
)

data class BonByNameItem(
    val nama: String,
    val total: Long
)

data class BonCategoryDiscount(
    val min: Long,
    val mak: Long,
    val rok: Long
)

object GuidoDefaults {
    data class SeedMenu(val cat: String, val name: String)

    val DEFAULT_MENU = listOf(
        SeedMenu("MINUMAN", "Kopi Kapal Api"),
        SeedMenu("MINUMAN", "Kopi Luwak"),
        SeedMenu("MINUMAN", "Air Mineral"),
        SeedMenu("MINUMAN", "Teh Manis"),
        SeedMenu("MINUMAN", "Teh Pucuk 350ml"),
        SeedMenu("MINUMAN", "Milku 200ml"),
        SeedMenu("MINUMAN", "Mizone 500ml"),
        SeedMenu("MINUMAN", "Coca Cola 390ml"),
        SeedMenu("MINUMAN", "Tebs 350ml"),
        SeedMenu("MINUMAN", "Fruittea 350ml"),
        SeedMenu("MINUMAN", "Floridina 350ml"),
        SeedMenu("MINUMAN", "Isotonic 350ml"),
        SeedMenu("MINUMAN", "Teh Kotak / Sosro 200ml"),
        SeedMenu("MINUMAN", "Kopi Expreso"),
        SeedMenu("MINUMAN", "Milk Tea"),
        SeedMenu("MINUMAN", "Lemon Tea"),
        SeedMenu("MINUMAN", "Susu Putih"),
        SeedMenu("MINUMAN", "Susu Coklat"),
        SeedMenu("MAKANAN", "Indomie Goreng"),
        SeedMenu("MAKANAN", "Indomie Ayam Bawang"),
        SeedMenu("MAKANAN", "Pop mie"),
        SeedMenu("MAKANAN", "Nasi Goreng"),
        SeedMenu("MAKANAN", "Ayam"),
        SeedMenu("MAKANAN", "Cumi"),
        SeedMenu("MAKANAN", "Udang"),
        SeedMenu("MAKANAN", "Telor Dadar"),
        SeedMenu("ROKO", "Sampoerna Mild"),
        SeedMenu("ROKO", "Magnum Djie Sam Soe")
    )

    fun createSeedEntities(): List<MenuItemEntity> = DEFAULT_MENU.mapIndexed { idx, m ->
        MenuItemEntity(
            id = "m$idx",
            cat = m.cat,
            name = m.name,
            price = 0L,
            priceOnline = 0L,
            stockAwal = 0,
            masuk = 0,
            ret = 0,
            sortIndex = idx
        )
    }

    val FILTER_CATEGORIES = listOf("SEMUA", "MINUMAN", "MAKANAN", "ROKOK", "ITEM TAMBAHAN")
    val NEW_MENU_CATEGORIES = listOf("MINUMAN", "MAKANAN", "ROKO", "ITEM TAMBAHAN")
}

object GuidoCalculations {
    private val idLocale = Locale.forLanguageTag("id-ID")
    private val isoFmt = DateTimeFormatter.ISO_LOCAL_DATE

    fun getToday(): String = LocalDate.now().format(isoFmt)

    fun fmtRupiah(n: Long): String {
        val nf = NumberFormat.getNumberInstance(idLocale)
        return "Rp ${nf.format(n)}"
    }

    fun fmtTgl(ds: String): String {
        val parts = ds.split("-")
        return if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else ds
    }

    fun parseLocalDate(ds: String): LocalDate {
        return try {
            LocalDate.parse(ds, isoFmt)
        } catch (_: Exception) {
            LocalDate.now()
        }
    }

    fun addDaysStr(ds: String, days: Long): String {
        return parseLocalDate(ds).plusDays(days).format(isoFmt)
    }

    fun catOrder(cat: String): Int = when (cat) {
        "MINUMAN" -> 1
        "MAKANAN" -> 2
        "ROKO", "ROKOK" -> 3
        else -> 4
    }

    fun catLabel(cat: String): String = when {
        cat == "ROKO" -> "ROKOK"
        catOrder(cat) == 4 -> "ITEM TAMBAHAN"
        else -> cat
    }

    fun matchesCategoryFilter(itemCat: String, filterCat: String): Boolean = when (filterCat) {
        "SEMUA" -> true
        "ROKOK" -> itemCat == "ROKO" || itemCat == "ROKOK"
        "ITEM TAMBAHAN" -> catOrder(itemCat) == 4
        else -> itemCat == filterCat
    }

    val itemComparator = Comparator<MenuItemEntity> { a, b ->
        val d = catOrder(a.cat) - catOrder(b.cat)
        if (d != 0) d
        else {
            val p = a.price.compareTo(b.price)
            if (p != 0) p else a.name.compareTo(b.name, ignoreCase = true)
        }
    }

    fun stockAkhir(it: MenuItemEntity, d: DayData): Int {
        return it.stockAwal + it.masuk - it.ret -
            (d.sales[it.id] ?: 0) -
            (d.salesOnline[it.id] ?: 0) -
            (d.manualStock[it.id] ?: 0) -
            (d.tamu[it.id] ?: 0)
    }

    fun totalItem(it: MenuItemEntity, d: DayData): Long {
        val off = (d.sales[it.id] ?: 0) * it.price
        val effectiveOnlinePrice = if (it.priceOnline > 0L) it.priceOnline else it.price
        val on = (d.salesOnline[it.id] ?: 0) * effectiveOnlinePrice
        return off + on
    }

    fun manualOnlineTotal(d: DayData): Long {
        return d.manualOnline.sumOf { it.total }
    }

    fun salesOfflineTotal(items: List<MenuItemEntity>, d: DayData): Long {
        return items.sumOf { (d.sales[it.id] ?: 0) * it.price }
    }

    fun bonUnpaidAll(bons: List<BonItem>): List<BonItem> = bons.filter { !it.paid }

    fun bonUnpaidAsOf(bons: List<BonItem>, dateStr: String): List<BonItem> {
        return bons.filter { b ->
            if (b.paid) (b.paidDate ?: "") > dateStr
            else b.createdDate.ifEmpty { dateStr } <= dateStr
        }
    }

    fun bonPaidOn(bons: List<BonItem>, dateStr: String): List<BonItem> {
        return bons.filter { b ->
            b.paid && (b.paidDate ?: b.createdDate) == dateStr
        }
    }

    fun bonCountForItem(bons: List<BonItem>, itemId: String): Int {
        return bonUnpaidAll(bons).sumOf { it.items[itemId] ?: 0 }
    }

    fun bonByName(bons: List<BonItem>, dateStr: String): List<BonByNameItem> {
        val map = mutableMapOf<String, Long>()
        bonUnpaidAsOf(bons, dateStr).forEach { b ->
            val nm = b.nama.trim().ifEmpty { "Tanpa Nama" }
            map[nm] = (map[nm] ?: 0L) + b.total
        }
        return map.keys.sorted().map { BonByNameItem(it, map[it] ?: 0L) }
    }

    fun bonDiscPaidTotal(bons: List<BonItem>, dateStr: String): Long {
        return bons.filter { it.createdDate.isEmpty() || it.createdDate == dateStr }
            .sumOf { it.diskon }
    }

    fun bonDiscEff(
        bons: List<BonItem>,
        items: List<MenuItemEntity>,
        dateStr: String
    ): BonCategoryDiscount {
        val out = mutableMapOf(
            "MINUMAN" to 0L,
            "MAKANAN" to 0L,
            "ROKOK" to 0L,
            "ITEM TAMBAHAN" to 0L
        )
        val itemMap = items.associateBy { it.id }
        bons.filter { it.createdDate.isEmpty() || it.createdDate == dateStr }.forEach { b ->
            val diskon = b.diskon
            if (diskon <= 0L) return@forEach
            val grossPer = mutableMapOf<String, Long>()
            var gross = 0L
            b.items.forEach { (k, qty) ->
                val it = itemMap[k]
                val g = qty * (it?.price ?: 0L)
                val cat = it?.cat ?: "MAKANAN"
                val normCat = if (cat == "ROKO") "ROKOK" else cat
                grossPer[normCat] = (grossPer[normCat] ?: 0L) + g
                gross += g
            }
            if (gross <= 0L) {
                out["MAKANAN"] = (out["MAKANAN"] ?: 0L) + diskon
            } else {
                var allocated = 0L
                val cats = grossPer.keys.sorted()
                cats.forEachIndexed { idx, cat ->
                    val share = if (idx == cats.lastIndex) {
                        diskon - allocated
                    } else {
                        val s = (diskon.toDouble() * (grossPer[cat] ?: 0L).toDouble() / gross.toDouble()).roundToLong()
                        allocated += s
                        s
                    }
                    out[cat] = (out[cat] ?: 0L) + share
                }
            }
        }
        return BonCategoryDiscount(
            min = out["MINUMAN"] ?: 0L,
            mak = (out["MAKANAN"] ?: 0L) + (out["ITEM TAMBAHAN"] ?: 0L),
            rok = out["ROKOK"] ?: 0L
        )
    }

    fun bonTotal(bons: List<BonItem>): Long = bonUnpaidAll(bons).sumOf { it.total }

    fun bonPaidLine(b: BonItem, itemsMap: Map<String, MenuItemEntity>): String {
        val desc = b.items.entries.joinToString(", ") { (k, qty) ->
            "${itemsMap[k]?.name ?: k} x$qty"
        }
        val discPart = if (b.diskon > 0L) "${fmtRupiah(b.gross)} - Diskon ${fmtRupiah(b.diskon)} = " else ""
        val ketNgutang = if (b.createdDate.isNotEmpty()) {
            val bayarPart = if (!b.paidDate.isNullOrEmpty() && b.paidDate != b.createdDate) {
                ", bayar tgl ${fmtTgl(b.paidDate)}"
            } else ""
            " - (ngutang tgl ${fmtTgl(b.createdDate)}$bayarPart)"
        } else ""
        return "${b.nama} sudah bayar - $desc - $discPart${fmtRupiah(b.total)}$ketNgutang"
    }

    fun onlineByNote(d: DayData): List<OnlineNoteTotal> {
        val map = linkedMapOf<String, OnlineNoteTotal>()
        d.manualOnline.forEach { o ->
            val raw = o.note.trim().ifEmpty { "Sales Online" }
            val key = raw.lowercase()
            val cur = map[key]
            if (cur == null) {
                map[key] = OnlineNoteTotal(raw.uppercase(), o.total)
            } else {
                map[key] = cur.copy(total = cur.total + o.total)
            }
        }
        return map.values.toList()
    }

    fun dayStats(
        dateStr: String,
        items: List<MenuItemEntity>,
        daysMap: Map<String, DayData>,
        bons: List<BonItem>
    ): DayStats {
        val dd = daysMap[dateStr] ?: DayData(dateStr)
        var off = 0L
        var itemsSold = 0
        items.forEach { it ->
            val q = dd.sales[it.id] ?: 0
            off += q * it.price
            itemsSold += q
        }
        var on = 0L
        dd.manualOnline.forEach { o ->
            on += o.total
            itemsSold += o.items.values.sum()
        }
        val bonDisc = bons.filter { it.createdDate == dateStr }.sumOf { it.diskon }
        val disc = dd.disc.min + dd.disc.mak + dd.disc.rok + bonDisc
        val qris = dd.qris
        val tot = off + on
        val sub = tot - disc - qris - on
        return DayStats(
            date = dateStr,
            off = off,
            on = on,
            tot = tot,
            disc = disc,
            qris = qris,
            sub = sub,
            itemsSold = itemsSold
        )
    }

    fun dashDates(
        endDate: String,
        range: PeriodRange,
        daysMap: Map<String, DayData>
    ): List<String> = when (range) {
        PeriodRange.ONE_DAY -> listOf(endDate)
        PeriodRange.SEVEN_DAYS -> (6 downTo 0).map { addDaysStr(endDate, -it.toLong()) }
        PeriodRange.THIRTY_DAYS -> (29 downTo 0).map { addDaysStr(endDate, -it.toLong()) }
        PeriodRange.THIS_MONTH -> {
            val d = parseLocalDate(endDate)
            (1..d.dayOfMonth).map { day ->
                d.withDayOfMonth(day).format(isoFmt)
            }
        }
        PeriodRange.ALL -> {
            val keys = daysMap.keys.sorted()
            if (keys.isEmpty()) listOf(endDate) else keys
        }
    }

    fun topSellingItems(
        dates: List<String>,
        items: List<MenuItemEntity>,
        daysMap: Map<String, DayData>
    ): List<TopSellingItem> {
        val topMap = mutableMapOf<String, Int>()
        dates.forEach { ds ->
            val dd = daysMap[ds] ?: return@forEach
            dd.sales.forEach { (id, qty) ->
                if (qty > 0) topMap[id] = (topMap[id] ?: 0) + qty
            }
        }
        val itemMap = items.associateBy { it.id }
        return topMap.entries
            .mapNotNull { (id, qty) -> itemMap[id]?.let { TopSellingItem(it, qty) } }
            .sortedByDescending { it.qty }
            .take(5)
    }

    fun buildLaporanHtml(
        dateStr: String,
        items: List<MenuItemEntity>,
        d: DayData,
        bons: List<BonItem>,
        logoBase64: String?
    ): String {
        val sortedItems = items.sortedWith(itemComparator)
        val itemMap = items.associateBy { it.id }
        val off = salesOfflineTotal(items, d)
        val on = manualOnlineTotal(d)
        val tot = off + on
        val disc = d.disc.min + d.disc.mak + d.disc.rok + bonDiscPaidTotal(bons, dateStr)
        val sub = tot - disc - d.qris - on
        val bonEff = bonDiscEff(bons, items, dateStr)
        val onlineNotes = onlineByNote(d)
        val bonRows = bonByName(bons, dateStr)
        val paidList = bonPaidOn(bons, dateStr)
        val unpaidAsOf = bonUnpaidAsOf(bons, dateStr)

        val rowsSb = StringBuilder()
        var cur = ""
        sortedItems.forEach { it ->
            if (it.cat != cur) {
                cur = it.cat
                rowsSb.append("<tr><td colspan=\"10\" style=\"background:#0B8A2A;color:#fff;font-weight:800\">${escapeHtml(catLabel(cur))}</td></tr>")
            }
            rowsSb.append(
                "<tr>" +
                    "<td>${escapeHtml(it.name)}</td>" +
                    "<td>${it.stockAwal}</td>" +
                    "<td>${it.masuk}</td>" +
                    "<td>${it.ret}</td>" +
                    "<td>${d.sales[it.id] ?: 0}</td>" +
                    "<td>${d.manualStock[it.id] ?: 0}</td>" +
                    "<td>${d.tamu[it.id] ?: 0}</td>" +
                    "<td>${stockAkhir(it, d)}</td>" +
                    "<td>${fmtRupiah(it.price)}</td>" +
                    "<td>${fmtRupiah(totalItem(it, d))}</td>" +
                    "</tr>"
            )
        }

        val logoImg = if (!logoBase64.isNullOrBlank()) {
            "<img src=\"data:image/jpeg;base64,$logoBase64\" style=\"width:150px\"><br>"
        } else ""

        val manualOnlineHtml = d.manualOnline.joinToString("<br>") { o ->
            val itemsDesc = o.items.entries.joinToString(", ") { (k, qty) ->
                "${escapeHtml(itemMap[k]?.name ?: k)} x$qty"
            }
            "${escapeHtml(o.note)} - ${fmtRupiah(o.total)} ($itemsDesc)"
        }

        val bonUnpaidHtml = unpaidAsOf.joinToString("<br>") { b ->
            val desc = b.items.entries.joinToString(", ") { (k, qty) ->
                "${escapeHtml(itemMap[k]?.name ?: k)} x$qty"
            }
            val discPart = if (b.diskon > 0L) "${fmtRupiah(b.gross)} - Diskon ${fmtRupiah(b.diskon)} = " else ""
            "${escapeHtml(b.nama)} - $desc - $discPart${fmtRupiah(b.total)}"
        }

        val paidHtml = if (paidList.isEmpty()) "" else {
            val lines = paidList.joinToString("<br>") { escapeHtml(bonPaidLine(it, itemMap)) }
            val paidSum = paidList.sumOf { it.total }
            "<div style=\"margin-top:10px;border:2px solid #0B8A2A;padding:10px;background:#E8F5E9\">" +
                "<b>BON SUDAH BAYAR / LUNAS:</b><br>$lines<br>" +
                "<b>Total yang sudah bayar kasbon hari ini: ${fmtRupiah(paidSum)}</b></div>"
        }

        val onlineNoteRows = onlineNotes.joinToString("") { o ->
            "<div><span>${escapeHtml(o.label)}</span><b>${fmtRupiah(o.total)}</b></div>"
        }

        val bonNameRows = bonRows.joinToString("") { b ->
            "<div><span>${escapeHtml(b.nama)} belom bayar</span><b>${fmtRupiah(b.total)}</b></div>"
        }

        return """
            <!DOCTYPE html>
            <html>
            <head>
            <meta charset="utf-8">
            <title>Laporan Guido Cafe $dateStr</title>
            <style>
            @page{size:A4 portrait;margin:14mm 12mm 14mm 12mm}
            body{font-family:Arial,sans-serif;padding:10px;margin:0;color:#111}
            h1{color:#0B8A2A;text-align:center;margin:4px 0;font-size:20px}
            p{text-align:center;margin:2px 0}
            table{width:100%;border-collapse:collapse;font-size:11px;margin-top:10px}
            th{background:#0B8A2A;color:#fff;padding:5px;border:1px solid #111}
            td{padding:4px;border:1px solid #111}
            .tot{width:320px;margin:12px 0 0 auto;border:1px solid #111}
            .tot div{display:flex;justify-content:space-between;padding:6px 10px;border-bottom:1px solid #ddd}
            .tot div:last-child{background:#FFEAEA;font-weight:900}
            </style>
            </head>
            <body>
            <div style="text-align:center">
            $logoImg
            <h1>GUIDO CAFE - LAPORAN HARIAN</h1>
            <p>HARI / TANGGAL: ${fmtTgl(dateStr)}</p>
            </div>
            <table>
            <tr><th>ITEM</th><th>STOCK AWAL</th><th>MASUK</th><th>RETURN</th><th>SALES</th><th>ONLINE</th><th>TAMU</th><th>STOCK AKHIR</th><th>HARGA JUAL</th><th>TOTAL</th></tr>
            $rowsSb
            </table>
            <div style="margin-top:10px"><b>ORDER ONLINE MANUAL (CHECKOUT):</b><br>$manualOnlineHtml</div>
            <div style="margin-top:10px"><b>BON / BELUM BAYAR:</b><br>$bonUnpaidHtml</div>
            $paidHtml
            <div class="tot">
            <div><span>SALES OFFLINE</span><b>${fmtRupiah(off)}</b></div>
            <div><span>SALES ONLINE</span><b>${fmtRupiah(on)}</b></div>
            <div><span>TOTAL</span><b>${fmtRupiah(tot)}</b></div>
            <div style="text-align:center;padding:2px 0;font-weight:900;color:#888;letter-spacing:4px">&minus;</div>
            <div><span>DISC MINUMAN</span><b>${fmtRupiah(d.disc.min + bonEff.min)}</b></div>
            <div><span>DISC MAKANAN</span><b>${fmtRupiah(d.disc.mak + bonEff.mak)}</b></div>
            <div><span>DISC ROKOK</span><b>${fmtRupiah(d.disc.rok + bonEff.rok)}</b></div>
            <div><span>QRIS</span><b>${fmtRupiah(d.qris)}</b></div>
            $onlineNoteRows
            $bonNameRows
            <div><span>SUBTOTAL</span><b>${fmtRupiah(sub)}</b></div>
            </div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
    }
}
