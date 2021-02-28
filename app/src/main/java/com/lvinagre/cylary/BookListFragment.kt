package com.lvinagre.cylary

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.graphics.drawable.toBitmap
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar
import com.lvinagre.cylary.databinding.CardBookBinding
import com.lvinagre.cylary.databinding.CardBookCoverBinding
import com.lvinagre.cylary.databinding.FragmentBookListBinding
import com.lvinagre.cylary.viewmodels.BookListViewModel

private const val SHARED_PREFS_BOOK_LIST_GRID_VIEW_SIZE: String = "BOOK_LIST_GRID_VIEW_SIZE"

class BookListFragment : Fragment() {

    private val bookListViewModel: BookListViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding = FragmentBookListBinding
            .inflate(inflater, container, false)
            .apply {
                lifecycleOwner = viewLifecycleOwner
                viewModel = bookListViewModel
                bookListViewModel.getUser()

                context?.getSharedPreferences(
                    getString(R.string.shared_prefs),
                    Context.MODE_PRIVATE
                )?.let { sharedPrefs ->
                    (bookListRecyclerView.layoutManager as GridLayoutManager).spanCount =
                        sharedPrefs.getInt(SHARED_PREFS_BOOK_LIST_GRID_VIEW_SIZE, 1)

                    if ((bookListRecyclerView.layoutManager as GridLayoutManager).spanCount > 1) {
                        bookListViewChangeIcon.setImageResource(R.drawable.single_column_list_view)
                        bookListRecyclerView.adapter = BookListCoverAdapter(bookListViewModel)
                        bookListViewModel.loadingBooks.observe(viewLifecycleOwner, Observer {
                            if (!it)
                                (bookListRecyclerView.adapter as BookListCoverAdapter).notifyDataSetChanged()
                        })
                    } else {
                        bookListViewChangeIcon.setImageResource(R.drawable.two_column_list_view)
                        bookListRecyclerView.adapter = BookListFullAdapter(bookListViewModel)
                        bookListViewModel.loadingBooks.observe(viewLifecycleOwner, Observer {
                            if (!it)
                                (bookListRecyclerView.adapter as BookListFullAdapter).notifyDataSetChanged()
                        })
                    }
                }

                bookListViewChange.setOnClickListener {
                    if ((bookListRecyclerView.layoutManager as GridLayoutManager).spanCount > 1) {
                        bookListViewChangeIcon.setImageResource(R.drawable.two_column_list_view)
                        (bookListRecyclerView.layoutManager as GridLayoutManager).spanCount = 1
                        bookListRecyclerView.adapter = BookListFullAdapter(bookListViewModel)
                        bookListViewModel.loadingBooks.observe(viewLifecycleOwner, Observer {
                            if (!it)
                                (bookListRecyclerView.adapter as BookListFullAdapter).notifyDataSetChanged()
                        })
                        context?.getSharedPreferences(
                            getString(R.string.shared_prefs),
                            Context.MODE_PRIVATE
                        )?.let {
                            it.edit {
                                this.putInt(SHARED_PREFS_BOOK_LIST_GRID_VIEW_SIZE, 1)
                            }
                        }
                    } else {
                        bookListViewChangeIcon.setImageResource(R.drawable.single_column_list_view)
                        (bookListRecyclerView.layoutManager as GridLayoutManager).spanCount = 2
                        bookListRecyclerView.adapter = BookListCoverAdapter(bookListViewModel)
                        bookListViewModel.loadingBooks.observe(viewLifecycleOwner, Observer {
                            if (!it)
                                (bookListRecyclerView.adapter as BookListCoverAdapter).notifyDataSetChanged()
                        })
                        context?.getSharedPreferences(
                            getString(R.string.shared_prefs),
                            Context.MODE_PRIVATE
                        )?.let {
                            it.edit {
                                this.putInt(SHARED_PREFS_BOOK_LIST_GRID_VIEW_SIZE, 2)
                            }
                        }
                    }
                }

                bookListSearch.doOnTextChanged { text, _, _, _ ->
                    bookListViewModel.updateBookList(text.toString())
                    bookListRecyclerView.adapter?.notifyDataSetChanged()
                }

                bookListViewModel.userMessage.observe(viewLifecycleOwner, Observer {
                    if (!it.isNullOrEmpty())
                        Snackbar.make(
                            requireView(),
                            it,
                            Snackbar.LENGTH_LONG
                        ).show()
                })
            }
        return binding.root
    }
}

