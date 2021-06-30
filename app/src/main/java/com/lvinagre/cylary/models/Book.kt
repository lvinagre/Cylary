package com.lvinagre.cylary.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/*
 * Book object class
 */
@Parcelize
data class Book(
    val author: String = "",
    var chapters: MutableMap<String, String> = mutableMapOf(),
    val contentType: String = "",
    val description: String = "",
    val language: String = "",
    var pages: MutableMap<String, Page> = mutableMapOf(),
    val publisher: String = "",
    val tags: MutableList<String> = mutableListOf(),
    val title: String = ""
) : Parcelable {
    override fun toString(): String {
        return "Book(" +
                "author=${author}, " +
                "contentType=${contentType}, " +
                "description=${description}, " +
                "language=${language}, " +
                "publisher=${publisher}, " +
                "tags=${tags}, " +
                "title=${title}"
    }
}
