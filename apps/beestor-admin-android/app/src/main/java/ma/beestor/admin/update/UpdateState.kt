package ma.beestor.admin.update

/** An available app release, fetched from update.json. */
data class UpdateInfo(
    val versionCode: Int = 0,
    val versionName: String = "",
    val url: String = "",
    val notes: String = "",
    val mandatory: Boolean = false,
) {
    val hasUrl: Boolean get() = url.isNotBlank()
}

/** Live state of the self-update flow, observed by the UI. */
data class UpdateState(
    val checking: Boolean = false,
    val info: UpdateInfo? = null,
    val progress: Int = -1,        // 0..100 while downloading, -1 otherwise
    val ready: Boolean = false,    // APK downloaded and installer launched
    val error: String? = null,
    val awaitingInstall: Boolean = false, // waiting for the "install unknown apps" permission
    val dismissed: Boolean = false // user postponed a non-mandatory update
) {
    val forced: Boolean get() = info?.mandatory == true
    val downloading: Boolean get() = progress in 0..100
    val visible: Boolean get() = info != null && (!dismissed || forced)
}
