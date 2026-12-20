package com.example.shoppinglist.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.shoppinglist.data.ShoppingRepository

@Composable
fun AppNavigation(repo: ShoppingRepository) {
    val navController = rememberNavController()
    val startDestination = if (repo.isLoggedIn()) "lists" else "login"

    LaunchedEffect(Unit) {
        repo.onUnauthorized = {
            navController.navigate("login") {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable("login") {
            AuthScreen(
                repo = repo,
                onLoggedIn = {
                    navController.navigate("lists") {
                        popUpTo("login") { inclusive = true }
                    }
                },
            )
        }

        composable("lists") {
            ListsScreen(
                repo = repo,
                onOpenList = { id -> navController.navigate("list/$id") },
                onNewList = { navController.navigate("list_new") },
                onLogout = {
                    repo.logout()
                    navController.navigate("login") {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
            )
        }

        composable("list_new") {
            ListFormScreen(
                repo = repo,
                listId = null,
                onBack = { navController.popBackStack() },
                onSaved = { id ->
                    navController.navigate("list/$id") {
                        popUpTo("lists")
                    }
                },
            )
        }

        composable(
            route = "list/{listId}",
            arguments = listOf(navArgument("listId") { type = NavType.IntType }),
        ) { entry ->
            val listId = entry.arguments?.getInt("listId") ?: 0
            ListDetailScreen(
                repo = repo,
                listId = listId,
                onBack = { navController.popBackStack() },
                onEditList = { navController.navigate("list/$listId/edit") },
                onAddItem = { navController.navigate("list/$listId/item_new") },
                onEditItem = { itemId -> navController.navigate("list/$listId/item/$itemId/edit") },
            )
        }

        composable(
            route = "list/{listId}/edit",
            arguments = listOf(navArgument("listId") { type = NavType.IntType }),
        ) { entry ->
            val listId = entry.arguments?.getInt("listId") ?: 0
            ListFormScreen(
                repo = repo,
                listId = listId,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }

        composable(
            route = "list/{listId}/item_new",
            arguments = listOf(navArgument("listId") { type = NavType.IntType }),
        ) { entry ->
            val listId = entry.arguments?.getInt("listId") ?: 0
            ItemFormScreen(
                repo = repo,
                listId = listId,
                itemId = null,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }

        composable(
            route = "list/{listId}/item/{itemId}/edit",
            arguments = listOf(
                navArgument("listId") { type = NavType.IntType },
                navArgument("itemId") { type = NavType.IntType },
            ),
        ) { entry ->
            val listId = entry.arguments?.getInt("listId") ?: 0
            val itemId = entry.arguments?.getInt("itemId") ?: 0
            ItemFormScreen(
                repo = repo,
                listId = listId,
                itemId = itemId,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
    }
}