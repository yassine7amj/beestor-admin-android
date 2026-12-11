package ma.beestor.admin.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ma.beestor.admin.BuildConfig
import ma.beestor.admin.ui.theme.BeestorMuted
import ma.beestor.admin.ui.theme.BeestorRed

/** The self-update prompt: optional (dismissible) or mandatory (blocking). */
@Composable
fun UpdateDialog(
    update: UpdateState,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
) {
    val info = update.info ?: return
    if (!update.visible) return

    AlertDialog(
        onDismissRequest = { if (!update.forced) onDismiss() },
        icon = { Icon(Icons.Outlined.SystemUpdate, null, tint = BeestorRed) },
        title = { Text(if (update.forced) "تحديث مطلوب" else "تحديث متوفّر", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("إصدار جديد ${info.versionName} (الحالي ${BuildConfig.VERSION_NAME})", fontSize = 14.sp)
                if (info.notes.isNotBlank()) {
                    Text(info.notes, color = BeestorMuted, fontSize = 13.sp)
                }
                if (update.downloading) {
                    LinearProgressIndicator(
                        progress = { update.progress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = BeestorRed,
                    )
                    Text("جارٍ التنزيل… ${update.progress}%", color = BeestorMuted, fontSize = 12.sp)
                }
                update.error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
                if (update.forced) {
                    Text(
                        "يتعذّر متابعة الاستخدام قبل التحديث إلى هذا الإصدار.",
                        color = MaterialTheme.colorScheme.error, fontSize = 12.sp,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onUpdate, enabled = !update.downloading) {
                Text(if (update.downloading) "جارٍ التنزيل…" else "تحديث الآن", color = BeestorRed, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            if (!update.forced) {
                TextButton(onClick = onDismiss, enabled = !update.downloading) {
                    Text("لاحقًا", color = BeestorMuted)
                }
            }
        },
    )
}
