package com.example.healthbee

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.healthbee.databinding.ActivityHomeBinding

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set a listener on our button
        binding.buttonGetStarted.setOnClickListener {
            // Create an intent to launch MainActivity
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)

            // Finish this activity so the user can't go back to it
            finish()
        }
    }
}