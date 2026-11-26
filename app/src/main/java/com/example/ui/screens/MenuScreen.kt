package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.data.GuidoDefaults
import com.example.data.MenuItemEntity
import com.example.ui.GuidoUiState
import com.example.ui.components.CategoryFilterChips
import com.example.ui.components.GuidoConfirmDialog
import com.example.ui.theme.GuidoBackground
import com.example.ui.theme.GuidoGreen
import com.example.ui.theme.GuidoRed
import com.example.ui.theme.GuidoSurface
import com.example.ui.theme.GuidoSurfaceBorder
import com.example.ui.theme.GuidoTextPrimary

@Composable
fun MenuScreen(
    state: GuidoUiState,
    onQueryChange: (String) -> Unit,
    onSelectFilterCat: (String) -> Unit,
    onUpdateItem: (MenuItemEntity) -> Unit,
    onDeleteItem: (String) -> Unit,
    onAddMenu: (String, String, Long) -> Boolean,
    onResetMenu: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var showResetDialog by remember { mutableStateOf(false) }
    var pendingDeleteItemId by remember { mutableStateOf<String?>(null) }

    var newName by remember { mutableStateOf("") }
    var newCat by remember { mutableStateOf("MINUMAN") }
    var newPriceText by remember { mutableStateOf("0") }
    var catMenuExpanded by remember { mutableStateOf(false) }

    val d = state.currentDay
    val filtered = remember(state.sortedMenuItems, state.menuFilterCat, state.menuQuery) {
        val q = state.menuQuery.trim().lowercase()
        state.sortedMenuItems.filter { it ->
            GuidoCalculations.matchesCategoryFilter(it.cat, state.menuFilterCat) &&
                it.name.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(GuidoBackground),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Kembali"
                    )
                }
                Text(
                    text = "Kelola Menu & Stok",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GuidoTextPrimary
                )
            }
        }

        item {
            OutlinedButton(
                onClick = { showResetDialog = true },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, GuidoRed),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = GuidoSurface,
                    contentColor = GuidoRed
                ),
                modifier = Modifier.testTag("reset_menu_button")
            ) {
                Text(
                    text = "Reset Menu (Kalau Menu Hilang)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }
        }

        item {
            OutlinedTextField(
                value = state.menuQuery,
                onValueChange = onQueryChange,
                placeholder = { Text("Cari di Daftar Menu...") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GuidoGreen,
                    unfocusedBorderColor = Color(0xFFDDDDDD)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("menu_search_field")
            )
            Spacer(modifier = Modifier.height(8.dp))
            CategoryFilterChips(
                selectedCategory = state.menuFilterCat,
                onSelectCategory = onSelectFilterCat
            )
        }

        items(filtered, key = { it.id }) { item ->
            val akhir = GuidoCalculations.stockAkhir(item, d)
            MenuEditCard(
                item = item,
                stockAkhir = akhir,
                onUpdate = onUpdateItem,
                onRequestDelete = { pendingDeleteItemId = item.id }
            )
        }

        // + Tambah Menu Baru Card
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
                        text = "+ Tambah Menu Baru",
                        color = GuidoGreen,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Nama", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF555555))
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_menu_name_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Kategori", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF555555))
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = newCat,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = {
                                Icon(Icons.Outlined.ArrowDropDown, contentDescription = "Pilih kategori")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { catMenuExpanded = true }
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { catMenuExpanded = true }
                        )
                        DropdownMenu(
                            expanded = catMenuExpanded,
                            onDismissRequest = { catMenuExpanded = false }
                        ) {
                            GuidoDefaults.NEW_MENU_CATEGORIES.forEach { catOption ->
                                DropdownMenuItem(
                                    text = { Text(catOption) },
                                    onClick = {
                                        newCat = catOption
                                        catMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Harga Jual", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF555555))
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = newPriceText,
                        onValueChange = { v -> if (v.all { it.isDigit() }) newPriceText = v },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_menu_price_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val p = newPriceText.toLongOrNull() ?: 0L
                            if (onAddMenu(newName, newCat, p)) {
                                newName = ""
                                newPriceText = "0"
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GuidoGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("add_new_menu_button")
                    ) {
                        Text("Tambah Menu", fontWeight = FontWeight.Black, fontSize = 15.sp)
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        GuidoConfirmDialog(
            title = "Reset Menu?",
            message = "Balikin menu ke 28 menu awal?",
            confirmText = "Reset Menu",
            onConfirm = {
                showResetDialog = false
                onResetMenu()
            },
            onDismiss = { showResetDialog = false }
        )
    }

    pendingDeleteItemId?.let { id ->
        GuidoConfirmDialog(
            title = "Hapus Menu?",
            message = "Hapus menu ini?",
            confirmText = "Hapus",
            onConfirm = {
                onDeleteItem(id)
                pendingDeleteItemId = null
            },
            onDismiss = { pendingDeleteItemId = null }
        )
    }
}

@Composable
private fun MenuEditCard(
    item: MenuItemEntity,
    stockAkhir: Int,
    onUpdate: (MenuItemEntity) -> Unit,
    onRequestDelete: () -> Unit
) {
    var priceText by remember(item.id, item.price) { mutableStateOf(item.price.toString()) }
    var onlineText by remember(item.id, item.priceOnline, item.price) {
        mutableStateOf((if (item.priceOnline > 0L) item.priceOnline else item.price).toString())
    }
    var stockAwalText by remember(item.id, item.stockAwal) { mutableStateOf(item.stockAwal.toString()) }
    var masukText by remember(item.id, item.masuk) { mutableStateOf(item.masuk.toString()) }
    var retText by remember(item.id, item.ret) { mutableStateOf(item.ret.toString()) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = GuidoSurface,
        border = BorderStroke(1.dp, GuidoSurfaceBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = GuidoTextPrimary
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = GuidoCalculations.catLabel(item.cat),
                    color = GuidoGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MenuNumField(
                    label = "Harga Jual (Toko)",
                    value = priceText,
                    onValueChange = { v ->
                        priceText = v
                        onUpdate(item.copy(price = v.toLongOrNull() ?: 0L))
                    },
                    modifier = Modifier.weight(1f)
                )
                MenuNumField(
                    label = "Harga Online",
                    value = onlineText,
                    onValueChange = { v ->
                        onlineText = v
                        onUpdate(item.copy(priceOnline = v.toLongOrNull() ?: 0L))
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MenuNumField(
                    label = "Stock Awal",
                    value = stockAwalText,
                    onValueChange = { v ->
                        stockAwalText = v
                        onUpdate(item.copy(stockAwal = v.toIntOrNull() ?: 0))
                    },
                    modifier = Modifier.weight(1f)
                )
                MenuNumField(
                    label = "Barang Masuk",
                    value = masukText,
                    onValueChange = { v ->
                        masukText = v
                        onUpdate(item.copy(masuk = v.toIntOrNull() ?: 0))
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MenuNumField(
                    label = "Return / Rusak",
                    value = retText,
                    onValueChange = { v ->
                        retText = v
                        onUpdate(item.copy(ret = v.toIntOrNull() ?: 0))
                    },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Stock Akhir: $stockAkhir",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GuidoTextPrimary
                )
                Text(
                    text = " - ",
                    fontSize = 12.sp,
                    color = GuidoTextPrimary
                )
                Text(
                    text = "Hapus",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GuidoRed,
                    modifier = Modifier
                        .clickable(onClick = onRequestDelete)
                        .padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MenuNumField(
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
        Spacer(modifier = Modifier.height(3.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { next ->
                if (next.all { it.isDigit() }) onValueChange(next)
            },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GuidoGreen,
                unfocusedBorderColor = Color(0xFFDDDDDD)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
