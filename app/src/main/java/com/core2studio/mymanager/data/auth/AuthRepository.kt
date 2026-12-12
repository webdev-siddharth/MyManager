package com.core2studio.mymanager.data.auth

import android.util.Log
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    val currentUser: Flow<com.google.firebase.auth.FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    val isSignedIn: Boolean get() = auth.currentUser != null

    val userId: String? get() = auth.currentUser?.uid

    /** Fresh ID token for authenticating server-side cleanup calls. */
    suspend fun getIdToken(): Result<String> = runCatching {
        val user = auth.currentUser ?: throw IllegalStateException("No user signed in")
        user.getIdToken(true).await().token
            ?: throw IllegalStateException("Could not obtain ID token")
    }

    val userEmail: String? get() = auth.currentUser?.email

    val displayName: String? get() = auth.currentUser?.displayName

    val isEmailVerified: Boolean get() = auth.currentUser?.isEmailVerified ?: false

    /** True when the account can be re-authenticated with a password. */
    val hasPasswordProvider: Boolean
        get() = auth.currentUser?.providerData
            ?.any { it.providerId == EmailAuthProvider.PROVIDER_ID } == true

    /** True when Google Sign-In is linked to the account. */
    val hasGoogleProvider: Boolean
        get() = auth.currentUser?.providerData
            ?.any { it.providerId == GoogleAuthProvider.PROVIDER_ID } == true

    suspend fun sendEmailVerification(): Result<Unit> = runCatching {
        auth.currentUser?.sendEmailVerification()?.await()
    }.map { }.onFailure { e ->
        Log.e("AuthRepository", "Failed to send verification email", e)
    }

    suspend fun reloadUser(): Result<Unit> = runCatching {
        auth.currentUser?.reload()?.await()
    }.map { }.onFailure { e ->
        Log.e("AuthRepository", "Failed to reload user", e)
    }

    suspend fun signUp(email: String, password: String, displayName: String): Result<Unit> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        result.user?.updateProfile(
            UserProfileChangeRequest.Builder().setDisplayName(displayName).build()
        )?.await()
    }

    suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email, password).await()
        Unit
    }

    suspend fun signInWithGoogle(idToken: String): Result<Boolean> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = auth.signInWithCredential(credential).await()
        result.additionalUserInfo?.isNewUser == true
    }

    suspend fun linkGoogleCredential(idToken: String): Result<Unit> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.currentUser?.linkWithCredential(credential)?.await()
        Unit
    }

    suspend fun updateDisplayName(newName: String): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw IllegalStateException("No user signed in")
        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(newName)
            .build()
        user.updateProfile(profileUpdates).await()
    }.map { }.onFailure { e ->
        Log.e("AuthRepository", "Failed to update display name", e)
    }

    suspend fun reauthenticate(password: String): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw IllegalStateException("No user signed in")
        val email = user.email ?: throw IllegalStateException("No email found")
        val credential = EmailAuthProvider.getCredential(email, password)
        user.reauthenticate(credential).await()
    }.map { }.onFailure { e ->
        Log.d("AuthRepository", "Reauthentication failed: ${e.message}")
    }

    /** Re-authenticates a Google-only account before sensitive actions such as deletion. */
    suspend fun reauthenticateWithGoogle(idToken: String): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw IllegalStateException("No user signed in")
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        user.reauthenticate(credential).await()
    }.map { }.onFailure { e ->
        Log.d("AuthRepository", "Google reauthentication failed: ${e.message}")
    }

    suspend fun updatePassword(newPassword: String): Result<Unit> = runCatching {
        val user = auth.currentUser ?: throw IllegalStateException("No user signed in")
        user.updatePassword(newPassword).await()
    }.map { }.onFailure { e ->
        Log.e("AuthRepository", "Failed to update password", e)
    }

    suspend fun sendPasswordResetEmail(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email).await()
    }.map { }.onFailure { e ->
        Log.e("AuthRepository", "Failed to send password reset email", e)
    }

    suspend fun deleteUser(): Result<Unit> = runCatching {
        auth.currentUser?.delete()?.await()
    }.map { }.onFailure { e ->
        Log.e("AuthRepository", "Failed to delete Firebase Auth user", e)
    }

    fun signOut() {
        auth.signOut()
    }
}
