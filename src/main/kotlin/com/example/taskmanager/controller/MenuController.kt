import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class MenuController(private val taskRepository: TaskRepository) {

    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    fun run() {
        while (true) {
            displayMenu()
            when (readlnOrNull()?.toIntOrNull()) {
                1 -> createTask()
                2 -> viewAllTasks()
                3 -> searchTasks()
                4 -> editTask()
                5 -> deleteTask()
                6 -> sortTasks()
                7 -> taskRepository.saveTasksToFile()
                8 -> taskRepository.loadTasksFromFile()
                0 -> {
                    println("Сохранить перед выходом? (y/n):")
                    if (readlnOrNull()?.equals("y", ignoreCase = true) == true) {
                        taskRepository.saveTasksToFile()
                    }
                    println("До свидания!")
                    return
                }
                else -> println("Некорректный ввод. Пожалуйста, выберите пункт меню.")
            }
            println("\nНажмите Enter для продолжения...")
            readlnOrNull()
            println("\u001b[H\u001b[2J")
        }
    }

    private fun displayMenu() {
        println("===== Меню Задач =====")
        println("1. Создать задачу")
        println("2. Показать все задачи")
        println("3. Найти задачу")
        println("4. Редактировать задачу")
        println("5. Удалить задачу")
        println("6. Сортировка")
        println("7. Сохранить задачи в файл")
        println("8. Загрузить задачи из файла")
        println("0. Выход")
        print("Выберите действие: ")
    }

    private fun createTask() {
        println("--- Создание новой задачи ---")
        print("Введите заголовок: ")
        val title = readlnOrNull()?.trim() ?: ""
        if (title.isEmpty()) {
            println("Заголовок не может быть пустым.")
            return
        }

        print("Введите описание: ")
        val description = readlnOrNull()?.trim() ?: ""

        val priority = selectPriority() ?: return

        val newTask = taskRepository.addTask(title, description, priority)
        println("Задача успешно создана с ID: ${newTask.id}")
    }

    private fun selectPriority(): Priority? {
        println("Доступные приоритеты:")
        Priority.values().forEach { println("${it.value}. ${it.name}") }
        print("Выберите приоритет (число): ")
        return when (readlnOrNull()?.toIntOrNull()) {
            1 -> Priority.LOW
            2 -> Priority.MEDIUM
            3 -> Priority.HIGH
            4 -> Priority.CRITICAL
            else -> {
                println("Некорректный ввод приоритета.")
                null
            }
        }
    }

    private fun viewAllTasks() {
        println("--- Список всех задач ---")
        val tasks = taskRepository.getAllTasks()
        if (tasks.isEmpty()) {
            println("Список задач пуст.")
            return
        }
        displayTasksTable(tasks)
    }

    private fun displayTasksTable(tasks: List<Task>) {
        if (tasks.isEmpty()) {
            println("Нет задач для отображения.")
            return
        }

        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

        var maxIdWidth = "ID".length
        var maxTitleWidth = "Заголовок".length
        var maxPriorityWidth = "Приоритет".length
        var maxDoneWidth = "Готовность".length
        var maxCreatedAtWidth = "Создано".length

        tasks.forEach { task ->
            maxIdWidth = maxOf(maxIdWidth, task.id.length)
            maxTitleWidth = maxOf(maxTitleWidth, task.title.length)
            maxPriorityWidth = maxOf(maxPriorityWidth, task.priority.name.length)
            maxDoneWidth = maxOf(maxDoneWidth, "Yes/No".length)
            maxCreatedAtWidth = maxOf(maxCreatedAtWidth, task.createdAt.format(formatter).length)
        }

        println(
            String.format(
                "%-${maxIdWidth}s %-${maxTitleWidth}s %-${maxPriorityWidth}s %-${maxDoneWidth}s %-${maxCreatedAtWidth}s",
                "ID", "Заголовок", "Приоритет", "Готовность", "Создано"
            )
        )
        println("-".repeat(maxIdWidth + maxTitleWidth + maxPriorityWidth + maxDoneWidth + maxCreatedAtWidth + 12))

        tasks.forEach { task ->
            println(
                String.format(
                    "%-${maxIdWidth}s %-${maxTitleWidth}s %-${maxPriorityWidth}s %-${maxDoneWidth}s %-${maxCreatedAtWidth}s",
                    task.id.take(maxIdWidth),
                    task.title.take(maxTitleWidth),
                    task.priority.name.take(maxPriorityWidth),
                    if (task.isDone) "Yes" else "No",
                    task.createdAt.format(formatter)
                )
            )
        }
    }

    private fun searchTasks() {
        println("--Поиск задач--")
        print("Введите заголовок для поиска (оставьте пустым, если не хотите искать по заголовку): ")
        val titleQuery = readlnOrNull()?.trim()?.takeIf { it.isNotEmpty() }

        val priority = if (titleQuery == null) selectPriority() else {
            print("Искать по приоритету? (y/n): ")
            if (readlnOrNull()?.equals("y", ignoreCase = true) == true) selectPriority() else null
        }

        val isDone = if (titleQuery == null && priority == null) {
            val input = readlnOrNull()?.trim()?.lowercase()
            when (input) {
                "yes", "y" -> true
                "no", "n" -> false
                else -> null
            }
        } else {
            print("Искать по статусу выполнения (yes/no)? (оставьте пустым, если не хотите искать по статусу): ")
            when (readlnOrNull()?.trim()?.lowercase()) {
                "yes", "y" -> true
                "no", "n" -> false
                else -> null
            }
        }

        val foundTasks = taskRepository.searchTasks(titleQuery, priority, isDone)
        println("--Результаты поиска--")
        displayTasksTable(foundTasks)
    }


    private fun editTask() {
        println("--Редактирование задачи--")
        print("Введите ID задачи для редактирования: ")
        val id = readlnOrNull()?.trim() ?: ""
        if (id.isEmpty()) {
            println("ID не может быть пустым.")
            return
        }

        val task = taskRepository.getTaskById(id)
        if (task == null) {
            println("Задача с ID '$id' не найдена.")
            return
        }

        println("Текущая задача:")
        displayTasksTable(listOf(task))

        print("Введите новый заголовок (оставьте пустым, чтобы не менять): ")
        val newTitle = readlnOrNull()?.trim()?.takeIf { it.isNotEmpty() }

        print("Введите новое описание (оставьте пустым, чтобы не менять): ")
        val newDescription = readlnOrNull()?.trim()?.takeIf { it.isNotEmpty() }

        var newPriority: Priority? = null
        print("Изменить приоритет? (y/n): ")
        if (readlnOrNull()?.equals("y", ignoreCase = true) == true) {
            newPriority = selectPriority()
        }

        var newIsDone: Boolean? = null
        print("Изменить статус выполнения? (yes/no, оставьте пустым, чтобы не менять): ")
        when (readlnOrNull()?.trim()?.lowercase()) {
            "yes", "y" -> newIsDone = true
            "no", "n" -> newIsDone = false
        }

        if (taskRepository.updateTask(id, newTitle, newDescription, newPriority, newIsDone)) {
            println("Задача успешно обновлена.")
        } else {
            println("Ошибка при обновлении задачи.")
        }
    }

    private fun deleteTask() {
        println("--Удаление задачи--")
        print("Введите ID задачи для удаления: ")
        val id = readlnOrNull()?.trim() ?: ""
        if (id.isEmpty()) {
            println("ID не может быть пустым.")
            return
        }

        if (taskRepository.getTaskById(id) == null) {
            println("Задача с ID '$id' не найдена.")
            return
        }

        print("Вы уверены, что хотите удалить задачу с ID '$id'? (y/n): ")
        if (readlnOrNull()?.equals("y", ignoreCase = true) == true) {
            if (taskRepository.deleteTask(id)) {
                println("Задача успешно удалена.")
            } else {
                println("Ошибка при удалении задачи.")
            }
        } else {
            println("Удаление отменено.")
        }
    }

    private fun sortTasks() {
        println("--Сортировка задач--")

        val sortBy = when (promptForSortCriteria()) {
            1 -> SortCriteria.CREATED_AT
            2 -> SortCriteria.PRIORITY
            3 -> SortCriteria.TITLE
            else -> {
                println("Некорректный ввод критерия сортировки.")
                return
            }
        }

        val order = when (promptForSortOrder()) {
            1 -> SortOrder.ASC
            2 -> SortOrder.DESC
            else -> {
                println("Некорректный ввод порядка сортировки.")
                return
            }
        }

        val sortedTasks = taskRepository.sortTasks(sortBy, order)
        println("--Отсортированный список задач--")
        displayTasksTable(sortedTasks)
    }

    private fun promptForSortCriteria(): Int? {
        println("Сортировать по:")
        println("1. Дате создания")
        println("2. Приоритету")
        println("3. Названию")
        print("Выберите критерий: ")
        return readlnOrNull()?.toIntOrNull()
    }

    private fun promptForSortOrder(): Int? {
        println("Порядок сортировки:")
        println("1. По возрастанию")
        println("2. По убыванию")
        print("Выберите порядок: ")
        return readlnOrNull()?.toIntOrNull()
    }
}