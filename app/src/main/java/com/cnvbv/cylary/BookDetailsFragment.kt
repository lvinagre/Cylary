package com.cnvbv.cylary

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.LinearLayoutCompat
import androidx.core.graphics.drawable.toDrawable
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.findNavController
import androidx.navigation.fragment.navArgs
import com.cnvbv.cylary.databinding.FragmentBookDetailsBinding
import com.cnvbv.cylary.databinding.FragmentBookReadBinding
import com.cnvbv.cylary.models.Paragraph
import com.cnvbv.cylary.viewmodels.BookReadViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textview.MaterialTextView
import kotlinx.android.synthetic.main.fragment_book_details.*
import kotlin.math.absoluteValue

class BookDetailsFragment : Fragment() {

    private val args: BookDetailsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding = FragmentBookDetailsBinding
            .inflate(inflater, container, false)
            .apply {
                book = args.book
                bookDetailsTags.text =
                    getString(R.string.book_details_tags, args.book.tags.joinToString(", "))
                bookDetailsRead.setOnClickListener {
                    it.findNavController()
                        .navigate(
                            BookDetailsFragmentDirections.actionBookDetailsFragmentToBookReadFragment(
                                args.bookId,
                                args.book,
                                args.bookmark
                            )
                        )
                }
            }
        return binding.root
    }
}