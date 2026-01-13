package com.example.todolist.utils

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

object DateUtils {
    fun isWithinLast7Days(dateMillis: Long?): Boolean {
        if (dateMillis == null) return false
        val date = Instant.ofEpochMilli(dateMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        val today = LocalDate.now()
        return date.isAfter(today.minusDays(7)) && !date.isAfter(today)
    }

    fun isWithinLast30Days(dateMillis: Long?): Boolean {
        if (dateMillis == null) return false
        val date = Instant.ofEpochMilli(dateMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        val today = LocalDate.now()
        return date.isAfter(today.minusMonths(1)) && !date.isAfter(today)
    }

    fun isToday(dateMillis: Long?): Boolean {
        if (dateMillis == null) return false
        val date = Instant.ofEpochMilli(dateMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        return date.isEqual(LocalDate.now())
    }

    fun isTomorrow(dateMillis: Long?): Boolean {
        if (dateMillis == null) return false
        val date = Instant.ofEpochMilli(dateMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        return date.isEqual(LocalDate.now().plusDays(1))
    }

    fun isThisWeek(dateMillis: Long?): Boolean {
        if (dateMillis == null) return false
        val date = Instant.ofEpochMilli(dateMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        val today = LocalDate.now()
        val startOfWeek = today.with(java.time.DayOfWeek.MONDAY)
        val endOfWeek = today.with(java.time.DayOfWeek.SUNDAY)
        return !date.isBefore(startOfWeek) && !date.isAfter(endOfWeek)
    }

    fun isOverdue(dateMillis: Long?): Boolean {
        if (dateMillis == null) return false
        val date = Instant.ofEpochMilli(dateMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        return date.isBefore(LocalDate.now())
    }

    fun Long.toLocalDate(): LocalDate {
        return Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()
    }

    fun Long.toLocalDateTime(): LocalDateTime {
        return Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDateTime()
    }
}