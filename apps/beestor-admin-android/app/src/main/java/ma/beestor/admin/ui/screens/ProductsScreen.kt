package ma.beestor.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import ma.beestor.admin.core.Fmt
import ma.beestor.admin.model.Product
import ma.beestor.admin.model.Role
import ma.beestor.admin.ui.DashboardState
import ma.beestor.admin.ui.components.BeestorField
import ma.beestor.admin.ui.components.CardBox
import ma.beestor.admin.ui.components.Chip
import ma.beestor.admin.ui.components.EmptyState
import ma.beestor.admin.ui.theme.BeestorLine
import ma.beestor.admin.ui.theme.BeestorMuted
import ma.beestor.admin.ui.theme.BeestorRed
import ma.beestor.admin.ui.theme.BeestorSurface
import ma.beestor.admin.ui.theme.BeestorSurfaceHigh
import ma.beestor.admin.ui.theme.StatusDelivered

@Composable
fun ProductsScreen(
    state: DashboardState,
    onToggleHidden: (Product) -> Unit,
    onSave: (Product, Int, Double) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Product?>(null) }
    val canEdit = state.role == Role.OWNER || state.role == Role.MANAGER

    val list = state.products.filter {
        query.isBlank() || it.name.contains(query, true) || it.category.contains(query, true)
    }

    LazyColumn(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("بحث عن منتج") },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = BeestorMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BeestorSurface,
                    unfocusedContainerColor = BeestorSurface,
                    focusedBorderColor = BeestorRed,
                    unfocusedBorderColor = BeestorLine,
                ),
            )
        }
        if (list.isEmpty()) item { EmptyState("لا توجد منتجات") }
        items(list, key = { it.id }) { p ->
            CardBox(onClick = { if (canEdit) editing = p }) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(BeestorSurfaceHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (p.img.isNotBlank()) {
                            AsyncImage(
                                model = p.img,
                                contentDescription = null,
                                modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            Icon(Icons.Outlined.Inventory2, null, tint = BeestorMuted)
                        }
                    }
                    Column(Modifier.weight(1f)) {
                        Text(p.name, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                        Text("${p.category} · ${Fmt.money(p.price)}", color = BeestorMuted, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                            Chip(if (p.stock > 0) "${p.stock} بالمخزون" else "نفد المخزون", if (p.stock > 0) StatusDelivered else BeestorRed)
                            if (p.hidden) Chip("مخفي", BeestorMuted)
                        }
                    }
                    Switch(
                        checked = !p.hidden,
                        enabled = canEdit,
                        onCheckedChange = { onToggleHidden(p) },
                    )
                }
            }
        }
    }

    val target = editing
    if (target != null) {
        EditProductDialog(
            product = target,
            onDismiss = { editing = null },
            onSave = { stock, price -> onSave(target, stock, price); editing = null },
        )
    }
}

@Composable
private fun EditProductDialog(product: Product, onDismiss: () -> Unit, onSave: (Int, Double) -> Unit) {
    var stock by remember { mutableStateOf(product.stock.toString()) }
    var price by remember { mutableStateOf(product.price.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(product.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BeestorField(price, { price = it }, "السعر (د.م)", keyboardType = KeyboardType.Number)
                BeestorField(stock, { stock = it }, "المخزون", keyboardType = KeyboardType.Number)
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(stock.toIntOrNull() ?: product.stock, price.toDoubleOrNull() ?: product.price) }) {
                Text("حفظ", color = BeestorRed)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء", color = BeestorMuted) } },
    )
}
