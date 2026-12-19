package com.example.shoppinglist.ui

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.shoppinglist.data.ApiResult
import com.example.shoppinglist.data.ItemDto
import com.example.shoppinglist.data.ListSummaryDto
import com.example.shoppinglist.data.ShoppingRepository
import java.math.BigDecimal
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListDetailScreen(
    repo: ShoppingRepository,
    listId: Int,
    onBack: () -> Unit,
    onEditList: () -> Unit,
    onAddItem: () -> Unit,
    onEditItem: (Int) -> Unit,
) {
    var summary by remember { mutableStateOf<ListSummaryDto?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var itemToDelete by remember { mutableStateOf<ItemDto?>(null) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            when (val result = repo.getSummary(listId)) {
                is ApiResult.Success -> {
                    summary = result.data
                    error = null
                }
                is ApiResult.Error -> error = result.message
            }
            loading = false
        }
    }

    LaunchedEffect(listId) { load() }

    val pendingDelete = itemToDelete
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Удалить товар?") },
            text = { Text("Товар «${pendingDelete.name}» будет удалён из списка.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        itemToDelete = null
                        scope.launch {
                            when (val result = repo.deleteItem(pendingDelete.id)) {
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
                TextButton(onClick = { itemToDelete = null }) { Text("Отмена") }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(summary?.title ?: "") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = onEditList) {
                        Icon(Icons.Default.Edit, contentDescription = "Переименовать список")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddItem) {
                Icon(Icons.Default.Add, contentDescription = "Добавить товар")
            }
        },
        bottomBar = {
            val data = summary
            if (data != null) {
                Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Итого", style = MaterialTheme.typography.titleMedium)
                        Text(formatMoney(data.total), style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            val data = summary
            val currentError = error
            when {
                loading -> CenteredLoading()
                data == null -> ErrorMessage(currentError ?: "Не удалось загрузить список") {
                    loading = true
                    load()
                }
                else -> LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (currentError != null) {
                        item { Text(currentError, color = MaterialTheme.colorScheme.error) }
                    }
                    if (data.groups.isEmpty()) {
                        item { Text("В списке пока нет товаров. Нажмите «+», чтобы добавить.") }
                    }
                    data.groups.forEach { group ->
                        item(key = "group_${group.category}") {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    group.category.uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Text(
                                    formatMoney(group.subtotal),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                        items(group.items, key = { it.id }) { product ->
                            ItemRow(
                                product = product,
                                onToggle = { checked ->
                                    scope.launch {
                                        when (val result = repo.setBought(product.id, checked)) {
                                            is ApiResult.Success -> load()
                                            is ApiResult.Error -> error = result.message
                                        }
                                    }
                                },
                                onEdit = { onEditItem(product.id) },
                                onDelete = { itemToDelete = product },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemRow(
    product: ItemDto,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val price = product.price.toBigDecimalOrNull() ?: BigDecimal.ZERO
    val lineTotal = price * product.quantity.toBigDecimal()

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = product.isBought, onCheckedChange = onToggle)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    product.name,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (product.isBought) TextDecoration.LineThrough else null,
                )
                Text(
                    "${product.quantity} × ${formatMoney(product.price)}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(
                formatMoney(lineTotal.toPlainString()),
                fontWeight = FontWeight.SemiBold,
            )
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Изменить товар")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Удалить товар")
            }
        }
    }
}