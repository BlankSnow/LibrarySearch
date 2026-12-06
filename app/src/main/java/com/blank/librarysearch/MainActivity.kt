package com.blank.librarysearch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.blank.librarysearch.ui.navigation.LibraryNavigation
import com.blank.librarysearch.ui.theme.LibrarySearchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LibrarySearchTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LibraryNavigation()
                }
            }
        }
    }
}
