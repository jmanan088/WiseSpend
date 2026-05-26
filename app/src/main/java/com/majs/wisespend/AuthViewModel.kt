package com.majs.wisespend // YOUR PACKAGE NAME

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

/**
 * We observe the state in the ViewModel
 * rather than putting Firebase listeners in the Composable view.
 */
class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    var authState by mutableStateOf<AuthState>(AuthState.Idle)
        private set

    init {
        checkCurrentUser()
    }
    /**
     * Main entry point to link the Google Credential to Firebase.
     */
    fun signInWithGoogle(credential: AuthCredential, onSignInSuccess: (FirebaseUser) -> Unit) {
        authState = AuthState.Loading
        Log.d("WiseSpend_AuthVM", "Linking Google token to Firebase...")

        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser!!
                    Log.d("WiseSpend_AuthVM", "Firebase link success: ${user.uid}")
                    authState = AuthState.Authenticated(user)
                    onSignInSuccess(user) // Notify navigation handler
                } else {
                    val errorMessage = task.exception?.message ?: "Firebase Auth Error"
                    Log.w("WiseSpend_AuthVM", "Firebase link failed", task.exception)
                    authState = AuthState.Error(errorMessage)
                }
            }
    }

    /**
     * Called when the app launches or returns from background.
     */
    fun checkCurrentUser() {
        Log.d("WiseSpend_AuthVM", "Checking current user...")
        val user = auth.currentUser
        if (user != null) {
            authState = AuthState.Authenticated(user)
            Log.d("WiseSpend_AuthVM", "User found: ${user.displayName}")
        } else {
            authState = AuthState.Idle
            Log.d("WiseSpend_AuthVM", "No user found.")
        }
    }

    fun signOut() {
        Log.d("WiseSpend_AuthVM", "Signing out...")
        auth.signOut()
        authState = AuthState.Idle
    }
}