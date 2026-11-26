package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.ui.theme.GuidoBlue
import com.example.ui.theme.GuidoRed
import com.example.ui.theme.GuidoSurface
import com.example.ui.theme.GuidoSurfaceBorder
import com.example.ui.theme.GuidoTextMuted
import com.example.ui.theme.GuidoTextPrimary
import com.example.ui.theme.GuidoTextSecondary

@Composable
fun OnlineScreen(
    state: GuidoUiState,
    onSearchChange: (String) -> Unit,
    onIncItem: (String) -> Unit,
    onDecItem: (String) -> Unit,
    onAddOrder: (Long, String) -> Boolean,
    onDeleteOrder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var totalText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }

    val d = state.currentDay
    val itemMap = remember(state.menuItems) { state.menuItems.associateBy { it.id } }
    val filteredItems = remember(state.sortedMenuItems, state.onlineSearch) {
        val q = state.onlineSearch.trim().lowercase()
        state.sortedMenuItems.filter { it.name.lowercase().contains(q) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GuidoBackground)
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Input Online - ${GuidoCalculations.fmtTgl(state.selectedDate)}",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = GuidoTextPrimary
        )

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = GuidoSurface,
            border = BorderStroke(2.dp, GuidoBlue),
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "ORDER ONLINE",
                    color = GuidoBlue,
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
                            text = "Total",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF555555)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = totalText,
                            onValueChange = { v ->
                                if (v.all { it.isDigit() }) totalText = v
                            },
                            placeholder = { Text("misal: 85000") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GuidoBlue,
                                unfocusedBorderColor = Color(0xFFDDDDDD)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("online_total_input")
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Catatan",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF555555)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            placeholder = { Text("GoFood / GrabFood / ShopeeFood") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GuidoBlue,
                                unfocusedBorderColor = Color(0xFFDDDDDD)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("online_note_input")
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
                    value = state.onlineSearch,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Cari item online... misal: kopi hitam") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GuidoBlue,
                        unfocusedBorderColor = Color(0xFFDDDDDD)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("online_search_input")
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
                            .heightIn(max = 240.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filteredItems, key = { it.id }) { it ->
                            val qty = state.onlineQty[it.id] ?: 0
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
                                            text = "Sisa: $sisa",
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
                                                containerColor = GuidoBlue,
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
                Button(
                    onClick = {
                        val tot = totalText.toLongOrNull() ?: 0L
                        if (onAddOrder(tot, noteText)) {
                            totalText = ""
                            noteText = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuidoBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("add_online_order_button")
                ) {
                    Text(
                        text = "+ TAMBAH ORDER ONLINE",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                if (d.manualOnline.isEmpty()) {
                    Text(
                        text = "Belum ada order online manual hari ini",
                        fontSize = 12.sp,
                        color = GuidoTextMuted
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        d.manualOnline.forEach { o ->
                            val itemSummary = o.items.entries.joinToString(", ") { (k, q) ->
                                "${itemMap[k]?.name ?: k} x$q"
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GuidoSurface,
                                border = BorderStroke(1.dp, GuidoSurfaceBorder),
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
                                            text = o.note,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = GuidoTextPrimary
                                        )
                                        if (itemSummary.isNotEmpty()) {
                                            Text(
                                                text = itemSummary,
                                                fontSize = 12.sp,
                                                color = GuidoTextSecondary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = GuidoCalculations.fmtRupiah(o.total),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = GuidoTextPrimary
                                        )
                                        Text(
                                            text = "Hapus",
                                            color = GuidoRed,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clickable { pendingDeleteId = o.id }
                                                .padding(vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDeleteId?.let { id ->
        GuidoConfirmDialog(
            title = "Hapus Order Online?",
            message = "Hapus order online ini? Stok akan dibalikin.",
            confirmText = "Hapus",
            onConfirm = {
                onDeleteOrder(id)
                pendingDeleteId = null
            },
            onDismiss = { pendingDeleteId = null }
        )
    }
}
