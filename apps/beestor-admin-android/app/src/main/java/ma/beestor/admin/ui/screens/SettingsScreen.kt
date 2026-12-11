package ma.beestor.admin.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ma.beestor.admin.model.StoreSettings
import ma.beestor.admin.ui.DashboardState
import ma.beestor.admin.ui.components.BeestorField
import ma.beestor.admin.ui.components.CardBox
import ma.beestor.admin.ui.components.SectionTitle
import ma.beestor.admin.ui.theme.BeestorMuted
import ma.beestor.admin.ui.theme.BeestorRed

@Composable
fun SettingsScreen(
    state: DashboardState,
    onSave: (StoreSettings) -> Unit,
) {
    val s = state.settings
    var email by remember(s) { mutableStateOf(s.email) }
    var phone by remember(s) { mutableStateOf(s.phone) }
    var whats by remember(s) { mutableStateOf(s.whats) }
    var freeOver by remember(s) { mutableStateOf(s.freeOver.toString()) }
    var ship by remember(s) { mutableStateOf(s.ship.toString()) }
    var maint by remember(s) { mutableStateOf(s.maint) }

    LazyColumn(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle("معلومات المتجر")
                    BeestorField(email, { email = it }, "بريد المتجر", keyboardType = KeyboardType.Email)
                    BeestorField(phone, { phone = it }, "هاتف المتجر", keyboardType = KeyboardType.Phone)
                    BeestorField(whats, { whats = it }, "رقم واتساب", keyboardType = KeyboardType.Phone)
                }
            }
        }
        item {
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle("التوصيل")
                    BeestorField(freeOver, { freeOver = it }, "توصيل مجاني ابتداءً من (د.م)", keyboardType = KeyboardType.Number)
                    BeestorField(ship, { ship = it }, "رسوم التوصيل (د.م)", keyboardType = KeyboardType.Number)
                }
            }
        }
        item {
            CardBox {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("وضع الصيانة", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                        Text("إغلاق المتجر مؤقتًا", color = BeestorMuted, fontSize = 12.sp)
                    }
                    Switch(checked = maint, onCheckedChange = { maint = it })
                }
            }
        }
        item {
            Button(
                onClick = {
                    onSave(
                        StoreSettings(
                            email = email.trim(),
                            phone = phone.trim(),
                            whats = whats.replace(Regex("[^0-9]"), ""),
                            freeOver = freeOver.toIntOrNull() ?: s.freeOver,
                            ship = ship.toIntOrNull() ?: s.ship,
                            maint = maint,
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = BeestorRed),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("حفظ الإعدادات", fontWeight = FontWeight.Bold) }
        }
    }
}
