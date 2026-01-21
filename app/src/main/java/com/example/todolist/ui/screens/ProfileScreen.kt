package com.example.todolist.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todolist.R
import com.example.todolist.data.AuthManager
import com.example.todolist.data.UserPreferences
import com.example.todolist.ui.LoginActivity
import com.example.todolist.ui.viewmodel.TaskViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(taskViewModel: TaskViewModel) {
    val context = LocalContext.current
    val user = AuthManager.currentUser
    val scope = rememberCoroutineScope()
    val tasks by taskViewModel.allTasks.observeAsState(initial = emptyList())

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    val preferences = remember { UserPreferences(context) }
    val themeMode by preferences.themeMode.collectAsState(initial = 0)
    val notificationsEnabled by preferences.notificationsEnabled.collectAsState(initial = true)
    val profilePicture by preferences.profilePicture.collectAsState(initial = 0)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Tài khoản", fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors()
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Image(
                                painter = painterResource(
                                    id = when (profilePicture) {
                                        1 -> R.drawable.profile_1
                                        2 -> R.drawable.profile_2
                                        3 -> R.drawable.profile_3
                                        else -> R.drawable.ic_profile_default
                                    }
                                ),
                                contentDescription = "Profile picture",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = { showEditProfileDialog = true },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                            ) {
                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription = "Edit profile",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = user?.username ?: "Khách",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = user?.email ?: "Chưa có email",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatItem(count = tasks.size.toString(), label = "Công việc")
                            StatItem(count = tasks.count { it.completed }.toString(), label = "Hoàn thành")
                            StatItem(count = tasks.count { !it.completed }.toString(), label = "Đang làm")
                        }
                    }
                }
            }

            item { Text("Cài đặt", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column {
                        PreferenceItem(
                            icon = Icons.Outlined.Palette,
                            title = "Giao diện",
                            subtitle = when (themeMode) {
                                0 -> "Tự động"
                                1 -> "Sáng"
                                else -> "Tối"
                            },
                            onClick = { showThemeDialog = true }
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                        PreferenceItem(
                            icon = Icons.Outlined.Notifications,
                            title = "Thông báo",
                            subtitle = if (notificationsEnabled) "Bật" else "Tắt",
                            onClick = { showNotificationsDialog = true }
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                        PreferenceItem(
                            icon = Icons.Outlined.Security,
                            title = "Đổi mật khẩu",
                            subtitle = "Bảo mật tài khoản",
                            onClick = { showChangePasswordDialog = true }
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                        PreferenceItem(
                            icon = Icons.AutoMirrored.Filled.Help,
                            title = "Trợ giúp & Hỗ trợ",
                            subtitle = "Câu hỏi thường gặp",
                            onClick = { showHelpDialog = true }
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                        PreferenceItem(
                            icon = Icons.Default.Info,
                            title = "Về ứng dụng",
                            subtitle = "Phiên bản 1.0.0",
                            onClick = { showAboutDialog = true }
                        )
                    }
                }
            }

            item { Text("Tài khoản", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column {
                        PreferenceItem(
                            icon = Icons.Default.Delete,
                            title = "Xóa tài khoản",
                            subtitle = "Xóa vĩnh viễn tài khoản",
                            titleColor = MaterialTheme.colorScheme.error,
                            onClick = { showDeleteAccountDialog = true }
                        )
                        HorizontalDivider(modifier = Modifier.padding(start = 56.dp))
                        PreferenceItem(
                            icon = Icons.AutoMirrored.Filled.ExitToApp,
                            title = "Đăng xuất",
                            subtitle = "Thoát khỏi tài khoản hiện tại",
                            titleColor = MaterialTheme.colorScheme.primary,
                            onClick = { showLogoutDialog = true }
                        )
                    }
                }
            }

            item {
                Text(
                    text = "© 2026 ToDo List App LEQUOCCUONG",
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            onDismiss = { showEditProfileDialog = false },
            currentUsername = user?.username ?: "",
            currentEmail = user?.email ?: "",
            currentProfilePicture = profilePicture,
            onProfilePictureChanged = { scope.launch { preferences.updateProfilePicture(it) } },
            onSave = { newUsername, newEmail ->
                AuthManager.updateUser(newUsername, newEmail) { _, _ -> }
            }
        )
    }

    if (showChangePasswordDialog) {
        ChangePasswordDialog(onDismiss = { showChangePasswordDialog = false }) { newPassword ->
            AuthManager.changePassword(newPassword) { success, message ->
                // Handle success or failure
            }
        }
    }

    if (showDeleteAccountDialog) {
        DeleteAccountDialog(
            onDismiss = { showDeleteAccountDialog = false },
            username = user?.username ?: "",
            onDelete = {
                AuthManager.deleteUser { success, _ ->
                    if (success) {
                        val intent = Intent(context, LoginActivity::class.java)
                        context.startActivity(intent)
                        (context as? Activity)?.finish()
                    }
                }
            }
        )
    }

    if (showThemeDialog) {
        ThemeSelectionDialog(
            onDismiss = { showThemeDialog = false },
            currentTheme = themeMode,
            onThemeSelected = { theme -> scope.launch { preferences.updateThemeMode(theme) } }
        )
    }

    if (showNotificationsDialog) {
        NotificationsSettingsDialog(
            onDismiss = { showNotificationsDialog = false },
            notificationsEnabled = notificationsEnabled,
            onNotificationsChanged = { enabled -> scope.launch { preferences.updateNotifications(enabled) } }
        )
    }

    if (showLogoutDialog) {
        LogoutConfirmationDialog(
            onConfirm = {
                showLogoutDialog = false
                AuthManager.logout()
                val intent = Intent(context, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                context.startActivity(intent)
                (context as? Activity)?.finish()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    if (showAboutDialog) {
        AboutAppDialog(onDismiss = { showAboutDialog = false })
    }

    if (showHelpDialog) {
        HelpAndSupportDialog(onDismiss = { showHelpDialog = false }, context = context)
    }
}

@Composable
private fun AboutAppDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Về ứng dụng") },
        text = { Text("ToDo List App\nPhiên bản 1.0.0\n© 2026 LEQUOCCUONG") },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("OK")
            }
        }
    )
}

@Composable
private fun HelpAndSupportDialog(onDismiss: () -> Unit, context: Context) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Trợ giúp & Hỗ trợ") },
        text = { Text("Nếu bạn có bất kỳ câu hỏi hoặc cần hỗ trợ, vui lòng truy cập trang web của chúng tôi.") },
        confirmButton = {
            Button(onClick = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.yourwebsite.com/help"))
                context.startActivity(intent)
                onDismiss()
            }) {
                Text("Truy cập")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}


@Composable
private fun LogoutConfirmationDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Đăng xuất") },
        text = { Text("Bạn có chắc chắn muốn đăng xuất không?") },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Đăng xuất")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Composable
fun StatItem(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun PreferenceItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = titleColor,
            modifier = Modifier.size(24.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                color = titleColor,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun EditProfileDialog(
    onDismiss: () -> Unit,
    currentUsername: String,
    currentEmail: String,
    currentProfilePicture: Int,
    onProfilePictureChanged: (Int) -> Unit,
    onSave: (String, String) -> Unit
) {
    var username by remember { mutableStateOf(currentUsername) }
    var email by remember { mutableStateOf(currentEmail) }
    var selectedPicture by remember { mutableStateOf(currentProfilePicture) }
    var errorMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chỉnh sửa hồ sơ") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Lựa chọn ảnh đại diện
                Text("Chọn ảnh đại diện", style = MaterialTheme.typography.titleSmall)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf(0, 1, 2, 3).forEach { pictureId ->
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (selectedPicture == pictureId) 3.dp else 1.dp,
                                    color = if (selectedPicture == pictureId)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { selectedPicture = pictureId })
                        {
                            Image(
                                painter = painterResource(
                                    id = when (pictureId) {
                                        1 -> R.drawable.profile_1
                                        2 -> R.drawable.profile_2
                                        3 -> R.drawable.profile_3
                                        else -> R.drawable.ic_profile_default
                                    }
                                ),
                                contentDescription = "Profile picture $pictureId",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Tên người dùng") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true
                )

                if (errorMsg.isNotEmpty()) {
                    Text(errorMsg, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (username.isBlank() || email.isBlank()) {
                    errorMsg = "Tên và email không được để trống"
                } else {
                    onProfilePictureChanged(selectedPicture)
                    onSave(username, email)
                    onDismiss()
                }
            }) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}


@Composable
fun ChangePasswordDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Đổi mật khẩu") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it },
                    label = { Text("Mật khẩu hiện tại") },
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("Mật khẩu mới") },
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Xác nhận mật khẩu mới") },
                )
                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (newPassword != confirmPassword) {
                    error = "Mật khẩu mới không khớp."
                } else {
                    onConfirm(newPassword)
                    onDismiss()
                }
            }) {
                Text("Lưu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Composable
fun DeleteAccountDialog(
    onDismiss: () -> Unit,
    username: String,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Xóa tài khoản") },
        text = { Text("Bạn có chắc chắn muốn xóa tài khoản $username không? Thao tác này không thể hoàn tác.") },
        confirmButton = {
            Button(
                onClick = onDelete,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Xóa")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}

@Composable
fun ThemeSelectionDialog(
    onDismiss: () -> Unit,
    currentTheme: Int,
    onThemeSelected: (Int) -> Unit
) {
    val themes = listOf("Tự động", "Sáng", "Tối")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chọn giao diện") },
        text = {
            Column {
                themes.forEachIndexed { index, theme ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { 
                                onThemeSelected(index)
                                onDismiss() 
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = currentTheme == index,
                            onClick = { 
                                onThemeSelected(index)
                                onDismiss()
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(theme)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {}
    )
}

@Composable
fun NotificationsSettingsDialog(
    onDismiss: () -> Unit,
    notificationsEnabled: Boolean,
    onNotificationsChanged: (Boolean) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cài đặt thông báo") },
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable {
                    onNotificationsChanged(!notificationsEnabled)
                    onDismiss()
                }
            ) {
                Switch(
                    checked = notificationsEnabled,
                    onCheckedChange = {
                        onNotificationsChanged(it)
                        onDismiss()
                    }
                )
                Spacer(Modifier.width(8.dp))
                Text("Bật thông báo")
            }
        },
        confirmButton = {},
        dismissButton = {}
    )
}
