package com.mago.citasmedicas.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    /*
     * 10.0.2.2 permite que el emulador de Android
     * se comunique con la computadora.
     */
    private const val BASE_URL = "http://10.181.113.65:5000/"

    val citasApi: CitasApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CitasApi::class.java)
    }
}