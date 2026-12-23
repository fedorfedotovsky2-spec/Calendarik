package ru.university.taskcalendar

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.LocalDate
import kotlinx.coroutines.launch
import ru.university.taskcalendar.databinding.ActivityTaskDetailsBinding

class TaskDetailsActivity : AppCompatActivity() {
    private val model by viewModels<TaskViewModel>()
    private lateinit var binding: ActivityTaskDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTaskDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()
        val id = intent.getIntExtra("task_id", -1)
        binding.btnBack.setOnClickListener { finish() }
        binding.btnEdit.setOnClickListener {
            startActivity(Intent(this, AddEditTaskActivity::class.java).putExtra("task_id", id))
        }
        binding.cbDone.setOnClickListener { model.setDone(id, binding.cbDone.isChecked) }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    model.task(id).collect { task ->
                        if (task == null) finish() else showTask(task)
                    }
                }
                launch {
                    model.saveState.collect { state ->
                        val active = state != SaveState.BUSY
                        binding.btnDelete.isEnabled = active
                        binding.btnEdit.isEnabled = active
                        binding.cbDone.isEnabled = active
                        if (state == SaveState.SAVED) finish()
                        if (state == SaveState.ERROR) {
                            Toast.makeText(this@TaskDetailsActivity, R.string.editor_save_error, Toast.LENGTH_LONG).show()
                            model.clearError()
                        }
                    }
                }
            }
        }
    }

    private fun showTask(task: Task) = with(binding) {
        tvTitle.text = task.title
        tvDate.text = getString(
            R.string.details_when,
            LocalDate.parse(task.date).format(shortDate),
            task.time.ifBlank { getString(R.string.editor_time_none) }
        )
        tvDescription.text = task.description.ifBlank { getString(R.string.details_empty) }
        cbDone.isChecked = task.isDone
        btnDelete.setOnClickListener {
            MaterialAlertDialogBuilder(this@TaskDetailsActivity)
                .setTitle(R.string.details_confirm)
                .setMessage(getString(R.string.details_message, task.title))
                .setNegativeButton(R.string.details_cancel, null)
                .setPositiveButton(R.string.details_delete) { _, _ -> model.deleteTask(task) }
                .show()
        }
    }
}
