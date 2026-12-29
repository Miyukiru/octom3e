package io.github.miyukiru.octonya.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

interface GitHubApi {
    @GET("user") suspend fun me(): User
    @PATCH("user") suspend fun updateUser(@Body body: Map<String, @JvmSuppressWildcards String?>): User
    @GET("user/repos") suspend fun myRepos(@Query("per_page") perPage: Int = 100,
                                           @Query("sort") sort: String = "updated"): List<Repo>
    @GET("search/repositories") suspend fun searchRepositories(@Query("q") q: String,
                                                               @Query("per_page") perPage: Int = 30): SearchResult
    @GET("repos/{owner}/{repo}") suspend fun repository(@Path("owner") owner: String, @Path("repo") repo: String): Repo
    @GET("repos/{owner}/{repo}/issues") suspend fun issues(@Path("owner") o: String, @Path("repo") r: String,
                                                           @Query("state") state: String = "open"): List<Issue>
    @GET("repos/{owner}/{repo}/pulls") suspend fun pulls(@Path("owner") o: String, @Path("repo") r: String,
                                                         @Query("state") state: String = "open"): List<PullRequest>
    @GET("repos/{owner}/{repo}/commits") suspend fun commits(@Path("owner") o: String, @Path("repo") r: String,
                                                             @Query("per_page") n: Int = 30): List<Commit>
    @GET("repos/{owner}/{repo}/releases") suspend fun releases(@Path("owner") o: String, @Path("repo") r: String): List<Release>
    @GET("repos/{owner}/{repo}/readme") suspend fun readme(@Path("owner") o: String, @Path("repo") r: String): Readme
    @GET("repos/{owner}/{repo}/contents/{path}") suspend fun contents(@Path("owner") o: String, @Path("repo") r: String,
                                                                      @Path("path", encoded = true) path: String,
                                                                      @Query("ref") ref: String): List<Content>
    @GET("repos/{owner}/{repo}/contents/{path}") suspend fun fileContent(@Path("owner") o: String, @Path("repo") r: String,
                                                                        @Path("path", encoded = true) path: String,
                                                                        @Query("ref") ref: String): Content
    @GET("repos/{owner}/{repo}/git/trees/{branch}") suspend fun tree(@Path("owner") o: String, @Path("repo") r: String,
                                                                    @Path("branch") branch: String,
                                                                    @Query("recursive") recursive: Int = 1): Tree
    @GET("repos/{owner}/{repo}/pulls/{n}/files") suspend fun prFiles(@Path("owner") o: String, @Path("repo") r: String,
                                                                     @Path("n") n: Int): List<DiffFile>
    @GET("repos/{owner}/{repo}/commits/{sha}") suspend fun commitDetail(@Path("owner") o: String, @Path("repo") r: String,
                                                                        @Path("sha") sha: String): CommitDetail
    @GET("notifications") suspend fun notifications(@Query("all") all: Boolean = false,
                                                    @Query("per_page") n: Int = 50): List<Notification>
}
data class CommitDetail(val sha: String = "", val files: List<DiffFile> = emptyList())
