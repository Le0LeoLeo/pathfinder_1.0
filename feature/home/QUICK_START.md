# 快速开始指南

## 集成新功能到现有应用

### 1. 修改 MainActivity

在 `MainActivity.kt` 中，将首页替换为模式感知的首页：

```kotlin
import com.youthcareerguide.feature.home.ui.ModeAwareHomeScreen
import com.youthcareerguide.feature.home.data.model.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// 在页面切换的地方（page == 0）：
0 -> {
    ModeAwareHomeScreen(
        onNavigateToInterview = { selectedTab = 1 },
        onNavigateToAI = { selectedTab = 2 },
        onNavigateToUniversity = { selectedTab = 3 },
        onNavigateToSettings = { selectedTab = 4 },
        
        // 冲刺模式数据（示例）
        goals = emptyList(), // 从ViewModel获取
        tasks = emptyList(), // 从ViewModel获取
        interviewCountdowns = emptyList(), // 从ViewModel获取
        gapAnalysis = null, // 从ViewModel获取
        userRanking = null, // 从ViewModel获取
        pointsSummary = null, // 从ViewModel获取
        
        // 探索模式数据（示例）
        discoveries = emptyList(), // 从ViewModel获取
        dailyQuote = null, // 从ViewModel获取
        careerCards = emptyList(), // 从ViewModel获取
        
        // 回调函数
        onGoalClick = { goal -> /* 处理目标点击 */ },
        onTaskClick = { task -> /* 处理任务点击 */ },
        onInterviewClick = { interview -> /* 处理面试点击 */ },
        onDiscoveryClick = { discovery -> /* 处理发现点击 */ },
        onDiscoveryLike = { id -> /* 处理点赞 */ },
        onCareerCardClick = { card -> /* 处理职业卡片点击 */ }
    )
}
```

### 2. 创建 ViewModel

创建 `HomeModeViewModel.kt` 来管理数据：

```kotlin
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.youthcareerguide.feature.home.data.model.*

class HomeModeViewModel : ViewModel() {
    
    // 冲刺模式数据
    private val _goals = MutableStateFlow<List<Goal>>(emptyList())
    val goals: StateFlow<List<Goal>> = _goals.asStateFlow()
    
    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()
    
    private val _interviewCountdowns = MutableStateFlow<List<InterviewCountdown>>(emptyList())
    val interviewCountdowns: StateFlow<List<InterviewCountdown>> = _interviewCountdowns.asStateFlow()
    
    // 探索模式数据
    private val _discoveries = MutableStateFlow<List<Discovery>>(emptyList())
    val discoveries: StateFlow<List<Discovery>> = _discoveries.asStateFlow()
    
    private val _dailyQuote = MutableStateFlow<DailyQuote?>(null)
    val dailyQuote: StateFlow<DailyQuote?> = _dailyQuote.asStateFlow()
    
    init {
        loadData()
    }
    
    private fun loadData() {
        // 从Repository加载数据
        viewModelScope.launch {
            // TODO: 实现数据加载逻辑
        }
    }
}
```

### 3. 使用示例数据

如果需要快速测试，可以使用示例数据：

```kotlin
// 示例目标
val sampleGoal = Goal(
    userId = "user123",
    title = "获得3个证书",
    description = "在年底前获得3个职业相关证书",
    category = GoalCategory.CERTIFICATE.name,
    targetValue = 3,
    currentValue = 1,
    targetDate = System.currentTimeMillis() + (90L * 24 * 60 * 60 * 1000) // 90天后
)

// 示例任务
val sampleTask = Task(
    userId = "user123",
    goalId = sampleGoal.id,
    title = "准备英语四级考试",
    description = "完成英语四级模拟测试",
    category = TaskCategory.STUDY.name,
    dueDate = System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000) // 7天后
)

// 示例发现内容
val sampleDiscovery = Discovery(
    id = "discovery1",
    type = DiscoveryType.CAREER_TRIVIA,
    title = "你知道吗？",
    content = "软件工程师的平均年薪在过去5年增长了35%！",
    tags = listOf("职业", "薪资", "科技")
)

// 示例每日一句
val sampleQuote = DailyQuote(
    id = "quote1",
    quote = "成功不是终点，失败也不是致命的，继续前进的勇气才是最重要的。",
    author = "温斯顿·丘吉尔"
)
```

### 4. 用户模式切换

用户模式切换已在设置页面实现。用户可以在设置中切换模式，首页会自动响应模式变化。

```kotlin
// 在设置页面中
import com.youthcareerguide.core.data.session.UserModeManager
import com.youthcareerguide.core.data.model.UserMode

UserModeManager.setMode(UserMode.SPRINT) // 切换到冲刺模式
UserModeManager.setMode(UserMode.EXPLORE) // 切换到探索模式
```

### 5. 数据持久化（可选）

如果需要数据持久化，需要：

1. 将数据模型添加到 `AppDatabase`：

```kotlin
@Database(
    entities = [
        // ... 现有实体
        Goal::class,
        Task::class,
        Achievement::class,
        PointsRecord::class
    ],
    version = 16, // 增加版本号
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    // ...
    abstract fun goalDao(): GoalDao
    abstract fun taskDao(): TaskDao
    // ...
}
```

2. 创建 DAO 接口：

```kotlin
@Dao
interface GoalDao {
    @Query("SELECT * FROM user_goals WHERE userId = :userId")
    fun getGoalsByUserId(userId: String): Flow<List<Goal>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: Goal)
    
    @Update
    suspend fun updateGoal(goal: Goal)
    
    @Delete
    suspend fun deleteGoal(goal: Goal)
}
```

## 注意事项

1. **数据模型枚举存储**：枚举值已转换为String存储，使用 `getCategory()` 和 `getStatus()` 方法获取枚举对象。

2. **模式切换**：首页会自动根据 `UserModeManager` 中的当前模式切换显示内容，无需手动刷新。

3. **空状态处理**：所有组件都已处理空状态，如果没有数据会显示友好的提示信息。

4. **待实现功能**：部分功能（如雷达图、兴趣探测卡）标记为待实现，可以在后续版本中完善。

## 下一步

1. 实现数据层（Repository 和 DAO）
2. 创建 ViewModel 管理状态
3. 添加数据持久化
4. 实现待实现的功能（雷达图、兴趣探测卡等）
5. 添加单元测试

---

**提示**: 查看 `IMPLEMENTATION_SUMMARY.md` 了解完整的实现情况。

