package com.laioffer

import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.http.content.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.net.URL
import javax.swing.plaf.metal.MetalBorders.PaletteBorder

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint = true
        })
    }
    // TODO: adding the routing configuration here
    routing {
        get("/") {
            call.respondText("Hello World!")
        }

        get(path= "/feed"){
            val feedJson: URL? = this::class.java.classLoader.getResource("feed.json")
            val jsonString = feedJson?.readText()
            call.respondText(jsonString ?: "")
        }

        get(path= "/playlists"){
            val jsonString = this::class.java.classLoader.getResource("playlists.json")?.readText()
            call.respondText(jsonString ?: "")
        }

        get(path= "/playlist/{id}") {

            val jsonString = this.javaClass.classLoader.getResource("playlists.json")?.readText()

            jsonString?.let {
                val playlists: List<Playlist> = Json.decodeFromString(ListSerializer(Playlist.serializer()), jsonString)

                val id = call.parameters["id"]
                val playlist = playlists.firstOrNull { item -> item.id.toString() == id}
                call.respondNullable(playlist)
            }?: call.respondText("No playlists found!")
        }

        static("/") {
            staticBasePackage = "static"
            static("songs") {
                resources("songs")
            }
        }

    }
}

@Serializable
data class Playlist(
    val id: Long,
    val songs: List<Song>
)

@Serializable
data class Song(
    val name: String,
    val lyric: String,
    val src: String,
    val length: String
)