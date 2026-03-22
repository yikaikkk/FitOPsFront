package com.fitops.ui.screens.profile

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitops.data.repositories.UserRepositoryImpl
import com.fitops.ui.components.AvatarSelector
import com.fitops.ui.components.FormSectionCard
import com.fitops.ui.components.ProfileDropdownField
import com.fitops.ui.components.ProfileInputField
import com.fitops.ui.theme.Primary
import com.fitops.utils.DatabaseInitializer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val db = DatabaseInitializer.getDatabase(context)
    val userRepository = UserRepositoryImpl(db)
    
    val viewModel: EditProfileViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return EditProfileViewModel(userRepository) as T
            }
        }
    )

    val uiState by viewModel.uiState.collectAsState()
    
    var genderExpanded by androidx.compose.runtime.remember { 
        androidx.compose.runtime.mutableStateOf(false) 
    }
    
    val genderOptions = listOf("男", "女", "保密")

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            Toast.makeText(context, "保存成功", Toast.LENGTH_SHORT).show()
            viewModel.resetSaveState()
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    val isFormValid = uiState.userName.isNotBlank() && 
        (uiState.height.isEmpty() || uiState.height.toIntOrNull()?.let { it in 50..250 } != false) &&
        (uiState.weight.isEmpty() || uiState.weight.toDoubleOrNull()?.let { it in 20.0..300.0 } != false) &&
        (uiState.age.isEmpty() || uiState.age.toIntOrNull()?.let { it in 1..150 } != false)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "编辑资料",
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
                actions = {
                    IconButton(
                        onClick = { viewModel.saveProfile() },
                        enabled = isFormValid && !uiState.isSaving
                    ) {
                        if (uiState.isSaving) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Primary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "保存",
                                tint = if (isFormValid) Primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator(color = Primary)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "加载中...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp)
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }

                item {
                    AvatarSelector(
                        userName = uiState.userName,
                        onAvatarClick = {
                            Toast.makeText(context, "头像更换功能开发中", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }

                item {
                    FormSectionCard(title = "基础信息") {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ProfileInputField(
                                label = "用户名",
                                value = uiState.userName,
                                onValueChange = { viewModel.updateUserName(it) },
                                placeholder = "请输入用户名",
                                errorMessage = if (uiState.userName.isBlank()) "用户名不能为空" else null
                            )

                            ProfileDropdownField(
                                label = "性别",
                                value = uiState.gender,
                                options = genderOptions,
                                onOptionSelect = { viewModel.updateGender(it) },
                                expanded = genderExpanded,
                                onExpandedChange = { genderExpanded = it }
                            )

                            ProfileInputField(
                                label = "年龄",
                                value = uiState.age,
                                onValueChange = { viewModel.updateAge(it) },
                                placeholder = "请输入年龄",
                                keyboardType = KeyboardType.Number,
                                errorMessage = uiState.age.toIntOrNull()?.let { 
                                    if (it !in 1..150) "请输入有效年龄" else null 
                                }
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item {
                    FormSectionCard(title = "身体数据") {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ProfileInputField(
                                label = "身高",
                                value = uiState.height,
                                onValueChange = { viewModel.updateHeight(it) },
                                placeholder = "请输入身高",
                                keyboardType = KeyboardType.Number,
                                errorMessage = uiState.height.toIntOrNull()?.let { 
                                    if (it !in 50..250) "身高范围: 50-250" else null 
                                }
                            )

                            ProfileInputField(
                                label = "体重",
                                value = uiState.weight,
                                onValueChange = { viewModel.updateWeight(it) },
                                placeholder = "请输入体重",
                                keyboardType = KeyboardType.Decimal,
                                errorMessage = uiState.weight.toDoubleOrNull()?.let { 
                                    if (it !in 20.0..300.0) "体重范围: 20-300" else null 
                                }
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                }

                item {
                    Column(
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        Text(
                            text = "提示：身体数据将用于计算 BMI 和训练建议",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}
