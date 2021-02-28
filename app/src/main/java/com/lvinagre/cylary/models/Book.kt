package com.lvinagre.cylary.models

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/*
 * Book object class
 */
@Parcelize
data class Book(
    val author: String = "",
    val chapters: MutableList<Chapter> = mutableListOf(),
    val contentType: String = "PDF",
    val description: String = "",
    val number_of_pages: Int = 1,
    val publisher: String = "",
    val tags: MutableList<String> = mutableListOf(),
    val title: String = ""
) : Parcelable {
    override fun toString(): String {
        return "Book(" +
                "author=${author}, " +
                "description=${description}, " +
                "number_of_pages=${number_of_pages}, " +
                "publisher=${publisher}, " +
                "tags=$tags, " +
                "title=${title}"
    }
}
