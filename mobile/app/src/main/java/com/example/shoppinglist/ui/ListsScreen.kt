package com.example.shoppinglist.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.shoppinglist.data.ApiResult
import com.example.shoppinglist.data.ShoppingListDto
import com.example.shoppinglist.data.ShoppingRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListsScreen(
    repo: ShoppingRepository,
    onOpenList: (Int) -> Unit,
    onNewList: () -> Unit,
    onLogout: () -> Unit,
) {
    var lists by remember { mutableStateOf<List<ShoppingListDto>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var listToDelete by remember { mutableStateOf<ShoppingListDto?>(null) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            when (val result = repo.getLists()) {
                is ApiResult.Success -> {
                    lists = result.data
                    error = null
                }
                is ApiResult.Error -> error = result.message
            }
            loading = false
        }
    }

    LaunchedEffect(Unit) { load() }

    val pendingDelete = listToDelete
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { listToDelete = null },
            title = { Text("Удалить список?") },
            text = { Text("Список «${pendingDelete.title}» будет удалён вместе со всеми товарами.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        listToDelete = null
                        scope.launch {
                            when (val result = repo.deleteList(pendingDelete.id)) {
                                is ApiResult.Success -> load()
                                is ApiResult.Error -> error = result.message
                            }
                        }
                    },
                ) {
                    Text("Удалить")
                }
            },
            dismissButton = {
                TextButton(onClick = { listToDelete = null }) { Text("Отмена") }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Мои списки") },
                actions = { TextButton(onClick = onLogout) { Text("Выйти") } },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNewList) {
                Icon(Icons.Default.Add, contentDescription = "Новый список")
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            val currentError = error
            when {
                loading -> CenteredLoading()
                currentError != null && lists.isEmpty() -> ErrorMessage(currentError) {
                    loading = true
                    load()
                }
                lists.isEmpty() -> Text(
                    "Списков пока нет. Нажмите «+», чтобы создать первый.",
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (currentError != null) {
                        item { Text(currentError, color = MaterialTheme.colorScheme.error) }
                    }
                    items(lists, key = { it.id }) { list ->
                        ListCard(
                            list = list,
                            onClick = { onOpenList(list.id) },
                            onDelete = { listToDelete = list },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ListCard(list: ShoppingListDto, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(list.title, style = MaterialTheme.typography.titleMedium)
                Text(formatDate(list.createdAt), style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Удалить список")
            }
        }
    }
}