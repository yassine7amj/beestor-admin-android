package ma.beestor.admin.core

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.database.FirebaseDatabase

/**
 * Firebase is initialised manually from [AppConfig] instead of a
 * google-services.json file. This keeps the app buildable in CI with no secrets
 * while still using the official SDK (realtime listeners, offline cache, token
 * refresh). Add app/google-services.json later if you also want Analytics,
 * Crashlytics or Google Sign-In.
 */
object FirebaseInit {
    @Volatile
    private var done = false

    fun ensure(context: Context) {
        if (done) return
        synchronized(this) {
            if (done) return
            val app = context.applicationContext
            if (FirebaseApp.getApps(app).isEmpty()) {
                val options = FirebaseOptions.Builder()
                    .setApiKey(AppConfig.API_KEY)
                    .setApplicationId(AppConfig.APP_ID)
                    .setProjectId(AppConfig.PROJECT_ID)
                    .setDatabaseUrl(AppConfig.DATABASE_URL)
                    .setGcmSenderId(AppConfig.SENDER_ID)
                    .build()
                FirebaseApp.initializeApp(app, options)
            }
            // Keep working offline and sync automatically when back online.
            runCatching { FirebaseDatabase.getInstance().setPersistenceEnabled(true) }
            done = true
        }
    }
}
