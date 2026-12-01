
package com.example.civicflow.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthManager {

    // Gets the Firebase Authentication instance.
    private val auth = FirebaseAuth.getInstance()

    // Returns the currently logged-in user.
    // Returns null if no user is logged in.
    val currentUser: FirebaseUser?
        get() = auth.currentUser

    // Flow is a stream that keeps sending updated user information.
    // callbackFlow converts Firebase's callback into a Flow.
    val authStateFlow: Flow<FirebaseUser?> = callbackFlow {

        // Listens for login and logout changes.
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->

            // Sends the latest user information into the Flow.
            trySend(firebaseAuth.currentUser)
        }

        // Starts listening for authentication changes.
        auth.addAuthStateListener(listener)

        // Removes the listener when the Flow is no longer being used.
        awaitClose {
            auth.removeAuthStateListener(listener)
        }
    }

    // Makes sure that the user is authenticated.
    // If already logged in, returns the existing user.
    // Otherwise, creates an anonymous Firebase account.
    suspend fun ensureAuthenticated(): FirebaseUser {

        val existing = auth.currentUser

        // No need to log in again if a user already exists.
        if (existing != null) return existing

        // Signs in anonymously and waits for Firebase to finish.
        val result = auth.signInAnonymously().await()

        // Returns the authenticated user or throws an error.
        return result.user
            ?: throw IllegalStateException("Firebase Anonymous Auth failed")
    }

    // Returns the unique Firebase ID (UID) of the current user.
    fun getUserId(): String {
        return auth.currentUser?.uid ?: "anonymous_citizen"
    }
}
