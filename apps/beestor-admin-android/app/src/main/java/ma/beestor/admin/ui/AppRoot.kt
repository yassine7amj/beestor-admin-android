package ma.beestor.admin.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import ma.beestor.admin.ui.screens.LoginScreen

/** Chooses between the login gate and the live dashboard from the ViewModel state. */
@Composable
fun AppRoot(vm: MainViewModel) {
    val state by vm.state.collectAsState()

    // The whole panel is Arabic, so it always lays out right-to-left like the website.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (state.signedIn) {
                DashboardScreen(state, vm)
            } else {
                LoginScreen(
                    state = state,
                    onSignIn = vm::signIn,
                    onReset = vm::resetPassword,
                    onClearError = vm::clearLoginError,
                )
            }
        }
    }
}
