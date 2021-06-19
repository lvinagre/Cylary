package com.lvinagre.cylary

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import androidx.navigation.fragment.navArgs
import com.lvinagre.cylary.databinding.FragmentBookDetailsBinding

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
                                args.bookmark,
                                args.bookCover
                            )
                        )
                }
            }
        return binding.root
    }
}