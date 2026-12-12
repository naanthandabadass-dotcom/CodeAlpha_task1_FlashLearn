package com.flashlearn.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flashlearn.app.data.Flashcard
import com.flashlearn.app.data.FlashcardDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import androidx.compose.material3.ExperimentalMaterial3Api

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = FlashcardDatabase.get(applicationContext).flashcardDao()
        val vm = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FlashcardViewModel(dao) as T
        })[FlashcardViewModel::class.java]

        setContent { FlashLearnApp(vm) }
    }
}

class FlashcardViewModel(private val dao: com.flashlearn.app.data.FlashcardDao) : ViewModel() {
    val cards = dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun add(question: String, answer: String) = viewModelScope.launch {
        dao.insert(Flashcard(question = question.trim(), answer = answer.trim()))
    }

    fun edit(card: Flashcard, question: String, answer: String) = viewModelScope.launch {
        dao.update(card.copy(question = question.trim(), answer = answer.trim()))
    }

    fun delete(card: Flashcard) = viewModelScope.launch { dao.delete(card) }
}

private enum class Page { HOME, STUDY, MANAGE, FORM }
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashLearnApp(vm: FlashcardViewModel) {
    var darkMode by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf(Page.HOME) }
    var editing by remember { mutableStateOf<Flashcard?>(null) }
    val cards by vm.cards.collectAsState()

    val light = lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF3159D9),
        secondary = androidx.compose.ui.graphics.Color(0xFF5865A8),
        background = androidx.compose.ui.graphics.Color(0xFFF6F7FB),
        surface = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    )
    val dark = darkColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF9EAEFF),
        secondary = androidx.compose.ui.graphics.Color(0xFFC0C7FF),
        background = androidx.compose.ui.graphics.Color(0xFF101522),
        surface = androidx.compose.ui.graphics.Color(0xFF1B2434)
    )

    MaterialTheme(colorScheme = if (darkMode) dark else light) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text("FlashLearn", fontWeight = FontWeight.Bold)
                    },
                    navigationIcon = {
                        if (page != Page.HOME) {
                            IconButton(onClick = { page = Page.HOME }) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { darkMode = !darkMode }) {
                            Icon(
                                if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle theme"
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = page == Page.HOME,
                        onClick = { page = Page.HOME },
                        icon = { Icon(Icons.Default.Home, null) },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = page == Page.STUDY,
                        onClick = { page = Page.STUDY },
                        icon = { Icon(Icons.Default.Style, null) },
                        label = { Text("Study") }
                    )
                    NavigationBarItem(
                        selected = page == Page.MANAGE,
                        onClick = { page = Page.MANAGE },
                        icon = { Icon(Icons.Default.EditNote, null) },
                        label = { Text("Manage") }
                    )
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (page) {
                    Page.HOME -> HomeScreen(
                        count = cards.size,
                        onStudy = { page = Page.STUDY },
                        onManage = { page = Page.MANAGE },
                        onAdd = { editing = null; page = Page.FORM }
                    )
                    Page.STUDY -> StudyScreen(cards)
                    Page.MANAGE -> ManageScreen(
                        cards = cards,
                        onAdd = { editing = null; page = Page.FORM },
                        onEdit = { editing = it; page = Page.FORM },
                        onDelete = { vm.delete(it) }
                    )
                    Page.FORM -> CardFormScreen(
                        card = editing,
                        onCancel = { page = Page.MANAGE },
                        onSave = { q, a ->
                            if (editing == null) vm.add(q, a) else vm.edit(editing!!, q, a)
                            page = Page.MANAGE
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(count: Int, onStudy: () -> Unit, onManage: () -> Unit, onAdd: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(Modifier.height(4.dp))
        Text("Learn something every day.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Your personal space for remembering what matters.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("YOUR FLASHCARDS", style = MaterialTheme.typography.labelLarge)
                Text("$count", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
                Text(if (count == 1) "card ready to study" else "cards ready to study")
            }
        }
        Button(onClick = onStudy, modifier = Modifier.fillMaxWidth().height(54.dp)) {
            Icon(Icons.Default.PlayArrow, null)
            Spacer(Modifier.width(8.dp))
            Text("Start studying")
        }
        OutlinedButton(onClick = onAdd, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(8.dp))
            Text("Create flashcard")
        }
        OutlinedButton(onClick = onManage, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Icon(Icons.Default.CollectionsBookmark, null)
            Spacer(Modifier.width(8.dp))
            Text("Manage flashcards")
        }
        Card {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.OfflineBolt,
                    contentDescription = "Works offline",
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Works offline", fontWeight = FontWeight.SemiBold)
                    Text("Your cards are saved on this device.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun StudyScreen(cards: List<Flashcard>) {
    var index by remember(cards) { mutableIntStateOf(0) }
    var revealed by remember(index) { mutableStateOf(false) }

    if (cards.isEmpty()) {
        EmptyState("No flashcards yet", "Add a card to start your first study session.")
        return
    }
    val safeIndex = index.coerceIn(0, cards.lastIndex)
    val card = cards[safeIndex]
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("STUDY SESSION", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text("${safeIndex + 1} / ${cards.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LinearProgressIndicator(progress = { (safeIndex + 1).toFloat() / cards.size }, modifier = Modifier.fillMaxWidth())
        Card(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(if (revealed) "ANSWER" else "QUESTION", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(22.dp))
                Text(
                    if (revealed) card.answer else card.question,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                AnimatedVisibility(visible = revealed) {
                    Text("Take a moment to remember it.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 18.dp))
                }
            }
        }
        Button(
            onClick = { revealed = !revealed },
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) {
            Icon(if (revealed) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
            Spacer(Modifier.width(8.dp))
            Text(if (revealed) "Hide Answer" else "Show Answer")
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { if (index > 0) index--; },
                enabled = index > 0,
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Icon(Icons.Default.ChevronLeft, null)
                Text("Previous")
            }
            Button(
                onClick = { if (index < cards.lastIndex) index++ },
                enabled = index < cards.lastIndex,
                modifier = Modifier.weight(1f).height(50.dp)
            ) {
                Text("Next")
                Icon(Icons.Default.ChevronRight, null)
            }
        }
    }
}

@Composable
private fun ManageScreen(
    cards: List<Flashcard>,
    onAdd: () -> Unit,
    onEdit: (Flashcard) -> Unit,
    onDelete: (Flashcard) -> Unit
) {
    var pendingDelete by remember { mutableStateOf<Flashcard?>(null) }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Your cards", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("${cards.size} saved", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(onClick = onAdd) {
                Icon(Icons.Default.Add, null)
                Text(" Add")
            }
        }
        if (cards.isEmpty()) {
            EmptyState("Nothing here yet", "Create your first flashcard.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                items(cards, key = { it.id }) { card ->
                    Card {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(card.question, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(5.dp))
                            Text(card.answer, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { onEdit(card) }) {
                                    Icon(Icons.Default.Edit, null)
                                    Text("Edit")
                                }
                                TextButton(onClick = { pendingDelete = card }) {
                                    Icon(Icons.Default.DeleteOutline, null, tint = MaterialTheme.colorScheme.error)
                                    Text("Delete", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    pendingDelete?.let { card ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete flashcard?") },
            text = { Text("This will permanently delete this question and answer from this device.") },
            confirmButton = {
                TextButton(onClick = { onDelete(card); pendingDelete = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun CardFormScreen(
    card: Flashcard?,
    onCancel: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var question by remember(card?.id) { mutableStateOf(card?.question.orEmpty()) }
    var answer by remember(card?.id) { mutableStateOf(card?.answer.orEmpty()) }
    var error by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(if (card == null) "Create flashcard" else "Edit flashcard", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Keep each question clear and each answer concise.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(
            value = question,
            onValueChange = { question = it; error = false },
            label = { Text("Question") },
            placeholder = { Text("Enter your question") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        OutlinedTextField(
            value = answer,
            onValueChange = { answer = it; error = false },
            label = { Text("Answer") },
            placeholder = { Text("Enter the answer") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4
        )
        if (error) {
            Text("Please enter both a question and an answer.", color = MaterialTheme.colorScheme.error)
        }
        Button(
            onClick = {
                if (question.isBlank() || answer.isBlank()) error = true
                else onSave(question, answer)
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Icon(Icons.Default.Save, null)
            Spacer(Modifier.width(8.dp))
            Text("Save flashcard")
        }
        OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text("Cancel")
        }
    }
}

@Composable
private fun EmptyState(title: String, message: String) {
    Column(
        Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Style, contentDescription = null, modifier = Modifier.size(54.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(message, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
