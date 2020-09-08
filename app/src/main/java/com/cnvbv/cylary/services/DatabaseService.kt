package com.cnvbv.cylary.services

import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import java.time.Year
import java.util.*

/*
 * Object to retrieve data from Database (Firestore)
 */
object DatabaseService {

    const val BOOK_ENABLED: String = "enabled"
    const val EPOCH: Int = 197001
    const val FIREBASE_LIBRARY_COLLECTION: String = "books"
    const val FIREBASE_LIBRARY_CONTENT_COLLECTION: String = "books_contents"
    const val FIREBASE_LIBRARY_CONTENT_CHAPTER_COLLECTION: String = "chapters"
    const val FIREBASE_LIBRARY_CONTENT_CHAPTER_PAGE_COLLECTION: String = "pages"
    const val FIREBASE_LIBRARY_CONTENT_CHAPTER_PAGE_PARAGRAPH_COLLECTION: String = "paragraphs"
    const val FIREBASE_USER_BOOKMARKS: String = "bookmarks"
    const val FIREBASE_USER_BOOKMARK_DELIMITER: String = "_"
    const val FIREBASE_USER_EXPIREDATE: String = "expireDate"
    const val FIREBASE_USER_COLLECTION: String = "users"

    fun getBookChapters(bookId: String) =
        Firebase.firestore
            .collection(FIREBASE_LIBRARY_CONTENT_COLLECTION)
            .document(bookId)
            .collection(FIREBASE_LIBRARY_CONTENT_CHAPTER_COLLECTION)
            .get()

    fun getBooksList() =
        Firebase.firestore
            .collection(FIREBASE_LIBRARY_COLLECTION)
            .whereEqualTo(BOOK_ENABLED, true)
            .get()

    fun getChapterPages(bookId: String, chapterId: String) =
        Firebase.firestore
            .collection(FIREBASE_LIBRARY_CONTENT_COLLECTION)
            .document(bookId)
            .collection(FIREBASE_LIBRARY_CONTENT_CHAPTER_COLLECTION)
            .document(chapterId)
            .collection(FIREBASE_LIBRARY_CONTENT_CHAPTER_PAGE_COLLECTION)
            .get()

    fun getPageParagraphs(bookId: String, chapterId: String, pageId: String) =
        Firebase.firestore
            .collection(FIREBASE_LIBRARY_CONTENT_COLLECTION)
            .document(bookId)
            .collection(FIREBASE_LIBRARY_CONTENT_CHAPTER_COLLECTION)
            .document(chapterId)
            .collection(FIREBASE_LIBRARY_CONTENT_CHAPTER_PAGE_COLLECTION)
            .document(pageId)
            .collection(FIREBASE_LIBRARY_CONTENT_CHAPTER_PAGE_PARAGRAPH_COLLECTION)
            .get()

    fun getUser(userId: String) =
        Firebase.firestore
            .collection(FIREBASE_USER_COLLECTION)
            .document(userId)
            .get()

    fun setUserExpire(userId: String, date: Int) =
        Firebase.firestore
            .collection(FIREBASE_USER_COLLECTION)
            .document(userId)
            .set(
                hashMapOf(FIREBASE_USER_EXPIREDATE to date),
                SetOptions.merge()
            )

    fun setUserBookmark(userId: String, bookmark: Pair<String, String>) =
        Firebase.firestore
            .collection(FIREBASE_USER_COLLECTION)
            .document(userId)
            .update("${FIREBASE_USER_BOOKMARKS}.${bookmark.first}", bookmark.second)
}
