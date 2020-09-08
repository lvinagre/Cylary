package com.cnvbv.cylary

import android.app.AlertDialog
import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.cnvbv.cylary.databinding.FragmentProfileBinding
import com.cnvbv.cylary.services.AuthService
import com.cnvbv.cylary.viewmodels.UserViewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.android.synthetic.main.dialog_email_change.view.*

class ProfileFragment : Fragment() {

    private val userViewModel: UserViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding = FragmentProfileBinding
            .inflate(inflater, container, false)
            .apply {
                lifecycleOwner = viewLifecycleOwner
                viewModel = userViewModel

                profileChangeEmail.setOnClickListener {
                    val dialog = AlertDialog.Builder(context).create()
                    dialog
                        .setView(inflater.inflate(R.layout.dialog_email_change, null).apply {
                            dialog_email_current_email.setText(userViewModel.getUserEmail())

                            dialog_email_new_email.doOnTextChanged { email, _, _, _ ->
                                dialog_email_confirm.isEnabled =
                                    userViewModel.validEmail(email.toString())
                            }

                            dialog_email_cancel.setOnClickListener {
                                dialog.cancel()
                            }

                            dialog_email_confirm.setOnClickListener {
                                userViewModel.updateUserEmail(dialog_email_new_email.text.toString())
                                dialog.dismiss()
                            }
                        })
                    dialog.show()
                }

                profilePasswordReset.setOnClickListener {
                    userViewModel.userPasswordReset(userViewModel.getUserEmail())
                }

                profileLogout.setOnClickListener {
                    userViewModel.userSignOut()
                }

                userViewModel.isSignedIn.observe(viewLifecycleOwner, Observer {
                    if (!it)
                        findNavController().navigate(
                            R.id.loginFragment,
                            savedInstanceState,
                            NavOptions.Builder().setPopUpTo(R.id.tabFragment, true).build()
                        )
                })

                userViewModel.userMessage.observe(viewLifecycleOwner, Observer {
                    if (!it.isNullOrEmpty())
                        when (it) {
                            AuthService.PASSWORD_RESET_EMAIL -> {
                                Snackbar.make(
                                    requireView(),
                                    getString(R.string.password_reset_email),
                                    Snackbar.LENGTH_LONG
                                ).show()
                            }
                            AuthService.USER_EMAIL_CHANGED -> {
                                Snackbar.make(
                                    requireView(),
                                    getString(R.string.user_email_changed),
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
            }
        return binding.root
    }
}