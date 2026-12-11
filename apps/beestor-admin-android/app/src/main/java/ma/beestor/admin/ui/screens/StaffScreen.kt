package ma.beestor.admin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import ma.beestor.admin.model.StaffMember
import ma.beestor.admin.ui.DashboardState
import ma.beestor.admin.ui.components.BeestorField
import ma.beestor.admin.ui.components.CardBox
import ma.beestor.admin.ui.components.Chip
import ma.beestor.admin.ui.components.EmptyState
import ma.beestor.admin.ui.components.SectionTitle
import ma.beestor.admin.ui.theme.BeestorMuted
import ma.beestor.admin.ui.theme.BeestorRed
import ma.beestor.admin.ui.theme.BeestorSurfaceHigh
import ma.beestor.admin.ui.theme.StatusDelivered

@Composable
fun StaffScreen(
    state: DashboardState,
    onSave: (String, StaffMember) -> Unit,
    onDelete: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var uid by remember { mutableStateOf("") }

    LazyColumn(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionTitle("إضافة موظف")
                    BeestorField(name, { name = it }, "الاسم")
                    BeestorField(email, { email = it }, "البريد الإلكتروني")
                    BeestorField(uid, { uid = it }, "معرّف الحساب (UID)")
                    Text(
                        "أنشئ الحساب أولاً في Firebase Authentication ثم الصق معرّفه هنا.",
                        color = BeestorMuted, fontSize = 12.sp,
                    )
                    Button(
                        onClick = {
                            if (uid.isNotBlank()) {
                                onSave(uid.trim(), StaffMember(uid = uid.trim(), name = name.trim(), email = email.trim(), role = "manager", on = true, added = System.currentTimeMillis()))
                                name = ""; email = ""; uid = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BeestorRed),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Filled.PersonAdd, null)
                        Text("  إضافة موظف", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item { SectionTitle("الفريق") }
        if (state.staff.isEmpty()) item { EmptyState("لا يوجد أعضاء في الفريق بعد") }
        items(state.staff.entries.toList(), key = { it.key }) { (uidKey, m) ->
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text(m.name.ifBlank { m.email }, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                            Text(m.email.ifBlank { uidKey }, color = BeestorMuted, fontSize = 12.sp)
                        }
                        Switch(checked = m.on, onCheckedChange = { onSave(uidKey, m.copy(on = it)) })
                        IconButton(onClick = { onDelete(uidKey) }) {
                            Icon(Icons.Filled.Delete, null, tint = BeestorRed)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("owner", "manager", "staff").forEach { r ->
                            val label = when (r) { "owner" -> "مالك"; "manager" -> "مدير"; else -> "موظف" }
                            RolePill(label, m.role == r) { onSave(uidKey, m.copy(role = r)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RolePill(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clickable { onClick() }
            .background(if (selected) BeestorRed.copy(alpha = 0.18f) else BeestorSurfaceHigh, RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (selected) Box(Modifier.background(StatusDelivered, RoundedCornerShape(50)).padding(2.dp)) {}
            Text(label, color = if (selected) BeestorRed else BeestorMuted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
