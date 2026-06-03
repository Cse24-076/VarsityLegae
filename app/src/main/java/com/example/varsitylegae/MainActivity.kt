package com.example.varsitylegae

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.rememberNavController
import com.example.varsitylegae.navigation.NavGraph
import com.example.varsitylegae.ui.theme.VarsityLegaeTheme

import com.example.varsitylegae.data.AppDatabase
import com.example.varsitylegae.data.DatabaseSeeder

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Seed database for requirements
        val db = AppDatabase.getDatabase(applicationContext)
        DatabaseSeeder.seedData(db)

        enableEdgeToEdge()
        setContent {
            VarsityLegaeTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}
