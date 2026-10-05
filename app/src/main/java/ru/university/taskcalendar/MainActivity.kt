package ru.university.taskcalendar

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ru.university.taskcalendar.databinding.ActivityMainBinding
import java.time.LocalDate

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TaskAdapter

    // by lazy — создастся только при первом обращении
    private val dao by lazy { AppDatabase.getInstance(applicationContext).taskDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        adapter = TaskAdapter(
            onTaskClick = { task ->
                val intent = Intent(this, TaskDetailsActivity::class.java)
                intent.putExtra("task_id", task.id)
                startActivity(intent)
            },
            onDoneChanged = { task, isDone ->
                // Работа с базой — НЕ в главном потоке, а в Dispatchers.IO
                lifecycleScope.launch(Dispatchers.IO) {
                    dao.update(task.copy(isDone = isDone))
                }
            }
        )
        binding.recyclerTasks.layoutManager = LinearLayoutManager(this)
        binding.recyclerTasks.adapter = adapter

        // Подписываемся на список из базы. Когда в таблице что-то меняется,
        // сюда сам прилетает новый список — и мы показываем его.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                dao.getAllTasks().collect { tasks -> adapter.submitList(tasks) }
            }
        }

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }

        // ВРЕМЕННАЯ отладочная кнопка: долгое нажатие на «+» добавляет 2 тестовые задачи
        binding.fabAdd.setOnLongClickListener {
            addTestTasks()
            true
        }
    }

    private fun addTestTasks() {
        lifecycleScope.launch(Dispatchers.IO) {
            val today = LocalDate.now().toString()
            dao.insert(Task(title = "Тестовая задача 1", description = "Описание", date = today))
            dao.insert(Task(title = "Тестовая задача 2", date = today, time = "18:30"))

            // Читаем всё из базы и печатаем в Logcat
            val all = dao.getAllTasks().first()
            all.forEach { Log.d("DB_TEST", "id=${it.id}, title=${it.title}, date=${it.date}, done=${it.isDone}") }
        }
    }
}