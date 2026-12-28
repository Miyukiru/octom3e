package io.github.miyukiru.octom3e.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface GitHubApi {
    @GET("user")
    suspend fun me(): User

    @GET("user/repos")
    suspend fun myRepos(
        @Query("per_page") perPage: Int = 100,
        @Query("sort") sort: String = "updated"
    ): List<Repo>

    @GET("search/repositories")
    suspend fun searchRepositories(
        @Query("q") query: String,
        @Query("per_page") perPage: Int = 30
    ): SearchResult

    @GET("repos/{owner}/{repo}")
    suspend fun repository(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Repo

    @GET("repos/{owner}/{repo}/issues")
    suspend fun issues(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("state") state: String = "open",
        @Query("per_page") perPage: Int = 20
    ): List<Issue>

    @GET("repos/{owner}/{repo}/readme")
    suspend fun readme(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): Readme
}
