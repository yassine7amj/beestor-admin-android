package ma.beestor.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import ma.beestor.admin.ui.AppRoot
import ma.beestor.admin.ui.MainViewModel
import ma.beestor.admin.ui.theme.BeestorTheme

class MainActivity : ComponentActivity() {

    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            BeestorTheme { AppRoot(vm) }
        }
    }

    override fun onStart() {
        super.onStart()
        vm.start()
    }

    override fun onResume() {
        super.onResume()
        // Returning from the "install unknown apps" screen: retry the pending update.
        vm.installPermissionChanged()
    }

    override fun onStop() {
        vm.stop()
        super.onStop()
    }
}
