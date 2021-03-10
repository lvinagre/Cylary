package com.lvinagre.cylary

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.lvinagre.cylary.databinding.FragmentLoginBinding
import com.lvinagre.cylary.services.AuthService
import com.lvinagre.cylary.utils.Preferences
import com.lvinagre.cylary.viewmodels.UserViewModel

class LoginFragment : Fragment() {

    private val userViewModel: UserViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding = FragmentLoginBinding
            .inflate(inflater, container, false)
            .apply {
                lifecycleOwner = viewLifecycleOwner
                viewModel = userViewModel

                loginLogin.setOnClickListener {
                    userViewModel.authWithUserPassword(
                        loginUsername.text.toString(),
                        loginPassword.text.toString()
                    )
                }

                loginPasswordForgot.setOnClickListener {
                    userViewModel.userPasswordReset(loginUsername.text.toString())
                }

                loginSignUp.setOnClickListener {
                    if (userViewModel.loginValid(
                            loginUsername.text.toString(),
                            loginPassword.text.toString()
                        )
                    ) {
                        userViewModel.createWithUserPassword(
                            loginUsername.text.toString(),
                            loginPassword.text.toString()
                        )
                    } else {
                        Snackbar.make(
                            requireView(),
                            getString(R.string.signUp_needInfo),
                            Snackbar.LENGTH_SHORT
                        ).show()
                    }
                }

                userViewModel.isSignedIn.observe(viewLifecycleOwner, Observer {
                    if (it) {
                        // TODO: This block should take place when payments are to be enabled
                        /*
                        if (!userViewModel.isUserExpired()) {
                            if (findNavController().previousBackStackEntry == null) {
                                findNavController()
                                    .navigate(LoginFragmentDirections.actionLoginFragmentToTabFragment())
                            } else {
                                findNavController().popBackStack()
                            }
                        } else {
                            findNavController()
                                .navigate(LoginFragmentDirections.actionLoginFragmentToPaymentFragment())
                        }
                         */
                        if (findNavController().previousBackStackEntry == null) {
                            findNavController()
                                .navigate(LoginFragmentDirections.actionLoginFragmentToTabFragment())
                        } else {
                            findNavController().popBackStack()
                        }
                    }
                })

                userViewModel.userMessage.observe(viewLifecycleOwner, Observer {
                    if (!it.isNullOrEmpty())
                        when (it) {
                            Preferences.PASSWORD_RESET_EMAIL -> {
                                Snackbar.make(
                                    requireView(),
                                    getString(R.string.password_reset_email),
                                    Snackbar.LENGTH_LONG
                                ).show()
                            }
                            else -> {
                                Snackbar.make(
                                    requireView(),
                                    it,
                                    Snackbar.LENGTH_LONG
                                ).show()
                            }
                        }
                })

                loginUsername.doOnTextChanged { _email, _, _, _ ->
                    loginLogin.isEnabled =
                        userViewModel.loginValid(
                            _email.toString(),
                            loginPassword.text.toString()
                        )
                    loginPasswordForgot.isEnabled = userViewModel.validEmail(_email.toString())
                }

                loginPassword.doOnTextChanged { _password, _, _, _ ->
                    loginLogin.isEnabled =
                        userViewModel.loginValid(
                            loginUsername.text.toString(),
                            _password.toString()
                        )
                }

                userViewModel.isUserSignedIn()
            }
        return binding.root
    }
}