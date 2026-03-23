package com.sschoi.inmaeknote

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sschoi.inmaeknote.data.local.AppDatabase
import com.sschoi.inmaeknote.data.remote.ApiService
import com.sschoi.inmaeknote.data.repository.BusinessCardRepository
import com.sschoi.inmaeknote.ui.MainViewModel
import com.sschoi.inmaeknote.ui.MainViewModelFactory
import com.sschoi.inmaeknote.ui.screens.HomeScreen
import com.sschoi.inmaeknote.ui.screens.CameraScreen
import com.sschoi.inmaeknote.ui.screens.DetailScreen
import com.sschoi.inmaeknote.ui.screens.AddEventScreen
import com.sschoi.inmaeknote.ui.screens.EventDetailScreen
import com.sschoi.inmaeknote.ui.theme.InmaekNoteTheme
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (!isGranted) {
            Toast.makeText(this, "카메라 권한이 필요합니다.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        checkCameraPermission()

        val database = AppDatabase.getDatabase(this)
        
        val retrofit = Retrofit.Builder()
            .baseUrl("https://example.com/") 
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val apiService = retrofit.create(ApiService::class.java)
        
        val repository = BusinessCardRepository(database.businessCardDao(), database.eventRecordDao(), apiService)
        val viewModelFactory = MainViewModelFactory(repository)

        setContent {
            InmaekNoteTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = com.sschoi.inmaeknote.ui.theme.Background
                ) {
                    val viewModel: MainViewModel = viewModel(factory = viewModelFactory)
                    AppNavigation(viewModel)
                }
            }
        }
    }

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
}

@Composable
fun AppNavigation(viewModel: MainViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onScanClick = { navController.navigate("camera/card") },
                onCardClick = { cardId -> navController.navigate("detail/$cardId") },
                onAddEventClick = { navController.navigate("add_event") },
                onEventClick = { eventId -> navController.navigate("event_detail/$eventId") }
            )
        }
        composable("camera/{mode}") { backStackEntry ->
            val mode = backStackEntry.arguments?.getString("mode") ?: "card"
            CameraScreen(
                onBack = { navController.popBackStack() },
                onCaptureCard = { card -> 
                    viewModel.insertCard(card)
                    navController.popBackStack()
                },
                onCaptureEvent = { eventMap ->
                    navController.previousBackStackEntry?.savedStateHandle?.set("scanned_data", eventMap)
                    navController.popBackStack()
                },
                mode = mode
            )
        }
        composable("detail/{cardId}") { backStackEntry ->
            val cardId = backStackEntry.arguments?.getString("cardId")?.toLongOrNull()
            DetailScreen(
                cardId = cardId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
        composable("add_event") { backStackEntry ->
            val scannedData = backStackEntry.savedStateHandle.getLiveData<Map<String, String>>("scanned_data").observeAsState().value
            
            AddEventScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onScanClick = { navController.navigate("camera/event") },
                initialScannedData = scannedData
            )
        }
        composable("event_detail/{eventId}") { backStackEntry ->
            val eventId = backStackEntry.arguments?.getString("eventId")?.toLongOrNull()
            EventDetailScreen(
                eventId = eventId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
