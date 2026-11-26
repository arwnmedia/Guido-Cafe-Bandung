package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GuidoCalculations
import com.example.data.PeriodRange
import com.example.ui.GuidoUiState
import com.example.ui.components.TotalsBoxCard
import com.example.ui.components.TotalsRow
import com.example.ui.theme.GuidoBackground
import com.example.ui.theme.GuidoGreen
import com.example.ui.theme.GuidoSurface
import com.example.ui.theme.GuidoTextPrimary

@Composable
fun PeriodScreen(
    state: GuidoUiState,
    onBackToDashboard: () -> Unit,
    onOpenDailyLaporan: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToDashboard)

    val title = when (state.dashRange) {
        PeriodRange.ONE_DAY -> "Laporan Hari Ini - ${GuidoCalculations.fmtTgl(state.selectedDate)}"
        PeriodRange.SEVEN_DAYS -> "Laporan 7 Hari Terakhir"
        PeriodRange.THIRTY_DAYS -> "Laporan 30 Hari Terakhir"
        PeriodRange.THIS_MONTH -> "Laporan Bulan Ini"
        PeriodRange.ALL -> "Laporan Semua Tanggal"
    }

    val dates = remember(state.selectedDate, state.dashRange, state.daysMap) {
        GuidoCalculations.dashDates(state.selectedDate, state.dashRange, state.daysMap)
    }
    val stats = remember(dates, state.menuItems, state.daysMap, state.bons) {
        dates.map { ds ->
            GuidoCalculations.dayStats(ds, state.menuItems, state.daysMap, state.bons)
        }
    }

    val off = stats.sumOf { it.off }
    val on = stats.sumOf { it.on }
    val tot = stats.sumOf { it.tot }
    val disc = stats.sumOf { it.disc }
    val qris = stats.sumOf { it.qris }
    val sub = stats.sumOf { it.sub }
    val items = stats.sumOf { it.itemsSold }

    val totalsRows = listOf(
        TotalsRow.Item("PENJUALAN OFFLINE", GuidoCalculations.fmtRupiah(off)),
        TotalsRow.Item("PENJUALAN ONLINE", GuidoCalculations.fmtRupiah(on)),
        TotalsRow.Item("TOTAL", GuidoCalculations.fmtRupiah(tot)),
        TotalsRow.Item("DISKON", GuidoCalculations.fmtRupiah(disc)),
        TotalsRow.Item("QRIS", GuidoCalculations.fmtRupiah(qris)),
        TotalsRow.Item("SUBTOTAL PERIODE", GuidoCalculations.fmtRupiah(sub)),
        TotalsRow.Item("ITEM TERJUAL", "$items item", highlightRed = true)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GuidoBackground)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = GuidoTextPrimary
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.border(1.dp, GuidoTextPrimary)) {
                Row(modifier = Modifier.background(GuidoGreen)) {
                    PeriodHeaderCell("TANGGAL", 96.dp)
                    PeriodHeaderCell("PENJUALAN OFFLINE", 112.dp)
                    PeriodHeaderCell("PENJUALAN ONLINE", 112.dp)
                    PeriodHeaderCell("TOTAL", 100.dp)
                    PeriodHeaderCell("DISKON", 90.dp)
                    PeriodHeaderCell("QRIS", 90.dp)
                    PeriodHeaderCell("SUBTOTAL", 104.dp)
                    PeriodHeaderCell("ITEM", 64.dp)
                }
                stats.forEach { st ->
                    Row(modifier = Modifier.background(GuidoSurface)) {
                        PeriodBodyCell(GuidoCalculations.fmtTgl(st.date), 96.dp, TextAlign.Start)
                        PeriodBodyCell(GuidoCalculations.fmtRupiah(st.off), 112.dp, TextAlign.End)
                        PeriodBodyCell(GuidoCalculations.fmtRupiah(st.on), 112.dp, TextAlign.End)
                        PeriodBodyCell(GuidoCalculations.fmtRupiah(st.tot), 100.dp, TextAlign.End)
                        PeriodBodyCell(GuidoCalculations.fmtRupiah(st.disc), 90.dp, TextAlign.End)
                        PeriodBodyCell(GuidoCalculations.fmtRupiah(st.qris), 90.dp, TextAlign.End)
                        PeriodBodyCell(GuidoCalculations.fmtRupiah(st.sub), 104.dp, TextAlign.End)
                        PeriodBodyCell(st.itemsSold.toString(), 64.dp, TextAlign.Center)
                    }
                }
            }
        }

        TotalsBoxCard(rows = totalsRows)

        Button(
            onClick = onBackToDashboard,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GuidoGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("period_back_dashboard_button")
        ) {
            Text(
                text = "KEMBALI KE DASHBOARD",
                fontWeight = FontWeight.Black,
                fontSize = 15.sp
            )
        }

        OutlinedButton(
            onClick = onOpenDailyLaporan,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(2.dp, GuidoGreen),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = GuidoSurface,
                contentColor = GuidoGreen
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("period_open_daily_laporan_button")
        ) {
            Text(
                text = "LIHAT LEMBAR LAPORAN HARI INI (PER TANGGAL)",
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PeriodHeaderCell(text: String, width: Dp) {
    Box(
        modifier = Modifier
            .width(width)
            .border(0.5.dp, GuidoTextPrimary)
            .padding(horizontal = 6.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun PeriodBodyCell(text: String, width: Dp, align: TextAlign) {
    Box(
        modifier = Modifier
            .width(width)
            .border(0.5.dp, GuidoTextPrimary)
            .padding(horizontal = 6.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = GuidoTextPrimary,
            fontSize = 12.sp,
            textAlign = align,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
