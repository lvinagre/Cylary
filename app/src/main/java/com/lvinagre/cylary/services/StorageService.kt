package com.lvinagre.cylary.services

import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.ktx.storage

private const val BOOK_PDF_NAME = "book.pdf"
private const val IMAGE_COVER = "cover"
private const val IMAGE_EXTENSION = ".png"

/*
 * Object to retrieve data from Storage (Firestore)
 */
object StorageService {
    fun getBookCoverReference(bookId: String) =
        Firebase.storage.getReference("${bookId}/${IMAGE_COVER}${IMAGE_EXTENSION}")

    fun getContentImageReference(bookId: String, imageUrl: String) =
        Firebase.storage.getReference("${bookId}/${imageUrl}${IMAGE_EXTENSION}")

    fun getPdf(bookId: String) =
        Firebase.storage.getReference("${bookId}/${BOOK_PDF_NAME}")
}