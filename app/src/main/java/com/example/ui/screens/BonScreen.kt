package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GuidoCalculations
import com.example.ui.GuidoUiState
import com.example.ui.components.GuidoConfirmDialog
import com.example.ui.theme.GuidoBackground
import com.example.ui.theme.GuidoGreen
import com.example.ui.theme.GuidoOrange
import com.example.ui.theme.GuidoOrangeBorder
import com.example.ui.theme.GuidoOrangeDark
import com.example.ui.theme.GuidoOrangeSoft
import com.example.ui.theme.GuidoRed
import com.example.ui.theme.GuidoSurface
import com.example.ui.theme.GuidoSurfaceBorder
import com.example.ui.theme.GuidoTextMuted
import com.example.ui.theme.GuidoTextPrimary
import com.example.ui.theme.GuidoTextSecondary
import kotlin.math.max

@Composable
fun BonScreen(
    state: GuidoUiState,
    onSearchChange: (String) -> Unit,
    onIncItem: (String) -> Unit,
    onDecItem: (String) -> Unit,
    onAddBon: (String, Long) -> Boolean,
    onMarkLunas: (String) -> Unit,
    onDeleteBon: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var namaText by remember { mutableStateOf("") }
    var diskonText by remember { mutableStateOf("0") }
    var pendingDeleteBonId by remember { mutableStateOf<String?>(null) }

    val d = state.currentDay
    val itemMap = remember(state.menuItems) { state.menuItems.associateBy { it.id } }
    val filteredItems = remember(state.sortedMenuItems, state.bonSearch) {
        val q = state.bonSearch.trim().lowercase()
        state.sortedMenuItems.filter { it.name.lowercase().contains(q) }
    }

    val grossPreview = state.bonQty.entries.sumOf { (id, qty) ->
        qty * (itemMap[id]?.price ?: 0L)
    }
    val discInput = diskonText.toLongOrNull() ?: 0L
    val discClamped = discInput.coerceIn(0L, grossPreview)
    val netPreview = max(0L, grossPreview - discClamped)

    val unpaidBons = remember(state.bons) {
        GuidoCalculations.bonUnpaidAll(state.bons).sortedBy { it.createdDate }
    }
    val bonTotal = remember(state.bons) {
        GuidoCalculations.bonTotal(state.bons)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GuidoBackground)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = GuidoSurface,
            border = BorderStroke(2.dp, GuidoOrange),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "BON",
                    color = GuidoOrangeDark,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Nama",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF555555)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = namaText,
                            onValueChange = { namaText = it },
                            placeholder = { Text("misal: Budi / Asep") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GuidoOrange,
                                unfocusedBorderColor = Color(0xFFDDDDDD)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bon_name_input")
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Diskon (Rp)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF555555)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = diskonText,
                            onValueChange = { v ->
                                if (v.all { it.isDigit() }) diskonText = v
                            },
                            placeholder = { Text("0 / misal: 5000") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GuidoOrange,
                                unfocusedBorderColor = Color(0xFFDDDDDD)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bon_diskon_input")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Pilih Item",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF555555)
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = state.bonSearch,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Cari item bon... misal: kopi hitam") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GuidoOrange,
                        unfocusedBorderColor = Color(0xFFDDDDDD)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bon_search_input")
                )

                Spacer(modifier = Modifier.height(8.dp))
                if (filteredItems.isEmpty()) {
                    Text(
                        text = "Tidak ketemu - coba kata lain",
                        fontSize = 12.sp,
                        color = GuidoTextMuted,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filteredItems, key = { it.id }) { it ->
                            val qty = state.bonQty[it.id] ?: 0
                            val sisa = GuidoCalculations.stockAkhir(it, d)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = GuidoSurface,
                                border = BorderStroke(1.dp, GuidoSurfaceBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = it.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = GuidoTextPrimary
                                        )
                                        Text(
                                            text = "${GuidoCalculations.fmtRupiah(it.price)} | Sisa: $sisa",
                                            fontSize = 12.sp,
                                            color = GuidoTextMuted
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { onDecItem(it.id) },
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, Color(0xFFDDDDDD)),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = GuidoSurface,
                                                contentColor = GuidoTextPrimary
                                            ),
                                            contentPadding = PaddingValues(0.dp),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Text("-", fontWeight = FontWeight.Black, fontSize = 16.sp)
                                        }
                                        Text(
                                            text = qty.toString(),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 15.sp,
                                            color = GuidoTextPrimary
                                        )
                                        Button(
                                            onClick = { onIncItem(it.id) },
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = GuidoOrange,
                                                contentColor = Color.White
                                            ),
                                            contentPadding = PaddingValues(0.dp),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Text("+", fontWeight = FontWeight.Black, fontSize = 16.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Total: ${GuidoCalculations.fmtRupiah(netPreview)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = GuidoTextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (onAddBon(namaText, discInput)) {
                            namaText = ""
                            diskonText = "0"
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuidoOrange,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("add_bon_button")
                ) {
                    Text(
                        text = "+ TAMBAH BON",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Daftar Bon",
                    color = GuidoOrangeDark,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (unpaidBons.isEmpty()) {
                    Text(
                        text = "Belom ada yang bon. Bon tersimpan terus sampai dipencet LUNAS, walau ganti tanggal.",
                        fontSize = 12.sp,
                        color = GuidoTextMuted
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        unpaidBons.forEach { b ->
                            val desc = b.items.entries.joinToString(", ") { (k, qty) ->
                                "${itemMap[k]?.name ?: k} x$qty"
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GuidoOrangeSoft,
                                border = BorderStroke(1.dp, GuidoOrangeBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${b.nama} (bon tgl ${GuidoCalculations.fmtTgl(b.createdDate.ifEmpty { state.selectedDate })})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = GuidoTextPrimary
                                        )
                                        Text(
                                            text = desc,
                                            fontSize = 12.sp,
                                            color = GuidoTextPrimary
                                        )
                                        Text(
                                            text = "${GuidoCalculations.fmtRupiah(b.total)} - BELOM BAYAR",
                                            fontSize = 12.sp,
                                            color = GuidoTextSecondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = { onMarkLunas(b.id) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = GuidoGreen,
                                                contentColor = Color.White
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier.height(40.dp)
                                        ) {
                                            Text("LUNAS", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                        }
                                        OutlinedButton(
                                            onClick = { pendingDeleteBonId = b.id },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, GuidoRed),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = GuidoSurface,
                                                contentColor = GuidoRed
                                            ),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier.height(40.dp)
                                        ) {
                                            Text("Hapus", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Total Bon Belom Bayar (semua tanggal): ${GuidoCalculations.fmtRupiah(bonTotal)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = GuidoTextPrimary
                )
            }
        }
    }

    pendingDeleteBonId?.let { bid ->
        GuidoConfirmDialog(
            title = "Hapus Bon?",
            message = "Hapus bon ini? Terjual & stok dibalikin, dianggap batal.",
            confirmText = "Hapus",
            onConfirm = {
                onDeleteBon(bid)
                pendingDeleteBonId = null
            },
            onDismiss = { pendingDeleteBonId = null }
        )
    }
}
