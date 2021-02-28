package com.lvinagre.cylary.models

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/*
 * User object class
 */
@Parcelize
data class User(
    var bookmarks: MutableMap<String, String> = mutableMapOf(),
    var expireDate: Int = 0
) : Parcelable {

    fun getReadableExpireDate(): String {
        val year: String
        val month: String

        expireDate.toString().let {
            year = it.substring(0, 4)
            month = it.substring(4, 6)
        }

        return "${month}/${year}"
    }
}