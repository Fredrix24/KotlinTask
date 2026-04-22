import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type as JavaReflectType

import com.google.gson.*
import java.lang.reflect.Type

class TaskRepository {
    private val tasks = mutableListOf<Task>()
    private val logFile = File("error.log")
    private val dataFile = File("tasks.json")

    private val gson: Gson = GsonBuilder()
        .registerTypeAdapter(LocalDateTime::class.java, LocalDateTimeSerializer())
        .registerTypeAdapter(LocalDateTime::class.java, LocalDateTimeDeserializer())
        .create()

    init {
        loadTasksFromFile()
    }

    fun addTask(title: String, description: String, priority: Priority): Task {
        val newTask = Task(title = title, description = description, priority = priority)
        tasks.add(newTask)
        return newTask
    }

    fun getTaskById(id: String): Task? {
        return tasks.find { it.id == id }
    }

    fun getAllTasks(): List<Task> {
        return tasks.toList()
    }

    fun updateTask(
        id: String,
        newTitle: String? = null,
        newDescription: String? = null,
        newPriority: Priority? = null,
        newIsDone: Boolean? = null
    ): Boolean {
        val task = getTaskById(id) ?: return false
        task.apply {
            if (newTitle != null) this.title = newTitle
            if (newDescription != null) this.description = newDescription
            if (newPriority != null) this.priority = newPriority
            if (newIsDone != null) this.isDone = newIsDone
        }
        return true
    }

    fun deleteTask(id: String): Boolean {
        val task = getTaskById(id) ?: return false
        tasks.remove(task)
        return true
    }

    fun searchTasks(
        titleQuery: String? = null,
        priorityQuery: Priority? = null,
        isDoneQuery: Boolean? = null
    ): List<Task> {
        var result = tasks.toList()

        if (titleQuery != null) {
            result = result.filter { it.title.contains(titleQuery, ignoreCase = true) }
        }
        if (priorityQuery != null) {
            result = result.filter { it.priority == priorityQuery }
        }
        if (isDoneQuery != null) {
            result = result.filter { it.isDone == isDoneQuery }
        }
        return result
    }

    fun sortTasks(sortBy: SortCriteria, order: SortOrder): List<Task> {
        return when (sortBy) {
            SortCriteria.CREATED_AT -> if (order == SortOrder.ASC) {
                tasks.sortedBy { it.createdAt }
            } else {
                tasks.sortedByDescending { it.createdAt }
            }
            SortCriteria.PRIORITY -> if (order == SortOrder.ASC) {
                tasks.sortedBy { it.priority.value }
            } else {
                tasks.sortedByDescending { it.priority.value }
            }
            SortCriteria.TITLE -> if (order == SortOrder.ASC) {
                tasks.sortedBy { it.title }
            } else {
                tasks.sortedByDescending { it.title }
            }
        }
    }

    fun saveTasksToFile() {
        try {
            val json = gson.toJson(tasks)
            dataFile.writeText(json)
            println("Задачи успешно сохранены в ${dataFile.name}.")
        } catch (e: Exception) {
            logError("Ошибка при сохранении задач в файл: ${e.message}")
            println("Ошибка при сохранении задач. См. error.log.")
        }
    }

    fun loadTasksFromFile() {
        if (dataFile.exists()) {
            try {
                val json = dataFile.readText()
                if (json.isNotEmpty()) {
                    val type: Type = object : TypeToken<MutableList<Task>>() {}.type
                    val loadedTasks: MutableList<Task> = gson.fromJson(json, type)
                    tasks.clear()
                    tasks.addAll(loadedTasks)
                    println("Задачи успешно загружены из ${dataFile.name}.")
                } else {
                    println("Файл ${dataFile.name} пуст. Задачи не загружены.")
                }
            } catch (e: Exception) {
                logError("Ошибка при загрузке задач из файла: ${e.message}")
                println("Ошибка при загрузке задач. См. error.log.")
            }
        } else {
            println("Файл ${dataFile.name} не найден. Задачи не загружены.")
        }
    }

    private fun logError(message: String) {
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        logFile.appendText("[$timestamp] ERROR: $message\n")
    }
}

class LocalDateTimeSerializer : JsonSerializer<LocalDateTime> {
    override fun serialize(src: LocalDateTime?, typeOfSrc: Type?, context: JsonSerializationContext?): JsonElement {
        return JsonPrimitive(src?.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
    }
}

class LocalDateTimeDeserializer : JsonDeserializer<LocalDateTime> {
    override fun deserialize(json: JsonElement?, typeOfT: Type?, context: JsonDeserializationContext?): LocalDateTime? {
        return LocalDateTime.parse(json?.asString, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
    }
}

enum class SortCriteria {
    CREATED_AT,
    PRIORITY,
    TITLE
}

enum class SortOrder {
    ASC,
    DESC
}