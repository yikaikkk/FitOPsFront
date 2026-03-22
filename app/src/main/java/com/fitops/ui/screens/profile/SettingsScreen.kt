package com.fitops.ui.screens.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fitops.ui.components.SettingItem
import com.fitops.ui.components.SettingSectionHeader
import com.fitops.ui.components.SettingSelectItem
import com.fitops.ui.components.SettingSwitchItem
import com.fitops.ui.theme.Accent
import com.fitops.ui.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    
    var darkMode by remember { mutableStateOf(false) }
    var notifications by remember { mutableStateOf(true) }
    var dataSync by remember { mutableStateOf(false) }
    var selectedUnit by remember { mutableStateOf("kg") }
    var unitExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "通用设置",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "返回",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                SettingSectionHeader(title = "外观")
            }

            item {
                SettingSwitchItem(
                    title = "深色模式",
                    icon = Icons.Rounded.DarkMode,
                    checked = darkMode,
                    onCheckedChange = { 
                        darkMode = it
                        Toast.makeText(context, "主题设置功能开发中", Toast.LENGTH_SHORT).show()
                    },
                    subtitle = "跟随系统或手动切换"
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                SettingSelectItem(
                    title = "单位切换",
                    icon = Icons.Rounded.Scale,
                    selectedValue = selectedUnit,
                    options = listOf("kg", "lb"),
                    onSelect = { selectedUnit = it },
                    subtitle = "重量单位显示",
                    expanded = unitExpanded,
                    onExpandedChange = { unitExpanded = it }
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                SettingSectionHeader(title = "通知")
            }

            item {
                SettingSwitchItem(
                    title = "训练提醒",
                    icon = Icons.Rounded.Notifications,
                    checked = notifications,
                    onCheckedChange = { 
                        notifications = it
                        if (it) {
                            Toast.makeText(context, "已开启训练提醒", Toast.LENGTH_SHORT).show()
                        }
                    },
                    subtitle = "每日训练时间提醒"
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                SettingSectionHeader(title = "数据")
            }

            item {
                SettingSwitchItem(
                    title = "数据同步",
                    icon = Icons.Rounded.Sync,
                    checked = dataSync,
                    onCheckedChange = { 
                        dataSync = it
                        Toast.makeText(context, "云同步功能开发中", Toast.LENGTH_SHORT).show()
                    },
                    subtitle = "同步训练数据到云端",
                    tint = Accent
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                SettingSectionHeader(title = "其他")
            }

            item {
                SettingItem(
                    title = "关于我们",
                    icon = Icons.Rounded.Info,
                    onClick = {
                        Toast.makeText(context, "FitOps v1.0.0\n一款简洁的健身记录应用", Toast.LENGTH_LONG).show()
                    },
                    subtitle = "版本 1.0.0"
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                SettingItem(
                    title = "隐私政策",
                    icon = Icons.Rounded.PrivacyTip,
                    onClick = {
                        Toast.makeText(context, "隐私政策页面开发中", Toast.LENGTH_SHORT).show()
                    },
                    tint = Accent
                )
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                    ),
                    onClick = {
                        Toast.makeText(context, "退出登录功能开发中", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "退出登录",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Text(
                    text = "FitOps v1.0.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}
