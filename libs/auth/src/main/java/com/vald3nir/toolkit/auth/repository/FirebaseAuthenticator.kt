package com.vald3nir.toolkit.auth.repository

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.vald3nir.toolkit.auth.domain.AuthenticatedUserDTO
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await

private fun FirebaseUser.toAuthenticatedUserDTO() = AuthenticatedUserDTO(
    uuid = this.uid,
    name = this.displayName,
    email = this.email,
    photoUrl = this.photoUrl?.toString()
)


object FirebaseAuthenticator { // todo valdenir trocar por usecase

    fun disconnect() {
        Firebase.auth.signOut()
    }

    fun getFirebaseUser() = Firebase.auth.currentUser?.toAuthenticatedUserDTO()

    fun isUserLogged(): Boolean = getFirebaseUser() != null

    fun observeUserLogged(): Flow<AuthenticatedUserDTO?> = callbackFlow {
        val auth = Firebase.auth
        val listener = FirebaseAuth.AuthStateListener { user ->
            trySend(user.currentUser?.toAuthenticatedUserDTO())
        }
        trySend(getFirebaseUser())
        auth.addAuthStateListener(listener)
        awaitClose {
            auth.removeAuthStateListener(listener)
        }
    }.distinctUntilChanged()

    suspend fun authenticate(googleIdToken: String): AuthenticatedUserDTO? {
        val credential = GoogleAuthProvider.getCredential(googleIdToken, null)
        Firebase.auth.signInWithCredential(credential).await()
        return getFirebaseUser()
    }
}