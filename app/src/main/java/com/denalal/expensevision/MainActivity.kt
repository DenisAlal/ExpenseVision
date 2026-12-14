package com.denalal.expensevision

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denalal.expensevision.core.designsystem.theme.ExpenseVisionTheme
import com.denalal.expensevision.core.model.ThemeMode
import com.denalal.expensevision.core.settings.ThemeModeCache
import com.denalal.expensevision.navigation.AppNavHost
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val openScan = MutableStateFlow(false)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openScan.value = intent.getBooleanExtra(EXTRA_OPEN_SCAN, false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val theme = ThemeModeCache.read(this)

        AppCompatDelegate.setDefaultNightMode(
            when (theme) {
                ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
                ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
        )

        super.onCreate(savedInstanceState)

        openScan.value = intent.getBooleanExtra(EXTRA_OPEN_SCAN, false)

        enableEdgeToEdge()

        setContent {
            val vm: MainViewModel = hiltViewModel()
            val mode by vm.themeMode.collectAsStateWithLifecycle()

            val openScanState by openScan.collectAsStateWithLifecycle()

            ExpenseVisionTheme(themeMode = mode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AppNavHost(
                        openScan = openScanState,
                        onScanConsumed = { openScan.value = false },
                    )
                }
            }
        }
    }

    companion object {
        const val EXTRA_OPEN_SCAN = "open_scan"
    }
}
