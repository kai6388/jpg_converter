package com.example.tiffconverter.data.api

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ConverterApiService {

    @GET("health")
    suspend fun health(): Response<Map<String, String>>

    @Multipart
    @POST("api/v1/convert")
    suspend fun convert(
        @Part file: MultipartBody.Part,
        @Part("format") format: RequestBody,
        @Part("quality") quality: RequestBody,
        @Part("lossless") lossless: RequestBody,
    ): Response<ResponseBody>
}
