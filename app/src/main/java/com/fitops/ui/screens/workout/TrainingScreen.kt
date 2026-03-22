package com.fitops.ui.screens.workout

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitops.ui.components.DurationInputDialog
import com.fitops.ui.components.ExerciseCard
import com.fitops.ui.components.FloatingActionButton
import com.fitops.ui.components.GradientButton
import com.fitops.ui.components.SetInfo
import com.fitops.ui.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingScreen() {
    val context = LocalContext.current
    val viewModel: TrainingViewModel = viewModel(factory = TrainingViewModel.Factory(context))

    val workoutName by viewModel.workoutName.collectAsState()
    val exercises by viewModel.exercises.collectAsState()
    val saveState by viewModel.saveState.collectAsState()

    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var newExerciseName by remember { mutableStateOf("") }
    var newExerciseSets by remember { mutableStateOf<List<SetInput>>(emptyList()) }
    var showDurationDialog by remember { mutableStateOf(false) }

    LaunchedEffect(saveState) {
        when (val state = saveState) {
            is TrainingViewModel.SaveState.Success -> {
                Toast.makeText(context, "保存成功！", Toast.LENGTH_SHORT).show()
                viewModel.resetSaveState()
            }
            is TrainingViewModel.SaveState.Error -> {
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                viewModel.resetSaveState()
            }
            else -> {}
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (exercises.isNotEmpty()) {
                FloatingActionButton(
                    icon = Icons.Rounded.Add,
                    onClick = { showAddExerciseDialog = true },
                    backgroundColor = Primary
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Column {
                    Text(
                        text = "开始训练",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Text(
                        text = "记录你的每一次突破",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                OutlinedTextField(
                    value = workoutName,
                    onValueChange = { viewModel.updateWorkoutName(it) },
                    label = { Text("训练名称") },
                    placeholder = { Text("例如：胸部训练日") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary,
                        focusedLabelColor = Primary,
                        cursorColor = Primary
                    ),
                    singleLine = true
                )
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }

            if (exercises.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        EmptyExerciseState(
                            onAddClick = { showAddExerciseDialog = true }
                        )
                    }
                }
            } else {
                itemsIndexed(
                    items = exercises,
                    key = { index, _ -> index }
                ) { index, exercise ->
                    ExerciseCard(
                        name = exercise.name,
                        sets = exercise.sets.map { SetInfo(it.weight, it.reps) },
                        onAddSet = { weight, reps ->
                            viewModel.addSet(index, weight, reps)
                        },
                        onRemoveSet = { setIndex ->
                            viewModel.removeSet(index, setIndex)
                        },
                        onRemove = {
                            viewModel.removeExercise(index)
                        },
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp)
                ) {
                    GradientButton(
                        text = if (saveState is TrainingViewModel.SaveState.Saving) "保存中..." else "完成训练",
                        onClick = { showDurationDialog = true },
                        enabled = saveState !is TrainingViewModel.SaveState.Saving && exercises.isNotEmpty(),
                        icon = if (saveState is TrainingViewModel.SaveState.Saving) null else Icons.Rounded.Check,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showAddExerciseDialog) {
        AddExerciseDialog(
            exerciseName = newExerciseName,
            onNameChange = { newExerciseName = it },
            sets = newExerciseSets,
            onSetsChange = { newExerciseSets = it },
            onDismiss = {
                showAddExerciseDialog = false
                newExerciseName = ""
                newExerciseSets = emptyList()
            },
            onAdd = {
                if (newExerciseName.isNotBlank()) {
                    viewModel.addExerciseWithSets(
                        name = newExerciseName,
                        sets = newExerciseSets.mapNotNull { setInput ->
                            val weight = setInput.weight.toDoubleOrNull()
                            val reps = setInput.reps.toIntOrNull()
                            if (weight != null && reps != null) {
                                weight to reps
                            } else {
                                null
                            }
                        }
                    )
                    newExerciseName = ""
                    newExerciseSets = emptyList()
                    showAddExerciseDialog = false
                }
            }
        )
    }

    if (showDurationDialog) {
        DurationInputDialog(
            onDismiss = { showDurationDialog = false },
            onConfirm = { durationMinutes ->
                showDurationDialog = false
                viewModel.saveWorkout(durationMinutes = durationMinutes)
            }
        )
    }
}
