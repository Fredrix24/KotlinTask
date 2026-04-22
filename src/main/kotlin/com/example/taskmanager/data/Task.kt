import java.time.LocalDateTime
import java.util.UUID

data class Task(
    val id: String = UUID.randomUUID().toString(),
    var title: String,
    var description: String,
    var priority: Priority,
    var isDone: Boolean = false,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class Priority(val value: Int) {
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    CRITICAL(4);

    companion object {
        fun fromInt(value: Int): Priority {
            return values().firstOrNull { it.value == value } ?: HIGH
        }
    }
}