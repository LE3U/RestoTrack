package com.example.restotrack.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.Observer
import com.example.restotrack.R
import com.example.restotrack.Repository.UserRepository
import com.example.restotrack.data.Data.Database

class LogInActivity : ComponentActivity() {

    lateinit var usernameInput: EditText
    lateinit var passwordInput: EditText
    lateinit var loginBtn: Button
    lateinit var signupRedirectBtn: Button
    lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.login_page_layout)

        val database = Database.getDatabase(this)
        userRepository = UserRepository(database.userDao())

        usernameInput = findViewById(R.id.username_input)
        passwordInput = findViewById(R.id.password_input)
        loginBtn = findViewById(R.id.login_btn)
        signupRedirectBtn = findViewById(R.id.signup_redirect_btn)

        loginBtn.setOnClickListener {
            val username = usernameInput.text.toString()
            val password = passwordInput.text.toString()

            if (username.isNotEmpty() && password.isNotEmpty()) {
                userRepository.login(username, password).observe(this, Observer { user ->
                    if (user != null) {
                        val intent = Intent(this, DashboardActivity::class.java).apply {
                            putExtra("USER_NAME", user.name)
                            putExtra("USER_STATUS", user.status)
                        }
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show()
                    }
                })
            } else {
                Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show()
            }
        }

        signupRedirectBtn.setOnClickListener {
            val intent = Intent(this, SignupActivity::class.java)
            startActivity(intent)
        }
    }
}
