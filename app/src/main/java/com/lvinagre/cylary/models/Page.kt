package com.lvinagre.cylary.models

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/*
 * Page object class
 */
@Parcelize
data class Page(
    val footer: String = "",
    val header: String = "",
    val paragraphs: MutableList<Paragraph> = mutableListOf()
) : Parcelable
