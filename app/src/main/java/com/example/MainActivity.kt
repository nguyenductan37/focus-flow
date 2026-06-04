package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.Task
import com.example.repository.TaskRepository
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.TaskViewModel
import com.example.viewmodel.TaskViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Local SQLite Initialization
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = TaskRepository(database.taskDao())
        val viewModel = ViewModelProvider(this, TaskViewModelFactory(repository))[TaskViewModel::class.java]

        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    FocusFlowApp(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FocusFlowApp(viewModel: TaskViewModel, modifier: Modifier = Modifier) {
    // Collect active task states reactively
    val tasks by viewModel.tasks.collectAsState()
    val suggestions by viewModel.suggestions.collectAsState()
    val isLoadingSuggestions by viewModel.isLoadingSuggestions.collectAsState()
    val selectedMinutes by viewModel.selectedSuggestionMinutes.collectAsState()
    
    // Filters and Expanded States
    val eisenhowerFilter by viewModel.eisenhowerFilter.collectAsState()
    val energyFilter by viewModel.energyLevelFilter.collectAsState()
    var isFormExpanded by remember { mutableStateOf(false) }

    // Space Palette Brush (Premium cosmic dark background)
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0F111E), // Ultra-deep dark cosmic blue
            Color(0xFF141727)  // Medium slate
        )
    )

    // Colors for Eisenhower Quadrants
    val q1Color = Color(0xFFE57373) // Pastel Red
    val q2Color = Color(0xFF64B5F6) // Pastel Blue
    val q3Color = Color(0xFFFFD54F) // Pastel Yellow
    val q4Color = Color(0xFFB0BEC5) // Pastel Gray

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = WindowInsets.safeDrawing.asPaddingValues()
        ) {
            // Header Hero Banner
            item {
                Spacer(modifier = Modifier.height(16.dp))
                FocusFlowHeader(
                    totalTasks = tasks.size,
                    doneTasks = tasks.count { it.status == "done" }
                )
            }

            // SECTION 1: Quick Action Suggestions Block (PBI-4, AC4-1 to 4-5)
            item {
                QuickActionBlock(
                    selectedMinutes = selectedMinutes,
                    suggestions = suggestions,
                    isLoading = isLoadingSuggestions,
                    onQuerySuggestions = { mins -> viewModel.getQuickSuggestions(mins) },
                    onClearSuggestions = { viewModel.clearSuggestions() },
                    q1Color = q1Color,
                    q2Color = q2Color,
                    q3Color = q3Color,
                    q4Color = q4Color
                )
            }

            // SECTION 2: Compact Expandable Form Component (PB-1.1, Chunk 4 & 5)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2138)),
                    border = BorderStroke(1.dp, Color(0xFF2F3459)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isFormExpanded = !isFormExpanded }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🎯", fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Nhiệm vụ mới",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = if (isFormExpanded) "▲" else "▼",
                                color = Color.LightGray,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (isFormExpanded) {
                            Spacer(modifier = Modifier.height(12.dp))
                            TaskCreateForm(
                                onTaskSaved = { title, desc, duration, q, energy, category ->
                                    val success = viewModel.addTask(title, desc, duration, q, energy, category)
                                    if (success) {
                                        isFormExpanded = false
                                    }
                                    success
                                },
                                q1Color = q1Color,
                                q2Color = q2Color,
                                q3Color = q3Color,
                                q4Color = q4Color
                            )
                        }
                    }
                }
            }

            // SECTION 3: Task Lists Filters & List Display Panel (Chunk 6 & 7)
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Lịch trình của tôi",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    // Filters: Eisenhower Pill Filters
                    Text(
                        text = "Ma trận khẩn cấp (Eisenhower):",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterPill(
                            label = "Tất cả",
                            isSelected = eisenhowerFilter == null,
                            onClick = { viewModel.setEisenhowerFilter(null) },
                            activeColor = MaterialTheme.colorScheme.primary
                        )
                        FilterPill(
                            label = "Q1 (Đỏ)",
                            isSelected = eisenhowerFilter == 1,
                            onClick = { viewModel.setEisenhowerFilter(1) },
                            activeColor = q1Color
                        )
                        FilterPill(
                            label = "Q2 (Xanh)",
                            isSelected = eisenhowerFilter == 2,
                            onClick = { viewModel.setEisenhowerFilter(2) },
                            activeColor = q2Color
                        )
                        FilterPill(
                            label = "Q3 (Vàng)",
                            isSelected = eisenhowerFilter == 3,
                            onClick = { viewModel.setEisenhowerFilter(3) },
                            activeColor = q3Color
                        )
                        FilterPill(
                            label = "Q4 (Xám)",
                            isSelected = eisenhowerFilter == 4,
                            onClick = { viewModel.setEisenhowerFilter(4) },
                            activeColor = q4Color
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Filters: Energy Level Pill Filters
                    Text(
                        text = "Mức năng lượng cần thiết:",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterPill(
                            label = "Tất cả",
                            isSelected = energyFilter == null,
                            onClick = { viewModel.setEnergyLevelFilter(null) },
                            activeColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        FilterPill(
                            label = "Cao ⚡",
                            isSelected = energyFilter == "high",
                            onClick = { viewModel.setEnergyLevelFilter("high") },
                            activeColor = Color(0xFFFFB74D),
                            modifier = Modifier.weight(1f)
                        )
                        FilterPill(
                            label = "Trung 🌊",
                            isSelected = energyFilter == "medium",
                            onClick = { viewModel.setEnergyLevelFilter("medium") },
                            activeColor = Color(0xFF4DB6AC),
                            modifier = Modifier.weight(1f)
                        )
                        FilterPill(
                            label = "Thấp 🍂",
                            isSelected = energyFilter == "low",
                            onClick = { viewModel.setEnergyLevelFilter("low") },
                            activeColor = Color(0xFFAED581),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Task List display (Scrollable feed of items)
            if (tasks.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🏝️",
                            fontSize = 48.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "Danh sách trống!",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Bạn chưa có nhiệm vụ nào đáp ứng điều kiện lọc này.",
                            fontSize = 12.sp,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                        )
                    }
                }
            } else {
                items(tasks, key = { it.id }) { task ->
                    TaskCardItem(
                        task = task,
                        onToggleDone = { viewModel.toggleTaskCompletion(task) },
                        onDelete = { viewModel.deleteTask(task.id) },
                        q1Color = q1Color,
                        q2Color = q2Color,
                        q3Color = q3Color,
                        q4Color = q4Color
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}

@Composable
fun FocusFlowHeader(totalTasks: Int, doneTasks: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF1E2138))
            .border(BorderStroke(1.dp, Color(0xFF2D3256)), RoundedCornerShape(20.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Focus Flow",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                letterSpacing = 1.sp
            )
            Text(
                text = "Làm việc ít hơn, đạt nhiều hơn",
                fontSize = 11.sp,
                color = Color(0xFF8F9BB3),
                fontWeight = FontWeight.Medium
            )
        }
        
        // Progress statistics chip
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF2E3355))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Hoàn thành",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.LightGray
            )
            Text(
                text = "$doneTasks / $totalTasks",
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF64B5F6)
            )
        }
    }
}

