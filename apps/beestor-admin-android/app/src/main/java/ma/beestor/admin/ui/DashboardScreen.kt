package ma.beestor.admin.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Hexagon
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ma.beestor.admin.core.Section
import ma.beestor.admin.ui.screens.AdvancedScreen
import ma.beestor.admin.ui.screens.MessagesScreen
import ma.beestor.admin.ui.screens.OrdersScreen
import ma.beestor.admin.ui.screens.OverviewScreen
import ma.beestor.admin.ui.screens.ProductsScreen
import ma.beestor.admin.ui.screens.SettingsScreen
import ma.beestor.admin.ui.screens.StaffScreen
import ma.beestor.admin.ui.theme.BeestorBg
import ma.beestor.admin.ui.theme.BeestorLine
import ma.beestor.admin.ui.theme.BeestorMuted
import ma.beestor.admin.ui.theme.BeestorOnBg
import ma.beestor.admin.ui.theme.BeestorRed
import ma.beestor.admin.ui.theme.BeestorRedBright
import ma.beestor.admin.ui.theme.BeestorSurface
import ma.beestor.admin.update.UpdateDialog

/** The four sections that live in the phone bottom bar — the rest go in the "المزيد" sheet. */
private val PRIMARY_SECTIONS = listOf(Section.OVERVIEW, Section.ORDERS, Section.PRODUCTS, Section.MESSAGES)

// Colours for the dark phone navigation, straight from admin-theme.css.
private val NavTop = Color(0xFF201517)
private val NavBottom = Color(0xFF171315)
private val NavDot = Color(0xFFFF2A2A)
private val NavActiveIcon = Color(0xFFFF6A6A)
private val Scrim = Color(0x8014080A)
private val NavActiveGradient = Brush.linearGradient(listOf(Color(0x3DFF3030), Color(0x1FC40D1C)))
private val NavIdleGradient = Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
private val BrandGradient = Brush.linearGradient(listOf(BeestorRedBright, BeestorRed))

private fun iconFor(s: Section): ImageVector = when (s) {
    Section.OVERVIEW -> Icons.Outlined.BarChart
    Section.ORDERS -> Icons.Outlined.ShoppingBag
    Section.PRODUCTS -> Icons.Outlined.Inventory2
    Section.MESSAGES -> Icons.Outlined.Mail
    Section.STAFF -> Icons.Outlined.People
    Section.SETTINGS -> Icons.Outlined.Settings
    Section.ADVANCED -> Icons.Outlined.Tune
}

@Composable
fun DashboardScreen(
    state: DashboardState,
    vm: MainViewModel,
) {
    val sections = state.sections
    var current by remember(sections) { mutableStateOf(sections.firstOrNull() ?: Section.OVERVIEW) }
    var sheetOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current

    if (current !in sections) current = sections.firstOrNull() ?: Section.OVERVIEW

    Box(
        Modifier.fillMaxSize().background(
            Brush.radialGradient(
                colors = listOf(BeestorRed.copy(alpha = 0.07f), BeestorBg),
                center = Offset(1040f, 0f),
                radius = 1000f,
            )
        )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                HeaderBar(
                    title = current.label,
                    roleLabel = state.role.label,
                    userName = state.userName,
                    hasUpdate = state.update.info != null,
                    onUpdate = vm::startUpdate,
                )
            },
            bottomBar = {
                MobileBottomNav(
                    sections = sections,
                    current = current,
                    unread = state.unreadMessages,
                    sheetOpen = sheetOpen,
                    onPick = { current = it; sheetOpen = false },
                    onMore = { sheetOpen = !sheetOpen },
                )
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (state.advanced.announcement.isNotBlank()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .background(BeestorRed.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                            .border(1.dp, BeestorRed.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Filled.Campaign, null, tint = BeestorRed)
                        Text(state.advanced.announcement, color = BeestorOnBg, fontSize = 13.sp)
                    }
                }

                Box(Modifier.fillMaxSize()) {
                    if (state.syncing && state.orders.isEmpty() && state.products.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = BeestorRed)
                        }
                    } else {
                        when (current) {
                            Section.OVERVIEW -> OverviewScreen(state)
                            Section.ORDERS -> OrdersScreen(state, vm::setOrderStatus)
                            Section.PRODUCTS -> ProductsScreen(
                                state,
                                onToggleHidden = vm::toggleProductHidden,
                                onSave = { p, stock, price ->
                                    vm.setProductStock(p, stock)
                                    vm.setProductPrice(p, price)
                                },
                            )
                            Section.MESSAGES -> MessagesScreen(state, vm::markMessageRead)
                            Section.STAFF -> StaffScreen(state, vm::saveStaff, vm::deleteStaff)
                            Section.SETTINGS -> SettingsScreen(state, vm::saveSettings)
                            Section.ADVANCED -> AdvancedScreen(state, vm::saveAdvanced)
                        }
                    }
                }
            }
        }

        if (sheetOpen) {
            MoreSheet(
                sections = sections,
                current = current,
                storeName = state.advanced.storeName.ifBlank { "Beestor" },
                onPick = { current = it; sheetOpen = false },
                onClose = { sheetOpen = false },
                onOpenStore = {
                    sheetOpen = false
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://beestor.ma/")))
                },
                onLogout = {
                    sheetOpen = false
                    vm.signOut()
                },
            )
        }
    }

    UpdateDialog(
        update = state.update,
        onUpdate = vm::startUpdate,
        onDismiss = vm::dismissUpdate,
    )
}

