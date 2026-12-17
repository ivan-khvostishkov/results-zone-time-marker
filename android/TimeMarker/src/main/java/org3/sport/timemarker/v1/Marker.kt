package org3.sport.timemarker.v1

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class Flag(@StringRes val label: Int, val color: Color) {
    NONE(R.string.flag_none, Color.Transparent),
    GREEN(R.string.flag_green, Color(0xFF2EBD6B)),
    YELLOW(R.string.flag_yellow, Color(0xFFF2C230)),
    RED(R.string.flag_red, Color(0xFFE5484D)),
    BLUE(R.string.flag_blue, Color(0xFF3E8BFF));

    /** Value stored in the database and used in shared text (e.g. "!red"). */
    val storageId: String get() = name.lowercase(Locale.US)

    companion object {
        fun fromStorageId(id: String?): Flag =
            entries.firstOrNull { it.storageId == id?.lowercase(Locale.US) } ?: NONE
    }
}

/**
 * A recorded time stamp.
 *
 * @param precision precision in milliseconds; 0 means precision was not accumulated yet.
 */
data class Marker(
    val timestamp: Long,
    val precision: Long,
    val flag: Flag = Flag.NONE,
) {
    val date: Date get() = Date(timestamp)

    fun formatForSharing(): String = buildString {
        append(DateFormats.share().format(date))
        append("    (").append(precision).append(')')
        if (flag != Flag.NONE) append(" !").append(flag.storageId)
        append('\n')
    }

    companion object {
        fun formatPrecision(precision: Long): String =
            if (precision > 0) "± $precision ms" else "NA"
    }
}

/** SimpleDateFormat is not thread safe, so every call returns a fresh instance. */
object DateFormats {
    fun listDate() = SimpleDateFormat("dd.MM.yyyy", Locale.US)
    fun listTime() = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
    fun clockDayOfWeek() = SimpleDateFormat("EEEE", Locale.US)
    fun clockMonthDate() = SimpleDateFormat("MMMM d", Locale.US)
    fun clockHhMm() = SimpleDateFormat("HH:mm", Locale.US)
    fun clockSs() = SimpleDateFormat("ss", Locale.US)
    fun clockMs() = SimpleDateFormat("SSS", Locale.US)
    fun share() = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
}
