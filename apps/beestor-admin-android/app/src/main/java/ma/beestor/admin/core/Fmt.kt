package ma.beestor.admin.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Shared display helpers used across the dashboard screens. */
object Fmt {
    private val day = SimpleDateFormat("yyyy/MM/dd", Locale("ar"))
    private val dayTime = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("ar"))

    fun money(v: Double): String {
        val n = if (v % 1.0 == 0.0) v.toLong().toString() else String.format(Locale.US, "%.2f", v)
        return "$n د.م"
    }

    fun money(v: Int): String = money(v.toDouble())

    fun date(ts: Long): String = if (ts <= 0) "—" else day.format(Date(ts))

    fun dateTime(ts: Long): String = if (ts <= 0) "—" else dayTime.format(Date(ts))

    fun relative(ts: Long): String {
        if (ts <= 0) return "—"
        val diff = System.currentTimeMillis() - ts
        val m = diff / 60000
        return when {
            m < 1 -> "الآن"
            m < 60 -> "قبل $m د"
            m < 1440 -> "قبل ${m / 60} س"
            m < 43200 -> "قبل ${m / 1440} ي"
            else -> date(ts)
        }
    }
}
