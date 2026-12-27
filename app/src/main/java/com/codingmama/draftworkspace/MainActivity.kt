package com.codingmama.draftworkspace

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.*
import androidx.lifecycle.ViewModelProvider
import com.codingmama.draftworkspace.app.TimesheetApp
import com.codingmama.draftworkspace.auth.AuthViewModel
import com.codingmama.draftworkspace.auth.AuthViewModelFactory
import com.codingmama.draftworkspace.auth.SessionViewModel
import com.codingmama.draftworkspace.auth.SessionViewModelFactory
import com.codingmama.draftworkspace.db.TimesheetDatabase

class MainActivity : ComponentActivity() {

    private val sessionViewModel: SessionViewModel by viewModels {
        SessionViewModelFactory() // pass db.userDao() later if needed
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        val db = TimesheetDatabase.getInstance(applicationContext)
        val authViewModel = ViewModelProvider(
            this,
            AuthViewModelFactory(db.userDao())
        )[AuthViewModel::class.java]

        enableEdgeToEdge()
        setContent {

            MaterialTheme {
                TimesheetApp(
                    db = db,
                    sessionViewModel = sessionViewModel,
                    authViewModel = authViewModel
                )
            }

            /*
            DraftWorkspaceTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        AuthGateScreen(viewModel = authViewModel)
                    }
                }
                */


        }
    }
}