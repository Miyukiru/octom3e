package io.github.miyukiru.octonya.data

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class GitHubRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(Interceptor { chain ->
            val req = chain.request().newBuilder()
                .apply { if (chain.request().header("Accept") == null)
                    header("Accept", "application/vnd.github+json") }
                .header("X-GitHub-Api-Version", "2022-11-28")
                .apply { TokenCache.token?.let { header("Authorization", "Bearer $it") } }
                .build()
            chain.proceed(req)
        }).build()

    private val api: GitHubApi = Retrofit.Builder().baseUrl("https://api.github.com/")
        .client(client).addConverterFactory(GsonConverterFactory.create()).build()
        .create(GitHubApi::class.java)

    suspend fun me() = api.me()
    suspend fun updateUser(body: Map<String, String?>) = api.updateUser(body)
    suspend fun myRepos() = api.myRepos()
    suspend fun search(q: String) = api.searchRepositories(q)
    suspend fun repository(o: String, r: String) = api.repository(o, r)
    suspend fun issues(o: String, r: String) = api.issues(o, r)
    suspend fun pulls(o: String, r: String) = api.pulls(o, r)
    suspend fun commits(o: String, r: String) = api.commits(o, r)
    suspend fun releases(o: String, r: String) = api.releases(o, r)
    suspend fun notifications() = api.notifications()
    suspend fun forkRepo(o: String, r: String) = api.forkRepo(o, r)
    /** 某仓库的派生列表。 */
    suspend fun forksOf(o: String, r: String): List<Repo> =
        runCatching { api.forks(o, r) }.getOrDefault(emptyList())
    /** 我复刻过的项目：/user/repos 里 fork=true，parent 带原仓库全名。 */
    suspend fun myForks(): List<Repo> =
        runCatching { api.myRepos().filter { it.fork } }.getOrDefault(emptyList())
    suspend fun createRepo(name: String, desc: String, private: Boolean) =
        api.createRepo(mapOf("name" to name, "description" to desc,
            "private" to private, "auto_init" to true))
    /** 调整仓库可见性，返回更新后的 Repo 便于本地列表即时同步。 */
    suspend fun setRepoVisibility(o: String, r: String, private: Boolean): Repo =
        api.setRepoVisibility(o, r, mapOf("private" to private))
    suspend fun deleteRepo(o: String, r: String) = api.deleteRepo(o, r)
    suspend fun putFile(o: String, r: String, path: String, message: String, base64: String,
                        branch: String, sha: String? = null) =
        api.putFile(o, r, path, buildMap {
            put("message", message); put("content", base64); put("branch", branch)
            if (!sha.isNullOrBlank()) put("sha", sha)
        })
    /** 文件内容 + sha（编辑器保存时需要 sha 才能更新已有文件）。 */
    suspend fun fileWithSha(o: String, r: String, path: String, ref: String): Content? =
        runCatching { api.fileContent(o, r, path, ref) }.getOrNull()

    suspend fun workflows(o: String, r: String): List<Workflow> =
        runCatching { api.workflows(o, r).workflows }.getOrDefault(emptyList())
    suspend fun workflowRuns(o: String, r: String): List<WorkflowRun> =
        runCatching { api.workflowRuns(o, r).workflowRuns }.getOrDefault(emptyList())
    suspend fun runJobs(o: String, r: String, id: Long): List<ActionJob> =
        runCatching { api.runJobs(o, r, id).jobs }.getOrDefault(emptyList())
    suspend fun dispatchWorkflow(o: String, r: String, id: Long, ref: String): Boolean =
        runCatching { api.dispatchWorkflow(o, r, id, mapOf("ref" to ref)).isSuccessful }
            .getOrDefault(false)
    /** 作业日志：GitHub 返回重定向，OkHttp 跟随读取纯文本；非文本则明确失败。 */
    suspend fun jobLogs(o: String, r: String, jobId: Long): String? = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url("https://api.github.com/repos/$o/$r/actions/jobs/$jobId/logs")
                .header("Accept", "application/vnd.github+json").build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@runCatching null
                val ct = res.header("Content-Type", "").orEmpty()
                if (ct.contains("zip", true) || ct.contains("application/octet", true)) null
                else res.body?.string()?.take(200_000)
            }
        }.getOrNull()
    }
    suspend fun subject(url: String): com.google.gson.JsonObject? =
        runCatching { api.subject(url) }.getOrNull()
    suspend fun starred(): List<StarredEntry> = api.starred()
    suspend fun followList(user: String?, following: Boolean): List<User> = runCatching {
        if (user.isNullOrBlank()) if (following) api.following() else api.followers()
        else if (following) api.userFollowing(user) else api.userFollowers(user)
    }.getOrDefault(emptyList())
    suspend fun isStarred(o: String, r: String): Boolean = runCatching { api.isStarred(o, r).isSuccessful }.getOrDefault(false)
    suspend fun star(o: String, r: String) = api.star(o, r)
    suspend fun unstar(o: String, r: String) = api.unstar(o, r)
    suspend fun prFiles(o: String, r: String, n: Int) = api.prFiles(o, r, n)
    suspend fun commitFiles(o: String, r: String, sha: String) = api.commitDetail(o, r, sha).files
    suspend fun tree(o: String, r: String, branch: String) = api.tree(o, r, branch)

    /** 仓库里实际存在的多语言 README 路径（默认那份排第一），用于语言切换。 */
    suspend fun readmeVariants(o: String, r: String, ref: String): List<String> = runCatching {
        val default = api.readme(o, r).path
        val root = api.contents(o, r, "", ref)
        (listOf(default) + root.filter {
            it.type == "file" && io.github.miyukiru.octonya.util.isReadmeVariant(it.name)
        }.map { it.path }).filter { it.isNotBlank() }.distinct()
    }.getOrDefault(emptyList())

    suspend fun readme(o: String, r: String): String? = runCatching {
        val raw = api.readme(o, r)
        if (raw.encoding == "base64") decode(raw.content) else raw.content
    }.getOrNull()

    /** contents 对目录返回数组、对单文件返回对象；分别用两个端点解析，避免 Gson 类型冲突。 */
    suspend fun directory(o: String, r: String, path: String, ref: String): List<Content> =
        runCatching { api.contents(o, r, path, ref) }.getOrDefault(emptyList())

    suspend fun file(o: String, r: String, path: String, ref: String): String? = runCatching {
        val resp = api.fileContent(o, r, path, ref)
        if (resp.encoding == "base64") decode(resp.content) else resp.content
    }.getOrNull()

    private fun decode(s: String): String = String(Base64.decode(s.replace("\n", ""), Base64.DEFAULT))

    /** OAuth Device Flow：GitHub 是 form-encoded，且要求 Accept: application/json。 */
    suspend fun deviceCode(clientId: String, scope: String = "repo read:user notifications"): DeviceCode =
        withContext(Dispatchers.IO) {
            val body = FormBody.Builder().add("client_id", clientId).add("scope", scope).build()
            val req = Request.Builder().url("https://github.com/login/device/code")
                .post(body).header("Accept", "application/json").build()
            client.newCall(req).execute().use { res ->
                val j = JSONObject(res.body!!.string())
                if (!res.isSuccessful) throw IllegalStateException(j.optString("error_description", j.optString("error", "请求失败")))
                DeviceCode(j.getString("device_code"), j.getString("user_code"),
                    j.getString("verification_uri"), j.optInt("expires_in", 900), j.optInt("interval", 5))
            }
        }

    suspend fun pollDeviceToken(clientId: String, deviceCode: String): String? = withContext(Dispatchers.IO) {
        val body = FormBody.Builder().add("client_id", clientId).add("device_code", deviceCode)
            .add("grant_type", "urn:ietf:params:oauth:grant-type:device_code").build()
        val req = Request.Builder().url("https://github.com/login/oauth/token")
            .post(body).header("Accept", "application/json").build()
        client.newCall(req).execute().use { res ->
            val j = JSONObject(res.body!!.string())
            j.optString("access_token", "").takeIf { it.isNotBlank() }
        }
    }
}