class BookListFullAdapter(
    private val bookListViewModel: BookListViewModel
) :
    RecyclerView.Adapter<BookListFullAdapter.BookItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookItemViewHolder {
        val binding =
            CardBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookItemViewHolder(binding)
    }

    override fun getItemCount() = bookListViewModel.bookList.size

    override fun onBindViewHolder(holder: BookItemViewHolder, position: Int) {
        val book = bookListViewModel.bookList.toList()[position].second
        val bookId = bookListViewModel.bookList.toList()[position].first

        holder.binding.book = book

        bookListViewModel.getBookCover(bookId).downloadUrl.continueWith {
            if (it.isSuccessful) {
                Glide
                    .with(holder.itemView.context)
                    .load(it.result)
                    .error(R.drawable.book_anim)
                    .placeholder(R.drawable.book_anim)
                    .into(holder.binding.cardBookCover)
            } else {
                holder.binding.cardBookCover.setImageDrawable(
                    ContextCompat.getDrawable(
                        holder.itemView.context,
                        R.drawable.book_anim
                    )
                )
            }
        }

        holder.binding.cardBookTags.text = book.tags.joinToString(", ")

        holder.binding.bookCard.setOnClickListener {
            it.findNavController()
                .navigate(
                    TabFragmentDirections.actionTabFragmentToBookReadFragment(
                        bookId,
                        book,
                        bookListViewModel.getBookBookmark(bookId, book.contentType)
                    )
                )
        }

        holder.binding.executePendingBindings()
    }


    inner class BookItemViewHolder(cardBookBinding: CardBookBinding) :
        RecyclerView.ViewHolder(cardBookBinding.root) {
        val binding: CardBookBinding = cardBookBinding
    }
}

class BookListCoverAdapter(
    private val bookListViewModel: BookListViewModel
) :
    RecyclerView.Adapter<BookListCoverAdapter.BookItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookItemViewHolder {
        val binding =
            CardBookCoverBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookItemViewHolder(binding)
    }

    override fun getItemCount() = bookListViewModel.bookList.size

    override fun onBindViewHolder(holder: BookItemViewHolder, position: Int) {
        val book = bookListViewModel.bookList.toList()[position].second
        val bookId = bookListViewModel.bookList.toList()[position].first

        holder.binding.book = book

        bookListViewModel.getBookCover(bookId).downloadUrl.continueWith {
            if (it.isSuccessful) {
                holder.binding.cardBookCover.scaleType = ImageView.ScaleType.MATRIX
                Glide
                    .with(holder.itemView.context)
                    .load(it.result)
                    .error(R.drawable.book_anim)
                    .placeholder(R.drawable.book_anim)
                    .into(holder.binding.cardBookCover)
            } else {
                holder.binding.cardBookCover.scaleType = ImageView.ScaleType.FIT_XY
                holder.binding.cardBookCover.setImageDrawable(
                    ContextCompat.getDrawable(
                        holder.itemView.context,
                        R.drawable.book_anim
                    )
                )
            }
        }

        holder.binding.bookCard.setOnClickListener {
            it.findNavController()
                .navigate(
                    TabFragmentDirections.actionTabFragmentToBookDetailsFragment(
                        bookId,
                        book,
                        bookListViewModel.getBookBookmark(bookId, book.contentType),
                        holder.binding.cardBookCover.drawable.toBitmap()
                    )
                )
        }

        holder.binding.executePendingBindings()
    }


    inner class BookItemViewHolder(cardBookCoverBinding: CardBookCoverBinding) :
        RecyclerView.ViewHolder(cardBookCoverBinding.root) {
        val binding: CardBookCoverBinding = cardBookCoverBinding
    }
}