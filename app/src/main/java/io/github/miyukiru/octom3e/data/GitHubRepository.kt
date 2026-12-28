package io.github.miyukiru.octom3e.data

import android.util.Base64
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class GitHubRepository {
    private val api: GitHubApi = Retrofit.Builder()
        .baseUrl("https://api.github.com/")
        .client(
            OkHttpClient.Builder()
                .addInterceptor(Interceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("Accept", "application/vnd.github+json")
                        .header("X-GitHub-Api-Version", "2022-11-28")
                        .apply {
                            TokenCache.token?.let { header("Authorization", "Bearer $it") }
                        }
                        .build()
                    chain.proceed(request)
                })
                .build()
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(GitHubApi::class.java)

    suspend fun me(): User = api.me()
    suspend fun myRepos(): List<Repo> = api.myRepos()
    suspend fun search(q: String): SearchResult = api.searchRepositories(q)
    suspend fun repository(owner: String, name: String): Repo = api.repository(owner, name)
    suspend fun issues(owner: String, name: String): List<Issue> = api.issues(owner, name)
    suspend fun readme(owner: String, name: String): String? = runCatching {
        val raw = api.readme(owner, name)
        if (raw.encoding == "base64") {
            String(Base64.decode(raw.content, Base64.DEFAULT))
        } else raw.content
    }.getOrNull()
}
