package com.example.moneybook2.data

import java.time.LocalDate

/**
 * 고정지출(isFixed=true)을 [today]까지 실제 발생일 단위로 펼쳐서 반환.
 * - today 이후는 절대 포함하지 않음
 * - recurringEndDate가 today보다 과거면 그 날까지만
 * - 비고정 내역은 그대로 통과
 */
fun List<Transaction>.expandFixedUntil(today: LocalDate): List<Transaction> = buildList {
    this@expandFixedUntil.forEach { t ->
        if (!t.isFixed) {
            add(t)
        } else {
            val start = runCatching { LocalDate.parse(t.date) }.getOrNull() ?: return@forEach

            val end = when {
                t.recurringEndDate.isBlank() -> today
                else -> runCatching { LocalDate.parse(t.recurringEndDate) }.getOrNull()
                    ?.let { if (it < today) it else today } ?: today
            }

            var cur = start
            while (!cur.isAfter(end)) {
                val shouldAdd = when (t.recurringType) {
                    "매일" -> true
                    "매주" -> cur.dayOfWeek.value == t.recurringWeekday
                    "매달" -> cur.dayOfMonth == start.dayOfMonth
                    else -> cur == start
                }
                if (shouldAdd) add(t.copy(date = cur.toString()))
                cur = cur.plusDays(1)
            }
        }
    }
}