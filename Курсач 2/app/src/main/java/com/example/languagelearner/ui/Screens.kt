package com.example.languagelearner.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.languagelearner.LocalAppRepository
import com.example.languagelearner.data.GrammarLesson
import com.example.languagelearner.data.Phrase
import com.example.languagelearner.data.VocabItem
import kotlinx.coroutines.launch

@Composable
fun FlashcardsScreen(vm: FlashcardsViewModel = viewModel(factory = FlashcardsViewModel.factory(LocalAppRepository.current))) {
    val state by vm.state.collectAsState()
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Карточки",
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(16.dp))

        val current = state.current
        if (current == null) {
            Text("Нет слов для изучения")
        } else {
            val showTranslation = remember(current.id) { mutableStateOf(false) }

            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = current.term,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    )
                    Spacer(Modifier.height(12.dp))
                    if (showTranslation.value) {
                        Text(
                            text = current.translation,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        current.example?.let {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        Spacer(Modifier.height(16.dp))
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

@Composable
fun PhrasesScreen(vm: PhrasesViewModel = viewModel(factory = PhrasesViewModel.factory(LocalAppRepository.current))) {
    val phrases by vm.phrases.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        Text(
            text = "Фразы",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier
                .padding(16.dp),
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(phrases) { phrase ->
                PhraseItem(phrase)
            }
        }
    }
}

@Composable
fun GrammarScreen(vm: GrammarViewModel = viewModel(factory = GrammarViewModel.factory(LocalAppRepository.current))) {
    val lessons by vm.lessons.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        Text(
            text = "Грамматика",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier
                .padding(16.dp),
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(lessons) { lesson ->
                GrammarItem(lesson)
            }
        }
    }
}

@Composable
fun ProfileScreen(vm: ProfileViewModel = viewModel(factory = ProfileViewModel.factory(LocalAppRepository.current))) {
    val state by vm.state.collectAsState()
    val nameState = remember(state.profile.name) { mutableStateOf(state.profile.name) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Профиль",
            style = MaterialTheme.typography.headlineMedium,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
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
                ) {
                    Text("Сохранить имя")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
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
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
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
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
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

