package ma.beestor.admin.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Done
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.Reply
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ma.beestor.admin.core.Fmt
import ma.beestor.admin.model.Message
import ma.beestor.admin.ui.DashboardState
import ma.beestor.admin.ui.components.CardBox
import ma.beestor.admin.ui.components.EmptyState
import ma.beestor.admin.ui.theme.BeestorMuted
import ma.beestor.admin.ui.theme.BeestorRed

@Composable
fun MessagesScreen(
    state: DashboardState,
    onToggleRead: (Message) -> Unit,
) {
    val ctx = LocalContext.current
    LazyColumn(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        if (state.messages.isEmpty()) item { EmptyState("لا توجد رسائل") }
        items(state.messages, key = { it.id }) { m ->
            CardBox {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!m.read) Box(Modifier.size(8.dp).background(BeestorRed, CircleShape))
                        Column(Modifier.weight(1f)) {
                            Text(m.name.ifBlank { m.email }, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                            Text(m.email, color = BeestorMuted, fontSize = 12.sp)
                        }
                        Text(Fmt.relative(m.ts), color = BeestorMuted, fontSize = 12.sp)
                    }
                    Text(m.text, color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = { onToggleRead(m) }) {
                            Icon(
                                if (m.read) Icons.Outlined.MarkEmailUnread else Icons.Outlined.Done,
                                contentDescription = null,
                                tint = BeestorMuted,
                            )
                        }
                        IconButton(onClick = {
                            val i = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${m.email}"))
                            runCatching { ctx.startActivity(i) }
                        }) {
                            Icon(Icons.Outlined.Reply, contentDescription = null, tint = BeestorRed)
                        }
                    }
                }
            }
        }
    }
}
