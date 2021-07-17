package com.lvinagre.cylary

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.doOnLayout
import androidx.core.view.drawToBitmap
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.target.SimpleTarget
import com.bumptech.glide.request.target.Target
import com.bumptech.glide.request.transition.Transition
import com.google.android.material.snackbar.Snackbar
import com.lvinagre.cylary.databinding.CardBookBinding
import com.lvinagre.cylary.databinding.CardBookCoverBinding
import com.lvinagre.cylary.databinding.FragmentBookListBinding
import com.lvinagre.cylary.utils.Preferences
import com.lvinagre.cylary.utils.encodeBitmap
import com.lvinagre.cylary.viewmodels.BookListViewModel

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
                bookListViewModel.getBooks()

                bookListViewModel.loadingBooks.observe(viewLifecycleOwner, Observer {
                    if (!it)
                        bookListRecyclerView.adapter?.notifyDataSetChanged()
                })

                context?.getSharedPreferences(
                    Preferences.SHARED_PREFS,
                    Context.MODE_PRIVATE
                )?.let { sharedPrefs ->
                    setGridSize(
                        sharedPrefs.getInt(Preferences.SHARED_PREFS_BOOK_LIST_GRID_VIEW_SIZE, 1),
                        bookListViewChangeIcon,
                        bookListRecyclerView
                    )
                }

                bookListViewChange.setOnClickListener {
                    if ((bookListRecyclerView.layoutManager as GridLayoutManager).spanCount == 1)
                        setGridSize(2, bookListViewChangeIcon, bookListRecyclerView)
                    else
                        setGridSize(1, bookListViewChangeIcon, bookListRecyclerView)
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

    private fun setGridSize(size: Int, icon: ImageView, bookList: RecyclerView) {
        context?.getSharedPreferences(
            Preferences.SHARED_PREFS,
            Context.MODE_PRIVATE
        )?.let {
            it.edit {
                this.putInt(Preferences.SHARED_PREFS_BOOK_LIST_GRID_VIEW_SIZE, size)
            }
        }

        (bookList.layoutManager as GridLayoutManager).spanCount = size

        when (size) {
            1 -> {
                icon.setImageResource(R.drawable.two_column_list_view)
                bookList.adapter = BookListFullAdapter(bookListViewModel)
            }
            2 -> {
                icon.setImageResource(R.drawable.single_column_list_view)
                bookList.adapter = BookListCoverAdapter(bookListViewModel)
            }
        }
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

    override fun getItemCount() = bookListViewModel.bookList.value?.size ?: 0

    override fun onBindViewHolder(holder: BookItemViewHolder, position: Int) {
        val book = bookListViewModel.bookList.value!!.toList()[position].second
        val bookId = bookListViewModel.bookList.value!!.toList()[position].first

        with(holder) {
            this.binding.book = book

            this.binding.cardBookTags.text = holder.itemView.context.getString(
                R.string.book_details_tags,
                book.tags.joinToString(", ")
            )

            if (position + 1 / 2 == 0) {
                this.binding.bookCard.setCardBackgroundColor(
                    ContextCompat.getColor(
                        this.itemView.context,
                        R.color.primary
                    )
                )
                this.binding.cardBookCover.setCardBackgroundColor(
                    ContextCompat.getColor(
                        this.itemView.context,
                        R.color.primary
                    )
                )
            } else {
                this.binding.bookCard.setCardBackgroundColor(
                    ContextCompat.getColor(
                        this.itemView.context,
                        R.color.accent
                    )
                )
                this.binding.cardBookCover.setCardBackgroundColor(
                    ContextCompat.getColor(
                        this.itemView.context,
                        R.color.accent
                    )
                )
            }

            Glide
                .with(this.itemView.context)
                .load(
                    this.itemView.context.resources.getIdentifier(
                        "flag_${book.language}",
                        "drawable",
                        this.itemView.context.packageName
                    )
                )
                .into(this.binding.bookDetailsLanguage)

            bookListViewModel.getBookCover(bookId).downloadUrl.continueWith {
                if (it.isSuccessful) {
                    Glide
                        .with(this.itemView.context)
                        .asBitmap()
                        .load(it.result)
                        .placeholder(R.drawable.book_placeholder)
                        .listener(object : RequestListener<Bitmap> {
                            override fun onLoadFailed(
                                e: GlideException?,
                                model: Any?,
                                target: Target<Bitmap>?,
                                isFirstResource: Boolean
                            ): Boolean {
                                binding.bookCard.setOnClickListener {
                                    it.findNavController()
                                        .navigate(
                                            TabFragmentDirections.actionTabFragmentToBookReadFragment(
                                                bookId,
                                                book,
                                                bookListViewModel.getBookBookmark(bookId),
                                                encodeBitmap(
                                                    AppCompatResources.getDrawable(
                                                        it.context,
                                                        R.drawable.book_cover_image
                                                    )!!.toBitmap(),
                                                    Bitmap.CompressFormat.PNG
                                                )
                                            )
                                        )
                                }
                                return false
                            }

                            override fun onResourceReady(
                                resource: Bitmap?,
                                model: Any?,
                                target: Target<Bitmap>?,
                                dataSource: DataSource?,
                                isFirstResource: Boolean
                            ): Boolean {
                                resource?.let { resource ->
                                    binding.bookCard.setOnClickListener {
                                        it.findNavController()
                                            .navigate(
                                                TabFragmentDirections.actionTabFragmentToBookReadFragment(
                                                    bookId,
                                                    book,
                                                    bookListViewModel.getBookBookmark(bookId),
                                                    encodeBitmap(
                                                        resource,
                                                        Bitmap.CompressFormat.PNG
                                                    )
                                                )
                                            )
                                    }
                                }
                                return false
                            }
                        })
                        .into(this.binding.cardBookCoverImage)
                } else {
                    Glide
                        .with(this.itemView.context)
                        .asBitmap()
                        .load(R.drawable.book_cover_image)
                        .placeholder(R.drawable.book_placeholder)
                        .into(object : CustomTarget<Bitmap>() {
                            override fun onResourceReady(
                                resource: Bitmap,
                                transition: Transition<in Bitmap>?
                            ) {
                                binding.cardBookCoverImage.setImageBitmap(resource)
                                binding.bookCard.setOnClickListener {
                                    it.findNavController()
                                        .navigate(
                                            TabFragmentDirections.actionTabFragmentToBookReadFragment(
                                                bookId,
                                                book,
                                                bookListViewModel.getBookBookmark(bookId),
                                                encodeBitmap(
                                                    resource,
                                                    Bitmap.CompressFormat.PNG
                                                )
                                            )
                                        )
                                }
                            }

                            override fun onLoadCleared(placeholder: Drawable?) {}
                        })
                }
            }

            this.binding.executePendingBindings()
        }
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

    override fun getItemCount() = bookListViewModel.bookList.value?.size ?: 0

    override fun onBindViewHolder(holder: BookItemViewHolder, position: Int) {
        val book = bookListViewModel.bookList.value!!.toList()[position].second
        val bookId = bookListViewModel.bookList.value!!.toList()[position].first

        with(holder) {
            this.binding.book = book

            Glide
                .with(this.itemView.context)
                .load(
                    this.itemView.context.resources.getIdentifier(
                        "flag_${book.language}",
                        "drawable",
                        this.itemView.context.packageName
                    )
                )
                .into(this.binding.cardBookLanguage)

            bookListViewModel.getBookCover(bookId).downloadUrl.continueWith {
                if (it.isSuccessful) {
                    Glide
                        .with(this.itemView.context)
                        .asBitmap()
                        .load(it.result)
                        .placeholder(R.drawable.book_placeholder)
                        .error(R.drawable.book_cover_image)
                        .listener(object : RequestListener<Bitmap> {
                            override fun onLoadFailed(
                                e: GlideException?,
                                model: Any?,
                                target: Target<Bitmap>?,
                                isFirstResource: Boolean
                            ): Boolean {
                                binding.cardBookCoverTitle.visibility = View.VISIBLE
                                binding.bookCard.setOnClickListener {
                                    it.findNavController()
                                        .navigate(
                                            TabFragmentDirections.actionTabFragmentToBookDetailsFragment(
                                                bookId,
                                                book,
                                                bookListViewModel.getBookBookmark(bookId),
                                                encodeBitmap(
                                                    AppCompatResources.getDrawable(
                                                        it.context,
                                                        R.drawable.book_cover_image
                                                    )!!.toBitmap(),
                                                    Bitmap.CompressFormat.PNG
                                                )
                                            )
                                        )
                                }
                                return false
                            }

                            override fun onResourceReady(
                                resource: Bitmap?,
                                model: Any?,
                                target: Target<Bitmap>?,
                                dataSource: DataSource?,
                                isFirstResource: Boolean
                            ): Boolean {
                                resource?.let { resource ->
                                    binding.cardBookCoverTitle.visibility = View.GONE
                                    binding.bookCard.setOnClickListener {
                                        it.findNavController()
                                            .navigate(
                                                TabFragmentDirections.actionTabFragmentToBookDetailsFragment(
                                                    bookId,
                                                    book,
                                                    bookListViewModel.getBookBookmark(bookId),
                                                    encodeBitmap(
                                                        resource,
                                                        Bitmap.CompressFormat.PNG
                                                    )
                                                )
                                            )
                                    }
                                }
                                return false
                            }
                        })
                        .into(this.binding.cardBookCover)
                } else {
                    Glide
                        .with(this.itemView.context)
                        .asBitmap()
                        .load(R.drawable.book_cover_image)
                        .placeholder(R.drawable.book_placeholder)
                        .into(object : CustomTarget<Bitmap>() {
                            override fun onResourceReady(
                                resource: Bitmap,
                                transition: Transition<in Bitmap>?
                            ) {
                                binding.cardBookCover.setImageBitmap(resource)
                                binding.cardBookCoverTitle.visibility = View.VISIBLE
                                binding.bookCard.setOnClickListener {
                                    it.findNavController()
                                        .navigate(
                                            TabFragmentDirections.actionTabFragmentToBookDetailsFragment(
                                                bookId,
                                                book,
                                                bookListViewModel.getBookBookmark(bookId),
                                                encodeBitmap(
                                                    resource,
                                                    Bitmap.CompressFormat.PNG
                                                )
                                            )
                                        )
                                }
                            }

                            override fun onLoadCleared(placeholder: Drawable?) {}
                        })
                }
            }

            this.binding.executePendingBindings()
        }
    }


    inner class BookItemViewHolder(cardBookCoverBinding: CardBookCoverBinding) :
        RecyclerView.ViewHolder(cardBookCoverBinding.root) {
        val binding: CardBookCoverBinding = cardBookCoverBinding
    }
}