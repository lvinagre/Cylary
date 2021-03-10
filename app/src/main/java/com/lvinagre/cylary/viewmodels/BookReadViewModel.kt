package com.lvinagre.cylary.viewmodels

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
    var bookFile: File?
    var bookmarkUpdateFlag: MutableLiveData<Boolean>
    var currentChapter: Int
    var currentPage: Int
    var loadingBookContent: MutableLiveData<Boolean>
    var readingBook: Book
    var readingBookId: String
    var userMessage: MutableLiveData<String>

    init {
        bookFile = null
        bookmarkUpdateFlag = MutableLiveData<Boolean>().apply { this.postValue(true) }
        currentChapter = 0
        currentPage = 0
        loadingBookContent = MutableLiveData<Boolean>().apply { this.postValue(true) }
        readingBook = Book()
        readingBookId = ""
        userMessage = MutableLiveData()
    }

    fun loadBook(bookId: String, book: Book, bookmark: String) {
        loadingBookContent.value = true
        readingBook = book
        readingBookId = bookId
        if (book.contentType != "PDF") {
            currentChapter =
                bookmark.split(Preferences.FIREBASE_USER_BOOKMARK_DELIMITER)[0].toInt()
            currentPage =
                bookmark.split(Preferences.FIREBASE_USER_BOOKMARK_DELIMITER)[1].toInt()
            loadBookContent()
        } else {
            currentPage =
                bookmark.toInt()
            loadPdf()
        }
    }

    fun loadBookContent() {
        var chapterPadLimit: Int
        var pagePadLimit: Int

        if (readingBook.chapters.isEmpty()) {
            DatabaseService.getBookChapters(readingBookId)
                .addOnSuccessListener { _chapters ->
                    for (_chapter in 0 until _chapters.documents.size) {
                        readingBook.chapters.add(
                            _chapters.documents[_chapter].toObject(
                                Chapter::class.java
                            )!!
                        )
                    }
                }
                .addOnFailureListener {
                    userMessage.value = it.localizedMessage
                    userMessage.postValue(null)
                }
                .continueWith {
                    for (_chapter in 0 until readingBook.chapters.size) {
                        chapterPadLimit =
                            if (readingBook.chapters.size.toString().length > 1) readingBook.chapters.size.toString().length else 2
                        DatabaseService.getChapterPages(
                            readingBookId,
                            (_chapter + 1).toString()
                                .padStart(chapterPadLimit, '0')
                        )
                            .addOnSuccessListener { _pages ->
                                for (_page in 0 until _pages.documents.size) {
                                    readingBook.chapters[_chapter].pages.add(
                                        _pages.documents[_page].toObject(
                                            Page::class.java
                                        )!!
                                    )
                                }
                            }
                            .addOnFailureListener {
                                userMessage.value = it.localizedMessage
                                userMessage.postValue(null)
                            }
                            .continueWith {
                                for (_page in 0 until readingBook.chapters[_chapter].pages.size) {
                                    pagePadLimit =
                                        if (readingBook.chapters[_chapter].pages.size.toString().length > 1) readingBook.chapters[_chapter].pages.size.toString().length else 2
                                    DatabaseService.getPageParagraphs(
                                        readingBookId,
                                        (_chapter + 1).toString()
                                            .padStart(chapterPadLimit, '0'),
                                        (_page + 1).toString()
                                            .padStart(pagePadLimit, '0')
                                    )
                                        .addOnSuccessListener { _paragraphs ->
                                            for (_paragraph in 0 until _paragraphs.documents.size) {
                                                readingBook.chapters[_chapter].pages[_page].paragraphs.add(
                                                    _paragraphs.documents[_paragraph].toObject(
                                                        Paragraph::class.java
                                                    )!!
                                                )
                                            }

                                            if (_chapter == readingBook.chapters.size - 1 &&
                                                _page == readingBook.chapters[_chapter].pages.size - 1
                                            ) {
                                                loadingBookContent.postValue(false)
                                            }
                                        }
                                        .addOnFailureListener {
                                            userMessage.value = it.localizedMessage
                                            userMessage.postValue(null)
                                        }
                                }
                            }
                    }
                }

        } else {
            loadingBookContent.postValue(false)
        }
    }

    fun loadPage(next: Boolean) {
        loadingBookContent.value = true
        if (next) {
            if (currentPage == readingBook.chapters[currentChapter].pages.size - 1) {
                if (currentChapter != readingBook.chapters.size - 1) {
                    currentChapter += 1
                    currentPage = 0
                    UpdateBookmark()
                }
            } else {
                currentPage += 1
                UpdateBookmark()
            }
        } else {
            if (currentPage == 0) {
                if (currentChapter != 0) {
                    currentChapter -= 1
                    currentPage = readingBook.chapters[currentChapter].pages.size - 1
                    UpdateBookmark()
                }
            } else {
                currentPage -= 1
                UpdateBookmark()
            }
        }
        loadingBookContent.value = false
    }

    fun getParagraphImage(imageUrl: String) =
        StorageService.getContentImageReference(readingBookId, imageUrl)

    fun loadPdf() {
        bookFile = File.createTempFile(readingBookId, "pdf")
        bookFile?.let { file ->
            StorageService.getPdf(readingBookId)
                .getFile(file)
                .addOnSuccessListener {
                    loadingBookContent.postValue(false)
                }
                .addOnFailureListener {
                    userMessage.value = it.localizedMessage
                    userMessage.postValue(null)
                }
        }
    }

    fun UpdateBookmark(page: Int? = null) {
        bookmarkUpdateFlag.value = false

        DatabaseService.setUserBookmark(
            AuthService.getUserId(),
            readingBookId to
                    (page?.toString()
                        ?: "${currentChapter}${Preferences.FIREBASE_USER_BOOKMARK_DELIMITER}${currentPage}")
        )
            .addOnCompleteListener {
                bookmarkUpdateFlag.postValue(true)
            }
            .addOnFailureListener {
                bookmarkUpdateFlag.postValue(false)
                userMessage.value = it.localizedMessage
                userMessage.postValue(null)
            }
    }

}