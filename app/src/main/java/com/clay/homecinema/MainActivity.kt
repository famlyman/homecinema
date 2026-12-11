package com.clay.homecinema

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.clay.homecinema.ui.AuthScreen
import com.clay.homecinema.ui.HomeScreen
import com.clay.homecinema.ui.MainViewModel
import com.clay.homecinema.model.EpisodeSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface {
                MainContent(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainContent(viewModel: MainViewModel) {
    val authSource by viewModel.authScreen.collectAsStateWithLifecycle()

    HomeScreen(
        modifier = androidx.compose.ui.Modifier.fillMaxSize(),
        onAuthComplete = { source ->
            viewModel.showAuth(source)
        }
    )

    // AuthScreen overlay
    authSource?.let { source ->
        AuthScreen(
            source = source,
            onAuthorized = { viewModel.dismissAuth() },
            onCancel = { viewModel.dismissAuth() }
        )
    }
}