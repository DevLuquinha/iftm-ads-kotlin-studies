package com.example.candysales.utils

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class DateUtils {
    companion object {
        val TIME_ZONE = TimeZone.of("America/Sao_Paulo")

        @OptIn(ExperimentalTime::class)
        fun now(): String {
            return Clock.System.now().toLocalDateTime(TIME_ZONE).toString()
        }
    }
}
