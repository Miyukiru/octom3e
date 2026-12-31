package io.github.miyukiru.octonya.data

import com.google.gson.annotations.SerializedName

data class Owner(val login: String = "", @SerializedName("avatar_url") val avatarUrl: String = "")
data class User(
    val login: String = "", val name: String? = null,
    @SerializedName("avatar_url") val avatarUrl: String = "", val bio: String? = null,
    val company: String? = null, val location: String? = null, val blog: String? = null,
    @SerializedName("twitter_username") val twitterUsername: String? = null,
    val followers: Int = 0, val following: Int = 0,
    @SerializedName("public_repos") val publicRepos: Int = 0,
    @SerializedName("html_url") val htmlUrl: String = "")
data class Repo(
    val id: Long = 0, val name: String = "", @SerializedName("full_name") val fullName: String = "",
    val description: String? = null, @SerializedName("stargazers_count") val stars: Int = 0,
    @SerializedName("forks_count") val forks: Int = 0, val language: String? = null,
    @SerializedName("default_branch") val defaultBranch: String = "main",
    @SerializedName("updated_at") val updatedAt: String = "",
    @SerializedName("html_url") val htmlUrl: String = "", val private: Boolean = false,
    val fork: Boolean = false, val parent: Repo? = null,
    val owner: Owner = Owner())
data class SearchResult(@SerializedName("total_count") val totalCount: Int = 0, val items: List<Repo> = emptyList())
data class Issue(val number: Int = 0, val title: String = "", val state: String = "",
                 @SerializedName("html_url") val htmlUrl: String = "", val user: Owner? = null)
data class Readme(val content: String = "", val encoding: String = "", val path: String = "")
data class Content(val name: String = "", val path: String = "", val type: String = "",
                   val sha: String = "", val size: Long = 0, val content: String = "", val encoding: String = "",
                   @SerializedName("download_url") val downloadUrl: String? = null,
                   @SerializedName("html_url") val htmlUrl: String = "")
data class Tree(val tree: List<TreeItem> = emptyList(), val truncated: Boolean = false)
data class TreeItem(val path: String = "", val type: String = "", val size: Long = 0)
data class Commit(val sha: String = "", @SerializedName("html_url") val htmlUrl: String = "",
                  val commit: CommitInfo = CommitInfo(), val author: Owner? = null)
data class CommitInfo(val message: String = "", val author: CommitAuthor = CommitAuthor())
data class CommitAuthor(val name: String = "", val date: String = "")
data class PullRequest(val number: Int = 0, val title: String = "", val state: String = "",
                       @SerializedName("html_url") val htmlUrl: String = "", val user: Owner? = null,
                       @SerializedName("created_at") val createdAt: String = "")
data class Release(val id: Long = 0, @SerializedName("tag_name") val tagName: String = "",
                   val name: String = "", val body: String? = null,
                   @SerializedName("published_at") val publishedAt: String = "",
                   @SerializedName("html_url") val htmlUrl: String = "",
                   @SerializedName("tarball_url") val tarballUrl: String = "",
                   @SerializedName("zipball_url") val zipballUrl: String = "",
                   val assets: List<Asset> = emptyList())
data class Asset(val id: Long = 0, val name: String = "", val size: Long = 0,
                 @SerializedName("browser_download_url") val browserDownloadUrl: String = "")
data class Notification(val id: String? = null, val unread: Boolean = true,
                        val reason: String? = null, @SerializedName("updated_at") val updatedAt: String? = null,
                        val subject: Subject = Subject(), val repository: Repo = Repo())
data class Subject(val title: String? = null, val url: String? = null, val type: String? = null)
data class DiffFile(val filename: String = "", val status: String = "", val additions: Int = 0,
                    val deletions: Int = 0, val patch: String? = null)
data class DeviceCode(val device_code: String = "", val user_code: String = "",
                      val verification_uri: String = "", val expires_in: Int = 900, val interval: Int = 5)

/** 通知对应的内容详情（Issue / PR / Commit / Release 摘要），在 App 内直接查看。 */
data class NotificationDetail(
    val title: String = "", val body: String? = null, val state: String? = null,
    val user: String? = null, val htmlUrl: String? = null, val apiUrl: String? = null,
    val type: String? = null, val repoFullName: String = "",
    val reason: String? = null, val updatedAt: String? = null,
    val loading: Boolean = false
)

/** /user/starred 在 Accept: application/vnd.github.star+json 下返回 {starred_at, repo}。 */
data class StarredEntry(
    @SerializedName("starred_at") val starredAt: String? = null,
    val repo: Repo = Repo()
)

/** GitHub Actions 工作流与运行记录。 */
data class WorkflowList(val workflows: List<Workflow> = emptyList())
data class Workflow(val id: Long = 0, val name: String = "", val state: String = "",
                    val path: String = "")
data class RunList(@SerializedName("workflow_runs") val workflowRuns: List<WorkflowRun> = emptyList())
data class WorkflowRun(val id: Long = 0, val name: String = "", val status: String = "",
                       val conclusion: String? = null, val event: String = "",
                       @SerializedName("html_url") val htmlUrl: String = "",
                       @SerializedName("created_at") val createdAt: String = "",
                       @SerializedName("head_branch") val headBranch: String = "")
data class JobList(val jobs: List<ActionJob> = emptyList())
data class ActionJob(val id: Long = 0, val name: String = "", val status: String = "",
                     val conclusion: String? = null)
