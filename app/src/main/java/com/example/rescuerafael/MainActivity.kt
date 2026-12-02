package com.example.rescuerafael

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rescuerafael.data.local.AppDatabase
import com.example.rescuerafael.data.repository.PetRepositoryImpl
import com.example.rescuerafael.ui.navigation.AppNavigation
import com.example.rescuerafael.ui.theme.RescueRafaelTheme
import com.example.rescuerafael.ui.viewmodel.PetViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getDatabase(applicationContext)
        val repository = PetRepositoryImpl(database.petDao())

        val viewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PetViewModel(repository) as T
            }
        }

        setContent {
            RescueRafaelTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val petViewModel: PetViewModel = viewModel(factory = viewModelFactory)
                    AppNavigation(viewModel = petViewModel)
                }
            }
        }
    }
}