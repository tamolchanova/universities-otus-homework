import kotlinx.coroutines.runBlocking
import java.io.IOException

fun main() = runBlocking {
  var country: String
  var universities: List<University> = emptyList()
  var validInput = false

  do {
    println("🌍 Введите страну для поиска вузов:")
    country = readln().trim()

    if (country.isEmpty()) {
      println("❌ Страна не может быть пустой. Попробуйте ещё раз.")
      continue
    }

    try {
      universities = fetchUniversitiesByCountry(country)
      if (universities.isEmpty()) {
        println("❌ По стране \"$country\" не найдено ни одного вуза. Попробуйте другую страну.")
      } else {
        validInput = true
      }
    } catch (e: IOException) {
      println("🌐 Не удалось подключиться к серверу. Проверьте подключение к интернету.")
    } catch (e: kotlinx.serialization.SerializationException) {
      println("⚠️ Ошибка обработки данных от сервера: ${e.message}")
    } catch (e: Exception) {
      println("❌ Произошла ошибка: ${e.message}")
    }

  } while (!validInput)

  println("✅ Найдено вузов: ${universities.size}")
  val dao = UniversityDao()
  universities.forEach { dao.insert(it) }

  println("🔍 Вы можете искать вузы по названию.")

  while (true) {
    println("Введите часть названия вуза (или 'exit' для выхода):")
    val query = readlnOrNull() ?: continue
    if (query.lowercase() == "exit") break

    val results = dao.searchByName(query)
    if (results.isEmpty()) {
      println("❌ Ничего не найдено.")
    } else {
      println("✅ Найденные вузы:")
      results.forEach { println(" - ${it.name}") }
    }
  }

  dao.deleteAll()
  println("👋 Программа завершена.")
}