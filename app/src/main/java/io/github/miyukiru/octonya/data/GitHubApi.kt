package io.github.miyukiru.octonya.data

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Headers
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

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
    /** 当前用户 star 过的仓库，按收藏时间倒序。 */
    /** 某仓库的派生列表（谁复刻了它），按创建时间倒序。 */
    @GET("repos/{owner}/{repo}/forks") suspend fun forks(@Path("owner") o: String,
                                                         @Path("repo") r: String,
                                                         @Query("sort") sort: String = "newest",
                                                         @Query("per_page") n: Int = 50): List<Repo>
    /** Fork 复刻：返回新仓库对象。 */
    @POST("repos/{owner}/{repo}/forks") suspend fun forkRepo(@Path("owner") o: String,
                                                              @Path("repo") r: String): Repo
    /** 在当前用户名下新建仓库。 */
    @POST("user/repos") suspend fun createRepo(
        @Body body: Map<String, @JvmSuppressWildcards Any>): Repo
    /** 修改仓库可见性（private=true 私密 / false 公开），需 repo 或 delete_repo 权限。 */
    @PATCH("repos/{owner}/{repo}") suspend fun setRepoVisibility(
        @Path("owner") o: String, @Path("repo") r: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>): Repo
    /** 删除仓库：GitHub 要求 delete_repo scope 或相应细粒度权限。 */
    @DELETE("repos/{owner}/{repo}") suspend fun deleteRepo(
        @Path("owner") o: String, @Path("repo") r: String): retrofit2.Response<Unit>
    /** Contents API 单文件提交（创建或更新），content 为 base64。 */
    @PUT("repos/{owner}/{repo}/contents/{path}") suspend fun putFile(
        @Path("owner") o: String, @Path("repo") r: String,
        @Path("path", encoded = true) path: String,
        @Body body: Map<String, @JvmSuppressWildcards String>): retrofit2.Response<Unit>
    /** star+json 才会带 starred_at（收藏时间）。 */
    @Headers("Accept: application/vnd.github.star+json")
    @GET("user/starred") suspend fun starred(@Query("per_page") perPage: Int = 100,
                                              @Query("sort") sort: String = "created",
                                              @Query("direction") direction: String = "desc"): List<StarredEntry>
    /** 204 表示已 star，404 表示未 star。 */
    @GET("user/starred/{owner}/{repo}") suspend fun isStarred(@Path("owner") o: String,
                                                               @Path("repo") r: String): retrofit2.Response<Unit>
    @PUT("user/starred/{owner}/{repo}") suspend fun star(@Path("owner") o: String,
                                                          @Path("repo") r: String): retrofit2.Response<Unit>
    @DELETE("user/starred/{owner}/{repo}") suspend fun unstar(@Path("owner") o: String,
                                                               @Path("repo") r: String): retrofit2.Response<Unit>
    /** 通知 subject 详情：url 来自 /notifications 的 subject.url，直接原样请求。 */
    @GET suspend fun subject(@Url url: String): com.google.gson.JsonObject
    /** 当前用户的粉丝 / 关注列表（也可查指定用户）。 */
    @GET("user/followers") suspend fun followers(@Query("per_page") n: Int = 100): List<User>
    @GET("user/following") suspend fun following(@Query("per_page") n: Int = 100): List<User>
    @GET("users/{user}/followers") suspend fun userFollowers(@Path("user") user: String,
                                                              @Query("per_page") n: Int = 100): List<User>
    @GET("users/{user}/following") suspend fun userFollowing(@Path("user") user: String,
                                                              @Query("per_page") n: Int = 100): List<User>
    /** Actions：工作流列表、手动触发、运行记录与作业。 */
    @GET("repos/{owner}/{repo}/actions/workflows")
    suspend fun workflows(@Path("owner") o: String, @Path("repo") r: String): WorkflowList
    @POST("repos/{owner}/{repo}/actions/workflows/{id}/dispatches")
    suspend fun dispatchWorkflow(@Path("owner") o: String, @Path("repo") r: String,
                                 @Path("id") id: Long,
                                 @Body body: Map<String, @JvmSuppressWildcards Any>): retrofit2.Response<Unit>
    @GET("repos/{owner}/{repo}/actions/runs")
    suspend fun workflowRuns(@Path("owner") o: String, @Path("repo") r: String,
                             @Query("per_page") n: Int = 20): RunList
    @GET("repos/{owner}/{repo}/actions/runs/{id}/jobs")
    suspend fun runJobs(@Path("owner") o: String, @Path("repo") r: String,
                        @Path("id") id: Long): JobList
    @GET("notifications") suspend fun notifications(@Query("all") all: Boolean = false,
                                                    @Query("per_page") n: Int = 50): List<Notification>
}
data class CommitDetail(val sha: String = "", val files: List<DiffFile> = emptyList())
