package com.example.suitmedia_mobiledevelopment

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton

class SecondActivity : AppCompatActivity() {
    private lateinit var tvSelectedUserName: TextView
    private val pickUserLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val selectedName = result.data
                    ?.getStringExtra(ThirdActivity.EXTRA_SELECTED_USER_NAME)
                if (!selectedName.isNullOrBlank()) {
                    tvSelectedUserName.text = selectedName
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_second)

        val topAppBar = findViewById<MaterialToolbar>(R.id.topAppBar)
        val tvUsername = findViewById<TextView>(R.id.tvUserName)
        tvSelectedUserName = findViewById(R.id.tvSelectedUserName)

        topAppBar.setNavigationOnClickListener { finish() }

        val username = intent.getStringExtra("extra_name").orEmpty()
        if (username.isNotEmpty()) {
            tvUsername.text = username
        }

        val btnChooseUser = findViewById<MaterialButton>(R.id.btnChooseUser)
        btnChooseUser.setOnClickListener {
            pickUserLauncher.launch(Intent(this, ThirdActivity::class.java))
        }
    }
}