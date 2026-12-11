package ma.beestor.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ma.beestor.admin.core.Fmt
import ma.beestor.admin.model.OrderStatus
import ma.beestor.admin.ui.DashboardState
import ma.beestor.admin.ui.components.CardBox
import ma.beestor.admin.ui.components.Chip
import ma.beestor.admin.ui.components.EmptyState
import ma.beestor.admin.ui.components.SectionTitle
import ma.beestor.admin.ui.components.StatCard
import ma.beestor.admin.ui.theme.BeestorLine
import ma.beestor.admin.ui.theme.BeestorMuted
import ma.beestor.admin.ui.theme.BeestorRed
import ma.beestor.admin.ui.theme.StatusNew
import ma.beestor.admin.ui.theme.StatusConfirmed
import ma.beestor.admin.ui.theme.statusColor

@Composable
fun OverviewScreen(state: DashboardState) {
    LazyColumn(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("الإيرادات", Fmt.money(state.revenue), Icons.Outlined.Payments, StatusConfirmed, Modifier.weight(1f))
                StatCard("الطلبات", state.orders.size.toString(), Icons.Outlined.ShoppingBag, StatusNew, Modifier.weight(1f))
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("المنتجات", state.products.size.toString(), Icons.Outlined.Inventory2, StatusConfirmed, Modifier.weight(1f))
                StatCard("رسائل غير مقروءة", state.unreadMessages.toString(), Icons.Outlined.Mail, BeestorRed, Modifier.weight(1f))
            }
        }

        item {
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("حالات الطلب")
                    OrderStatus.ALL.forEach { s ->
                        val count = state.orders.count { it.status == s }
                        val max = (state.orders.size).coerceAtLeast(1)
                        val w = count.toFloat() / max
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(OrderStatus.label(s), color = statusColor(s), fontSize = 13.sp)
                                Text(count.toString(), color = BeestorMuted, fontSize = 13.sp)
                            }
                            Box(
                                Modifier.fillMaxWidth().height(8.dp)
                                    .background(BeestorLine, RoundedCornerShape(50))
                            ) {
                                Box(
                                    Modifier.fillMaxWidth(w).height(8.dp)
                                        .background(statusColor(s), RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }
            }
        }

        item { SectionTitle("آخر الطلبات") }
        if (state.orders.isEmpty()) {
            item { EmptyState("لا توجد بيانات بعد") }
        } else {
            items(state.orders.take(5)) { o ->
                CardBox {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(o.customer.ifBlank { o.id }, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                            Text("${o.city} · ${Fmt.relative(o.ts)}", color = BeestorMuted, fontSize = 12.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Fmt.money(o.total), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            Chip(OrderStatus.label(o.status), statusColor(o.status))
                        }
                    }
                }
            }
        }

        item { SectionTitle("مخزون منخفض") }
        if (state.lowStock.isEmpty()) {
            item { EmptyState("كل المنتجات متوفرة") }
        } else {
            items(state.lowStock.take(6)) { p ->
                CardBox {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            androidx.compose.material3.Icon(Icons.Filled.Warning, null, tint = StatusNew)
                            Text(p.name, color = MaterialTheme.colorScheme.onBackground)
                        }
                        Chip("${p.stock} قطعة", StatusNew)
                    }
                }
            }
        }
    }
}
