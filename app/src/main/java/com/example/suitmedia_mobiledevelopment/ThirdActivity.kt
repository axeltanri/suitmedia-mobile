package com.example.suitmedia_mobiledevelopment

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.suitmedia_mobiledevelopment.model.UserAdapter
import com.example.suitmedia_mobiledevelopment.remote.ApiClient
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.launch

class ThirdActivity : AppCompatActivity() {

    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var rvUsers: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var progressBottom: ProgressBar

    private val adapter = UserAdapter { selectedUser ->
        val resultIntent = Intent().apply {
            putExtra(EXTRA_SELECTED_USER_NAME, selectedUser.fullName)
        }
        setResult(RESULT_OK, resultIntent)
        finish()
    }

    private var currentPage = 1
    private var totalPages = 1
    private var isLoading = false
    private val perPage = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_third)

        val topAppBar = findViewById<MaterialToolbar>(R.id.topAppBar)
        topAppBar.setNavigationOnClickListener { finish() }

        swipeRefresh = findViewById(R.id.swipeRefresh)
        rvUsers = findViewById(R.id.rvUsers)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        progressBottom = findViewById(R.id.progressBottom)

        val layoutManager = LinearLayoutManager(this)
        rvUsers.layoutManager = layoutManager
        rvUsers.adapter = adapter

        swipeRefresh.setOnRefreshListener {
            loadUsers(page = 1, isRefresh = true)
        }

        rvUsers.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (dy <= 0 || isLoading) return

                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                val reachedBottom =
                    firstVisibleItemPosition + visibleItemCount >= totalItemCount - 1
                if (reachedBottom && currentPage < totalPages) {
                    loadUsers(page = currentPage + 1, isRefresh = false)
                }
            }
        })

        loadUsers(page = 1, isRefresh = true)
    }

    private fun loadUsers(page: Int, isRefresh: Boolean) {
        if (isLoading) return
        isLoading = true

        if (isRefresh) {
            swipeRefresh.isRefreshing = true
        } else {
            progressBottom.visibility = View.VISIBLE
        }

        lifecycleScope.launch {
            try {
                val response = ApiClient.reqresApi.getUsers(
                    apiKey = API_KEY,
                    page = page,
                    perPage = perPage
                )

                currentPage = response.page
                totalPages = response.totalPages

                if (isRefresh) {
                    adapter.submitList(response.data)
                } else {
                    adapter.appendItems(response.data)
                }

                tvEmptyState.visibility =
                    if (adapter.itemCount == 0) View.VISIBLE else View.GONE
            } catch (e: Exception) {
                Toast.makeText(
                    this@ThirdActivity,
                    "Failed to load users: ${e.localizedMessage ?: "error"}",
                    Toast.LENGTH_SHORT
                ).show()
                tvEmptyState.visibility =
                    if (adapter.itemCount == 0) View.VISIBLE else View.GONE
            } finally {
                isLoading = false
                swipeRefresh.isRefreshing = false
                progressBottom.visibility = View.GONE
            }
        }
    }

    companion object {
        const val EXTRA_SELECTED_USER_NAME = "extra_selected_user_name"
        private val API_KEY: String? = null
    }
}