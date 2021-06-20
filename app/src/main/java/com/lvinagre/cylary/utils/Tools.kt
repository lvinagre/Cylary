package com.lvinagre.cylary.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.util.*

fun encodeBitmap(bitmap: Bitmap, type: Bitmap.CompressFormat): String {
    var byteStream = ByteArrayOutputStream()
    bitmap.compress(type, 100, byteStream)
    return Base64.encodeToString(byteStream.toByteArray(), Base64.DEFAULT)
}

fun decodeBitmap(string: String): Bitmap? {
    val byteArray = Base64.decode(string, Base64.DEFAULT)
    return BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
}