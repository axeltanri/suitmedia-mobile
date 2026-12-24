package com.example.suitmedia_mobiledevelopment

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etPalindrome: EditText
    private lateinit var btnCheck: Button
    private lateinit var btnNext: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etName = findViewById(R.id.etName)
        etPalindrome = findViewById(R.id.etPalindrome)
        btnCheck = findViewById(R.id.btnCheck)
        btnNext = findViewById(R.id.btnNext)

        btnCheck.setOnClickListener {
            val name = etName.text.toString().trim()
            val candidate = etPalindrome.text.toString().trim()

            if (candidate.isEmpty()) {
                etPalindrome.error = "Enter text to check"
                return@setOnClickListener
            }

            val prefix = if (name.isNotEmpty()) "$name: " else ""
            val message = if (isPalindrome(candidate)) {
                "$prefix\"$candidate\" is a palindrome"
            } else {
                "$prefix\"$candidate\" is not a palindrome"
            }
            AlertDialog.Builder(this)
                .setTitle("Palindrome Check")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show()
        }

        btnNext.setOnClickListener {
            val name = etName.text.toString().trim()

            if (name.isEmpty()) {
                etName.error = "Name is required"
                return@setOnClickListener
            }

            val intent = Intent(this, SecondActivity::class.java).apply {
                putExtra("extra_name", name)
            }
            startActivity(intent)
        }
    }

    private fun isPalindrome(input: String): Boolean {
        val cleanedString = input.filter { it.isLetterOrDigit() }.lowercase()
        if (cleanedString.isEmpty()) return false
        return cleanedString == cleanedString.reversed()
    }
}
