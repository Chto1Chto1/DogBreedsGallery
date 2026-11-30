package com.example.dogbreedsgallery

import android.content.Context
import com.example.dogbreedsgallery.data.BreedRepository
import com.example.dogbreedsgallery.data.local.AppDatabase
import com.example.dogbreedsgallery.data.local.LocalDataSource
import com.example.dogbreedsgallery.data.remote.RemoteDataSource
import com.example.dogbreedsgallery.data.remote.createDogApi

object AppDependencies {

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val database: AppDatabase by lazy {
        AppDatabase.getInstance(appContext)
    }

    private val dogApi by lazy { createDogApi() }

    val breedRepository: BreedRepository by lazy {
        BreedRepository(
            remoteDataSource = RemoteDataSource(dogApi),
            localDataSource = LocalDataSource(database.breedDao())
        )
    }
}