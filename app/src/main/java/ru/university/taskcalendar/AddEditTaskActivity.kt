package ru.university.taskcalendar

import android.app.DatePickerDialog
import android.app.Dialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ru.university.taskcalendar.databinding.ActivityAddTaskBinding
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class AddEditTaskActivity : AppCompatActivity() {
    private val model by viewModels<TaskViewModel>()
    private lateinit var binding: ActivityAddTaskBinding
    private val recordId by lazy { intent.getIntExtra("task_id", 0) }
    private var day = LocalDate.now()
    private var time = ""
    private var ready = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddTaskBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        if (recordId > 0) binding.tvHeading.setText(R.string.editor_edit)
        binding.etTitle.doAfterTextChanged { binding.titleInput.error = null }
        binding.btnBack.setOnClickListener { finish() }
        binding.btnDate.setOnClickListener { pick("date", day.toString()) }
        binding.btnTime.setOnClickListener { pick("time", time) }
        binding.btnClearTime.setOnClickListener {
            time = ""
            showSchedule()
        }
        binding.btnSave.setOnClickListener { save() }

        // Android восстанавливает текст и флажок по id. Запрос к Room нужен только при первом открытии.
        when {
            savedInstanceState?.getBoolean("ready") == true -> {
                day = LocalDate.parse(savedInstanceState.getString("date"))
                time = savedInstanceState.getString("time").orEmpty()
                ready = true
            }
            recordId == 0 -> {
                intent.getStringExtra("date")?.let { day = LocalDate.parse(it) }
                ready = true
            }
            else -> lifecycleScope.launch {
                val task = model.task(recordId).first()
                if (task == null) {
                    Toast.makeText(this@AddEditTaskActivity, R.string.editor_missing, Toast.LENGTH_SHORT).show()
                    finish()
                    return@launch
                }
                binding.etTitle.setText(task.title)
                binding.etDescription.setText(task.description)
                binding.cbDone.isChecked = task.isDone
                day = LocalDate.parse(task.date)
                time = task.time
                ready = true
                showSchedule()
                enableInput()
            }
        }
        showSchedule()
        enableInput()
        val blockBack = onBackPressedDispatcher.addCallback(this, enabled = false) {}
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.saveState.collect { state ->
                    blockBack.isEnabled = state == SaveState.BUSY
                    enableInput()
                    when (state) {
                        SaveState.SAVED -> finish()
                        SaveState.ERROR -> {
                            Toast.makeText(this@AddEditTaskActivity, R.string.editor_save_error, Toast.LENGTH_LONG).show()
                            model.clearError()
                        }
                        else -> Unit
                    }
                }
            }
        }
    }

    private fun enableInput() = with(binding) {
        val busy = model.saveState.value == SaveState.BUSY
        btnBack.isEnabled = !busy
        listOf(etTitle, etDescription, btnDate, btnTime, btnClearTime, cbDone, btnSave)
            .forEach { it.isEnabled = ready && !busy }
    }

    private fun showSchedule() {
        binding.btnDate.text = day.format(shortDate)
        binding.btnTime.text = time.ifBlank { getString(R.string.editor_time_none) }
        binding.btnClearTime.isVisible = time.isNotEmpty()
    }

    private fun save() {
        val name = binding.etTitle.text.toString().trim()
        if (name.isBlank()) {
            binding.titleInput.error = getString(R.string.editor_title_error)
            binding.etTitle.requestFocus()
            return
        }
        val task = Task(
            id = recordId,
            title = name,
            description = binding.etDescription.text.toString().trim(),
            date = day.toString(),
            time = time,
            isDone = binding.cbDone.isChecked
        )
        if (recordId == 0) model.addTask(task) else model.updateTask(task)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("ready", ready)
        outState.putString("date", day.toString())
        outState.putString("time", time)
        super.onSaveInstanceState(outState)
    }

    private fun pick(field: String, value: String) {
        if (supportFragmentManager.findFragmentByTag("picker") != null) return
        Picker().apply {
            arguments = bundleOf(field to value)
        }.show(supportFragmentManager, "picker")
    }

    // DialogFragment возвращает открытый диалог при повороте экрана.
    class Picker : DialogFragment() {
        override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
            val editor = requireActivity() as AddEditTaskActivity
            val date = arguments?.getString("date")
            if (date != null) {
                val current = LocalDate.parse(date)
                return DatePickerDialog(editor, { _, y, m, d ->
                    editor.day = LocalDate.of(y, m + 1, d)
                    editor.showSchedule()
                }, current.year, current.monthValue - 1, current.dayOfMonth)
            }
            val value = arguments?.getString("time").orEmpty()
            val current = if (value.isBlank()) LocalTime.now().plusMinutes(5) else LocalTime.parse(value)
            return TimePickerDialog(editor, { _, h, m ->
                editor.time = LocalTime.of(h, m).toString()
                editor.showSchedule()
            }, current.hour, current.minute, true)
        }
    }
}

internal val shortDate: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.ROOT)
