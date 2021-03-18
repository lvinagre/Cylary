package com.lvinagre.cylary.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.lvinagre.cylary.models.Book
import com.lvinagre.cylary.models.User
import com.lvinagre.cylary.services.AuthService
import com.lvinagre.cylary.services.DatabaseService
import com.lvinagre.cylary.services.StorageService
import com.lvinagre.cylary.utils.Preferences

class BookListViewModel : ViewModel() {

    private val _bookList = MutableLiveData<MutableMap<String, Book>>()
    val bookList: LiveData<MutableMap<String, Book>>
        get() = _bookList

    private val _loadingBooks = MutableLiveData<Boolean>()
    val loadingBooks: LiveData<Boolean>
        get() = _loadingBooks

    private lateinit var _originalBookList: Map<String, Book>

    private val _user = MutableLiveData<User>()
    val user: LiveData<User>
        get() = _user

    private val _userMessage = MutableLiveData<String>()
    val userMessage: LiveData<String>
        get() = _userMessage

    init {
        _bookList.value = mutableMapOf()
        _loadingBooks.value = true
        _user.value = User()
    }

    fun getUser() {
        DatabaseService.getUser(AuthService.getUserId())
            .addOnSuccessListener {
                _user.value = it.toObject(User::class.java)
            }
            .addOnFailureListener {
                _userMessage.value = it.localizedMessage
                _userMessage.postValue(null)
            }
    }

    fun getBooks() {
        DatabaseService.getBooksList()
            .addOnSuccessListener { books ->
                for (i in 0 until books.size()) {
                    _bookList.value?.put(
                        books.documents[i].id,
                        books.documents[i].toObject(Book::class.java) as Book
                    )
                }

                _bookList.value?.let {
                    _originalBookList = it.toMap()
                }

                _loadingBooks.postValue(false)
            }
            .addOnFailureListener {
                _userMessage.value = it.localizedMessage
                _userMessage.postValue(null)
            }
    }

    fun getBookBookmark(bookId: String, contentType: String): String = if (contentType != "PDF")
        user.value?.bookmarks?.get(bookId)
            ?: "0${Preferences.FIREBASE_USER_BOOKMARK_DELIMITER}0"
    else
        user.value?.bookmarks?.get(bookId)
            ?: "0"


    fun getBookCover(bookId: String) =
        StorageService.getBookCoverReference(bookId)

    fun updateBookList(filter: String) {
        if (!filter.isNullOrEmpty()) {
            _bookList.value =
                _originalBookList.filter { bookmap ->
                    bookmap.value.toString()
                        .matches(".*${filter}.*".toRegex(RegexOption.IGNORE_CASE))
                }.toMutableMap()
        } else {
            _bookList.value = _originalBookList.toMutableMap()
        }
    }
}