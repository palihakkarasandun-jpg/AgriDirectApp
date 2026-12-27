package com.nibm.agridirectapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private var selectedRole = "Buyer"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        val cardBuyer = findViewById<LinearLayout>(R.id.cardRoleBuyer)
        val cardFarmer = findViewById<LinearLayout>(R.id.cardRoleFarmer)
        val tvBuyerTitle = findViewById<TextView>(R.id.tvRoleBuyerTitle)
        val tvFarmerTitle = findViewById<TextView>(R.id.tvRoleFarmerTitle)

        val etName = findViewById<TextInputEditText>(R.id.etRegName)
        val etPhone = findViewById<TextInputEditText>(R.id.etRegPhone)
        val etEmail = findViewById<TextInputEditText>(R.id.etRegEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etRegPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val pbRegister = findViewById<ProgressBar>(R.id.pbRegister)
        val tvGoToLogin = findViewById<TextView>(R.id.tvGoToLogin)

        // Buyer / Farmer card click කළාම highlight මාරු වෙන function එක
        fun selectRole(role: String) {
            selectedRole = role
            if (role == "Buyer") {
                cardBuyer.setBackgroundResource(R.drawable.bg_role_selected)
                cardFarmer.setBackgroundResource(R.drawable.bg_role_unselected)
                tvBuyerTitle.setTextColor(ContextCompat.getColor(this, R.color.emerald_neon))
                tvFarmerTitle.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            } else {
                cardFarmer.setBackgroundResource(R.drawable.bg_role_selected)
                cardBuyer.setBackgroundResource(R.drawable.bg_role_unselected)
                tvFarmerTitle.setTextColor(ContextCompat.getColor(this, R.color.emerald_neon))
                tvBuyerTitle.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            }
        }

        cardBuyer.setOnClickListener { selectRole("Buyer") }
        cardFarmer.setOnClickListener { selectRole("Farmer") }

        btnRegister.setOnClickListener {
            val name = etName.text?.toString()?.trim().orEmpty()
            val phone = etPhone.text?.toString()?.trim().orEmpty()
            val email = etEmail.text?.toString()?.trim().orEmpty()
            val password = etPassword.text?.toString()?.trim().orEmpty()

            if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || password.length < 6) {
                Toast.makeText(
                    this,
                    "සියලුම කොටු පුරවන්න (Password අඩුම අකුරු 6ක් ඕනේ)",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            pbRegister.visibility = View.VISIBLE
            btnRegister.isEnabled = false

            auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener { result ->
                    val uid = result.user?.uid ?: return@addOnSuccessListener
                    val userMap = mapOf(
                        "uid" to uid,
                        "name" to name,
                        "phone" to phone,
                        "email" to email,
                        "role" to selectedRole
                    )

                    FirebaseDatabase.getInstance()
                        .getReference("users")
                        .child(uid)
                        .setValue(userMap)
                        .addOnSuccessListener {
                            pbRegister.visibility = View.GONE
                            btnRegister.isEnabled = true
                            Toast.makeText(this, "Account එක හැදුවා!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this, MainActivity::class.java))
                            finishAffinity()
                        }
                        .addOnFailureListener { e ->
                            pbRegister.visibility = View.GONE
                            btnRegister.isEnabled = true
                            Toast.makeText(this, "DB error: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                }
                .addOnFailureListener { e ->
                    pbRegister.visibility = View.GONE
                    btnRegister.isEnabled = true
                    Toast.makeText(this, "Registration failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }

        tvGoToLogin.setOnClickListener { finish() }
    }
}