package com.ejemplo.miapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Post(
	val id:Int,
	@SerialName("userId") val userId: Int,
	val title: String,
	val body: String
)
