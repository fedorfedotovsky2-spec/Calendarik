package ru.university.taskcalendar

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.GridLayout
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import ru.university.taskcalendar.databinding.MonthHeaderBinding

data class MonthPage(val date: LocalDate, val rows: List<Task>, val marks: Set<String>, val total: Int)

private val russian = Locale.forLanguageTag("ru")
private fun LocalDate.label(pattern: String) =
    format(DateTimeFormatter.ofPattern(pattern, russian)).replaceFirstChar { it.titlecase(russian) }

// Одна шапка и адаптер карточек прокручиваются вместе даже в альбомной ориентации.
class MonthAdapter(private val choose: (LocalDate) -> Unit) : RecyclerView.Adapter<MonthAdapter.Holder>() {
    private var page: MonthPage? = null
    private var compact = false

    fun collapseMonth(hidden: Boolean) {
        if (hidden == compact) return
        compact = hidden
        notifyItemChanged(0)
    }
    class Holder(val ui: MonthHeaderBinding) : RecyclerView.ViewHolder(ui.root)
    override fun getItemCount() = 1

    override fun onCreateViewHolder(parent: ViewGroup, type: Int) =
        Holder(MonthHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    fun show(next: MonthPage) {
        if (next == page) return
        page = next
        notifyItemChanged(0)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val current = page ?: return
        val (date, rows, marks) = current
        with(holder.ui) {
            val context = root.context
            monthControls.isVisible = !compact
            monthGrid.isVisible = !compact
            monthLabel.text = date.label("LLLL yyyy")
            previous.setOnClickListener { choose(date.minusMonths(1)) }
            next.setOnClickListener { choose(date.plusMonths(1)) }
            dayLabel.text = date.label("d MMMM, EEE")
            progress.text = if (rows.isEmpty()) "" else context.getString(
                R.string.day_progress, rows.count { it.isDone }, rows.size
            )
            empty.isVisible = rows.isEmpty()
            empty.setText(if (current.total == 0) R.string.free_day else R.string.no_matches)
            if (compact) return
            val month = YearMonth.from(date)
            val offset = month.atDay(1).dayOfWeek.value - 1
            val weeks = (offset + month.lengthOfMonth() + 6) / 7
            val weekdays = context.resources.getStringArray(R.array.week)
            val cells = (weeks + 1) * 7
            if (monthGrid.childCount != cells) {
                monthGrid.removeAllViews()
                repeat(cells) { index ->
                    val view = DayCell(context)
                    val spec = GridLayout.LayoutParams(
                        GridLayout.spec(index / 7), GridLayout.spec(index % 7, 1f)
                    )
                    spec.width = 0
                    spec.height = ((if (index < 7) 30 else 46) * context.resources.displayMetrics.density).toInt()
                    monthGrid.addView(view, spec)
                }
            }
            val today = LocalDate.now()
            for (index in 0 until cells) {
                val cell = monthGrid.getChildAt(index) as DayCell
                val number = index - 6 - offset
                if (index < 7) {
                    cell.weekday(weekdays[index])
                } else if (number in 1..month.lengthOfMonth()) {
                    val day = month.atDay(number)
                    cell.bind(day, day == date, day == today, day.toString() in marks, choose)
                } else {
                    cell.visibility = android.view.View.INVISIBLE
                }
            }
        }
    }
}

private class DayCell(context: Context) : AppCompatTextView(context) {
    private val dp = resources.displayMetrics.density
    private val paintDay = Paint(Paint.ANTI_ALIAS_FLAG)
    private var dot = false
    private var today = false
    private val clay = context.getColor(R.color.clay)
    private val ink = context.getColor(R.color.ink)
    private val muted = context.getColor(R.color.subtle)

    init {
        gravity = Gravity.CENTER
        includeFontPadding = false
    }

    fun weekday(name: String) {
        text = name
        textSize = 13f
        setTextColor(muted)
    }

    fun bind(day: LocalDate, chosen: Boolean, current: Boolean, marked: Boolean, choose: (LocalDate) -> Unit) {
        visibility = VISIBLE
        text = day.label("d")
        textSize = 16f
        isSelected = chosen
        today = current
        dot = marked
        val full = day.label("EEEE, d MMMM yyyy")
        contentDescription = if (marked) context.getString(R.string.day_with_tasks, full) else full
        setTypeface(Typeface.DEFAULT, if (chosen || current) Typeface.BOLD else Typeface.NORMAL)
        setTextColor(when {
            chosen -> context.getColor(R.color.on_clay)
            day.dayOfWeek.value > 5 -> clay
            else -> ink
        })
        setOnClickListener { choose(day) }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val x = width / 2f
        val y = height / 2f
        paintDay.color = clay
        if (isSelected || today) {
            paintDay.style = if (isSelected) Paint.Style.FILL else Paint.Style.STROKE
            paintDay.strokeWidth = 1.4f * dp
            canvas.drawCircle(x, y, minOf(19f * dp, x - 1.4f * dp), paintDay)
        }
        if (dot) {
            paintDay.color = if (isSelected) currentTextColor else clay
            paintDay.style = Paint.Style.FILL
            canvas.drawCircle(x, y + 12.5f * dp, 2f * dp, paintDay)
        }
        super.onDraw(canvas)
    }
}
