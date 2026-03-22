package com.fitops.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitops.data.local.db.dao.WorkoutDao
import com.fitops.data.repositories.UserRepositoryImpl
import com.fitops.data.repositories.WorkoutRepositoryImpl
import com.fitops.ui.components.BodyDataCard
import com.fitops.ui.components.ProfileHeader
import com.fitops.ui.components.ProfileMenuItem
import com.fitops.ui.components.ProfileSectionTitle
import com.fitops.ui.components.ProfileStatCard
import com.fitops.ui.theme.Accent
import com.fitops.ui.theme.Primary
import com.fitops.utils.DatabaseInitializer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateToEditProfile: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val viewModel: ProfileViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                val db = DatabaseInitializer.getDatabase(context)
                val workoutRepository = WorkoutRepositoryImpl(db)
                val userRepository = UserRepositoryImpl(db)
                val sessionManager = com.fitops.data.local.UserSessionManager(context)
                return ProfileViewModel(workoutRepository, db.workoutDao(), userRepository, sessionManager) as T
            }
        }
    )

    val uiState by viewModel.uiState.collectAsState()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState(initial = false)
    val userName by viewModel.loggedInUserName.collectAsState(initial = null)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        if (uiState.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    color = Primary
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (isLoggedIn && userName != null) "你好，$userName" else "我的",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(20.dp))

                if (isLoggedIn) {
                    ProfileHeader(
                        userName = userName ?: uiState.userName,
                        trainingDays = uiState.trainingDays,
                        onEditClick = onNavigateToEditProfile
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    BodyDataCard(
                        weight = uiState.weight,
                        bmi = uiState.bmi,
                        height = uiState.height
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    ProfileStatCard(
                        totalWorkouts = uiState.totalWorkouts,
                        totalCalories = uiState.totalCalories,
                        totalDuration = uiState.totalDuration
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    ProfileSectionTitle(title = "设置")

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileMenuItem(
                            title = "编辑资料",
                            icon = Icons.Rounded.Edit,
                            subtitle = "修改个人信息和身体数据",
                            onClick = onNavigateToEditProfile
                        )

                        ProfileMenuItem(
                            title = "通用设置",
                            icon = Icons.Rounded.Settings,
                            subtitle = "通知、主题、数据管理",
                            onClick = onNavigateToSettings,
                            tint = Accent
                        )

                        ProfileMenuItem(
                            title = "退出登录",
                            icon = Icons.Rounded.ExitToApp,
                            subtitle = "退出当前账户",
                            onClick = {
                                viewModel.logout()
                            },
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(64.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "登录后查看完整功能",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "登录后可以同步训练数据，\n在不同设备间保持数据一致",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = onNavigateToLogin,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Primary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Login,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                                Text("登录 / 注册")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    ProfileSectionTitle(title = "设置")

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileMenuItem(
                            title = "通用设置",
                            icon = Icons.Rounded.Settings,
                            subtitle = "通知、主题、数据管理",
                            onClick = onNavigateToSettings,
                            tint = Accent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "FitOps v1.0.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
