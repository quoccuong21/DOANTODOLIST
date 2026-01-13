package com.example.todolist.data

enum class DateFilter(val displayName: String) {
    ALL("Tất cả"),
    TODAY("Hôm nay"),
    TOMORROW("Ngày mai"),
    THIS_WEEK("Tuần này"),
    OVERDUE("Quá hạn")
}