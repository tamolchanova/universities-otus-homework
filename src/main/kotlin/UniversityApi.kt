import io.ktor.client.*
import io.ktor.client.call.body
import io.ktor.client.engine.cio.*
import io.ktor.client.request.*
import io.ktor.http.*
import kotlinx.serialization.json.Json

suspend fun fetchUniversitiesByCountry(country: String): List<University> {
  val client = HttpClient(CIO)

  return try {
    val response = client.get("http://universities.hipolabs.com/search") {
      parameter("country", country)
      accept(ContentType.Application.Json)
    }

    val responseBody = response.body<String>()
    Json.decodeFromString(responseBody)
  } catch (e: Exception) {
    println("⚠️ Ошибка при получении данных: ${e.message}")
    emptyList()
  } finally {
    client.close()
  }
}