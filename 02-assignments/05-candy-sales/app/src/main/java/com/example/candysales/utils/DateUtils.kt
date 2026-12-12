package com.example.candysales.utils

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class DateUtils {
    companion object {
        val TIME_ZONE = TimeZone.of("America/Sao_Paulo")

        private val DATE_FORMAT = LocalDateTime.Format {
            day()
            char('/')
            monthNumber()
            char('/')
            year()
        }

        fun now(): String {
            return Clock.System.now().toLocalDateTime(TIME_ZONE).toString()
        }

        fun toInstant(orderDate: String): Instant {
            return LocalDateTime.parse(orderDate).toInstant(TIME_ZONE)
        }

        fun daysAgo(days: Int): Instant {
            return Clock.System.now().plus(-days, DateTimeUnit.DAY, TIME_ZONE)
        }

        fun monthsAgo(months: Int): Instant {
            return Clock.System.now().plus(-months, DateTimeUnit.MONTH, TIME_ZONE)
        }

        fun format(orderDate: String): String {
            return LocalDateTime.parse(orderDate).format(DATE_FORMAT)
        }

        fun formatMonth(month: String): String {
            return month.substring(5, 7) + "/" + month.substring(0, 4)
        }

        fun startOfDay(millis: Long): Instant {
            val date = Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC)

            return LocalDateTime(
                year = date.year,
                month = date.month,
                day = date.day,
                hour = 0,
                minute = 0,
                second = 0
            ).toInstant(TIME_ZONE)
        }

        fun endOfDay(millis: Long): Instant {
            val date = Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC)

            return LocalDateTime(
                year = date.year,
                month = date.month,
                day = date.day,
                hour = 23,
                minute = 59,
                second = 59,
                nanosecond = 999_999_999
            ).toInstant(TIME_ZONE)
        }

        fun formatMillis(millis: Long): String {
            return Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).format(DATE_FORMAT)
        }
    }
}
