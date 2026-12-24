package com.pinder.app

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.facebook.login.LoginManager
import com.pinder.app.util.PaintText
import com.pinder.app.utils.BuildVariantsHelper
import com.pinder.app.viewmodels.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class RegistrationActivity : AppCompatActivity() {
    @Inject
    lateinit var authViewModel: AuthViewModel
    private var logoTextView: TextView? = null;
    private var registerType: String? = null
    private var fragment: Fragment? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)
        registerType = intent.getStringExtra("register_type")
        logoTextView = findViewById(R.id.logo_text_view)
        PaintText.paintLogo(logoTextView, "Pinder")
        handleBackArrow()
        onBackPressedDispatcher.addCallback(this) {
            // The account exists already, but without a profile
            if (registerType == "external" || registerType == "phone") {
                cancelRegistration()
            }
            finish()
        }
        when (registerType) {
            "email" -> {
                fragment = RegistrationFragment.newInstance(true)
            }
            "phone", "external" -> {
                fragment = RegistrationFragment.newInstance(false)
            }
        }
        if (fragment == null) {
            cancelRegistration()
        } else {
            supportFragmentManager
                    .beginTransaction()
                    .replace(R.id.register_frame, fragment!!)
                    .commit()
        }
    }

    fun handleBackArrow() {
        var backArrowImage: ImageView = findViewById(R.id.back_arrow)
        BuildVariantsHelper.disableButton(backArrowImage)
        backArrowImage.setOnClickListener {
            val i = Intent(this, StartActivity::class.java)
            startActivity(i)
        }
    }

    private fun cancelRegistration() {
        authViewModel.cancelRegistration()
        LoginManager.getInstance().logOut()
    }
}
