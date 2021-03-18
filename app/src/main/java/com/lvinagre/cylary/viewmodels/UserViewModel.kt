package com.lvinagre.cylary.viewmodels

import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.lvinagre.cylary.models.User
import com.lvinagre.cylary.services.AuthService
import com.lvinagre.cylary.services.DatabaseService
import com.lvinagre.cylary.utils.Preferences
import java.util.*

class UserViewModel : ViewModel() {

    private val _user = MutableLiveData<User>()
    val user: LiveData<User>
        get() = _user

    private val _isSignedIn = MutableLiveData<Boolean>()
    val isSignedIn: LiveData<Boolean>
        get() = _isSignedIn

    private val _renewCompleted = MutableLiveData<Boolean>()
    val renewCompleted: LiveData<Boolean>
        get() = _renewCompleted

    private val _signInProgress = MutableLiveData<Boolean>()
    val signInProgress: LiveData<Boolean>
        get() = _signInProgress

    private val _userMessage = MutableLiveData<String>()
    val userMessage: LiveData<String>
        get() = _userMessage

    init {
        _user.value = User()
        _isSignedIn.value = false
        _renewCompleted.value = false
        _signInProgress.value = true
    }

    fun authWithUserPassword(email: String, password: String) {
        _signInProgress.value = true
        _userMessage.value = null

        AuthService.authWithEmailPassword(email, password)
            .addOnSuccessListener {
                DatabaseService.getUser(AuthService.getUserId())
                    .addOnSuccessListener {
                        _user.value = it.toObject(User::class.java)
                        _isSignedIn.value = true
                        _signInProgress.postValue(false)
                    }
                    .addOnFailureListener {
                        _userMessage.value = it.localizedMessage
                        _userMessage.postValue(null)
                        userSignOut()
                    }
            }
            .addOnFailureListener {
                _userMessage.value = it.localizedMessage
                _userMessage.postValue(null)
                _signInProgress.postValue(false)
            }
    }

    fun createWithUserPassword(email: String, password: String) {
        _signInProgress.value = true
        _userMessage.value = null

        AuthService.createWithEmailPassword(email, password)
            .addOnSuccessListener {
                DatabaseService.setUserExpire(AuthService.getUserId(), Preferences.EPOCH)
                    .addOnCompleteListener {
                        isUserSignedIn()
                    }
                    .addOnFailureListener {
                        _userMessage.value = it.localizedMessage
                        _userMessage.postValue(null)
                    }
            }
            .addOnFailureListener {
                _userMessage.value = it.localizedMessage
                _userMessage.postValue(null)
                _signInProgress.postValue(false)
            }
    }

    fun getUserEmail(): String = AuthService.getUserEmail()

    fun isUserExpired(): Boolean =
        _user.value!!.expireDate < "${Calendar.getInstance().get(Calendar.YEAR)}${
            String.format(
                "%02d",
                Calendar.getInstance().get(Calendar.MONTH).plus(1)
            )
        }".toInt()

    fun isUserSignedIn() {
        if (AuthService.isUserSignedIn()) {
            DatabaseService.getUser(AuthService.getUserId())
                .addOnSuccessListener {
                    if (it.exists()) {
                        _user.value = it.toObject(User::class.java)
                        _isSignedIn.postValue(true)
                        _signInProgress.postValue(false)
                        //TODO: This should be removed when payments are to be enabled
                        renewUserExpire()
                    } else {
                        userSignOut()
                    }
                }
                .addOnFailureListener {
                    _userMessage.value = it.localizedMessage
                    _userMessage.postValue(null)
                    userSignOut()
                }
        } else {
            _signInProgress.value = false
        }
    }

    fun loginValid(email: String, password: String): Boolean =
        validEmail(email) && validPassword(password)

    fun renewUserExpire() {
        val newExpire = "${Calendar.getInstance().get(Calendar.YEAR)}${
            String.format(
                "%02d",
                Calendar.getInstance().get(Calendar.MONTH) + 2
            )
        }".toInt()

        DatabaseService.setUserExpire(AuthService.getUserId(), newExpire)
            .addOnCompleteListener {
                _user.value!!.expireDate = newExpire
                _renewCompleted.value = true
                _renewCompleted.postValue(false)
            }
            .addOnFailureListener {
                _userMessage.value = it.localizedMessage
                _userMessage.postValue(null)
            }
    }

    fun updateUserEmail(email: String) =
        AuthService.updateUserEmail(email)
            .addOnSuccessListener {
                _userMessage.value = Preferences.USER_EMAIL_CHANGED
                _userMessage.value = null
                userSignOut()
            }
            .addOnFailureListener {
                _userMessage.value = it.localizedMessage
                _userMessage.value = null
            }

    fun userPasswordReset(email: String) =
        AuthService.userResetPassword(email)
            .addOnSuccessListener {
                _userMessage.value = Preferences.PASSWORD_RESET_EMAIL
                _userMessage.value = null
                userSignOut()
            }
            .addOnFailureListener {
                _userMessage.value = it.localizedMessage
                _userMessage.value = null
            }

    fun userSignOut() {
        AuthService.userSignOut()
        _isSignedIn.value = false
        _signInProgress.value = false
    }

    fun validEmail(email: String): Boolean =
        email.isNotEmpty() && email.matches(Patterns.EMAIL_ADDRESS.toRegex())

    private fun validPassword(password: String): Boolean = password.isNotEmpty()
}