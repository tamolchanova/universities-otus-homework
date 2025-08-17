import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.transaction

object Universities : Table() {
  val id = integer("id").autoIncrement()
  val name = varchar("name", 512)
  val country = varchar("country", 128)
  val alphaTwoCode = varchar("alpha_two_code", 4)
  val domains = varchar("domains", 255) // или TEXT, если много доменов
  val webPages = varchar("web_pages", 512) // аналогично
  val stateProvince = varchar("state_province", 128).nullable()

  override val primaryKey = PrimaryKey(id)
}

class UniversityDao {
  init {
    connect()
    createTable()
  }

  private fun connect() {
    Database.connect(
      url = "jdbc:postgresql://localhost:5432/university_db",
      driver = "org.postgresql.Driver",
      user = "university_user",
      password = "university_pass"
    )
  }

  private fun createTable() {
    transaction {
      SchemaUtils.createMissingTablesAndColumns(Universities)
    }
  }

  fun insert(university: University) {
    transaction {
      Universities.insert {
        it[name] = university.name
        it[country] = university.country
        it[alphaTwoCode] = university.alpha_two_code
        it[domains] = university.domains.joinToString(",")
        it[webPages] = university.web_pages.joinToString(",")
        it[stateProvince] = university.`state-province`
      }
    }
  }

  fun searchByName(query: String): List<University> {
    return transaction {
      Universities.select { Universities.name like "%$query%" }
        .map {
          University(
            name = it[Universities.name],
            country = it[Universities.country],
            alpha_two_code = it[Universities.alphaTwoCode],
            domains = it[Universities.domains].split(","),
            web_pages = it[Universities.webPages].split(","),
            `state-province` = it[Universities.stateProvince]
          )
        }
    }
  }

  fun deleteAll() {
    transaction {
      Universities.deleteAll()
      println("🗑️ Все записи о вузах удалены из базы данных.")
    }
  }
}