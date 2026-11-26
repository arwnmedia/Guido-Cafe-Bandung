package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.DeliveryDining
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.GuidoDefaults
import com.example.ui.theme.GuidoGreen
import com.example.ui.theme.GuidoRed
import com.example.ui.theme.GuidoRedSoft
import com.example.ui.theme.GuidoSurface
import com.example.ui.theme.GuidoSurfaceBorder
import com.example.ui.theme.GuidoTextMuted
import com.example.ui.theme.GuidoTextPrimary

@Composable
fun GuidoTopHeader(
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = GuidoSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.guido_logo),
                    contentDescription = stringResource(R.string.cd_guido_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .height(52.dp)
                )

                OutlinedButton(
                    onClick = onLogoutClick,
                    shape = CircleShape,
                    border = BorderStroke(1.5.dp, GuidoRed),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = GuidoSurface,
                        contentColor = GuidoRed
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .height(36.dp)
                        .testTag("logout_button")
                ) {
                    Text(
                        text = stringResource(R.string.logout_button),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
            }
            HorizontalDivider(color = GuidoSurfaceBorder, thickness = 1.dp)
        }
    }
}

enum class BottomTab(val tag: String) {
    INPUT("tab_input"),
    ONLINE("tab_online"),
    DASHBOARD("tab_dashboard"),
    BON("tab_bon"),
    LAPORAN("tab_laporan")
}

@Composable
fun GuidoBottomBar(
    activeTab: BottomTab?,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = GuidoSurface,
        shadowElevation = 8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = GuidoSurfaceBorder, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    label = stringResource(R.string.nav_input),
                    icon = Icons.Outlined.ReceiptLong,
                    selected = activeTab == BottomTab.INPUT,
                    testTag = BottomTab.INPUT.tag,
                    onClick = { onSelectTab(BottomTab.INPUT) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = stringResource(R.string.nav_online),
                    icon = Icons.Outlined.DeliveryDining,
                    selected = activeTab == BottomTab.ONLINE,
                    testTag = BottomTab.ONLINE.tag,
                    onClick = { onSelectTab(BottomTab.ONLINE) },
                    modifier = Modifier.weight(1f)
                )
                // Center Dashboard logo item matching index.html
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1.2f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTab(BottomTab.DASHBOARD) }
                        .padding(vertical = 2.dp)
                        .testTag(BottomTab.DASHBOARD.tag)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .shadow(3.dp, CircleShape)
                            .clip(CircleShape)
                            .background(GuidoGreen)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.guido_logo),
                            contentDescription = stringResource(R.string.nav_dashboard),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.nav_dashboard),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GuidoGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BottomNavItem(
                    label = stringResource(R.string.nav_bon),
                    icon = Icons.Outlined.MenuBook,
                    selected = activeTab == BottomTab.BON,
                    testTag = BottomTab.BON.tag,
                    onClick = { onSelectTab(BottomTab.BON) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = stringResource(R.string.nav_laporan),
                    icon = Icons.Outlined.Assessment,
                    selected = activeTab == BottomTab.LAPORAN,
                    testTag = BottomTab.LAPORAN.tag,
                    onClick = { onSelectTab(BottomTab.LAPORAN) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (selected) GuidoGreen else GuidoTextMuted
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryFilterChips(
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        GuidoDefaults.FILTER_CATEGORIES.forEach { cat ->
            val active = selectedCategory == cat
            Surface(
                shape = CircleShape,
                color = if (active) GuidoGreen else GuidoSurface,
                border = BorderStroke(1.5.dp, GuidoGreen),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onSelectCategory(cat) }
                    .testTag("filter_chip_$cat")
            ) {
                Text(
                    text = cat,
                    color = if (active) Color.White else GuidoGreen,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

sealed interface TotalsRow {
    data class Item(val label: String, val value: String, val highlightRed: Boolean = false) : TotalsRow
    object MinusDivider : TotalsRow
}

@Composable
fun TotalsBoxCard(
    rows: List<TotalsRow>,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = GuidoSurface,
        border = BorderStroke(1.5.dp, GuidoTextPrimary),
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            rows.forEachIndexed { index, row ->
                when (row) {
                    is TotalsRow.MinusDivider -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "−",
                                fontWeight = FontWeight.Black,
                                color = GuidoTextMuted,
                                fontSize = 15.sp
                            )
                        }
                    }
                    is TotalsRow.Item -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (row.highlightRed) GuidoRedSoft else GuidoSurface)
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = row.label,
                                fontWeight = if (row.highlightRed) FontWeight.Black else FontWeight.Medium,
                                fontSize = 13.sp,
                                color = GuidoTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = row.value,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = GuidoTextPrimary
                            )
                        }
                    }
                }
                if (index < rows.lastIndex) {
                    HorizontalDivider(color = Color(0xFFDDDDDD), thickness = 1.dp)
                }
            }
        }
    }
}

@Composable
fun GuidoConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    confirmColor: Color = GuidoRed,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = title, fontWeight = FontWeight.ExtraBold)
        },
        text = {
            Text(text = message, style = MaterialTheme.typography.bodyLarge)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = confirmColor)
            ) {
                Text(confirmText, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", fontWeight = FontWeight.Bold)
            }
        }
    )
}
