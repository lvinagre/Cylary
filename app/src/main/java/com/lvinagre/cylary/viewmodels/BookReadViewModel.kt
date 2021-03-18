package com.lvinagre.cylary.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.lvinagre.cylary.models.Book
import com.lvinagre.cylary.models.Chapter
import com.lvinagre.cylary.models.Page
import com.lvinagre.cylary.models.Paragraph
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

    private val _currentChapter = MutableLiveData<Int>()
    val currentChapter: LiveData<Int>
        get() = _currentChapter

    private val _currentPage = MutableLiveData<Int>()
    val currentPage: LiveData<Int>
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
        _currentChapter.value = 0
        _currentPage.value = 0
        _loadingBookContent.value = true
        readingBookId = ""
    }

    fun loadBook(bookId: String, book: Book, bookmark: String) {
        _loadingBookContent.value = true
        _readingBook.value = book
        readingBookId = bookId
        if (book.contentType != "PDF") {
            _currentChapter.value =
                bookmark.split(Preferences.FIREBASE_USER_BOOKMARK_DELIMITER)[0].toInt()
            _currentPage.value =
                bookmark.split(Preferences.FIREBASE_USER_BOOKMARK_DELIMITER)[1].toInt()
            loadBookContent()
        } else {
            _currentPage.value =
                bookmark.toInt()
            loadPdf()
        }
    }

    private fun loadBookContent() {
        var chapterPadLimit: Int
        var pagePadLimit: Int

        if (_readingBook.value!!.chapters.isEmpty()) {
            DatabaseService.getBookChapters(readingBookId)
                .addOnSuccessListener { _chapters ->
                    for (_chapter in 0 until _chapters.documents.size) {
                        _readingBook.value!!.chapters.add(
                            _chapters.documents[_chapter].toObject(
                                Chapter::class.java
                            )!!
                        )
                    }
                }
                .addOnFailureListener {
                    _userMessage.value = it.localizedMessage
                    _userMessage.postValue(null)
                }
                .continueWith {
                    for (_chapter in 0 until _readingBook.value!!.chapters.size) {
                        chapterPadLimit =
                            if (_readingBook.value!!.chapters.size.toString().length > 1) _readingBook.value!!.chapters.size.toString().length else 2
                        DatabaseService.getChapterPages(
                            readingBookId,
                            (_chapter + 1).toString()
                                .padStart(chapterPadLimit, '0')
                        )
                            .addOnSuccessListener { _pages ->
                                for (_page in 0 until _pages.documents.size) {
                                    _readingBook.value!!.chapters[_chapter].pages.add(
                                        _pages.documents[_page].toObject(
                                            Page::class.java
                                        )!!
                                    )
                                }
                            }
                            .addOnFailureListener {
                                _userMessage.value = it.localizedMessage
                                _userMessage.postValue(null)
                            }
                            .continueWith {
                                for (_page in 0 until _readingBook.value!!.chapters[_chapter].pages.size) {
                                    pagePadLimit =
                                        if (_readingBook.value!!.chapters[_chapter].pages.size.toString().length > 1) _readingBook.value!!.chapters[_chapter].pages.size.toString().length else 2
                                    DatabaseService.getPageParagraphs(
                                        readingBookId,
                                        (_chapter + 1).toString()
                                            .padStart(chapterPadLimit, '0'),
                                        (_page + 1).toString()
                                            .padStart(pagePadLimit, '0')
                                    )
                                        .addOnSuccessListener { _paragraphs ->
                                            for (_paragraph in 0 until _paragraphs.documents.size) {
                                                _readingBook.value!!.chapters[_chapter].pages[_page].paragraphs.add(
                                                    _paragraphs.documents[_paragraph].toObject(
                                                        Paragraph::class.java
                                                    )!!
                                                )
                                            }

                                            if (_chapter == _readingBook.value!!.chapters.size - 1 &&
                                                _page == _readingBook.value!!.chapters[_chapter].pages.size - 1
                                            ) {
                                                _loadingBookContent.postValue(false)
                                            }
                                        }
                                        .addOnFailureListener {
                                            _userMessage.value = it.localizedMessage
                                            _userMessage.postValue(null)
                                        }
                                }
                            }
                    }
                }

        } else {
            _loadingBookContent.postValue(false)
        }
    }

    fun loadPage(next: Boolean) {
        _loadingBookContent.value = true
        if (next) {
            if (_currentPage.value == _readingBook.value!!.chapters[_currentChapter.value!!].pages.size - 1) {
                if (_currentChapter.value != _readingBook.value!!.chapters.size - 1) {
                    _currentChapter.value = _currentChapter.value!!.plus(1)
                    _currentPage.value = 0
                    updateBookmark()
                }
            } else {
                _currentPage.value = _currentPage.value!!.plus(1)
                updateBookmark()
            }
        } else {
            if (_currentPage.value!! == 0) {
                if (_currentChapter.value!! != 0) {
                    _currentChapter.value = currentChapter.value!!.minus(1)
                    _currentPage.value =
                        _readingBook.value!!.chapters[_currentChapter.value!!].pages.size.minus(1)
                    updateBookmark()
                }
            } else {
                _currentPage.value = _currentPage.value!!.minus(1)
                updateBookmark()
            }
        }
        _loadingBookContent.value = false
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
                    _userMessage.value = it.localizedMessage
                    _userMessage.postValue(null)
                }
        }
    }

    fun updateBookmark(page: Int? = null) {
        _bookmarkUpdateFlag.value = false

        DatabaseService.setUserBookmark(
            AuthService.getUserId(),
            readingBookId to
                    (page?.toString()
                        ?: "${_currentChapter.value!!}${Preferences.FIREBASE_USER_BOOKMARK_DELIMITER}${_currentPage.value!!}")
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