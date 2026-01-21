package com.example.todolist.data

import android.os.Parcelable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.parcelize.Parcelize

@Parcelize
enum class Priority(val displayName: String) : Parcelable {
    HIGH("Cao"),
    MEDIUM("Trung bình"),
    LOW("Thấp");

    val color: Color
        get() = when (this) {
            HIGH -> Color(0xFFFF5252)
            MEDIUM -> Color(0xFFFF9800)
            LOW -> Color(0xFF4CAF50)
        }

    val icon: ImageVector
        get() = when (this) {
            HIGH -> Icons.Filled.Whatshot
            MEDIUM -> Icons.Filled.Timeline
            LOW -> Icons.Filled.LowPriority
        }
}

@Parcelize
enum class Category(val displayName: String) : Parcelable {
    WORK("Công việc"),
    PERSONAL("Cá nhân"),
    SHOPPING("Mua sắm"),
    HEALTH("Sức khỏe"),
    STUDY("Học tập");

    val color: Color
        get() = when (this) {
            WORK -> Color(0xFF2196F3)
            PERSONAL -> Color(0xFF9C27B0)
            SHOPPING -> Color(0xFF4CAF50)
            HEALTH -> Color(0xFFFF5722)
            STUDY -> Color(0xFF009688)
        }

    val icon: ImageVector
        get() = when (this) {
            WORK -> Icons.Filled.Work
            PERSONAL -> Icons.Filled.Person
            SHOPPING -> Icons.Filled.ShoppingCart
            HEALTH -> Icons.Filled.Favorite
            STUDY -> Icons.Filled.School
        }
}
