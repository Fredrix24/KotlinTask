fun main() {
    val taskRepository = TaskRepository()
    val menuController = MenuController(taskRepository)
    menuController.run()
}