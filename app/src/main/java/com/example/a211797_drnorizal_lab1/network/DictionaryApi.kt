package com.example.a211797_drnorizal_lab1.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

// DATA MODELS
data class DictionaryResponse(
    val word: String,
    val meanings: List<Meaning>
)

data class Meaning(
    val partOfSpeech: String,
    val definitions: List<Definition>
)

data class Definition(
    val definition: String
)

// API INTERFACE
interface DictionaryApi {

    @GET("api/v2/entries/en/{word}")
    suspend fun getWord(
        @Path("word") word: String
    ): List<DictionaryResponse>
}

// RETROFIT INSTANCE
object RetrofitInstance {

    private const val BASE_URL =
        "https://api.dictionaryapi.dev/"

    val api: DictionaryApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(DictionaryApi::class.java)
    }
}