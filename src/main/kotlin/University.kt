import kotlinx.serialization.Serializable

@Serializable
data class University(
  val name: String,
  val country: String,
  val alpha_two_code: String,
  val domains: List<String>,
  val web_pages: List<String>,
  val `state-province`: String?
)