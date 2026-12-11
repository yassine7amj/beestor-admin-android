package ma.beestor.admin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BeestorScheme = darkColorScheme(
    primary = BeestorRed,
    onPrimary = BeestorOnBg,
    secondary = BeestorRedBright,
    onSecondary = BeestorOnBg,
    background = BeestorBg,
    onBackground = BeestorOnBg,
    surface = BeestorSurface,
    onSurface = BeestorOnBg,
    surfaceVariant = BeestorSurfaceHigh,
    onSurfaceVariant = BeestorMuted,
    outline = BeestorLine,
    error = StatusCancelled,
)

/** The app is always dark — one consistent, professional look on every device. */
@Composable
fun BeestorTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = BeestorScheme, content = content)
}

/** Colour used for an order status chip. */
fun statusColor(status: String): Color = when (status) {
    "new" -> StatusNew
    "confirmed" -> StatusConfirmed
    "shipped" -> StatusShipped
    "delivered" -> StatusDelivered
    "cancelled" -> StatusCancelled
    else -> BeestorMuted
}
