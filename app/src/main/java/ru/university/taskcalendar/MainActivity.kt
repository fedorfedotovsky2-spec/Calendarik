package ru.university.taskcalendar

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.launch
import ru.university.taskcalendar.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TaskAdapter

    private val model by viewModels<TaskViewModel>()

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
                model.setDone(task.id, isDone)
            }
        )
        binding.recyclerTasks.layoutManager = LinearLayoutManager(this)
        binding.recyclerTasks.adapter = adapter

        // Подписываемся на список из базы. Когда в таблице что-то меняется,
        // сюда сам прилетает новый список — и мы показываем его.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.tasks.collect { tasks -> adapter.submitList(tasks) }
            }
        }

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddTaskActivity::class.java))
        }

        if (BuildConfig.DEBUG) {
            binding.fabAdd.setOnLongClickListener {
                model.insertExamples()
                true
            }
        }
    }
}
