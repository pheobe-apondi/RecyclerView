package com.example.recyclerview

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ViewPostActivity : AppCompatActivity() {
    private var postId = 0

    private lateinit var tvPostTitle: TextView
    private lateinit var tvPostBody: TextView
    private lateinit var rvComments: RecyclerView
    private lateinit var commentsAdapter: CommentsRVAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_view_post_activity)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Get postId from intent
        postId = intent.extras?.getInt("POST_ID") ?: 0

        // Bind views
        tvPostTitle = findViewById(R.id.tvPostTitle)
        tvPostBody = findViewById(R.id.tvPostBody)
        rvComments = findViewById(R.id.rvComments)

        // Setup RecyclerView
        rvComments.layoutManager = LinearLayoutManager(this)
        commentsAdapter = CommentsRVAdapter(this, mutableListOf())
        rvComments.adapter = commentsAdapter
    }

    override fun onResume() {
        super.onResume()
        Toast.makeText(this, "Post ID: $postId", Toast.LENGTH_SHORT).show()
        fetchPost(postId)
        fetchComments(postId)
    }

    private fun fetchPost(postId: Int) {
        val retrofit = ApiClient.buildApiClient(APIInterface::class.java)
        val request = retrofit.getPostbyId(postId)
        request.enqueue(object : Callback<Post> {
            override fun onResponse(call: Call<Post>, response: Response<Post>) {
                if (response.isSuccessful) {
                    val post = response.body()
                    if (post != null) {
                        tvPostTitle.text = post.title
                        tvPostBody.text = post.body
                    }
                } else {
                    Toast.makeText(this@ViewPostActivity, "Error loading post", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<Post>, t: Throwable) {
                Toast.makeText(this@ViewPostActivity, t.message, Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun fetchComments(postId: Int) {
        val retrofit = ApiClient.buildApiClient(APIInterface::class.java)
        val request = retrofit.getCommentsbyid(postId)
        request.enqueue(object : Callback<List<Comment>> {
            override fun onResponse(call: Call<List<Comment>>, response: Response<List<Comment>>) {
                if (response.isSuccessful) {
                    val newComments = response.body() ?: emptyList()
                    commentsAdapter = CommentsRVAdapter(this@ViewPostActivity, newComments)
                    rvComments.adapter = commentsAdapter
                } else {
                    Toast.makeText(this@ViewPostActivity, "Error loading comments", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Comment>>, t: Throwable) {
                Toast.makeText(this@ViewPostActivity, t.message, Toast.LENGTH_LONG).show()
            }
        })
    }
}
