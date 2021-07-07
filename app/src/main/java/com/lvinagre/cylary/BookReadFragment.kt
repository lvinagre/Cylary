package com.lvinagre.cylary

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.content.ContextCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.lvinagre.cylary.databinding.FragmentBookReadBinding
import com.lvinagre.cylary.models.Paragraph
import com.lvinagre.cylary.utils.JustifyTextView
import com.lvinagre.cylary.utils.Preferences
import com.lvinagre.cylary.utils.decodeBitmap
import com.lvinagre.cylary.viewmodels.BookReadViewModel
import com.unity3d.ads.IUnityAdsListener
import com.unity3d.ads.UnityAds
import kotlin.math.absoluteValue

class BookReadFragment : Fragment() {

    private val args: BookReadFragmentArgs by navArgs()
    private val bookReadViewModel: BookReadViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val unityAdsListener = UnityAdsListener()
        UnityAds.addListener(unityAdsListener)
        UnityAds.initialize(context, Preferences.UNITY_ID, false)

        var readPageCounter = 1

        val binding = FragmentBookReadBinding
            .inflate(inflater, container, false)
            .apply {
                lifecycleOwner = viewLifecycleOwner
                viewModel = bookReadViewModel

                Glide
                    .with(root.context)
                    .load(decodeBitmap(args.bookCover))
                    .placeholder(R.drawable.book_placeholder)
                    .error(R.drawable.book_cover_image)
                    .into(bookReadCover)

                bookReadViewModel.loadBook(args.bookId, args.book, args.bookmark)

                if (args.book.contentType != "PDF") {
                    // Control swipe on reader - check bookPageReader.setOnTouchListener
                    val swipeDistance: Float = resources.displayMetrics.widthPixels.toFloat() / 2
                    var swipeXInit: Float = 0f
                    var swipeXFinal: Float = 0f
                    var swipeYInit: Float = 0f
                    var swipeYFinal: Float = 0f

                    bookPageReader.setOnTouchListener { v, event ->
                        when (event.action) {
                            MotionEvent.ACTION_DOWN -> {
                                swipeXInit = event.x
                                swipeYInit = event.y
                                true
                            }
                            MotionEvent.ACTION_UP -> {
                                swipeXFinal = event.x
                                var change = false
                                if ((swipeXFinal - swipeXInit).absoluteValue > swipeDistance) {
                                    if (swipeXFinal > swipeXInit) {
                                        change = bookReadViewModel.loadPage(false)

                                    } else {
                                        change = bookReadViewModel.loadPage(true)
                                    }
                                    if (change) ++readPageCounter

                                    if (readPageCounter >= 5) {
                                        displayRewardedVideoAd()
                                        readPageCounter = 0
                                    }

                                    bookPageReader.scrollTo(0, 0)
                                }
                                true
                            }
                            MotionEvent.ACTION_MOVE -> {
                                swipeYFinal = event.y
                                bookPageReader.smoothScrollBy(
                                    0,
                                    (swipeYFinal - swipeYInit).toInt().unaryMinus()
                                )
                                swipeYInit = swipeYFinal
                                true
                            }
                            else -> true
                        }
                    }
                }

                bookReadViewModel.loadingBookContent.observe(viewLifecycleOwner, Observer {
                    if (!it) {
                        if (args.book.contentType != "PDF") {
                            changeReadingContent(
                                bookReadChapterTitle,
                                bookReadPageCounter,
                                bookReadPageFooter,
                                bookReadPageHeader,
                                bookReadPageParagraphs
                            )
                        } else {
                            bookReadViewModel.bookFile.value?.let { book ->
                                pdfReader.fromFile(book)
                                    .autoSpacing(true)
                                    .defaultPage(bookReadViewModel.currentPage.value!!.toInt())
                                    .onPageChange { page, _ ->
                                        bookReadViewModel.updateBookmark(page.toString())

                                        bookReadPageCounter.text = getString(
                                            R.string.book_page_counter,
                                            page + 1,
                                            pdfReader.pageCount
                                        )
                                    }
                                    .pageFling(true)
                                    .pageSnap(true)
                                    .swipeHorizontal(true)
                                    .load()
                            }
                        }
                    }
                })

                // TODO: Should pop back on error loading content
                bookReadViewModel.userMessage.observe(viewLifecycleOwner, Observer {
                    if (!it.isNullOrEmpty())
                        when (it) {
                            Preferences.FIREBASE_BOOK_LOAD_ERROR -> {
                                findNavController().popBackStack()
                                Snackbar.make(
                                    requireView(),
                                    getString(R.string.book_load_error),
                                    Snackbar.LENGTH_LONG
                                ).show()
                            }

                            else -> Snackbar.make(
                                requireView(),
                                it,
                                Snackbar.LENGTH_LONG
                            ).show()
                        }
                })
            }
        return binding.root
    }

    private fun changeReadingContent(
        chapterTitle: TextView,
        pageCounter: TextView,
        pageFooter: TextView,
        pageHeader: TextView,
        pageParagraphs: LinearLayoutCompat
    ) {
        chapterTitle.text = getCurrentChapterTitle()

        pageCounter.text = getString(
            R.string.book_page_counter,
            bookReadViewModel.currentPage.value!!.toInt(),
            bookReadViewModel.readingBook.value!!.pages.size
        )

        getCurrentPageFooter().run {
            if (this.isEmpty()) {
                pageFooter.visibility = View.GONE
            } else {
                pageFooter.visibility = View.VISIBLE
                pageFooter.text = this
            }
        }

        getCurrentPageHeader().run {
            if (this.isEmpty()) {
                pageHeader.visibility = View.GONE
            } else {
                pageHeader.visibility = View.VISIBLE
                pageHeader.updatePadding(
                    bottom = resources.getDimension(R.dimen.margin_small).toInt()
                )
                pageHeader.text = this
            }
        }
        pageParagraphs.removeAllViews()
        for (i in 1..getCurrentPageParagraphs().size) {
            val paragraph = getCurrentPageParagraphs()[i.toString()]!!
            if (paragraph.header.isNotEmpty()) {
                val header =
                    LayoutInflater.from(this.context)
                        .inflate(
                            R.layout.layout_paragraph_header,
                            pageParagraphs,
                            false
                        ) as JustifyTextView
                pageParagraphs.addView(header)
                header.text = paragraph.header
            }

            if (paragraph.content.isNotEmpty()) {
                if (paragraph.content.startsWith(Preferences.IMAGE_URL_PREFIX, true)) {
                    val paragraphImage = LayoutInflater.from(this.context)
                        .inflate(
                            R.layout.layout_paragraph_content_image,
                            pageParagraphs,
                            false
                        ) as ImageView
                    pageParagraphs.addView(paragraphImage)

                    bookReadViewModel.getParagraphImage(
                        paragraph.content.split(Preferences.IMAGE_URL_PREFIX)[1]
                    ).downloadUrl.continueWith { imageUrl ->
                        if (imageUrl.isSuccessful) {
                            Glide
                                .with(paragraphImage)
                                .load(imageUrl.result)
                                .placeholder(R.drawable.book_placeholder)
                                .error(R.drawable.book_placeholder)
                                .into(paragraphImage)
                        } else {
                            context?.let { ctx ->
                                paragraphImage.setImageDrawable(
                                    ContextCompat.getDrawable(ctx, R.drawable.book_placeholder)
                                )
                            }
                        }
                        if (paragraph.footer.isEmpty())
                            paragraphImage.updatePadding(
                                bottom = resources.getDimension(R.dimen.margin_small).toInt()
                            )
                    }
                } else {
                    val paragraphText = LayoutInflater.from(this.context)
                        .inflate(
                            R.layout.layout_paragraph_content,
                            pageParagraphs,
                            false
                        ) as JustifyTextView
                    pageParagraphs.addView(paragraphText)
                    paragraphText.text = paragraph.content
                    if (paragraph.footer.isEmpty())
                        paragraphText.updatePadding(
                            bottom = resources.getDimension(R.dimen.margin_small).toInt()
                        )
                }
            }
            if (paragraph.footer.isNotEmpty()) {
                val footer = LayoutInflater.from(this.context)
                    .inflate(
                        R.layout.layout_paragraph_footer,
                        pageParagraphs,
                        false
                    ) as JustifyTextView
                pageParagraphs.addView(footer)
                footer.text = paragraph.footer
                footer.updatePadding(
                    bottom = resources.getDimension(R.dimen.margin_small).toInt()
                )
            }
        }
    }

    private fun getCurrentChapterTitle(): String =
        "${
            getString(
                R.string.chapter,
                bookReadViewModel.readingBook.value!!.pages[bookReadViewModel.currentPage.value!!]!!.chapter
            )
        } ${
            bookReadViewModel.readingBook.value!!.chapters[bookReadViewModel.readingBook.value!!.pages[bookReadViewModel.currentPage.value!!]!!.chapter]
        }"

    private fun getCurrentPageFooter(): String =
        bookReadViewModel.readingBook.value!!.pages[bookReadViewModel.currentPage.value!!]!!.footer

    private fun getCurrentPageHeader(): String =
        bookReadViewModel.readingBook.value!!.pages[bookReadViewModel.currentPage.value!!]!!.header

    private fun getCurrentPageParagraphs(): MutableMap<String, Paragraph> =
        bookReadViewModel.readingBook.value!!.pages[bookReadViewModel.currentPage.value!!]!!.paragraphs

    private fun displayRewardedVideoAd() {
        if (UnityAds.isReady(Preferences.UNITY_PLACEMENT)) {
            UnityAds.show(activity, Preferences.UNITY_PLACEMENT);
        }
    }

    inner class UnityAdsListener : IUnityAdsListener {
        override fun onUnityAdsReady(p0: String?) {
            // Do nothing.
            // Implement functionality for an ad being ready to show.
        }

        override fun onUnityAdsStart(p0: String?) {
            // Do nothing.
            // Implement functionality for a user starting to watch an ad.
        }

        override fun onUnityAdsFinish(p0: String?, p1: UnityAds.FinishState?) {
            // Do nothing
            // Implement conditional logic for each ad completion status
        }

        override fun onUnityAdsError(p0: UnityAds.UnityAdsError?, p1: String?) {
            p1?.let {
                Snackbar.make(
                    requireView(),
                    it,
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }
}
