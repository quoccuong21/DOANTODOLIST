package com.example.todolist.data

enum class SortOption(val displayName: String) {
    PRIORITY_DESC("Ưu tiên (Cao đến Thấp)"),
    PRIORITY_ASC("Ưu tiên (Thấp đến Cao)"),
    DUE_DATE_ASC("Ngày hết hạn (Gần nhất)"),
    DUE_DATE_DESC("Ngày hết hạn (Xa nhất)"),
    DATE_CREATED_DESC("Ngày tạo (Mới nhất)"),
    DATE_CREATED_ASC("Ngày tạo (Cũ nhất)"),
    TITLE_ASC("Tiêu đề (A-Z)"),
    TITLE_DESC("Tiêu đề (Z-A)")
}