@Composable
fun QuickActionBlock(
    selectedMinutes: Int?,
    suggestions: List<Task>,
    isLoading: Boolean,
    onQuerySuggestions: (Int) -> Unit,
    onClearSuggestions: () -> Unit,
    q1Color: Color,
    q2Color: Color,
    q3Color: Color,
    q4Color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2138)),
        border = BorderStroke(1.dp, Color(0xFF2D3256)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "⚡ Giải quyết nhanh (Quick Action)",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Bấm để chọn nhiệm vụ phù hợp với thời gian trống",
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // 3 suggestion action buttons (AC4-1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(15, 30, 60).forEach { mins ->
                    val isRunning = selectedMinutes == mins
                    Button(
                        onClick = { onQuerySuggestions(mins) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRunning) Color(0xFF42A5F5) else Color(0xFF2E3355)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_${mins}m"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            val emoji = when(mins) {
                                15 -> "⏱️"
                                30 -> "⏳"
                                else -> "📂"
                            }
                            Text(emoji, fontSize = 18.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$mins phút",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Suggestions outputs
            if (selectedMinutes != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF131526))
                        .padding(12.dp)
                        .animateContentSize()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Nhiệm vụ khuyên dùng cho $selectedMinutes phút:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64B5F6)
                        )
                        IconButton(
                            onClick = onClearSuggestions,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Đóng gợi ý",
                                tint = Color.LightGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    if (isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF64B5F6))
                        }
                    } else if (suggestions.isEmpty()) {
                        // Empty action recommendation (AC4-5)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🎉", fontSize = 28.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Bạn đang trống lịch — hãy nghỉ ngơi! 🎉",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFAED581),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    } else {
                        // Max 2 Suggestions List (AC4-3 & 4-4)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            suggestions.forEach { task ->
                                SuggestionTaskRow(
                                    task = task,
                                    q1Color = q1Color,
                                    q2Color = q2Color,
                                    q3Color = q3Color,
                                    q4Color = q4Color
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SuggestionTaskRow(
    task: Task,
    q1Color: Color,
    q2Color: Color,
    q3Color: Color,
    q4Color: Color
) {
    val qColor = when(task.eisenhowerQ) {
        1 -> q1Color
        2 -> q2Color
        3 -> q3Color
        else -> q4Color
    }
    
    val energyTag = when(task.energyLevel.lowercase()) {
        "high" -> "Cao ⚡"
        "medium" -> "Trung bình 🌊"
        else -> "Thấp 🍂"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF1E2138))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Eisenhower small Color border strip
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(qColor)
        )
        Spacer(modifier = Modifier.width(10.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Q${task.eisenhowerQ}",
                    color = qColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
                Text(" • ", color = Color.Gray, fontSize = 11.sp)
                Text(
                    text = energyTag,
                    color = Color.LightGray,
                    fontSize = 11.sp
                )
                task.estimatedMin?.let { mins ->
                    Text(" • ", color = Color.Gray, fontSize = 11.sp)
                    Text(
                        text = "⏱️ $mins phút",
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
fun TaskCreateForm(
    onTaskSaved: (String, String?, String, Int?, String?, String?) -> Boolean,
    q1Color: Color,
    q2Color: Color,
    q3Color: Color,
    q4Color: Color
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var durationStr by remember { mutableStateOf("") }
    
    // Eisenhower matrix grid choice (AC1-1)
    var selectedQ by remember { mutableStateOf<Int?>(null) }
    
    // Energy level choices (AC1-1)
    var selectedEnergy by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Tên nhiệm vụ (Bắt buộc)") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("task_title_input"),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.LightGray,
                focusedLabelColor = Color(0xFF64B5F6),
                unfocusedLabelColor = Color.Gray,
                focusedBorderColor = Color(0xFF64B5F6),
                unfocusedBorderColor = Color(0xFF2F3459)
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Mô tả chi tiết (Tùy chọn)") },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 2,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.LightGray,
                focusedBorderColor = Color(0xFF64B5F6),
                unfocusedBorderColor = Color(0xFF2F3459)
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = durationStr,
            onValueChange = { durationStr = it },
            label = { Text("Dự lượng (phút)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.LightGray,
                focusedBorderColor = Color(0xFF64B5F6),
                unfocusedBorderColor = Color(0xFF2F3459)
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Eisenhower matrix 2x2 grid selector
        Text(
            text = "Lựa chọn phân loại khẩn cấp (Eisenhower):",
            fontSize = 12.sp,
            color = Color.LightGray,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EisenhowerGridCell(
                    id = 1,
                    text = "Q1: Khẩn cấp & Q.Trọng",
                    color = q1Color,
                    isSelected = selectedQ == 1,
                    onClick = { selectedQ = 1 },
                    modifier = Modifier.weight(1f)
                )
                EisenhowerGridCell(
                    id = 2,
                    text = "Q2: Q.Trọng, Chưa khẩn",
                    color = q2Color,
                    isSelected = selectedQ == 2,
                    onClick = { selectedQ = 2 },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EisenhowerGridCell(
                    id = 3,
                    text = "Q3: Khẩn, Chưa Q.Trọng",
                    color = q3Color,
                    isSelected = selectedQ == 3,
                    onClick = { selectedQ = 3 },
                    modifier = Modifier.weight(1f)
                )
                EisenhowerGridCell(
                    id = 4,
                    text = "Q4: Không khẩn & Không quan",
                    color = q4Color,
                    isSelected = selectedQ == 4,
                    onClick = { selectedQ = 4 },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Energy Level Segmented selector
        Text(
            text = "Yêu cầu lượng năng lượng:",
            fontSize = 12.sp,
            color = Color.LightGray,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EnergyFormPill(
                level = "high",
                label = "Cao ⚡",
                activeColor = Color(0xFFFFB74D),
                isSelected = selectedEnergy == "high",
                onClick = { selectedEnergy = "high" },
                modifier = Modifier.weight(1f)
            )
            EnergyFormPill(
                level = "medium",
                label = "Vừa 🌊",
                activeColor = Color(0xFF4DB6AC),
                isSelected = selectedEnergy == "medium",
                onClick = { selectedEnergy = "medium" },
                modifier = Modifier.weight(1f)
            )
            EnergyFormPill(
                level = "low",
                label = "Thấp 🍂",
                activeColor = Color(0xFFAED581),
                isSelected = selectedEnergy == "low",
                onClick = { selectedEnergy = "low" },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Save Button with fields cleanups
        Button(
            onClick = {
                if (title.isBlank()) {
                    Toast.makeText(context, "Hãy nhập tên nhiệm vụ!", Toast.LENGTH_SHORT).show()
                } else {
                    val saved = onTaskSaved(
                        title,
                        description,
                        durationStr,
                        selectedQ,
                        selectedEnergy,
                        null
                    )
                    if (saved) {
                        Toast.makeText(context, "Đã lưu nhiệm vụ!", Toast.LENGTH_SHORT).show()
                        title = ""
                        description = ""
                        durationStr = ""
                        selectedQ = null
                        selectedEnergy = null
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64B5F6)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("save_task_button")
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Save Task",
                tint = Color.Black
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Lưu nhiệm vụ 🎯",
                color = Color.Black,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
fun EisenhowerGridCell(
    id: Int,
    text: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) color else Color(0xFF2D3256)
    val backgroundBg = if (isSelected) color.copy(alpha = 0.15f) else Color(0xFF131526)
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(backgroundBg)
            .clickable { onClick() }
            .border(BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor), RoundedCornerShape(10.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = text,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (isSelected) Color.White else Color.Gray,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun EnergyFormPill(
    level: String,
    label: String,
    activeColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val finalBg = if (isSelected) activeColor else Color(0xFF131526)
    val finalBorder = if (isSelected) activeColor else Color(0xFF2D3256)
    val textAndIconColor = if (isSelected) Color.Black else Color.Gray

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(finalBg)
            .clickable { onClick() }
            .border(BorderStroke(1.dp, finalBorder), RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textAndIconColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun FilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    activeColor: Color,
    modifier: Modifier = Modifier
) {
    val finalBg = if (isSelected) activeColor else Color(0xFF1E2138)
    val finalBorderColor = if (isSelected) activeColor else Color(0xFF2F3459)
    val textColor = if (isSelected) Color.Black else Color.LightGray

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(finalBg)
            .clickable { onClick() }
            .border(BorderStroke(1.dp, finalBorderColor), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .animateContentSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium
        )
    }
}

@Composable
fun TaskCardItem(
    task: Task,
    onToggleDone: () -> Unit,
    onDelete: () -> Unit,
    q1Color: Color,
    q2Color: Color,
    q3Color: Color,
    q4Color: Color
) {
    val isDone = task.status == "done"
    
    val qColor = when(task.eisenhowerQ) {
        1 -> q1Color
        2 -> q2Color
        3 -> q3Color
        else -> q4Color
    }

    val energyTagAndEmoji = when(task.energyLevel.lowercase()) {
        "high" -> "Cao ⚡"
        "medium" -> "Trung 🌊"
        else -> "Thấp 🍂"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_item_${task.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isDone) Color(0xFF141727).copy(alpha = 0.5f) else Color(0xFF1E2138)
        ),
        border = BorderStroke(1.dp, if (isDone) Color(0xFF202336) else Color(0xFF2D3256)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Task status Checkbox area (designed to meet accessibility requirement of 48dp target)
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isDone) Color(0xFF42A5F5) else Color(0xFF131526))
                    .clickable { onToggleDone() }
                    .border(BorderStroke(1.5.dp, if (isDone) Color(0xFF42A5F5) else Color.Gray), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isDone) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Task completed indicator",
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Task info text
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDone) Color.Gray else Color.White,
                    modifier = Modifier.animateContentSize()
                )
                
                if (!task.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = task.description,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        maxLines = 2
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Custom badges row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Eisenhower Quadrant Badge (Strict label color assignment from AC1-6)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(qColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Q${task.eisenhowerQ}",
                            color = qColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    // Energy Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF2D3256))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = energyTagAndEmoji,
                            color = Color.LightGray,
                            fontSize = 10.sp
                        )
                    }

                    // Optional Duration Badge
                    task.estimatedMin?.let { mins ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF131526))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "⏱️ $mins m",
                                color = Color.White,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            // Accessibility target touch-friendly delete button
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .testTag("delete_task_${task.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Soft deletes task",
                    tint = Color(0xFFEF5350),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
