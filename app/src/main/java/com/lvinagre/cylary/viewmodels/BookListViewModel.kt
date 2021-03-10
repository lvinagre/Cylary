package com.lvinagre.cylary.viewmodels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.lvinagre.cylary.models.Book
import com.lvinagre.cylary.models.User
import com.lvinagre.cylary.services.AuthService
import com.lvinagre.cylary.services.DatabaseService
import com.lvinagre.cylary.services.StorageService
import com.lvinagre.cylary.utils.Preferences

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

    fun getBookBookmark(bookId: String, contentType: String): String {
        var bookmark: String
        if (contentType != "PDF") {
            bookmark = user.value?.bookmarks?.get(bookId)
                ?: "0${Preferences.FIREBASE_USER_BOOKMARK_DELIMITER}0"
        } else {
            bookmark = user.value?.bookmarks?.get(bookId)
                ?: "0"
        }
        return bookmark
    }


    fun getBookCover(bookId: String) =
        StorageService.getBookCoverReference(bookId)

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