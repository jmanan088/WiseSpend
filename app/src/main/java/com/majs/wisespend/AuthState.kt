package com.majs.wisespend // YOUR PACKAGE NAME

import com.google.firebase.auth.FirebaseUser

/**
 * A sealed class to represent the rigid states of authentication
 * that our UI can observe.
 */
sealed class AuthState {
    object Idle : AuthState() // Waiting for input
    object Loading : AuthState() // Auth in progress
    data class Authenticated(val user: FirebaseUser) : AuthState()
    data class Error(val message: String) : AuthState()
}