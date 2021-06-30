package com.lvinagre.cylary.services

import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.lvinagre.cylary.utils.Preferences

/*
 * Object to retrieve data from Database (Firestore)
 */
object DatabaseService {

    fun getBookContent(bookId: String) =
        Firebase.firestore
            .collection(Preferences.FIREBASE_LIBRARY_CONTENT_COLLECTION)
            .document(bookId)
            .get()

    fun getBooksList() =
        Firebase.firestore
            .collection(Preferences.FIREBASE_LIBRARY_COLLECTION)
            .whereEqualTo(Preferences.BOOK_ENABLED, true)
            .get()

    fun getUser(userId: String) =
        Firebase.firestore
            .collection(Preferences.FIREBASE_USER_COLLECTION)
            .document(userId)
            .get()

    fun setUserExpire(userId: String, date: Int) =
        Firebase.firestore
            .collection(Preferences.FIREBASE_USER_COLLECTION)
            .document(userId)
            .set(
                hashMapOf(Preferences.FIREBASE_USER_EXPIREDATE to date),
                SetOptions.merge()
            )

    fun setUserBookmark(userId: String, bookmark: Pair<String, String>) =
        Firebase.firestore
            .collection(Preferences.FIREBASE_USER_COLLECTION)
            .document(userId)
            .update("${Preferences.FIREBASE_USER_BOOKMARKS}.${bookmark.first}", bookmark.second)
}
