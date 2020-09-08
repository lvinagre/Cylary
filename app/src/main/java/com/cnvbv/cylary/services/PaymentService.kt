package com.cnvbv.cylary.services

import android.content.Context
import android.content.Intent
import com.cnvbv.cylary.R
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.paypal.android.sdk.payments.PayPalConfiguration
import com.paypal.android.sdk.payments.PayPalPayment
import com.paypal.android.sdk.payments.PayPalService
import com.paypal.android.sdk.payments.PaymentActivity

/*
 * Object to process payments with PayPal
 */
object PaymentService {

    const val FEE_VALUE: Int = 20
    private const val FEE_CURRENCY: String = "BRL"

    private val paypalConfig: PayPalConfiguration = PayPalConfiguration()
        .environment(PayPalConfiguration.ENVIRONMENT_SANDBOX)
        .clientId("AeYj7nPWaMT4s1uOlJhwoD6SZ7T2GG0GHGFAFdeT3tj1jNQvUMWy7ZE_jmRkha2MSR20x0krKBQwic5F")

    fun getPaypalServiceIntent(context: Context): Intent {
        val intent = Intent(context, PayPalService::class.java)
        intent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, paypalConfig)

        return intent
    }

    fun getPaymentIntent(itemDescription: String, context: Context): Intent {
        val paypalPayment = PayPalPayment(
            FEE_VALUE.toBigDecimal(),
            FEE_CURRENCY,
            itemDescription,
            PayPalPayment.PAYMENT_INTENT_SALE
        )

        val intent = Intent(context, PaymentActivity::class.java)
        intent.putExtra(PayPalService.EXTRA_PAYPAL_CONFIGURATION, paypalConfig)
        intent.putExtra(PaymentActivity.EXTRA_PAYMENT, paypalPayment)

        return intent
    }
}
