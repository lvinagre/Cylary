package com.cnvbv.cylary.services

import android.view.View
import com.bumptech.glide.Glide
import com.bumptech.glide.Registry
import com.bumptech.glide.annotation.GlideModule
import com.bumptech.glide.module.AppGlideModule
import com.firebase.ui.storage.images.FirebaseImageLoader
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.ktx.storage
import java.io.InputStream

private const val IMAGE_COVER = "cover"
private const val IMAGE_EXTENSION = ".jpg"

/*
 * Object to retrieve data from Storage (Firestore)
 */
object ImageService {
    fun getBookCover(bookId: String, view: View) =
        GlideApp
            .with(view)
            .load(Firebase.storage.getReference("${bookId}/${IMAGE_COVER}${IMAGE_EXTENSION}"))

    fun getContentImage(bookId: String, imageUrl: String, view: View) =
        GlideApp
            .with(view)
            .load(Firebase.storage.getReference("${bookId}/${imageUrl}${IMAGE_EXTENSION}"))
}

@GlideModule
class MyGlideAppModule : AppGlideModule() {

    override fun registerComponents(
        context: android.content.Context,
        glide: Glide,
        registry: Registry
    ) {
        super.registerComponents(context, glide, registry)
        registry.append(
            StorageReference::class.java, InputStream::class.java,
            FirebaseImageLoader.Factory()
        )

    }
}