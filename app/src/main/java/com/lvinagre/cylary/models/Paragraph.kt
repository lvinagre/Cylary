package com.lvinagre.cylary.models

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/*
 * Paragraph object class
 */
@Parcelize
data class Paragraph(
    val content: String = "",
    val footer: String = "",
    val header: String = ""
) : Parcelable