package io.github.miyukiru.octom3e.data

import com.google.gson.annotations.SerializedName

data class Owner(
    val login: String = "",
    @SerializedName("avatar_url") val avatarUrl: String = ""
)

data class User(
    val login: String = "",
    val name: String? = null,
    @SerializedName("avatar_url") val avatarUrl: String = "",
    val bio: String? = null,
    val followers: Int = 0,
    val following: Int = 0,
    @SerializedName("public_repos") val publicRepos: Int = 0,
    @SerializedName("html_url") val htmlUrl: String = ""
)

data class Repo(
    val id: Long = 0,
    val name: String = "",
    @SerializedName("full_name") val fullName: String = "",
    val description: String? = null,
    @SerializedName("stargazers_count") val stars: Int = 0,
    @SerializedName("forks_count") val forks: Int = 0,
    val language: String? = null,
    @SerializedName("updated_at") val updatedAt: String = "",
    @SerializedName("html_url") val htmlUrl: String = "",
    val private: Boolean = false,
    val owner: Owner = Owner()
)

data class SearchResult(
    @SerializedName("total_count") val totalCount: Int = 0,
    val items: List<Repo> = emptyList()
)

data class Issue(
    val number: Int = 0,
    val title: String = "",
    val state: String = "",
    @SerializedName("html_url") val htmlUrl: String = "",
    val user: Owner? = null
)

data class Readme(
    val content: String = "",
    val encoding: String = ""
)
