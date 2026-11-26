package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GuidoCalculations
import com.example.data.MenuItemEntity
import com.example.ui.GuidoUiState
import com.example.ui.components.CategoryFilterChips
import com.example.ui.theme.GuidoAmber
import com.example.ui.theme.GuidoBackground
import com.example.ui.theme.GuidoGreen
import com.example.ui.theme.GuidoGreenSoft
import com.example.ui.theme.GuidoRed
import com.example.ui.theme.GuidoSurface
import com.example.ui.theme.GuidoSurfaceBorder
import com.example.ui.theme.GuidoTextMuted
import com.example.ui.theme.GuidoTextPrimary
import com.example.ui.theme.GuidoTextSecondary
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputScreen(
    state: GuidoUiState,
    onQueryChange: (String) -> Unit,
    onSelectDate: (String) -> Unit,
    onSelectToday: () -> Unit,
    onSelectFilterCat: (String) -> Unit,
    onAddSale: (String) -> Unit,
    onMinSale: (String) -> Unit,
    onAddTamu: (String) -> Unit,
    onMinTamu: (String) -> Unit,
    onSaveDiscountsAndQris: (Long, Long, Long, Long, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val d = state.currentDay
    val filtered = remember(state.sortedMenuItems, state.inputFilterCat, state.inputQuery) {
        val q = state.inputQuery.trim().lowercase()
        state.sortedMenuItems.filter { it ->
            GuidoCalculations.matchesCategoryFilter(it.cat, state.inputFilterCat) &&
                it.name.lowercase().contains(q)
        }
    }

    var dMinText by remember(state.selectedDate) { mutableStateOf(d.disc.min.toString()) }
    var dMakText by remember(state.selectedDate) { mutableStateOf(d.disc.mak.toString()) }
    var dRokText by remember(state.selectedDate) { mutableStateOf(d.disc.rok.toString()) }
    var qrisText by remember(state.selectedDate) { mutableStateOf(d.qris.toString()) }

    LaunchedEffect(state.selectedDate, d.disc, d.qris) {
        if ((dMinText.toLongOrNull() ?: 0L) != d.disc.min) dMinText = d.disc.min.toString()
        if ((dMakText.toLongOrNull() ?: 0L) != d.disc.mak) dMakText = d.disc.mak.toString()
        if ((dRokText.toLongOrNull() ?: 0L) != d.disc.rok) dRokText = d.disc.rok.toString()
        if ((qrisText.toLongOrNull() ?: 0L) != d.qris) qrisText = d.qris.toString()
    }

    var showDatePicker by remember { mutableStateOf(false) }

    val dMinVal = dMinText.toLongOrNull() ?: 0L
    val dMakVal = dMakText.toLongOrNull() ?: 0L
    val dRokVal = dRokText.toLongOrNull() ?: 0L
    val qrisVal = qrisText.toLongOrNull() ?: 0L

    val manualOnline = GuidoCalculations.manualOnlineTotal(d)
    val totUang = state.menuItems.sumOf { GuidoCalculations.totalItem(it, d) } + manualOnline
    val bonDisc = GuidoCalculations.bonDiscPaidTotal(state.bons, state.selectedDate)
    val totalDisc = dMinVal + dMakVal + dRokVal + bonDisc
    val subtotal = totUang - totalDisc - qrisVal - manualOnline

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GuidoBackground)
    ) {
        // Sticky top controls matching .top in index.html
        Surface(
            color = GuidoSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                OutlinedTextField(
                    value = state.inputQuery,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Ketik menu... misal: kopi hitam") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        if (state.inputQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GuidoGreen,
                        unfocusedBorderColor = Color(0xFFDDDDDD)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_search_field")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Green Datebar
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GuidoGreenSoft,
                    border = BorderStroke(1.5.dp, GuidoGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showDatePicker = true }
                                .padding(vertical = 6.dp)
                                .testTag("date_picker_trigger")
                        ) {
                            Text(
                                text = "TANGGAL:",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = GuidoTextPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Outlined.DateRange,
                                contentDescription = "Pilih tanggal",
                                tint = GuidoGreen
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = GuidoCalculations.fmtTgl(state.selectedDate),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = GuidoTextPrimary
                            )
                        }

                        Button(
                            onClick = onSelectToday,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = GuidoGreen),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("today_date_button")
                        ) {
                            Text(
                                text = "Hari Ini",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                CategoryFilterChips(
                    selectedCategory = state.inputFilterCat,
                    onSelectCategory = onSelectFilterCat
                )
            }
        }
        HorizontalDivider(color = GuidoSurfaceBorder, thickness = 1.dp)

        // Content List
        val isSearching = state.inputQuery.trim().isNotEmpty()
        val displayItems = if (isSearching) filtered.take(8) else filtered

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isSearching) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GuidoSurface,
                        border = BorderStroke(2.dp, GuidoGreen),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Hasil Cepat - ${displayItems.size} menu",
                                    fontWeight = FontWeight.Bold,
                                    color = GuidoTextPrimary
                                )
                                TextButton(onClick = { onQueryChange("") }) {
                                    Text("X", fontWeight = FontWeight.Black, color = GuidoTextPrimary)
                                }
                            }
                            if (displayItems.isEmpty()) {
                                Text(
                                    text = "Tidak ketemu - coba kata lain",
                                    color = GuidoTextSecondary,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { onQueryChange("") },
                                    border = BorderStroke(1.dp, GuidoGreen),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Lihat Semua Menu", fontWeight = FontWeight.Bold, color = GuidoGreen)
                                }
                            }
                        }
                    }
                }
            }

            if (!isSearching && displayItems.isEmpty()) {
                item {
                    Text(
                        text = "Tidak ada menu",
                        fontSize = 12.sp,
                        color = GuidoTextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }

            items(displayItems, key = { it.id }) { item ->
                val sCount = d.sales[item.id] ?: 0
                val tCount = d.tamu[item.id] ?: 0
                val bCount = GuidoCalculations.bonCountForItem(state.bons, item.id)
                InputMenuItemCard(
                    item = item,
                    salesCount = sCount,
                    tamuCount = tCount,
                    bonCount = bCount,
                    onAddSale = { onAddSale(item.id) },
                    onMinSale = { onMinSale(item.id) },
                    onAddTamu = { onAddTamu(item.id) },
                    onMinTamu = { onMinTamu(item.id) }
                )
            }

            // RINGKASAN Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GuidoSurface,
                    border = BorderStroke(1.dp, GuidoSurfaceBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "RINGKASAN",
                            color = GuidoGreen,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NumericSummaryField(
                                label = "Diskon Minuman (Rp)",
                                value = dMinText,
                                onValueChange = { v ->
                                    dMinText = v
                                    onSaveDiscountsAndQris(
                                        v.toLongOrNull() ?: 0L,
                                        dMakVal,
                                        dRokVal,
                                        qrisVal,
                                        false
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                            NumericSummaryField(
                                label = "Diskon Makanan (Rp)",
                                value = dMakText,
                                onValueChange = { v ->
                                    dMakText = v
                                    onSaveDiscountsAndQris(
                                        dMinVal,
                                        v.toLongOrNull() ?: 0L,
                                        dRokVal,
                                        qrisVal,
                                        false
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NumericSummaryField(
                                label = "Diskon Rokok (Rp)",
                                value = dRokText,
                                onValueChange = { v ->
                                    dRokText = v
                                    onSaveDiscountsAndQris(
                                        dMinVal,
                                        dMakVal,
                                        v.toLongOrNull() ?: 0L,
                                        qrisVal,
                                        false
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                            NumericSummaryField(
                                label = "QRIS (Rp)",
                                value = qrisText,
                                onValueChange = { v ->
                                    qrisText = v
                                    onSaveDiscountsAndQris(
                                        dMinVal,
                                        dMakVal,
                                        dRokVal,
                                        v.toLongOrNull() ?: 0L,
                                        false
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Total Uang: ${GuidoCalculations.fmtRupiah(totUang)}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = GuidoTextPrimary
                        )
                        Text(
                            text = "SUBTOTAL: ${GuidoCalculations.fmtRupiah(subtotal)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = GuidoTextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                onSaveDiscountsAndQris(dMinVal, dMakVal, dRokVal, qrisVal, true)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GuidoGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("save_diskon_qris_button")
                        ) {
                            Text(
                                text = "MASUKAN DISKON / QRIS",
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                        }

                        if (state.diskonSavedMsg.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = state.diskonSavedMsg,
                                color = GuidoGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(state.selectedDate) {
            GuidoCalculations.parseLocalDate(state.selectedDate)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toString()
                            onSelectDate(picked)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih", fontWeight = FontWeight.Bold, color = GuidoGreen)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun InputMenuItemCard(
    item: MenuItemEntity,
    salesCount: Int,
    tamuCount: Int,
    bonCount: Int,
    onAddSale: () -> Unit,
    onMinSale: () -> Unit,
    onAddTamu: () -> Unit,
    onMinTamu: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = GuidoSurface,
        border = BorderStroke(1.dp, GuidoSurfaceBorder),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("input_item_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = GuidoTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = GuidoCalculations.fmtRupiah(item.price),
                    color = GuidoGreen,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Sales = $salesCount | Tamu = $tamuCount | Bon = $bonCount",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = GuidoTextPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAddSale,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuidoGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("add_sale_${item.id}")
                ) {
                    Text("+SALE", fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
                Button(
                    onClick = onAddTamu,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuidoAmber,
                        contentColor = GuidoTextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("add_tamu_${item.id}")
                ) {
                    Text("+TAMU", fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onMinSale,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuidoRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("min_sale_${item.id}")
                ) {
                    Text("-SALE", fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
                Button(
                    onClick = onMinTamu,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuidoRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("min_tamu_${item.id}")
                ) {
                    Text("-TAMU", fontWeight = FontWeight.Black, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun NumericSummaryField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF555555)
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { next ->
                if (next.all { it.isDigit() }) onValueChange(next)
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GuidoGreen,
                unfocusedBorderColor = Color(0xFFDDDDDD)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
