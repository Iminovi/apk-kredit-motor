package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.KreditRepository
import com.example.ui.KreditMotorApp
import com.example.ui.KreditViewModel
import com.example.ui.theme.KreditMotorTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val database = AppDatabase.getInstance(applicationContext)
    val repository = KreditRepository(database)

    setContent {
      KreditMotorTheme {
        val viewModel: KreditViewModel = viewModel(
          factory = KreditViewModel.Factory(repository),
        )
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background,
        ) {
          KreditMotorApp(viewModel = viewModel)
        }
      }
    }
  }
}
