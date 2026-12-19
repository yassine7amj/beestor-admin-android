package ma.beestor.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ma.beestor.admin.core.Fmt
import ma.beestor.admin.model.Order
import ma.beestor.admin.model.OrderStatus
import ma.beestor.admin.model.Role
import ma.beestor.admin.ui.DashboardState
import ma.beestor.admin.ui.components.CardBox
import ma.beestor.admin.ui.components.Chip
import ma.beestor.admin.ui.components.EmptyState
import ma.beestor.admin.ui.theme.BeestorLine
import ma.beestor.admin.ui.theme.BeestorMuted
import ma.beestor.admin.ui.theme.BeestorRed
import ma.beestor.admin.ui.theme.BeestorSurface
import ma.beestor.admin.ui.theme.statusColor

@Composable
fun OrdersScreen(
    state: DashboardState,
    onStatus: (String, String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("all") }
    var openId by remember { mutableStateOf<String?>(null) }

    val canEdit = state.role == Role.OWNER || state.role == Role.MANAGER
    val list = state.orders.filter { o ->
        (filter == "all" || o.status == filter) &&
            (query.isBlank() ||
                o.customer.contains(query, true) ||
                o.phone.contains(query) ||
                o.id.contains(query, true))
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
                placeholder = { Text("بحث بالاسم أو الهاتف أو الرمز") },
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
        item {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip("الكل", filter == "all") { filter = "all" }
                OrderStatus.ALL.forEach { s ->
                    FilterChip(OrderStatus.label(s), filter == s) { filter = s }
                }
            }
        }
        if (list.isEmpty()) {
            item { EmptyState("لا توجد طلبات") }
        }
        items(list, key = { it.id }) { o ->
            OrderCard(o, open = openId == o.id, canEdit = canEdit, onToggle = { openId = if (openId == o.id) null else o.id }, onStatus = onStatus)
        }
    }
}

@Composable
private fun FilterChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val c = if (selected) MaterialTheme.colorScheme.primary else BeestorMuted
    val shape = RoundedCornerShape(50)
    Box(
        Modifier
            .background(if (selected) c.copy(alpha = 0.14f) else BeestorSurface, shape)
            .border(1.dp, if (selected) c.copy(alpha = 0.4f) else BeestorLine, shape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(text, color = c, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun OrderCard(o: Order, open: Boolean, canEdit: Boolean, onToggle: () -> Unit, onStatus: (String, String) -> Unit) {
    CardBox(onClick = onToggle) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(o.customer.ifBlank { "—" }, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                    Text("${o.id} · ${Fmt.dateTime(o.ts)}", color = BeestorMuted, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(Fmt.money(o.total), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    Chip(OrderStatus.label(o.status), statusColor(o.status))
                }
            }
            if (open) {
                Text("${o.city} — ${o.address}", color = BeestorMuted, fontSize = 13.sp)
                Text("الهاتف: ${o.phone}", color = BeestorMuted, fontSize = 13.sp)
                if (o.coupon.isNotBlank()) Text("كود الخصم: ${o.coupon}", color = BeestorMuted, fontSize = 13.sp)
                o.items.forEach { i ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${i.qty}× ${i.name}", color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp)
                        Text(Fmt.money(i.price * i.qty), color = BeestorMuted, fontSize = 13.sp)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("التوصيل", color = BeestorMuted, fontSize = 13.sp)
                    Text(if (o.shipping <= 0) "مجاني" else Fmt.money(o.shipping), color = BeestorMuted, fontSize = 13.sp)
                }
                if (canEdit) {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OrderStatus.ALL.forEach { s ->
                            Box(
                                Modifier
                                    .background(
                                        if (o.status == s) statusColor(s).copy(alpha = 0.16f) else BeestorSurface,
                                        RoundedCornerShape(50)
                                    )
                                    .border(
                                        1.dp,
                                        if (o.status == s) statusColor(s).copy(alpha = 0.4f) else BeestorLine,
                                        RoundedCornerShape(50)
                                    )
                                    .clickable { onStatus(o.id, s) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(OrderStatus.label(s), color = statusColor(s), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
