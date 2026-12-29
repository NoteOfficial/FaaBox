package com.tkofficial.faabox.data.remote.api

import com.tkofficial.faabox.data.remote.dto.ApiEnvelope
import com.tkofficial.faabox.data.remote.dto.HealthDataDto
import com.tkofficial.faabox.data.remote.dto.HomeDataDto
import com.tkofficial.faabox.data.remote.dto.PagedItemsDataDto
import com.tkofficial.faabox.data.remote.dto.SeasonsDataDto
import com.tkofficial.faabox.data.remote.dto.StaffDataDto
import com.tkofficial.faabox.data.remote.dto.StreamsDataDto
import com.tkofficial.faabox.data.remote.dto.SuggestDataDto
import com.tkofficial.faabox.data.remote.dto.TitleDetailDataDto
import com.tkofficial.faabox.data.remote.dto.TrendingDataDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface FaaBoxApiService {

    @GET("api/health")
    suspend fun getHealth(): ApiEnvelope<HealthDataDto>

    @GET("api/home")
    suspend fun getHome(): ApiEnvelope<HomeDataDto>

    @GET("api/trending")
    suspend fun getTrending(): ApiEnvelope<TrendingDataDto>

    @GET("api/browse")
    suspend fun browse(
        @Query("genre") genre: String? = null,
        @Query("country") country: String? = null,
        @Query("year") year: String? = null,
        @Query("sort") sort: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): ApiEnvelope<PagedItemsDataDto>

    @GET("api/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): ApiEnvelope<PagedItemsDataDto>

    @GET("api/suggest")
    suspend fun suggest(
        @Query("q") query: String
    ): ApiEnvelope<SuggestDataDto>

    @GET("api/title/{id}")
    suspend fun getTitleDetail(
        @Path("id") id: String
    ): ApiEnvelope<TitleDetailDataDto>

    @GET("api/seasons/{id}")
    suspend fun getSeasons(
        @Path("id") id: String
    ): ApiEnvelope<SeasonsDataDto>

    @GET("api/related/{id}")
    suspend fun getRelated(
        @Path("id") id: String
    ): ApiEnvelope<PagedItemsDataDto>

    @GET("api/staff/{id}")
    suspend fun getStaffDetail(
        @Path("id") id: String
    ): ApiEnvelope<StaffDataDto>

    @GET("api/staff/{id}/works")
    suspend fun getStaffWorks(
        @Path("id") id: String,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): ApiEnvelope<PagedItemsDataDto>

    @GET("api/streams/{id}")
    suspend fun getStreams(
        @Path("id") id: String,
        @Query("season") season: Int = 0,
        @Query("episode") episode: Int = 0
    ): ApiEnvelope<StreamsDataDto>
}
