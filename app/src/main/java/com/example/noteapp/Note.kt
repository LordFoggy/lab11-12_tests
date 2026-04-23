package com.example.noteapp

import java.io.Serializable

data class Note(
    val id: Int,
    var title: String,
    var content: String
) : Serializable