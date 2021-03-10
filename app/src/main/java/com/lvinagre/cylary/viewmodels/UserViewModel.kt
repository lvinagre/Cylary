package com.lvinagre.cylary.viewmodels

import android.util.Patterns
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.lvinagre.cylary.models.User
import com.lvinagre.cylary.services.AuthService
import com.lvinagre.cylary.services.DatabaseService
import com.lvinagre.cylary.utils.Preferences
import java.util.*

class UserViewModel : ViewModel() {

    var user: MutableLiveData<User>
    var isSignedIn: MutableLiveData<Boolean>
    var renewCompleted: MutableLiveData<Boolean>
    var signInProgress: MutableLiveData<Boolean>
    var userMessage: MutableLiveData<String>

    init {
        user = MutableLiveData<User>().apply { this.value = User() }
        isSignedIn = MutableLiveData<Boolean>()
        renewCompleted = MutableLiveData<Boolean>().apply { this.value = false }
        signInProgress = MutableLiveData<Boolean>().apply { this.value = true }
        userMessage = MutableLiveData<String>()
    }

    fun authWithUserPassword(email: String, password: String) {
        signInProgress.value = true
        userMessage.value = null

        AuthService.authWithEmailPassword(email, password)
            .addOnSuccessListener {
                DatabaseService.getUser(AuthService.getUserId())
                    .addOnSuccessListener {
                        user.value = it.toObject(User::class.java)
                        isSignedIn.value = true
                        signInProgress.postValue(false)
                    }
                    .addOnFailureListener {
                        userMessage.value = it.localizedMessage
                        userMessage.postValue(null)
                        userSignOut()
                    }
            }
            .addOnFailureListener {
                userMessage.value = it.localizedMessage
                userMessage.postValue(null)
                signInProgress.postValue(false)
            }
    }

    fun createWithUserPassword(email: String, password: String) {
        userMessage.value = null

        AuthService.createWithEmailPassword(email, password)
            .addOnSuccessListener {
                DatabaseService.setUserExpire(AuthService.getUserId(), Preferences.EPOCH)
                    .addOnCompleteListener {
                        signInProgress.value = true
                        isUserSignedIn()
                    }
                    .addOnFailureListener {
                        userMessage.value = it.localizedMessage
                        userMessage.postValue(null)
                    }
            }
            .addOnFailureListener {
                userMessage.value = it.localizedMessage
                userMessage.postValue(null)
            }
    }

    fun getUserEmail(): String = AuthService.getUserEmail()

    fun isUserExpired(): Boolean =
        user.value!!.expireDate < "${Calendar.getInstance().get(Calendar.YEAR)}${String.format(
            "%02d",
            Calendar.getInstance().get(Calendar.MONTH) + 1
        )}".toInt()

    fun isUserSignedIn() {
        if (AuthService.isUserSignedIn()) {
            DatabaseService.getUser(AuthService.getUserId())
                .addOnSuccessListener {
                    user.value = it.toObject(User::class.java)
                    isSignedIn.postValue(true)
                    signInProgress.postValue(false)
                }
                .addOnFailureListener {
                    userMessage.value = it.localizedMessage
                    userMessage.postValue(null)
                    userSignOut()
                }
        } else {
            signInProgress.value = false
        }
    }

    fun loginValid(email: String, password: String): Boolean =
        validEmail(email) && validPassword(password)

    fun renewUserExpire() {
        val newExpire = "${Calendar.getInstance().get(Calendar.YEAR)}${String.format(
            "%02d",
            Calendar.getInstance().get(Calendar.MONTH) + 2
        )}".toInt()

        DatabaseService.setUserExpire(AuthService.getUserId(), newExpire)
            .addOnCompleteListener {
                user.value!!.expireDate = newExpire
                renewCompleted.value = true
                renewCompleted.postValue(false)
            }
            .addOnFailureListener {
                userMessage.value = it.localizedMessage
                userMessage.postValue(null)
            }
    }

    fun updateUserEmail(email: String) =
        AuthService.updateUserEmail(email)
            .addOnSuccessListener {
                userMessage.value = Preferences.USER_EMAIL_CHANGED
                userMessage.value = null
                userSignOut()
            }
            .addOnFailureListener {
                userMessage.value = it.localizedMessage
                userMessage.value = null
            }

    fun userPasswordReset(email: String) =
        AuthService.userResetPassword(email)
            .addOnSuccessListener {
                userMessage.value = Preferences.PASSWORD_RESET_EMAIL
                userMessage.value = null
                userSignOut()
            }
            .addOnFailureListener {
                userMessage.value = it.localizedMessage
                userMessage.value = null
            }

    fun userSignOut() {
        AuthService.userSignOut()
        isSignedIn.value = false
        signInProgress.value = false
    }

    fun validEmail(email: String): Boolean =
        email.isNotEmpty() && email.matches(Patterns.EMAIL_ADDRESS.toRegex())

    private fun validPassword(password: String): Boolean = password.isNotEmpty()
}