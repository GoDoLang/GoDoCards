package one.felsen.auraquiz.data.card

import java.util.Calendar

/** The study day rolls over at 4 a.m. local time. */
internal fun studyDayStartTimestamp(now: Long = System.currentTimeMillis()): Long {
    val calendar = Calendar.getInstance().apply {
        timeInMillis = now
        set(Calendar.HOUR_OF_DAY, 4)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (now < timeInMillis) add(Calendar.DAY_OF_MONTH, -1)
    }
    return calendar.timeInMillis
}
