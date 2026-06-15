package com.example.budgetapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.budgetapp.R.id.bottom_navigation
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    // Store user
    private var savedEmail: String = ""
    private var savedPassword: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Buttons
        val signupButton = findViewById<Button>(R.id.sg_button)
        val loginButton = findViewById<Button>(R.id.login_button)

        // Layouts
        val loginPage = findViewById<View>(R.id.login_window)
        val signupPage = findViewById<View>(R.id.signup_window)

        //Navigation UI
        val navHost = findViewById<View>(R.id.nav_host_fragment)
        val bottomNav = findViewById<View>(/* id = */ bottom_navigation)

        // Toggle buttons
        val toLoginButton = findViewById<View>(R.id.to_login_button)
        val toSignupButton = findViewById<View>(R.id.to_signup_button)

        // Initial state: Show Signup first
        signupPage.visibility = View.VISIBLE
        loginPage.visibility = View.GONE
        navHost.visibility = View.GONE
        bottomNav.visibility = View.GONE

        //TOGGLE LOGIC
        toLoginButton.setOnClickListener {
            signupPage.visibility = View.GONE
            loginPage.visibility = View.VISIBLE
        }

        toSignupButton.setOnClickListener {
            loginPage.visibility = View.GONE
            signupPage.visibility = View.VISIBLE
        }

        //Signup inputs
        val signEmail = findViewById<EditText>(R.id.sg_email_input)
        val signPassword = findViewById<EditText>(R.id.sg_password_input)
        val signName = findViewById<EditText>(R.id.sg_name_input)
        val signSurname = findViewById<EditText>(R.id.sg_surname_input)

        // Login inputs
        val loginEmail = findViewById<EditText>(R.id.login_email_input)
        val loginPassword = findViewById<EditText>(R.id.login_password_input)

        //SIGN UP page logic
        signupButton.setOnClickListener {

            val email = signEmail.text.toString().trim()
            val password = signPassword.text.toString().trim()
            val name = signName.text.toString().trim()
            val surname = signSurname.text.toString().trim()

            //error handling
            when {
                email.isEmpty() || password.isEmpty() || name.isEmpty() || surname.isEmpty() ->
                    showDialog("Error", "Please fill in all fields")

                !email.contains("@") ->
                    showDialog("Error", "Invalid email format")

                password.length < 6 ->
                    showDialog("Error", "Password must be at least 6 characters")

                else -> {
                    // Save user data
                    savedEmail = email
                    savedPassword = password

                    showDialog("Success", "Signup successful")

                    // Clear fields
                    signEmail.text.clear()
                    signPassword.text.clear()
                    signName.text.clear()
                    signSurname.text.clear()

                    signupPage.visibility = View.GONE
                    loginPage.visibility = View.VISIBLE
                }
            }
        }

        //LOGIN LOGIC
        loginButton.setOnClickListener {

            val email = loginEmail.text.toString().trim()
            val password = loginPassword.text.toString().trim()

            when {
                email.isEmpty() || password.isEmpty() ->
                    showDialog("Error", "Please fill in all fields")

                email != savedEmail ->
                    showDialog("Error", "Email not registered")

                password != savedPassword ->
                    showDialog("Error", "Incorrect password")

                else -> {
                    showDialog("Success", "Login successful")

                    // Clear fields
                    loginEmail.text.clear()
                    loginPassword.text.clear()

                    // Hide auth screens
                    loginPage.visibility = View.GONE

                    // Show app
                    navHost.visibility = View.VISIBLE
                    bottomNav.visibility = View.VISIBLE
                }
            }
        }

        // NAVIGATION SETUP
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment

        val navController = navHostFragment.navController

        val bottomNavigationView = findViewById<BottomNavigationView>(/* id = */ bottom_navigation)
        bottomNavigationView.setupWithNavController(navController)
    }

    // Reusable dialog function
    private fun showDialog(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}