package com.example.ui.screens

import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GuidoCalculations
import com.example.data.PeriodRange
import com.example.ui.GuidoUiState
import com.example.ui.theme.GuidoBackground
import com.example.ui.theme.GuidoGreen
import com.example.ui.theme.GuidoGreenBorder
import com.example.ui.theme.GuidoGreenLight
import com.example.ui.theme.GuidoGreenMuted
import com.example.ui.theme.GuidoGreenSoft
import com.example.ui.theme.GuidoOrange
import com.example.ui.theme.GuidoSurface
import com.example.ui.theme.GuidoSurfaceBorder
import com.example.ui.theme.GuidoTextMuted
import com.example.ui.theme.GuidoTextPrimary
import com.example.ui.theme.GuidoTextSecondary
import kotlin.math.max

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    state: GuidoUiState,
    onSelectRange: (PeriodRange) -> Unit,
    onOpenPeriodLaporan: () -> Unit,
    onOpenBonTab: () -> Unit,
    onOpenInputTab: () -> Unit,
    onOpenMenuScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayStats = remember(state.selectedDate, state.menuItems, state.daysMap, state.bons) {
        GuidoCalculations.dayStats(state.selectedDate, state.menuItems, state.daysMap, state.bons)
    }
    val dates = remember(state.selectedDate, state.dashRange, state.daysMap) {
        GuidoCalculations.dashDates(state.selectedDate, state.dashRange, state.daysMap)
    }
    val series = remember(dates, state.menuItems, state.daysMap, state.bons) {
        dates.map { ds ->
            GuidoCalculations.dayStats(ds, state.menuItems, state.daysMap, state.bons)
        }
    }

    val omzet = series.sumOf { it.sub }
    val disc = series.sumOf { it.disc }
    val qris = series.sumOf { it.qris }
    val itemsSold = series.sumOf { it.itemsSold }

    val lastSub = series.lastOrNull()?.sub ?: 0L
    val prevAvg = if (series.size > 1) (omzet - lastSub).toDouble() / max(1, series.size - 1) else 0.0
    val delta = when {
        prevAvg > 0.0 -> (lastSub - prevAvg) / prevAvg * 100.0
        lastSub > 0L -> 100.0
        else -> 0.0
    }
    val deltaText = "${if (delta >= 0) "↗ +" else "↘ "}${String.format("%.1f", delta)}%"

    val laporanBtnLabel = when (state.dashRange) {
        PeriodRange.ONE_DAY -> "LIHAT LEMBAR LAPORAN HARI INI"
        PeriodRange.SEVEN_DAYS -> "LIHAT LAPORAN 7 HARI"
        PeriodRange.THIRTY_DAYS -> "LIHAT LAPORAN 30 HARI"
        PeriodRange.THIS_MONTH -> "LIHAT LAPORAN BULAN INI"
        PeriodRange.ALL -> "LIHAT LAPORAN SEMUA"
    }
    val chartTitle = when (state.dashRange) {
        PeriodRange.ONE_DAY -> "Hari Ini"
        PeriodRange.SEVEN_DAYS -> "7 Hari Terakhir"
        PeriodRange.THIRTY_DAYS -> "30 Hari Terakhir"
        PeriodRange.THIS_MONTH -> "Bulan Ini"
        PeriodRange.ALL -> "Semua Tanggal"
    }

    val topItems = remember(dates, state.menuItems, state.daysMap) {
        GuidoCalculations.topSellingItems(dates, state.menuItems, state.daysMap)
    }
    val unpaidBons = remember(state.bons) {
        GuidoCalculations.bonUnpaidAll(state.bons)
    }
    val bonTotal = remember(state.bons) {
        GuidoCalculations.bonTotal(state.bons)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GuidoBackground)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = GuidoCalculations.fmtTgl(state.selectedDate),
                    fontSize = 13.sp,
                    color = GuidoTextSecondary
                )
                Text(
                    text = stringResource(R.string.subtitle_performance),
                    fontSize = 12.sp,
                    color = GuidoTextMuted
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "SUBTOTAL HARI INI",
                    fontSize = 12.sp,
                    color = GuidoTextSecondary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = GuidoCalculations.fmtRupiah(todayStats.sub),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black,
                    color = GuidoGreen
                )
            }
        }

        // Performance Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = GuidoSurface,
            border = BorderStroke(1.dp, GuidoSurfaceBorder),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = GuidoGreenLight
                    ) {
                        Text(
                            text = deltaText,
                            color = GuidoGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        text = "${state.dashRange.label}: ${GuidoCalculations.fmtRupiah(omzet)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = GuidoGreen,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Performa Bisnis • ${state.dashRange.shortLabel}",
                    fontSize = 12.sp,
                    color = GuidoTextMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onOpenPeriodLaporan,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GuidoGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("open_period_laporan_button")
                ) {
                    Text(
                        text = laporanBtnLabel,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Range Pills
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PeriodRange.entries.forEach { range ->
                val active = state.dashRange == range
                Surface(
                    shape = CircleShape,
                    color = if (active) GuidoGreen else GuidoGreenSoft,
                    border = BorderStroke(1.5.dp, if (active) GuidoGreen else GuidoGreenBorder),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onSelectRange(range) }
                        .testTag("dash_pill_${range.code}")
                ) {
                    Text(
                        text = range.code,
                        color = if (active) Color.White else GuidoTextSecondary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Bar Chart Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = GuidoSurface,
            border = BorderStroke(1.dp, GuidoSurfaceBorder),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = chartTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = GuidoTextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                val maxV = max(1L, series.maxOfOrNull { it.sub } ?: 1L)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                ) {
                    val n = max(1, series.size)
                    val padL = 10.dp.toPx()
                    val padR = 10.dp.toPx()
                    val padT = 14.dp.toPx()
                    val padB = 22.dp.toPx()
                    val chartW = size.width - padL - padR
                    val chartH = size.height - padT - padB
                    val bw = chartW / n

                    val textPaint = Paint().apply {
                        color = android.graphics.Color.parseColor("#666666")
                        textSize = 10.sp.toPx()
                        textAlign = Paint.Align.CENTER
                        isAntiAlias = true
                    }

                    series.forEachIndexed { idx, st ->
                        val ratio = (st.sub.toFloat() / maxV.toFloat()).coerceIn(0f, 1f)
                        val bh = max(2f, chartH * ratio)
                        val bx = padL + idx * bw + bw * 0.18f
                        val by = padT + chartH - bh
                        val barColor = if (st.date == state.selectedDate) GuidoGreen else GuidoGreenMuted
                        drawRoundRect(
                            color = barColor,
                            topLeft = Offset(bx, by),
                            size = Size(bw * 0.64f, bh),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                        val showLabel = n <= 16 || idx % 2 == 0 || idx == n - 1
                        if (showLabel) {
                            val dayNum = GuidoCalculations.parseLocalDate(st.date).dayOfMonth.toString()
                            drawContext.canvas.nativeCanvas.drawText(
                                dayNum,
                                bx + bw * 0.32f,
                                size.height - 4.dp.toPx(),
                                textPaint
                            )
                        }
                    }
                }
                if (omzet == 0L) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Belom ada penjualan di periode ini.",
                        fontSize = 12.sp,
                        color = GuidoTextMuted
                    )
                }
            }
        }

        // 2x2 Summary Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DashMiniCard(
                label = "PENJUALAN PERIODE",
                value = GuidoCalculations.fmtRupiah(omzet),
                modifier = Modifier.weight(1f)
            )
            DashMiniCard(
                label = "ITEM TERJUAL",
                value = "$itemsSold item",
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DashMiniCard(
                label = "DISKON PERIODE",
                value = GuidoCalculations.fmtRupiah(disc),
                modifier = Modifier.weight(1f)
            )
            DashMiniCard(
                label = "QRIS PERIODE",
                value = GuidoCalculations.fmtRupiah(qris),
                modifier = Modifier.weight(1f)
            )
        }

        // Top Selling Items
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = GuidoSurface,
            border = BorderStroke(1.dp, GuidoSurfaceBorder),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Item Terlaris Periode Ini",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = GuidoTextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (topItems.isEmpty()) {
                    Text(
                        text = "Belom ada penjualan di periode ini.",
                        fontSize = 13.sp,
                        color = GuidoTextMuted
                    )
                } else {
                    topItems.forEachIndexed { i, top ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${i + 1}. ${top.item.name}",
                                fontSize = 13.sp,
                                color = GuidoTextPrimary
                            )
                            Text(
                                text = "${top.qty} terjual",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GuidoTextPrimary
                            )
                        }
                        if (i < topItems.lastIndex) {
                            HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp)
                        }
                    }
                }
            }
        }

        // Unpaid Bons Summary
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = GuidoSurface,
            border = BorderStroke(1.dp, GuidoSurfaceBorder),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Bon Belom Bayar (Semua Tanggal)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = GuidoTextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (unpaidBons.isEmpty()) {
                    Text(
                        text = "Gak ada yang bon. Semua lunas.",
                        fontSize = 13.sp,
                        color = GuidoTextMuted
                    )
                } else {
                    unpaidBons.forEachIndexed { idx, b ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = b.nama,
                                    fontSize = 13.sp,
                                    color = GuidoTextPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "(bon tgl ${if (b.createdDate.isNotEmpty()) GuidoCalculations.fmtTgl(b.createdDate) else "-"})",
                                    fontSize = 11.sp,
                                    color = GuidoTextMuted
                                )
                            }
                            Text(
                                text = GuidoCalculations.fmtRupiah(b.total),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GuidoTextPrimary
                            )
                        }
                        if (idx < unpaidBons.lastIndex) {
                            HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Total: ${GuidoCalculations.fmtRupiah(bonTotal)}",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = GuidoTextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onOpenBonTab,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GuidoOrange),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("open_bon_tab_button")
                ) {
                    Text(
                        text = "BUKA TAB BON",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Bottom 2-column Quick Actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenInputTab,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GuidoGreen),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("dash_input_jual_button")
            ) {
                Text(
                    text = "+ INPUT JUAL",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    maxLines = 1
                )
            }
            OutlinedButton(
                onClick = onOpenMenuScreen,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(2.dp, GuidoGreen),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = GuidoSurface,
                    contentColor = GuidoGreen
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("dash_kelola_menu_button")
            ) {
                Text(
                    text = "KELOLA MENU",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun DashMiniCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = GuidoGreenSoft,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = GuidoTextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = GuidoTextPrimary
            )
        }
    }
}
