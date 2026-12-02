package com.lessons.widget

import java.util.Calendar.*

/** num = номер урока (null у внеурочки). room — готовая подпись, например «каб. 308». */
data class Lesson(
    val num: Int?, val subject: String, val room: String,
    val start: String, val end: String, val extra: Boolean = false
)

private fun K(n: String) = "каб. $n"
private fun X(s: String, a: String, b: String, room: String = "") = Lesson(null, s, room, a, b, true)

/** Звонки II смены по бумажному расписанию школы. Строка i — урок номер i+1. */
private val WEEK_BELLS = listOf(
    "13:30" to "14:10", "14:25" to "15:05", "15:20" to "16:00",
    "16:15" to "16:55", "17:05" to "17:45", "17:55" to "18:35"
)
/** Понедельник: классный час в 13:40, перемены 10/10/10/5/5/5 минут. */
private val MON_BELLS = listOf(
    "14:20" to "15:00", "15:10" to "15:50", "16:00" to "16:40",
    "16:45" to "17:25", "17:30" to "18:10", "18:15" to "18:55"
)
private fun w(n: Int, s: String, room: String = "") = Lesson(n, s, room, WEEK_BELLS[n - 1].first, WEEK_BELLS[n - 1].second)
private fun m(n: Int, s: String, room: String = "") = Lesson(n, s, room, MON_BELLS[n - 1].first, MON_BELLS[n - 1].second)

/** ====== ВСЁ РАСПИСАНИЕ ЗДЕСЬ ======
 *  Кабинеты взяты из школьных таблиц (колонка 6 В, сентябрь–октябрь) — если что-то изменилось, поправь тут. */
object Schedule {
    const val CLASS_NAME = "6 В класс"

    val days: Map<Int, List<Lesson>> = mapOf(
        MONDAY to listOf(
            X("Разговоры о важном", "13:40", "14:10", K("110")),
            m(1, "Труд (технология)", "мастерские"),
            m(2, "Труд (технология)", "мастерские"),
            m(3, "Английский язык", K("110/109")),
            m(4, "Математика", K("313")),
            m(5, "Русский язык", K("308")),
        ),
        TUESDAY to listOf(
            w(1, "Физическая культура", "спортзал 2"),
            w(2, "Математика", K("314")),
            w(3, "История", K("115")),
            w(4, "Английский язык", K("4/110")),
            w(5, "Русский язык", K("312")),
            w(6, "Русский язык", K("308")),
        ),
        WEDNESDAY to listOf(
            w(1, "Математика", K("307")),
            w(2, "Литература", K("308")),
            w(3, "Русский язык", K("308")),
            w(4, "Изобразительное искусство", K("101")),
            w(5, "История", K("115")),
            w(6, "География", K("117")),
        ),
        THURSDAY to listOf(
            w(1, "Биология", K("316")),
            w(2, "Математика", K("313")),
            w(3, "Литература", K("308")),
            w(4, "Русский язык", K("308")),
            w(5, "Россия — мои горизонты", K("110")),
            w(6, "Английский язык", K("110/4")),
        ),
        FRIDAY to listOf(
            w(1, "Русский язык", K("308")),
            w(2, "Математика", K("313")),
            w(3, "Физическая культура", "спортзал 2"),
            w(4, "Литература", K("308")),
            w(5, "Музыка", K("221")),
            w(6, "История", K("115")),
        ),
        SATURDAY to emptyList(),
    )
}
