package com.lvinagre.cylary

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.lvinagre.cylary.databinding.FragmentPaymentBinding
import com.lvinagre.cylary.services.PaymentService
import com.lvinagre.cylary.utils.Preferences
import com.lvinagre.cylary.viewmodels.UserViewModel
import com.paypal.android.sdk.payments.PayPalConfiguration
import com.paypal.android.sdk.payments.PaymentActivity
import com.paypal.android.sdk.payments.PaymentConfirmation


class PaymentFragment : Fragment() {

    private val userViewModel: UserViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activity?.startService(PaymentService.getPaypalServiceIntent(requireContext()))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding = FragmentPaymentBinding
            .inflate(inflater, container, false)
            .apply {
                lifecycleOwner = viewLifecycleOwner
                viewModel = userViewModel

                paymentRenew.setOnClickListener {
                    startActivityForResult(
                        PaymentService.getPaymentIntent(
                            getString(R.string.payment_item),
                            requireContext()
                        ), 0
                    )
                }

                paymentLogout.setOnClickListener {
                    userViewModel.userSignOut()
                }

                userViewModel.renewCompleted.observe(viewLifecycleOwner, Observer {
                    if (it) {
                        paymentMessage.text = getString(R.string.payment_successful)
                        findNavController().popBackStack()
                    }
                })

                userViewModel.isSignedIn.observe(viewLifecycleOwner, Observer {
                    if (!it)
                        findNavController().navigate(
                            R.id.loginFragment,
                            savedInstanceState,
                            NavOptions.Builder().setPopUpTo(R.id.paymentFragment, true).build()
                        )
                })

                userViewModel.userMessage.observe(viewLifecycleOwner, Observer {
                    if (!it.isNullOrEmpty())
                        Snackbar.make(
                            requireView(),
                            it,
                            Snackbar.LENGTH_LONG
                        ).show()
                })
            }
        return binding.root
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode == Activity.RESULT_OK) {
            val confirm: PaymentConfirmation? =
                data?.getParcelableExtra(PaymentActivity.EXTRA_RESULT_CONFIRMATION)
            if (confirm != null && confirm.environment == PayPalConfiguration.ENVIRONMENT_SANDBOX
                && confirm.payment.amountAsLocalizedString.reversed()
                    .substring(3, 3 + Preferences.FEE_VALUE.toString().length)
                    .reversed() == Preferences.FEE_VALUE.toString()
            ) {
                userViewModel.renewUserExpire()
            } else {
                Snackbar.make(
                    requireView(),
                    getString(R.string.payment_error),
                    Snackbar.LENGTH_LONG
                ).show()
            }
        } else {
            Snackbar.make(
                requireView(),
                getString(R.string.payment_error),
                Snackbar.LENGTH_LONG
            ).show()
        }
    }

    override fun onDestroy() {
        activity?.stopService(PaymentService.getPaypalServiceIntent(requireContext()))
        super.onDestroy()
    }
}