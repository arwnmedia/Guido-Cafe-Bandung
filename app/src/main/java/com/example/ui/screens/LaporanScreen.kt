package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GuidoCalculations
import com.example.ui.GuidoUiState
import com.example.ui.ReportExporter
import com.example.ui.components.TotalsBoxCard
import com.example.ui.components.TotalsRow
import com.example.ui.theme.GuidoBackground
import com.example.ui.theme.GuidoGreen
import com.example.ui.theme.GuidoGreenLight
import com.example.ui.theme.GuidoSurface
import com.example.ui.theme.GuidoTextPrimary

@Composable
fun LaporanScreen(
    state: GuidoUiState,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val d = state.currentDay
    val sortedItems = state.sortedMenuItems
    val itemMap = remember(state.menuItems) { state.menuItems.associateBy { it.id } }

    val off = remember(state.menuItems, d) { GuidoCalculations.salesOfflineTotal(state.menuItems, d) }
    val on = remember(d) { GuidoCalculations.manualOnlineTotal(d) }
    val tot = off + on
    val bonDisc = remember(state.bons, state.selectedDate) {
        GuidoCalculations.bonDiscPaidTotal(state.bons, state.selectedDate)
    }
    val disc = d.disc.min + d.disc.mak + d.disc.rok + bonDisc
    val sub = tot - disc - d.qris - on
    val bonEff = remember(state.bons, state.menuItems, state.selectedDate) {
        GuidoCalculations.bonDiscEff(state.bons, state.menuItems, state.selectedDate)
    }
    val onlineNotes = remember(d) { GuidoCalculations.onlineByNote(d) }
    val bonByName = remember(state.bons, state.selectedDate) {
        GuidoCalculations.bonByName(state.bons, state.selectedDate)
    }
    val paidList = remember(state.bons, state.selectedDate) {
        GuidoCalculations.bonPaidOn(state.bons, state.selectedDate)
    }

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/msword")
    ) { uri ->
        if (uri != null) {
            val logoB64 = ReportExporter.loadLogoBase64(context)
            val html = GuidoCalculations.buildLaporanHtml(
                dateStr = state.selectedDate,
                items = state.menuItems,
                d = d,
                bons = state.bons,
                logoBase64 = logoB64
            )
            val ok = ReportExporter.writeDocToUri(context, uri, html)
            onShowToast(
                if (ok) {
                    "Dokumen .doc ${GuidoCalculations.fmtTgl(state.selectedDate)} berhasil disimpan."
                } else {
                    "Gagal menyimpan dokumen."
                }
            )
        }
    }

    val totalsRows = buildList {
        add(TotalsRow.Item("SALES OFFLINE", GuidoCalculations.fmtRupiah(off)))
        add(TotalsRow.Item("SALES ONLINE", GuidoCalculations.fmtRupiah(on)))
        add(TotalsRow.Item("TOTAL", GuidoCalculations.fmtRupiah(tot)))
        add(TotalsRow.MinusDivider)
        add(TotalsRow.Item("DISC MINUMAN", GuidoCalculations.fmtRupiah(d.disc.min + bonEff.min)))
        add(TotalsRow.Item("DISC MAKANAN", GuidoCalculations.fmtRupiah(d.disc.mak + bonEff.mak)))
        add(TotalsRow.Item("DISC ROKOK", GuidoCalculations.fmtRupiah(d.disc.rok + bonEff.rok)))
        add(TotalsRow.Item("QRIS", GuidoCalculations.fmtRupiah(d.qris)))
        onlineNotes.forEach { o ->
            add(TotalsRow.Item(o.label, GuidoCalculations.fmtRupiah(o.total)))
        }
        bonByName.forEach { b ->
            add(TotalsRow.Item("${b.nama} belom bayar", GuidoCalculations.fmtRupiah(b.total)))
        }
        add(TotalsRow.Item("SUBTOTAL", GuidoCalculations.fmtRupiah(sub), highlightRed = true))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GuidoBackground)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Lembar Laporan - ${GuidoCalculations.fmtTgl(state.selectedDate)}",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = GuidoTextPrimary
        )

        // Horizontally scrollable table matching index.html columns
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.border(1.dp, GuidoTextPrimary)) {
                // Header Row
                Row(modifier = Modifier.background(GuidoGreen)) {
                    TableHeaderCell("ITEM", 150.dp)
                    TableHeaderCell("STOCK AWAL", 72.dp)
                    TableHeaderCell("MASUK", 64.dp)
                    TableHeaderCell("RETURN", 68.dp)
                    TableHeaderCell("SALES", 64.dp)
                    TableHeaderCell("ONLINE", 68.dp)
                    TableHeaderCell("TAMU", 64.dp)
                    TableHeaderCell("STOCK AKHIR", 76.dp)
                    TableHeaderCell("HARGA JUAL", 92.dp)
                    TableHeaderCell("TOTAL", 100.dp)
                }

                var currentCat = ""
                sortedItems.forEach { it ->
                    if (it.cat != currentCat) {
                        currentCat = it.cat
                        Box(
                            modifier = Modifier
                                .width(818.dp)
                                .background(GuidoGreen)
                                .border(0.5.dp, GuidoTextPrimary)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = GuidoCalculations.catLabel(currentCat),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Row(modifier = Modifier.background(GuidoSurface)) {
                        TableBodyCell(it.name, 150.dp, TextAlign.Start)
                        TableBodyCell(it.stockAwal.toString(), 72.dp, TextAlign.Center)
                        TableBodyCell(it.masuk.toString(), 64.dp, TextAlign.Center)
                        TableBodyCell(it.ret.toString(), 68.dp, TextAlign.Center)
                        TableBodyCell((d.sales[it.id] ?: 0).toString(), 64.dp, TextAlign.Center)
                        TableBodyCell((d.manualStock[it.id] ?: 0).toString(), 68.dp, TextAlign.Center)
                        TableBodyCell((d.tamu[it.id] ?: 0).toString(), 64.dp, TextAlign.Center)
                        TableBodyCell(GuidoCalculations.stockAkhir(it, d).toString(), 76.dp, TextAlign.Center)
                        TableBodyCell(GuidoCalculations.fmtRupiah(it.price), 92.dp, TextAlign.End)
                        TableBodyCell(GuidoCalculations.fmtRupiah(GuidoCalculations.totalItem(it, d)), 100.dp, TextAlign.End)
                    }
                }
            }
        }

        if (paidList.isNotEmpty()) {
            val paidSum = paidList.sumOf { it.total }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GuidoGreenLight,
                border = BorderStroke(2.dp, GuidoGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "BON SUDAH BAYAR / LUNAS:",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = GuidoTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    paidList.forEach { b ->
                        Text(
                            text = GuidoCalculations.bonPaidLine(b, itemMap),
                            fontSize = 12.sp,
                            color = GuidoTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Total yang sudah bayar kasbon hari ini: ${GuidoCalculations.fmtRupiah(paidSum)}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = GuidoTextPrimary
                    )
                }
            }
        }

        TotalsBoxCard(rows = totalsRows)

        Button(
            onClick = {
                if (activity != null) {
                    val logoB64 = ReportExporter.loadLogoBase64(context)
                    val html = GuidoCalculations.buildLaporanHtml(
                        dateStr = state.selectedDate,
                        items = state.menuItems,
                        d = d,
                        bons = state.bons,
                        logoBase64 = logoB64
                    )
                    ReportExporter.printHtmlReport(activity, state.selectedDate, html)
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GuidoGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("laporan_cetak_button")
        ) {
            Text("Cetak", fontWeight = FontWeight.Black, fontSize = 16.sp)
        }

        OutlinedButton(
            onClick = {
                createDocLauncher.launch("Laporan-Guido-Cafe-${state.selectedDate}.doc")
            },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(2.dp, GuidoGreen),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = GuidoSurface,
                contentColor = GuidoGreen
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("laporan_simpan_button")
        ) {
            Text("Simpan", fontWeight = FontWeight.Black, fontSize = 16.sp)
        }
    }
}

@Composable
private fun TableHeaderCell(text: String, width: Dp) {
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
private fun TableBodyCell(text: String, width: Dp, align: TextAlign) {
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
