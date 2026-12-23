package ru.university.taskcalendar

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ConcatAdapter
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.time.LocalDate
import kotlinx.coroutines.launch
import ru.university.taskcalendar.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TaskAdapter

    private val model by viewModels<TaskViewModel>()
    private val notificationAccess = registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (!allowed) Toast.makeText(this, R.string.notice_off, Toast.LENGTH_LONG).show()
    }

    private fun askForNotifications() {
        if (Build.VERSION.SDK_INT < 33) return
        val prefs = getSharedPreferences("calendar", MODE_PRIVATE)
        val permission = Manifest.permission.POST_NOTIFICATIONS
        if (!prefs.getBoolean("asked", false) && checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            prefs.edit { putBoolean("asked", true) }
            notificationAccess.launch(permission)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()
        if (savedInstanceState == null) askForNotifications()

        adapter = TaskAdapter(
            onTaskClick = { task ->
                startActivity(Intent(this, AddEditTaskActivity::class.java).putExtra("task_id", task.id))
            },
            onDetails = { task ->
                val intent = Intent(this, TaskDetailsActivity::class.java)
                intent.putExtra("task_id", task.id)
                startActivity(intent)
            },
            onDoneChanged = { task, isDone ->
                model.setDone(task.id, isDone)
            }
        )
        binding.recyclerTasks.layoutManager = LinearLayoutManager(this)
        val header = MonthAdapter(model::choose)
        binding.recyclerTasks.adapter = ConcatAdapter(header, adapter)
        binding.recyclerTasks.itemAnimator = null
        binding.today.setOnClickListener {
            model.choose(LocalDate.now())
            binding.recyclerTasks.scrollToPosition(0)
        }
        attachSwipe()
        setupSearch(header)
        binding.options.setOnClickListener {
            binding.search.clearFocus()
            CalendarOptions().show(supportFragmentManager, "options")
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.saveState.collect {
                    if (it == SaveState.ERROR) {
                        Toast.makeText(this@MainActivity, R.string.editor_save_error, Toast.LENGTH_SHORT).show()
                        model.clearError()
                    }
                }
            }
        }

        // Подписываемся на список из базы. Когда в таблице что-то меняется,
        // сюда сам прилетает новый список — и мы показываем его.
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.page.collect { page ->
                    header.show(page)
                    adapter.submitList(page.rows)
                }
            }
        }

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddEditTaskActivity::class.java).putExtra("date", model.day.value))
        }

        if (BuildConfig.DEBUG) {
            binding.fabAdd.setOnLongClickListener {
                model.insertExamples()
                true
            }
        }
    }

    private fun setupSearch(header: MonthAdapter) {
        binding.search.setQuery(model.query.value, false)
        binding.search.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                binding.search.clearFocus()
                return true
            }
            override fun onQueryTextChange(text: String?): Boolean {
                model.search(text.orEmpty())
                binding.recyclerTasks.scrollToPosition(0)
                return true
            }
        })
        ViewCompat.setOnApplyWindowInsetsListener(binding.recyclerTasks) { list, insets ->
            val hidden = insets.isVisible(WindowInsetsCompat.Type.ime())
            list.post { header.collapseMonth(hidden) }
            insets
        }
    }

    private fun attachSwipe() {
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(list: RecyclerView, from: RecyclerView.ViewHolder, to: RecyclerView.ViewHolder) = false
            override fun getSwipeDirs(list: RecyclerView, holder: RecyclerView.ViewHolder) =
                if (holder.bindingAdapter === adapter) super.getSwipeDirs(list, holder) else 0

            override fun onSwiped(holder: RecyclerView.ViewHolder, direction: Int) {
                val position = holder.bindingAdapterPosition
                val task = adapter.currentList.getOrNull(position) ?: return
                adapter.notifyItemChanged(position)
                MaterialAlertDialogBuilder(this@MainActivity)
                    .setTitle(R.string.details_confirm)
                    .setMessage(getString(R.string.details_message, task.title))
                    .setNegativeButton(R.string.details_cancel, null)
                    .setPositiveButton(R.string.details_delete) { _, _ -> model.removeFromList(task) }
                    .show()
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.recyclerTasks)
    }
}