/** Phone top bar: section title on the start side, permission pill + avatar on the end side. */
@Composable
private fun HeaderBar(
    title: String,
    roleLabel: String,
    userName: String,
    hasUpdate: Boolean,
    onUpdate: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                title,
                color = BeestorOnBg,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            if (hasUpdate) {
                IconButton(onClick = onUpdate) {
                    Icon(Icons.Filled.Campaign, null, tint = BeestorRed)
                }
            }
            if (roleLabel.isNotBlank()) {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, BeestorLine, RoundedCornerShape(50))
                        .background(BeestorSurface)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Outlined.Person, null, tint = BeestorMuted, modifier = Modifier.size(14.dp))
                    Text(roleLabel, color = BeestorOnBg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Avatar(userName)
        }
        HorizontalDivider(color = BeestorLine)
    }
}

@Composable
private fun Avatar(name: String) {
    Box(
        Modifier
            .size(40.dp)
            .background(BeestorRed.copy(alpha = 0.12f), CircleShape)
            .border(2.dp, BeestorRed.copy(alpha = 0.35f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            name.firstOrNull()?.uppercase() ?: "?",
            color = BeestorRed,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
        )
    }
}

/** Fixed dark bottom bar mirroring `.mnav` from the web dashboard. */
@Composable
private fun MobileBottomNav(
    sections: List<Section>,
    current: Section,
    unread: Int,
    sheetOpen: Boolean,
    onPick: (Section) -> Unit,
    onMore: () -> Unit,
) {
    val primary = PRIMARY_SECTIONS.filter { it in sections }
    Column(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(NavTop, NavBottom)))
            .navigationBarsPadding(),
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.1f)))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            primary.forEach { s ->
                NavButton(
                    icon = iconFor(s),
                    label = s.label,
                    active = current == s,
                    badge = s == Section.MESSAGES && unread > 0,
                ) { onPick(s) }
            }
            NavButton(
                icon = Icons.Filled.MoreHoriz,
                label = "المزيد",
                active = sheetOpen || current !in primary,
                badge = false,
                onClick = onMore,
            )
        }
    }
}

@Composable
private fun RowScope.NavButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    badge: Boolean,
    onClick: () -> Unit,
) {
    val tint = if (active) NavActiveIcon else Color.White.copy(alpha = 0.66f)
    Column(
        Modifier
            .weight(1f)
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) NavActiveGradient else NavIdleGradient)
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box {
            Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
            if (badge) {
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .size(8.dp)
                        .background(NavDot, CircleShape)
                        .border(2.dp, NavBottom, CircleShape)
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            color = if (active) Color.White else Color.White.copy(alpha = 0.66f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

/** Bottom sheet with every remaining section, matching `.msheet` on the website. */
@Composable
private fun MoreSheet(
    sections: List<Section>,
    current: Section,
    storeName: String,
    onPick: (Section) -> Unit,
    onClose: () -> Unit,
    onOpenStore: () -> Unit,
    onLogout: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onClose() }
        )
        Column(
            Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(BeestorSurface)
                .navigationBarsPadding()
                .padding(16.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    Modifier
                        .size(42.dp)
                        .background(BeestorRed.copy(alpha = 0.1f), CircleShape)
                        .border(2.dp, BeestorRed.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Hexagon, null, tint = BeestorRed, modifier = Modifier.size(22.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(storeName, color = BeestorOnBg, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
                    Text("لوحة التحكم", color = BeestorRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, BeestorLine, RoundedCornerShape(12.dp))
                        .clickable { onClose() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Close, null, tint = BeestorMuted, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = BeestorLine)

            Column(
                Modifier.fillMaxWidth().padding(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                sections.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { s ->
                            SheetItem(s, current == s, Modifier.weight(1f)) { onPick(s) }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            HorizontalDivider(color = BeestorLine)

            Column(
                Modifier.fillMaxWidth().padding(top = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 46.dp)
                        .clip(RoundedCornerShape(50))
                        .border(1.dp, BeestorLine, RoundedCornerShape(50))
                        .background(BeestorSurface)
                        .clickable { onOpenStore() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.Outlined.Storefront, null, tint = BeestorOnBg, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("فتح المتجر", color = BeestorOnBg, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 46.dp)
                        .clip(RoundedCornerShape(50))
                        .background(BrandGradient)
                        .clickable { onLogout() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("خروج", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun SheetItem(
    section: Section,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(if (active) BrandGradient else Brush.linearGradient(listOf(BeestorSurface, BeestorSurface)))
            .border(1.dp, if (active) Color.Transparent else BeestorLine, shape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            iconFor(section),
            null,
            tint = if (active) Color.White else BeestorRed,
            modifier = Modifier.size(20.dp),
        )
        Text(
            section.label,
            color = if (active) Color.White else BeestorOnBg,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            maxLines = 1,
        )
    }
}
