# Guido Cafe - Laporan Harian (Android)

Native Android application built with Kotlin, Jetpack Compose, Material 3, and Room Database for daily cafe sales, stock tracking, online orders, customer credit (BON), and printable/exportable daily reports.

## Features
- **Local Login & Session Lock**: First-run account creation, login validation, logout, and credential reset without losing cafe data.
- **Dashboard**: Period selector (`1H`, `7H`, `30H`, `1B`, `Semua`), daily subtotal & trend percentage, bar chart, period KPIs, top-selling items, and unpaid BON summary.
- **Input Penjualan**: Fast menu search with quick results, date picker, category filters (`SEMUA`, `MINUMAN`, `MAKANAN`, `ROKOK`, `ITEM TAMBAHAN`), `+SALE`/`-SALE`/`+TAMU`/`-TAMU` counters, and category discounts & QRIS summary.
- **Order Online**: Record manual checkout orders (GoFood, GrabFood, ShopeeFood) with multi-item stock deductions and reversal on delete.
- **BON (Kasbon)**: Persistent cross-date unpaid customer tabs with discount support, `LUNAS` settlement tracking, and cancellation reversal.
- **Laporan Harian & Periode**: Full daily stock/sales table, paid BON breakdown, totals summary, Android `PrintManager` printing, and `.doc` document export via Storage Access Framework.
- **Kelola Menu & Stok**: Edit dine-in/online prices, starting/incoming/returned stock, add new items, or reset to the 28 default menu items.
