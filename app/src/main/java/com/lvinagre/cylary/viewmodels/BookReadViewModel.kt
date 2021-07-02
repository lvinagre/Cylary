package com.lvinagre.cylary.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.lvinagre.cylary.models.Book
import com.lvinagre.cylary.services.AuthService
import com.lvinagre.cylary.services.DatabaseService
import com.lvinagre.cylary.services.StorageService
import com.lvinagre.cylary.utils.Preferences
import java.io.File

class BookReadViewModel : ViewModel() {
    private val _bookFile = MutableLiveData<File>()
    val bookFile: LiveData<File>
        get() = _bookFile

    private val _bookmarkUpdateFlag = MutableLiveData<Boolean>()
    val bookmarkUpdateFlag: LiveData<Boolean>
        get() = _bookmarkUpdateFlag

    private val _currentPage = MutableLiveData<String>()
    val currentPage: LiveData<String>
        get() = _currentPage

    private val _loadingBookContent = MutableLiveData<Boolean>()
    val loadingBookContent: LiveData<Boolean>
        get() = _loadingBookContent

    private val _readingBook = MutableLiveData<Book>()
    val readingBook: LiveData<Book>
        get() = _readingBook

    private var readingBookId: String

    private val _userMessage = MutableLiveData<String>()
    val userMessage: LiveData<String>
        get() = _userMessage

    init {
        _bookmarkUpdateFlag.value = true
        _currentPage.value = ""
        _loadingBookContent.value = true
        readingBookId = ""
    }

    fun loadBook(bookId: String, book: Book, bookmark: String) {
        _loadingBookContent.value = true
        _readingBook.value = book
        readingBookId = bookId
        _currentPage.value = bookmark
        if (book.contentType != "PDF") {
            loadBookContent()
        } else {
            loadPdf()
        }
    }

    private fun loadBookContent() {
        var chapterPadLimit: Int
        var pagePadLimit: Int

        if (_readingBook.value!!.chapters.isEmpty() || _readingBook.value!!.pages.isEmpty()) {
            DatabaseService.getBookContent(readingBookId)
                .addOnSuccessListener {
                    val tmpBook = it.toObject(
                        Book::class.java
                    )
                    _readingBook.value!!.chapters = tmpBook?.chapters!!
                    _readingBook.value!!.pages = tmpBook?.pages!!

                    _loadingBookContent.postValue(false)
                }
                .addOnFailureListener {
                    _userMessage.value =
                        Preferences.FIREBASE_BOOK_LOAD_ERROR
                    _userMessage.postValue(null)
                }
        } else {
            _loadingBookContent.postValue(false)
        }
    }

    fun loadPage(next: Boolean): Boolean {
        _loadingBookContent.value = true
        if (next) {
            if (_currentPage.value!!.toInt() != _readingBook.value!!.pages.size) {
                _currentPage.value = _currentPage.value!!.toInt().plus(1).toString()
                updateBookmark(_currentPage.value!!)
                _loadingBookContent.value = false
                return true
            }
            _loadingBookContent.value = false
            return false
        } else {
            if (_currentPage.value!!.toInt() != 1) {
                _currentPage.value = _currentPage.value!!.toInt().minus(1).toString()
                updateBookmark(_currentPage.value!!)
                _loadingBookContent.value = false
                return true
            }
            _loadingBookContent.value = false
            return false
        }
    }

    fun getParagraphImage(imageUrl: String) =
        StorageService.getContentImageReference(readingBookId, imageUrl)

    private fun loadPdf() {
        _bookFile.value = File.createTempFile(readingBookId, "pdf")
        _bookFile.value?.let { file ->
            StorageService.getPdf(readingBookId)
                .getFile(file)
                .addOnSuccessListener {
                    _loadingBookContent.postValue(false)
                }
                .addOnFailureListener {
                    _userMessage.value = Preferences.FIREBASE_BOOK_LOAD_ERROR
                    _userMessage.postValue(null)
                }
        }
    }

    fun updateBookmark(page: String) {
        _bookmarkUpdateFlag.value = false

        DatabaseService.setUserBookmark(
            AuthService.getUserId(),
            readingBookId to page
        )
            .addOnCompleteListener {
                _bookmarkUpdateFlag.postValue(true)
            }
            .addOnFailureListener {
                _bookmarkUpdateFlag.postValue(false)
                _userMessage.value = it.localizedMessage
                _userMessage.postValue(null)
            }
    }

}