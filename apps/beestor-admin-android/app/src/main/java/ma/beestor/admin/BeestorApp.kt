package ma.beestor.admin

import android.app.Application
import ma.beestor.admin.core.FirebaseInit

class BeestorApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialise Firebase from the shared config before anything else runs.
        FirebaseInit.ensure(this)
    }
}
