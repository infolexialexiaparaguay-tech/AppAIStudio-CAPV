package com.example.lexiapy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lexiapy.ai.LexiaAiViewModel
import com.example.lexiapy.ai.configureAppCheck
import com.example.lexiapy.auth.GoogleAuthHelper
import com.example.lexiapy.auth.authStateFlow
import com.example.lexiapy.data.LexiaFirestoreRepository
import com.example.lexiapy.ui.LexiaApp
import com.example.lexiapy.ui.screens.AuthScreen
import com.example.lexiapy.ui.theme.LexIAParaguayTheme
import com.example.lexiapy.ui.theme.ThemePreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by remember {
                mutableStateOf(ThemePreferences.getIsDarkMode(context, systemDark))
            }

            val firebaseAuth = remember { FirebaseAuth.getInstance() }
            val currentUser by remember(firebaseAuth) {
                firebaseAuth.authStateFlow()
            }.collectAsStateWithLifecycle(initialValue = firebaseAuth.currentUser)

            LexIAParaguayTheme(darkTheme = isDarkTheme) {
                val user = currentUser
                if (user == null) {
                    AuthScreen(
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = {
                            val next = !isDarkTheme
                            isDarkTheme = next
                            ThemePreferences.setIsDarkMode(context, next)
                        }
                    )
                } else {
                    key(user.uid) {
                        val firestoreDb = remember(context) {
                            FirebaseFirestore.getInstance(
                                context.getString(R.string.firestore_database_id)
                            )
                        }
                        val repository = remember(firestoreDb, firebaseAuth) {
                            LexiaFirestoreRepository(firestoreDb, firebaseAuth)
                        }
                        val lexiaViewModel: LexiaAiViewModel = viewModel(
                            key = user.uid,
                            factory = viewModelFactory {
                                initializer {
                                    LexiaAiViewModel(repository = repository, user = user)
                                }
                            }
                        )
                        val scope = rememberCoroutineScope()

                        LexiaApp(
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = {
                                val next = !isDarkTheme
                                isDarkTheme = next
                                ThemePreferences.setIsDarkMode(context, next)
                            },
                            userDisplayName = user.displayName.orEmpty().ifBlank { "Profesional LexIA" },
                            userEmail = user.email.orEmpty(),
                            onSignOut = {
                                scope.launch {
                                    GoogleAuthHelper.signOut(context)
                                }
                            },
                            lexiaViewModel = lexiaViewModel
                        )
                    }
                }
            }
        }
    }
}
