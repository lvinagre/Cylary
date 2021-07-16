package com.lvinagre.cylary

import android.app.AlertDialog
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
import com.google.android.material.snackbar.Snackbar
import com.lvinagre.cylary.databinding.DialogEmailChangeBinding
import com.lvinagre.cylary.databinding.FragmentProfileBinding
import com.lvinagre.cylary.utils.Preferences
import com.lvinagre.cylary.viewmodels.UserViewModel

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

                // Update user bookmarks counting
                userViewModel.isUserSignedIn()

                profileChangeEmail.setOnClickListener {
                    var db = DialogEmailChangeBinding.inflate(LayoutInflater.from(context))
                    val dialog = AlertDialog.Builder(context).create()
                    dialog
                        .setView(db.root).apply {
                            db.dialogEmailCurrentEmail.setText(userViewModel.getUserEmail())

                            db.dialogEmailNewEmail.doOnTextChanged { email, _, _, _ ->
                                db.dialogEmailConfirm.isEnabled =
                                    userViewModel.validEmail(email.toString())
                            }

                            db.dialogEmailCancel.setOnClickListener {
                                dialog.cancel()
                            }

                            db.dialogEmailConfirm.setOnClickListener {
                                userViewModel.updateUserEmail(db.dialogEmailNewEmail.text.toString())
                                dialog.dismiss()
                            }
                        }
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
                            Preferences.PASSWORD_RESET_EMAIL -> {
                                Snackbar.make(
                                    requireView(),
                                    getString(R.string.password_reset_email),
                                    Snackbar.LENGTH_LONG
                                ).show()
                            }
                            Preferences.USER_EMAIL_CHANGED -> {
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