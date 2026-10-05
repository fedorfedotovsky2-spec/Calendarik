package ru.university.taskcalendar

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import ru.university.taskcalendar.databinding.ActivityTaskDetailsBinding

class TaskDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val binding = ActivityTaskDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        // Достаём номер задачи, который передал главный экран через Intent
        val taskId = intent.getIntExtra("task_id", -1)
        binding.tvDetails.text = getString(R.string.task_number, taskId)
    }
}