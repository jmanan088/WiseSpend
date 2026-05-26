package com.majs.wisespend // YOUR PACKAGE NAME

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider

/**
 * Fully encapsulated Authentication Screen. It contains its own
 * launcher logic and just observes the ViewModel for status updates.
 */
@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    webClientId: String,
    onSignInSuccess: (FirebaseUser) -> Unit
) {
    val context = LocalContext.current
    val authState = viewModel.authState // Observe the ViewModel state

    // Launcher for handling the Google Sign-In Popup Result
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // This execution runs AFTER Google Popup closes
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)!!
            Log.d("WiseSpend_AuthUI", "Google Token success. Passing to ViewModel.")
            // Convert to Firebase Credential
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            // PASS CONTROL to ViewModel
            viewModel.signInWithGoogle(credential, onSignInSuccess)
        } catch (e: ApiException) {
            Log.w("WiseSpend_AuthUI", "Google sign in failed code=${e.statusCode}", e)
            // This is just UI failure (user cancelled), not a backend failure.
            Toast.makeText(context, "Google Sign-In Cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    // Configure the Google options once
    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId) // REQUIRED
            .requestEmail()
            .build()
    }
    val googleSignInClient = remember { GoogleSignIn.getClient(context, gso) }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (authState) {
                AuthState.Loading -> {
                    Text(text = "Authenticating...")
                }
                is AuthState.Error -> {
                    // Show error, but allow trying again
                    Button(onClick = {
                        googleSignInLauncher.launch(googleSignInClient.signInIntent)
                    }) {
                        Text(text = "Retry Google Sign-In")
                    }
                    Text(text = authState.message, modifier = Modifier.padding(top=16.dp), color = MaterialTheme.colorScheme.error)
                }
                is AuthState.Authenticated -> {
                    // Transition phase, shouldn't show much here as navigation takes over
                    Text(text = "Success! ${authState.user.displayName}")
                }
                AuthState.Idle -> {
                    // Main button
                    Button(onClick = {
                        // LAUNCH POPUP
                        googleSignInLauncher.launch(googleSignInClient.signInIntent)
                    }) {
                        Text(text = "Sign in with Google")
                    }
                }
            }
        }
    }
}