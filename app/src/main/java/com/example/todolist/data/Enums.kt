package com.example.todolist.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class Priority(
    val color: Color,
    val icon: ImageVector,
    val displayName: String
) {
    HIGH(Color(0xFFFF5252), Icons.Filled.Whatshot, "Cao"),
    MEDIUM(Color(0xFFFF9800), Icons.Filled.Timeline, "Trung bình"),
    LOW(Color(0xFF4CAF50), Icons.Filled.LowPriority, "Thấp")
}

enum class Category(
    val color: Color,
    val icon: ImageVector,
    val displayName: String
) {
    WORK(Color(0xFF2196F3), Icons.Filled.Work, "Công việc"),
    PERSONAL(Color(0xFF9C27B0), Icons.Filled.Person, "Cá nhân"),
    SHOPPING(Color(0xFF4CAF50), Icons.Filled.ShoppingCart, "Mua sắm"),
    HEALTH(Color(0xFFFF5722), Icons.Filled.Favorite, "Sức khỏe"),
    STUDY(Color(0xFF009688), Icons.Filled.School, "Học tập")
}
