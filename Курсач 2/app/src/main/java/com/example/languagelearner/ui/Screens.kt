package com.example.languagelearner.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedFilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberFilterChipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.languagelearner.LocalAppRepository
import com.example.languagelearner.data.GrammarLesson
import com.example.languagelearner.data.Phrase
import com.example.languagelearner.data.VocabItem
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(vm: AuthViewModel = viewModel(factory = AuthViewModel.factory(LocalAppRepository.current))) {
    val state by vm.state.collectAsState()
    val scope = rememberCoroutineScope()

    val nameState = remember { mutableStateOf("") }
    val emailState = remember { mutableStateOf("") }
    val passwordState = remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.surface,
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = if (state.hasAccount) "Добро пожаловать!" else "Создание аккаунта",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = if (state.hasAccount) "Войдите, чтобы продолжить обучение." else "Заполните поля, чтобы начать учиться.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(8.dp))

                if (!state.hasAccount) {
                    OutlinedTextField(
                        value = nameState.value,
                        onValueChange = {
                            nameState.value = it
                            vm.clearError()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Имя") },
                        singleLine = true,
                    )
                }

                OutlinedTextField(
                    value = emailState.value,
                    onValueChange = {
                        emailState.value = it
                        vm.clearError()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Email") },
                    singleLine = true,
                )

                OutlinedTextField(
                    value = passwordState.value,
                    onValueChange = {
                        passwordState.value = it
                        vm.clearError()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Пароль") },
                    singleLine = true,
                )

                if (state.errorMessage != null) {
                    Text(
                        text = state.errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                if (state.isLoading) {
                    CircularProgressIndicator()
                } else {
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            scope.launch {
                                if (state.hasAccount) {
                                    vm.login(
                                        email = emailState.value,
                                        password = passwordState.value,
                                    )
                                } else {
                                    vm.register(
                                        name = nameState.value,
                                        email = emailState.value,
                                        password = passwordState.value,
                                    )
                                }
                            }
                        },
                    ) {
                        Text(if (state.hasAccount) "Войти" else "Зарегистрироваться")
                    }
                }
            }
        }
    }
}

@Composable
fun FlashcardsScreen(vm: FlashcardsViewModel = viewModel(factory = FlashcardsViewModel.factory(LocalAppRepository.current))) {
    val state by vm.state.collectAsState()
    val scope = rememberCoroutineScope()
    val current = state.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.surface,
                    ),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Карточки",
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(Modifier.height(16.dp))

            if (current == null) {
                Text("Нет слов для изучения")
            } else {
                val showTranslation = remember(current.id) { mutableStateOf(false) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.9f),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = current.term,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = current.category,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (showTranslation.value) {
                            Text(
                                text = current.translation,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            current.example?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(onClick = {
                                    scope.launch { vm.markKnown(current) }
                                }) {
                                    Text("Знаю")
                                }
                                Button(onClick = {
                                    scope.launch { vm.skip(current) }
                                }) {
                                    Text("Повторить позже")
                                }
                            }
                        } else {
                            Button(onClick = { showTranslation.value = true }) {
                                Text("Показать перевод")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhrasesScreen(vm: PhrasesViewModel = viewModel(factory = PhrasesViewModel.factory(LocalAppRepository.current))) {
    val phrases by vm.phrases.collectAsState()
    val categories = remember(phrases) {
        val base = phrases.map { it.category }.distinct().sorted()
        listOf("Все") + base
    }
    val selectedCategory = remember { mutableStateOf("Все") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.surface,
                    ),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            Text(
                text = "Фразы",
                style = MaterialTheme.typography.headlineMedium,
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                categories.forEach { cat ->
                    val selected = selectedCategory.value == cat
                    ElevatedFilterChip(
                        selected = selected,
                        onClick = { selectedCategory.value = cat },
                        label = { Text(cat) },
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxSize(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val filtered = if (selectedCategory.value == "Все") {
                        phrases
                    } else {
                        phrases.filter { it.category == selectedCategory.value }
                    }
                    items(filtered) { phrase ->
                        PhraseItem(phrase)
                    }
                }
            }
        }
    }
}

@Composable
fun GrammarScreen(vm: GrammarViewModel = viewModel(factory = GrammarViewModel.factory(LocalAppRepository.current))) {
    val lessons by vm.lessons.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.surface,
                    ),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            Text(
                text = "Грамматика",
                style = MaterialTheme.typography.headlineMedium,
            )

            Spacer(Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxSize(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(lessons) { lesson ->
                        GrammarItem(lesson)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(vm: ProfileViewModel = viewModel(factory = ProfileViewModel.factory(LocalAppRepository.current))) {
    val state by vm.state.collectAsState()
    val nameState = remember(state.profile.name) { mutableStateOf(state.profile.name) }
    val selectedTheme = remember(state.profile.theme) { mutableStateOf(state.profile.theme) }
    val fontScaleState = remember(state.profile.fontScale) { mutableStateOf(state.profile.fontScale) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.surface,
                    ),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Профиль",
                style = MaterialTheme.typography.headlineMedium,
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = nameState.value,
                        onValueChange = { nameState.value = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Имя") },
                        singleLine = true,
                    )
                    Button(
                        onClick = { vm.setName(nameState.value) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Сохранить имя")
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Оформление",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("system", "light", "dark", "ocean").forEach { themeKey ->
                            val label = when (themeKey) {
                                "system" -> "Системная"
                                "light" -> "Светлая"
                                "dark" -> "Тёмная"
                                "ocean" -> "Ocean"
                                else -> themeKey
                            }
                            Button(
                                onClick = {
                                    selectedTheme.value = themeKey
                                    vm.setTheme(themeKey)
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(label)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = fontScaleState.value.toString(),
                        onValueChange = { text ->
                            text.toFloatOrNull()?.let {
                                fontScaleState.value = it
                                vm.setFontScale(it)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Масштаб шрифта (например, 1.0)") },
                        singleLine = true,
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Уровень: ${state.level}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "XP: ${state.profile.xp} (в текущем уровне ${state.xpInLevel}/${state.xpInLevel + state.xpToNext})",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "До следующего уровня: ${state.xpToNext} XP",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Прогресс",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Слова: ${state.vocabLearned}/${state.vocabTotal} выучено",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Ачивки",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    state.achievements.forEach { a ->
                        val color = if (a.isUnlocked) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                        }
                        Text(
                            text = "• ${a.title} — ${a.description}",
                            color = color,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Уровни обучения",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    state.currentStudyLevel?.let { current ->
                        Text(
                            text = "Текущий: ${current.code} (${current.title}), сложность ${current.difficulty}/5",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    state.studyLevels.forEach { lvl ->
                        val status = if (lvl.isUnlocked) "открыт" else "закрыт (нужно ${lvl.requiredXp} XP)"
                        Text(
                            text = "${lvl.code} — ${lvl.title}. Сложность ${lvl.difficulty}/5 • $status",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            Text(
                text = "Подсказка: за кнопку «Знаю» на карточке начисляется +10 XP.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun PhraseItem(phrase: Phrase) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp),
        ) {
            Text(text = phrase.text, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(text = phrase.translation, style = MaterialTheme.typography.bodyMedium)
            phrase.context?.let {
                Spacer(Modifier.height(4.dp))
                Text(text = it, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = phrase.category,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun GrammarItem(lesson: GrammarLesson) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp),
        ) {
            Text(text = lesson.title, style = MaterialTheme.typography.titleMedium)
            lesson.level?.let {
                Text(
                    text = "Уровень: $it",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(text = lesson.description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

