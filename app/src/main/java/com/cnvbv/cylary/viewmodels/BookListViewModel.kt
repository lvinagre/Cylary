package com.cnvbv.cylary.viewmodels

import android.view.View
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.cnvbv.cylary.models.Book
import com.cnvbv.cylary.models.User
import com.cnvbv.cylary.services.AuthService
import com.cnvbv.cylary.services.DatabaseService
import com.cnvbv.cylary.services.ImageService

class BookListViewModel : ViewModel() {
    var bookList: Map<String, Book>
    var loadingBooks: MutableLiveData<Boolean>
    var originalBookList: MutableLiveData<MutableMap<String, Book>>
    var user: MutableLiveData<User>
    var userMessage: MutableLiveData<String>

    init {
        bookList = mapOf()
        loadingBooks = MutableLiveData<Boolean>().apply { this.value = true }
        originalBookList =
            MutableLiveData<MutableMap<String, Book>>().apply { this.postValue(mutableMapOf()) }
        user = MutableLiveData<User>()
        userMessage = MutableLiveData()
        getBooks()
    }

    fun getUser() {
        DatabaseService.getUser(AuthService.getUserId())
            .addOnSuccessListener {
                user.value = it.toObject(User::class.java)
            }
            .addOnFailureListener {
                userMessage.value = it.localizedMessage
                userMessage.postValue(null)
            }
    }

    private fun getBooks() {
        val _bookList: MutableMap<String, Book> = mutableMapOf()
        DatabaseService.getBooksList()
            .addOnSuccessListener { books ->
                for (i in 0 until books.size()) {
                    _bookList[books.documents[i].id] =
                        books.documents[i].toObject(Book::class.java) as Book
                }
                originalBookList.postValue(_bookList)
                bookList = _bookList
                loadingBooks.postValue(false)
            }
            .addOnFailureListener {
                userMessage.value = it.localizedMessage
                userMessage.postValue(null)
            }
    }

    fun getBookBookmark(bookId: String): String =
        user.value?.bookmarks?.get(bookId)
            ?: "0${DatabaseService.FIREBASE_USER_BOOKMARK_DELIMITER}0"

    fun getBookCover(bookId: String, view: View) =
        ImageService.getBookCover(bookId, view)

    fun updateBookList(filter: String) {
        originalBookList.value?.let {
            if (!filter.isNullOrEmpty()) {
                bookList =
                    it.filter { bookmap ->
                        bookmap.value.toString()
                            .matches(".*${filter}.*".toRegex(RegexOption.IGNORE_CASE))
                    }
            } else {
                bookList = it
            }
        }
    }
}