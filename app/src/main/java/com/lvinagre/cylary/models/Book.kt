package com.lvinagre.cylary.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/*
 * Book object class
 */
@Parcelize
data class Book(
    val author: String = "",
    val chapters: MutableList<Chapter> = mutableListOf(),
    val contentType: String = "PDF",
    val description: String = "",
    val language: String = "",
    val numberOfPages: Int = 1,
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
                "numberOfPages=${numberOfPages}, " +
                "publisher=${publisher}, " +
                "tags=${tags}, " +
                "title=${title}"
    }
}
