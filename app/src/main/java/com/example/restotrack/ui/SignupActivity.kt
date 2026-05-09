package com.example.restotrack.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.example.restotrack.R
import com.example.restotrack.Repository.UserRepository
import com.example.restotrack.data.Data.Database
import com.example.restotrack.data.Data.User
import kotlinx.coroutines.launch

class SignupActivity : ComponentActivity() {

    lateinit var usernameInput: EditText
    lateinit var passwordInput: EditText
    lateinit var isOwnerCheckbox: CheckBox
    lateinit var signupBtn: Button
    lateinit var backBtn: Button
    lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.signup_page_layout)

        val database = Database.getDatabase(this)
        userRepository = UserRepository(database.userDao())

        usernameInput = findViewById(R.id.signup_username)
        passwordInput = findViewById(R.id.signup_password)
        isOwnerCheckbox = findViewById(R.id.signup_is_owner)
        signupBtn = findViewById(R.id.signup_btn)
        backBtn = findViewById(R.id.back_to_login_btn)

        userRepository.ownerExist("owner").observe(this) { owner ->
            if (owner != null) {
                isOwnerCheckbox.visibility = View.GONE
                isOwnerCheckbox.isChecked = false
            } else {
                isOwnerCheckbox.visibility = View.VISIBLE
            }
        }

        signupBtn.setOnClickListener {
            val username = usernameInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()
            val status = if (isOwnerCheckbox.isChecked) "owner" else "employee"

            if (username.isNotEmpty() && password.isNotEmpty()) {
                lifecycleScope.launch {
                    val existingUser = userRepository.getUserByName(username)
                    if (existingUser != null) {
                        Toast.makeText(this@SignupActivity, "Username already exists", Toast.LENGTH_SHORT).show()
                    } else {
                        val newUser = User(name = username, password = password, status = status)
                        userRepository.insertUser(newUser)
                        Toast.makeText(this@SignupActivity, "Account created successfully as $status", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        backBtn.setOnClickListener {
            finish()
        }
    }
}
