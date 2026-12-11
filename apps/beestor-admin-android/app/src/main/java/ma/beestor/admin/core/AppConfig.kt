package ma.beestor.admin.core

/**
 * Shared configuration. These values mirror public/assets/js/firebase-config.js
 * so the Android app talks to the exact same Firebase project and Realtime
 * Database as the website — that is what keeps the two in sync.
 */
object AppConfig {
    const val PROJECT_ID = "beestor"
    const val API_KEY = "AIzaSyA7NdGYKJXv4MXpiWC338DqjEvcKtx03dU"
    const val DATABASE_URL = "https://beestor-default-rtdb.europe-west1.firebasedatabase.app"
    const val APP_ID = "1:604660459498:web:7fc38a25ef38469b75f493"
    const val SENDER_ID = "604660459498"

    // The single main owner — always full access (mirrors BEESTOR_ADMIN.uid).
    const val OWNER_UID = "VIvBjE37WlMcQQFi4DQywQxzN1Y2"
    const val OWNER_EMAIL = "beestor.maroc@gmail.com"

    // Legacy hard-coded staff UIDs kept for parity with the web bridge.
    val LEGACY_STAFF = listOf(
        "5cdpCJDR1fQ3ntfxs6z0vNzMKSt2", // amina
        "ZfOybQfcxDcaSDL1qAku1qf5bnb2", // kawtar
        "ZtoMoCWrL0dyMV61VkJbF7qNPg32", // jawad
    )

    // Where the self-update manifest is published (written by the CI workflow).
    const val UPDATE_MANIFEST_URL = "https://beestor.ma/app/android/update.json"
}
