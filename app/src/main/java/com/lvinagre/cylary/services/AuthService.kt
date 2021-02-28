package com.lvinagre.cylary.services

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth

/*
 * Object to authenticate with Firebase
 */
object AuthService {

    const val PASSWORD_RESET_EMAIL: String = "PASSWORD_RESET_EMAIL"
    const val USER_EMAIL_CHANGED: String = "USER_EMAIL_CHANGED"

    fun authWithEmailPassword(username: String, password: String): Task<AuthResult> =
        FirebaseAuth.getInstance().signInWithEmailAndPassword(username, password)

    fun createWithEmailPassword(username: String, password: String): Task<AuthResult> =
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(username, password)

    fun getUserEmail(): String =
        FirebaseAuth.getInstance().currentUser?.email ?: ""

    fun getUserId(): String =
        FirebaseAuth.getInstance().currentUser?.uid ?: ""

    fun isUserSignedIn(): Boolean =
        FirebaseAuth.getInstance().currentUser != null

    fun updateUserEmail(email: String): Task<Void> =
        FirebaseAuth.getInstance().currentUser!!.updateEmail(email)

    fun userResetPassword(email: String): Task<Void> =
        FirebaseAuth.getInstance().sendPasswordResetEmail(email)

    fun userSignOut() =
        FirebaseAuth.getInstance().signOut()
}
