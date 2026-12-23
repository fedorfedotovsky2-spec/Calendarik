package ru.university.taskcalendar

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.university.taskcalendar.databinding.ItemTaskBinding

/**
 * Адаптер связывает список задач (данные) с карточками на экране (вид).
 * onTaskClick — что делать при нажатии на карточку.
 * onDoneChanged — что делать, когда поставили/сняли галочку «выполнено».
 */
class TaskAdapter(
    private val onTaskClick: (Task) -> Unit,
    private val onDetails: (Task) -> Unit,
    private val onDoneChanged: (Task, Boolean) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(DiffCallback) {

    /** ViewHolder хранит ссылки на элементы ОДНОЙ карточки, чтобы не искать их заново при каждой прокрутке. */
    class TaskViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = getItem(position)
        val b = holder.binding

        b.tvTitle.text = task.title
        b.tvDate.text = if (task.time.isBlank()) {
            b.root.context.getString(R.string.all_day)
        } else task.time
        b.cbDone.contentDescription = b.root.context.getString(R.string.done_label, task.title)

        // Зачёркиваем название выполненной задачи
        b.tvTitle.paintFlags = if (task.isDone) {
            b.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            b.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        // Сначала убираем старый слушатель, потом ставим галочку, потом ставим новый слушатель.
        // Иначе при переиспользовании карточки сработают «чужие» события.
        b.cbDone.setOnCheckedChangeListener(null)
        b.cbDone.isChecked = task.isDone
        b.cbDone.setOnCheckedChangeListener { _, isChecked -> onDoneChanged(task, isChecked) }

        b.btnInfo.contentDescription = b.root.context.getString(R.string.open_details, task.title)
        b.btnInfo.setOnClickListener { onDetails(task) }
        b.root.setOnClickListener { onTaskClick(task) }
    }

    /** Помогает списку понять, что именно изменилось, и обновить только нужные карточки. */
    object DiffCallback : DiffUtil.ItemCallback<Task>() {
        override fun areItemsTheSame(oldItem: Task, newItem: Task) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Task, newItem: Task) = oldItem == newItem
    }
}
