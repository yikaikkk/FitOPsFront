# FitOpsFront

健身数据管理 Android 应用

## 项目简介

FitOpsFront 是一个 Android 健身数据管理应用，采用 Jetpack Compose 构建现代化 UI，支持本地数据存储和云端同步。

## 技术栈

- **语言**: Kotlin
- **UI框架**: Jetpack Compose
- **架构**: MVVM + Clean Architecture
- **网络**: Retrofit + OkHttp
- **本地数据库**: Room
- **状态管理**: StateFlow + ViewModel
- **依赖注入**: Manual DI

## 项目结构

```
app/src/main/java/com/fitops/
├── data/
│   ├── local/           # 本地数据存储
│   │   ├── db/          # Room 数据库
│   │   └── UserSessionManager.kt
│   ├── remote/          # 网络请求
│   │   ├── ApiService.kt
│   │   ├── ApiModels.kt
│   │   └── RetrofitClient.kt
│   └── repositories/    # 数据仓库
├── domain/
│   ├── entities/        # 领域模型
│   └── repositories/   # 仓库接口
├── ui/
│   ├── screens/        # 页面
│   │   ├── auth/       # 登录注册
│   │   ├── profile/   # 个人资料
│   │   ├── workout/   # 训练
│   │   ├── history/   # 历史记录
│   │   └── analysis/  # 数据分析
│   ├── components/     # 通用组件
│   ├── navigation/    # 导航
│   └── theme/         # 主题
└── utils/             # 工具类
```

## 功能特性

- 用户注册/登录（邮箱认证）
- 训练记录管理（增删改查）
- 训练动作和组数记录
- 训练历史查看
- 数据统计分析
- 云端数据同步

## 配置说明

### 后端地址配置

在 [RetrofitClient.kt](app/src/main/java/com/fitops/data/remote/RetrofitClient.kt) 中修改 `BASE_URL`：

```kotlin
private const val BASE_URL = "http://10.0.2.2:8080/"  // 模拟器访问本机
// 或
private const val BASE_URL = "http://127.0.0.1:8080/"  // 真机/本地
// 或
private const val BASE_URL = "http://192.168.x.x:8080/"  // 局域网IP
```

### 网络安全配置

对于 HTTP（非 HTTPS）连接，需要配置网络安全策略：

- `AndroidManifest.xml` 中设置 `android:usesCleartextTraffic="true"`
- 或使用 `network_security_config.xml` 配置白名单

## 构建运行

### 前置条件

- Android Studio Arctic Fox 或更高版本
- JDK 18
- Gradle 8.x
- Android SDK 36

### 构建命令

```bash
# Debug 构建
./gradlew assembleDebug

# Release 构建
./gradlew assembleRelease
```

### 运行

1. 在 Android Studio 中打开项目
2. 连接设备或启动模拟器
3. 点击 Run 按钮或使用快捷键 Shift + F10

## API 接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/api/users/register` | POST | 用户注册 |
| `/api/users/login` | POST | 用户登录 |
| `/api/users/{id}` | GET | 获取用户信息 |
| `/api/workouts` | POST | 创建训练记录 |
| `/api/workouts/{id}` | PUT | 更新训练记录 |
| `/api/workouts/{id}` | DELETE | 删除训练记录 |
| `/api/workouts/user/{userId}` | GET | 获取用户训练列表 |

## 数据模型

### 用户

```kotlin
data class User(
    val id: Long,
    val name: String,
    val email: String,
    val gender: String?,
    val age: Int?,
    val height: Int?,
    val weight: Double?
)
```

### 训练记录

```kotlin
data class Workout(
    val id: Long,
    val userId: Long,
    val name: String,
    val date: LocalDate,
    val durationMinutes: Int,
    val notes: String?,
    val exercises: List<Exercise>
)
```

## 注意事项

1. 首次运行需要启动后端服务
2. 确保设备/模拟器网络能访问后端服务
3. 本地数据存储使用 Room，应用卸载会清除数据
4. 云端同步需要用户登录

## 相关文档

- [FitOpsServer 后端项目](../FitOpsServer/README.md)
