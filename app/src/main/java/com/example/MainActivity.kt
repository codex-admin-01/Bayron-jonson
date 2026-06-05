package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.FragmentActivity
import com.example.ui.HisabKitabApp
import com.example.viewmodel.TransactionViewModel

class MainActivity : FragmentActivity() {

    private val viewModel: TransactionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HisabKitabApp(viewModel = viewModel)
        }
    }

    override fun onStop() {
        super.onStop()
        // Automatically request secure PIN locking when app matches backstack or goes to background
        viewModel.lockApp()
    }
}
