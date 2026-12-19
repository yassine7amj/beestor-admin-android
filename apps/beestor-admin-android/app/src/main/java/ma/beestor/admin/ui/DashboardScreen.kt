package ma.beestor.admin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Hexagon
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ma.beestor.admin.core.Section
import ma.beestor.admin.ui.screens.AdvancedScreen
import ma.beestor.admin.ui.screens.MessagesScreen
import ma.beestor.admin.ui.screens.OrdersScreen
import ma.beestor.admin.ui.screens.OverviewScreen
import ma.beestor.admin.ui.screens.ProductsScreen
import ma.beestor.admin.ui.screens.SettingsScreen
import ma.beestor.admin.ui.screens.StaffScreen
import ma.beestor.admin.ui.theme.BeestorLine
import ma.beestor.admin.ui.theme.BeestorMuted
import ma.beestor.admin.ui.theme.BeestorOnBg
import ma.beestor.admin.ui.theme.BeestorRed
import ma.beestor.admin.ui.theme.BeestorRedBright
import ma.beestor.admin.ui.theme.SidebarEnd
import ma.beestor.admin.ui.theme.SidebarMid
import ma.beestor.admin.ui.theme.SidebarStart
import ma.beestor.admin.ui.theme.SidebarText
import ma.beestor.admin.update.UpdateDialog

private fun iconFor(s: Section): ImageVector = when (s) {
    Section.OVERVIEW -> Icons.Outlined.BarChart
    Section.ORDERS -> Icons.Outlined.ShoppingBag
    Section.PRODUCTS -> Icons.Outlined.Inventory2
    Section.MESSAGES -> Icons.Outlined.Mail
    Section.STAFF -> Icons.Outlined.People
    Section.SETTINGS -> Icons.Outlined.Settings
    Section.ADVANCED -> Icons.Outlined.Tune
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: DashboardState,
    vm: MainViewModel,
) {
    val sections = state.sections
    var current by remember(sections) { mutableStateOf(sections.firstOrNull() ?: Section.OVERVIEW) }
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    if (current !in sections) current = sections.firstOrNull() ?: Section.OVERVIEW

    Box(
        Modifier.fillMaxSize().background(
            Brush.radialGradient(
                colors = listOf(BeestorRed.copy(alpha = 0.07f), MaterialTheme.colorScheme.background),
                center = Offset(1040f, 0f),
                radius = 1000f,
            )
        )
    ) {
        ModalNavigationDrawer(
            drawerState = drawer,
            drawerContent = {
                ModalDrawerSheet(
                    drawerContainerColor = Color.Transparent,
                    drawerShape = RoundedCornerShape(topEnd = 26.dp, bottomEnd = 26.dp),
                ) {
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.linearGradient(listOf(SidebarStart, SidebarMid, SidebarEnd))
                        )
                    ) {
                        Column(Modifier.fillMaxSize().padding(vertical = 22.dp)) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(48.dp)
                                        .background(Color.White.copy(alpha = 0.06f), CircleShape)
                                        .border(2.dp, Color.White.copy(alpha = 0.82f), CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) { Icon(Icons.Outlined.Hexagon, null, tint = Color.White, modifier = Modifier.size(26.dp)) }
                                Column {
                                    Text(
                                        state.advanced.storeName,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 18.sp,
                                    )
                                    Text("TENSANTS GROUP", color = BeestorRedBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            Box(Modifier.padding(horizontal = 18.dp)) {
                                Box(
                                    Modifier
                                        .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(50))
                                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                ) {
                                    Text(state.role.label.ifBlank { "—" }, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            Spacer(Modifier.height(18.dp))
                            sections.forEach { s ->
                                DrawerItem(s, current == s) {
                                    current = s
                                    scope.launch { drawer.close() }
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Box(Modifier.fillMaxWidth().padding(horizontal = 18.dp).height(1.dp).background(SidebarLine(0.18f)))
                            Spacer(Modifier.height(12.dp))
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(state.userName.ifBlank { "Beestor" }, color = SidebarText, fontSize = 13.sp)
                            }
                        }
                    }
                }
            },
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    Column {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                            title = { Text(current.label, fontWeight = FontWeight.Bold, color = BeestorOnBg, fontSize = 20.sp) },
                            navigationIcon = {
                                IconButton(onClick = { scope.launch { drawer.open() } }) {
                                    Icon(Icons.Filled.Menu, null, tint = BeestorOnBg)
                                }
                            },
                            actions = {
                                if (state.update.info != null) {
                                    IconButton(onClick = { vm.startUpdate() }) {
                                        Icon(Icons.Filled.Campaign, null, tint = BeestorRed)
                                    }
                                }
                                IconButton(onClick = { vm.signOut() }) {
                                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = BeestorMuted)
                                }
                            },
                        )
                        HorizontalDivider(color = BeestorLine)
                    }
                },
            ) { padding ->
                Column(Modifier.fillMaxSize().padding(padding)) {
                    if (state.advanced.announcement.isNotBlank()) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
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
        }
    }

    UpdateDialog(
        update = state.update,
        onUpdate = vm::startUpdate,
        onDismiss = vm::dismissUpdate,
    )
}

/** `Color.copy` with an explicit alpha, kept tiny so the sidebar dividers stay consistent. */
private fun SidebarLine(alpha: Float): Color = Color(0xFFFFFFFF).copy(alpha = alpha)

@Composable
private fun DrawerItem(section: Section, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    var m = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 3.dp)
    if (selected) m = m.shadow(12.dp, shape)
    m = m
        .background(
            if (selected) Brush.linearGradient(listOf(BeestorRedBright, BeestorRed)) else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)),
            shape,
        )
        .clickable { onClick() }
        .padding(horizontal = 14.dp, vertical = 13.dp)

    Row(
        m,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(iconFor(section), null, tint = if (selected) Color.White else SidebarText, modifier = Modifier.size(20.dp))
        Text(
            section.label,
            color = if (selected) Color.White else SidebarText,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 15.sp,
        )
    }
}
