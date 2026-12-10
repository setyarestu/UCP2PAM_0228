package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.data.AuthRepository
import com.example.ternakku.data.KatalogRepository
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.data.remote.RetrofitClient
import com.example.ternakku.ui.AddKatalogScreen
import com.example.ternakku.ui.AddKatalogViewModel
import com.example.ternakku.ui.AddKatalogViewModelFactory
import com.example.ternakku.ui.EditKatalogScreen
import com.example.ternakku.ui.EditKatalogViewModel
import com.example.ternakku.ui.EditKatalogViewModelFactory
import com.example.ternakku.ui.KatalogListScreen
import com.example.ternakku.ui.KatalogViewModel
import com.example.ternakku.ui.KatalogViewModelFactory
import com.example.ternakku.ui.LoginScreen
import com.example.ternakku.ui.LoginViewModel
import com.example.ternakku.ui.LoginViewModelFactory
import com.example.ternakku.ui.theme.TernakKuTheme
import com.example.ternakku.util.SessionEvents
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val ADD = "add"
    const val EDIT = "edit/{id}"
    fun edit(id: Int) = "edit/$id"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenManager = TokenManager(applicationContext)
        val api = RetrofitClient.create(tokenManager)
        val repository = AuthRepository(api, tokenManager)
        val katalogRepository = KatalogRepository(api)
        val hasToken = runBlocking { !tokenManager.token.first().isNullOrBlank() }

        setContent {
            TernakKuTheme {
                val navController = rememberNavController()
                val scope = rememberCoroutineScope()
                val snackbarHostState = remember { SnackbarHostState() }

                // Token kedaluwarsa (401) -> kembali ke login
                LaunchedEffect(Unit) {
                    SessionEvents.unauthorized.collect {
                        if (navController.currentDestination?.route != Routes.LOGIN) {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = if (hasToken) Routes.HOME else Routes.LOGIN,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Routes.LOGIN) {
                            val vm: LoginViewModel =
                                viewModel(factory = LoginViewModelFactory(repository))

                            LoginScreen(
                                viewModel = vm,
                                onLoginSuccess = {
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.LOGIN) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.HOME) { backStackEntry ->
                            val vm: KatalogViewModel =
                                viewModel(factory = KatalogViewModelFactory(katalogRepository))

                            // Muat ulang daftar setelah tambah / edit
                            val refresh by backStackEntry.savedStateHandle
                                .getStateFlow("refresh", false)
                                .collectAsState()
                            LaunchedEffect(refresh) {
                                if (refresh) {
                                    vm.load()
                                    backStackEntry.savedStateHandle["refresh"] = false
                                }
                            }

                            // Pesan sukses dari layar tambah / edit
                            val message by backStackEntry.savedStateHandle
                                .getStateFlow<String?>("message", null)
                                .collectAsState()
                            LaunchedEffect(message) {
                                message?.let {
                                    backStackEntry.savedStateHandle["message"] = null
                                    snackbarHostState.showSnackbar(it)
                                }
                            }

                            // Pesan dari hapus
                            LaunchedEffect(Unit) {
                                vm.events.collect { snackbarHostState.showSnackbar(it) }
                            }

                            KatalogListScreen(
                                viewModel = vm,
                                onAdd = { navController.navigate(Routes.ADD) },
                                onEdit = { item ->
                                    item.id?.let { navController.navigate(Routes.edit(it)) }
                                },
                                onLogout = {
                                    scope.launch {
                                        tokenManager.clearToken()
                                        navController.navigate(Routes.LOGIN) {
                                            popUpTo(Routes.HOME) { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        composable(Routes.ADD) {
                            val vm: AddKatalogViewModel =
                                viewModel(factory = AddKatalogViewModelFactory(katalogRepository))
                            AddKatalogScreen(
                                viewModel = vm,
                                onSuccess = {
                                    navController.previousBackStackEntry?.savedStateHandle?.apply {
                                        set("refresh", true)
                                        set("message", "Data berhasil ditambahkan")
                                    }
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = Routes.EDIT,
                            arguments = listOf(navArgument("id") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val id = backStackEntry.arguments?.getInt("id") ?: 0
                            val vm: EditKatalogViewModel = viewModel(
                                factory = EditKatalogViewModelFactory(katalogRepository, id)
                            )
                            EditKatalogScreen(
                                viewModel = vm,
                                onSuccess = {
                                    navController.previousBackStackEntry?.savedStateHandle?.apply {
                                        set("refresh", true)
                                        set("message", "Data berhasil diperbarui")
                                    }
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}