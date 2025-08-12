package com.example.recyclerview

import com.example.recyclerview.Comment
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Path

interface APIInterface {
    @GET("/posts")
    fun getPosts(): Call<List<Post>>

    @GET ("/posts/{postId}")
    fun getPostbyId(@Path("postId")postId: Int): Call<Post>

    @GET("posts/{postId}/comments")
    fun getCommentsbyid(@Path("postId")postId:Int): Call<List<Comment>>
}