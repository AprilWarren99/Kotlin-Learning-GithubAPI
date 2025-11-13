package com.learning

import com.learning.PageGenerators.GhHelper
import io.ktor.client.*
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.routing.*
import io.ktor.server.html.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.job
import kotlinx.serialization.json.Json
import kotlinx.html.*
import kotlinx.html.stream.createHTML


fun Application.configureRouting() {
    routing {
        // Static plugin. Try to access `/static/index.html`
        staticResources("/static", "static")
        val client = HttpClient(CIO) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        //Close the client when application shuts down
        coroutineContext.job.invokeOnCompletion {
            client.close()
        }
        get("/"){
            print("Root path")
        }
        get("/getgithubrepos/{username}") {
            print("mesg")
            var content = StringBuilder()
            var username = call.parameters["username"]
            if(username==null){
                call.respondHtml(HttpStatusCode.ExpectationFailed) {
                    head {
                        title { +"Github Repos" }
                    }
                    body {
                        +"Please provide a username"
                    }
                }
                return@get
            }else{
                try {
                    content.append(GhHelper(client).getReposForUser(username = username))
                } catch (e: Exception){
                    content.append(createHTML().p{+"Could not get Github Data"})
                    content.append(createHTML().p{+"Error: $e"})
                }
                call.respondHtml (HttpStatusCode.OK){
                    head{
                        title{
                            +"Github Projects"
                        }
                    }
                    body{
                        unsafe {
                            +content.toString()
                        }
                    }
                }
            }
        }
        get("/getrepo/{username}/{repoName}"){
            var content = StringBuilder()
            val username = call.pathParameters["username"]
            val repoName = call.pathParameters["repoName"]

            if(username == null || repoName == null){
                content.append(createHTML().p{+"Did not recieve appropriate parameters"})
            }else{
                try{
                    content.append(GhHelper(client).getUserRepo(username, repoName))
                }catch (e: Error){
                    content.append(createHTML().p{+"Error getting data from Github"})
                    content.append(createHTML().p{+"Error: $e"})
                }
            }

            call.respondHtml {
                head {
                    title{
                        +"GetRepo"
                    }
                }
                body {
                    unsafe{
                        +content.toString()
                    }
                }
            }
        }
    }
}
