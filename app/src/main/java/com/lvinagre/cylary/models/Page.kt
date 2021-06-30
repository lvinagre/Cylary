package com.lvinagre.cylary.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/*
 * Page object class
 */
@Parcelize
data class Page(
    val chapter: String = "",
    val footer: String = "",
    val header: String = "",
    val paragraphs: MutableMap<String, Paragraph> = mutableMapOf(),
) : Parcelable
