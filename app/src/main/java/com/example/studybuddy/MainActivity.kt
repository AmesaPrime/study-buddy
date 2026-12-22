package com.example.studybuddy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studybuddy.ui.MainScreen
import com.example.studybuddy.ui.StudyBuddyTheme
import com.example.studybuddy.viewmodel.StudyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudyBuddyTheme {
                val vm: StudyViewModel = viewModel()
                MainScreen(vm)
            }
        }
    }
}
