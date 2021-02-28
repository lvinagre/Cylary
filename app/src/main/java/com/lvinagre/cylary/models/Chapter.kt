package com.lvinagre.cylary.models

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/*
 * Chapter object class
 */
@Parcelize
data class Chapter(
    val pages: MutableList<Page> = mutableListOf(),
    val title: String = ""
) : Parcelable
