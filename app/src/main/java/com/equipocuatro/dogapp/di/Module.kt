package com.equipocuatro.dogapp.di

import android.content.Context
import androidx.room.Room
import com.equipocuatro.dogapp.data.CitaDB
import com.equipocuatro.dogapp.data.CitaDao
import com.equipocuatro.dogapp.utils.Constants.BASE_URL
import com.equipocuatro.dogapp.utils.Constants.NAME_BD
import com.equipocuatro.dogapp.webservice.ApiService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object Module {

    @Singleton
    @Provides
    fun provideCitaDB(@ApplicationContext context: Context): CitaDB {
        return Room.databaseBuilder(
            context,
            CitaDB::class.java,
            NAME_BD
        ).build()
    }

    @Singleton
    @Provides
    fun provideCitaDao(citaDB: CitaDB): CitaDao {
        return citaDB.citaDao()
    }

    @Singleton
    @Provides
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Singleton
    @Provides
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    @Singleton
    @Provides
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    @Singleton
    @Provides
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }
}
