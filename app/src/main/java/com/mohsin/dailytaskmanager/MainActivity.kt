package com.mohsin.dailytaskmanager

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.mohsin.dailytaskmanager.ui.theme.DailyTaskManagerTheme
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val auth = FirebaseAuth.getInstance()

        setContent {
            DailyTaskManagerTheme {
                val navController = rememberNavController()
                AppNavGraph(navController = navController, auth = auth)
            }
        }


    }
}
