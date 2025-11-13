package com.learning.PageGenerators


import com.learning.dataclasses.GitHubUserRepoList
import com.learning.dataclasses.GhRepoData
import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.headers
import kotlinx.html.stream.createHTML
import kotlinx.html.*

class GhHelper (
    val client: HttpClient
){
    suspend fun getReposForUser(username: String): String{
        try {
            val repos: List<GitHubUserRepoList> = client.get("https://api.github.com/users/${username}/repos") {
                headers {
                    append("X-GitHub-Api-Version", "2022-11-28")
                }
            }.body()

            val bodyContent = createHTML().body {
                h1 {

                    +"$username's Public Repos"
                }

                ul {
                    for (repo in repos) {
                        li {
                            p { +"ID: ${repo.id}" }
                            p { +"Name: ${repo.name}" }
                            p {
                                +"URL: "
                                a(href = repo.html_url) { +repo.html_url }
                            }
                            hr {}
                        }
                    }
                }
            }
            return bodyContent
        } catch (e: Error){
            throw e
        }
    }
    suspend fun getUserRepo(username: String, repo: String): String{
        val apiURL = "https://api.github.com/repos/${username}/${repo}/contents"
        try {
            val repoContents: List<GhRepoData> = client.get(apiURL) {
                headers {
                    append("X-GitHub-Api-Version", "2022-11-28")
                }
            }.body()
            val bodyContent = createHTML().body{
                h1{
                    +"$username -> $repo"
                }
                for(contentItem in repoContents){
                    ul {
                        li{
                            p{
                                +("Name: " + contentItem.name)
                            }
                            p{
                                +("Path: " + contentItem.path)
                            }
                            p{
                                +("Size: " + contentItem.size.toString())
                            }
                            p{
                                +("URL: " + contentItem.url)
                            }
                            if (contentItem.download_url != null){
                                p{
                                   +("DownloadURL: " + contentItem.download_url)
                                }
                            }else{
                                p {
                                    +"_Links: "
                                    ul {
                                        style = "list-style-type: none"
                                        li {
                                            p {
                                                +("self: " + contentItem._links.self)
                                            }
                                            p {
                                                +("git: " + contentItem._links.git)
                                            }
                                            p {
                                                +("links: " + contentItem._links.html)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    hr{}
                }
            }

            return bodyContent
        } catch (e: Error){
            throw e
        }
    }
}