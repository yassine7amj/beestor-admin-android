package ma.beestor.admin.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ma.beestor.admin.model.Advanced
import ma.beestor.admin.ui.DashboardState
import ma.beestor.admin.ui.components.BeestorField
import ma.beestor.admin.ui.components.CardBox
import ma.beestor.admin.ui.components.SectionTitle
import ma.beestor.admin.ui.theme.BeestorMuted
import ma.beestor.admin.ui.theme.BeestorRed

@Composable
fun AdvancedScreen(
    state: DashboardState,
    onSave: (Advanced) -> Unit,
) {
    val a = state.advanced
    var storeName by remember(a) { mutableStateOf(a.storeName) }
    var storeDesc by remember(a) { mutableStateOf(a.storeDesc) }
    var instagram by remember(a) { mutableStateOf(a.instagram) }
    var tiktok by remember(a) { mutableStateOf(a.tiktok) }
    var notifyUrl by remember(a) { mutableStateOf(a.notifyUrl) }
    var maintMsg by remember(a) { mutableStateOf(a.maintMsg) }
    var maintUntil by remember(a) { mutableStateOf(a.maintUntil) }
    var lowStock by remember(a) { mutableStateOf(a.lowStock.toString()) }
    var announcement by remember(a) { mutableStateOf(a.announcement) }
    var minApp by remember(a) { mutableStateOf(a.minAppVersionCode.toString()) }

    LazyColumn(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle("هوية المتجر")
                    BeestorField(storeName, { storeName = it }, "اسم المتجر")
                    BeestorField(storeDesc, { storeDesc = it }, "وصف المتجر")
                    BeestorField(instagram, { instagram = it }, "رابط إنستغرام")
                    BeestorField(tiktok, { tiktok = it }, "رابط تيك توك")
                }
            }
        }
        item {
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle("الإشعارات والصيانة")
                    BeestorField(notifyUrl, { notifyUrl = it }, "رابط الويب هوك")
                    BeestorField(maintMsg, { maintMsg = it }, "رسالة الصيانة", singleLine = false)
                    BeestorField(maintUntil, { maintUntil = it }, "موعد إعادة الفتح (ISO)", keyboardType = KeyboardType.Text)
                    BeestorField(lowStock, { lowStock = it }, "حد تنبيه المخزون", keyboardType = KeyboardType.Number)
                }
            }
        }
        item {
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionTitle("التطبيق والتحديثات")
                    Text(
                        "هذان الحقلان يصلان للتطبيق فورًا دون تحديث: إعلان يظهر للموظفين، وأدنى إصدار مطلوب يفرض التحديث.",
                        color = BeestorMuted, fontSize = 12.sp,
                    )
                    BeestorField(announcement, { announcement = it }, "إعلان داخل التطبيق", singleLine = false)
                    BeestorField(minApp, { minApp = it }, "أدنى versionCode مطلوب (0 = لا إلزام)", keyboardType = KeyboardType.Number)
                }
            }
        }
        item {
            Button(
                onClick = {
                    onSave(
                        a.copy(
                            storeName = storeName.trim().ifEmpty { "Beestor" },
                            storeDesc = storeDesc.trim(),
                            instagram = instagram.trim(),
                            tiktok = tiktok.trim(),
                            notifyUrl = notifyUrl.trim(),
                            maintMsg = maintMsg,
                            maintUntil = maintUntil.trim(),
                            lowStock = lowStock.toIntOrNull() ?: a.lowStock,
                            announcement = announcement,
                            minAppVersionCode = minApp.toIntOrNull() ?: 0,
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = BeestorRed),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("حفظ الإعدادات المتقدّمة", fontWeight = FontWeight.Bold) }
        }
    }
}
