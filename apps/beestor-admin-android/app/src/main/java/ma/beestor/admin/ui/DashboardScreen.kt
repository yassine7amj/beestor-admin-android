package ma.beestor.admin.ui

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ma.beestor.admin.core.Section
import ma.beestor.admin.ui.components.Chip
import ma.beestor.admin.ui.screens.AdvancedScreen
import ma.beestor.admin.ui.screens.MessagesScreen
import ma.beestor.admin.ui.screens.OrdersScreen
import ma.beestor.admin.ui.screens.OverviewScreen
import ma.beestor.admin.ui.screens.ProductsScreen
import ma.beestor.admin.ui.screens.SettingsScreen
import ma.beestor.admin.ui.screens.StaffScreen
import ma.beestor.admin.ui.theme.BeestorMuted
import ma.beestor.admin.ui.theme.BeestorRed
import ma.beestor.admin.ui.theme.BeestorSurface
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

    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = BeestorSurface) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier.size(46.dp).background(BeestorRed.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Outlined.Hexagon, null, tint = BeestorRed) }
                        Column {
                            Text(state.advanced.storeName, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, fontSize = 17.sp)
                            Text(state.userName.ifBlank { "Beestor" }, color = BeestorMuted, fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Chip(state.role.label.ifBlank { "—" }, BeestorRed)
                }
                Spacer(Modifier.height(6.dp))
                sections.forEach { s ->
                    DrawerItem(s, current == s) {
                        current = s
                        scope.launch { drawer.close() }
                    }
                }
            }
        },
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                    title = { Text(current.label, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawer.open() } }) {
                            Icon(Icons.Filled.Menu, null, tint = MaterialTheme.colorScheme.onBackground)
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
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                if (state.advanced.announcement.isNotBlank()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .background(BeestorRed.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Filled.Campaign, null, tint = BeestorRed)
                        Text(state.advanced.announcement, color = MaterialTheme.colorScheme.onBackground, fontSize = 13.sp)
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

    UpdateDialog(
        update = state.update,
        onUpdate = vm::startUpdate,
        onDismiss = vm::dismissUpdate,
    )
}

@Composable
private fun DrawerItem(section: Section, selected: Boolean, onClick: () -> Unit) {
    val tint = if (selected) BeestorRed else BeestorMuted
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .background(if (selected) BeestorRed.copy(alpha = 0.12f) else MaterialTheme.colorScheme.background, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(iconFor(section), null, tint = tint, modifier = Modifier.size(20.dp))
        Text(
            section.label,
            color = if (selected) MaterialTheme.colorScheme.onBackground else BeestorMuted,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 15.sp,
        )
    }
}
