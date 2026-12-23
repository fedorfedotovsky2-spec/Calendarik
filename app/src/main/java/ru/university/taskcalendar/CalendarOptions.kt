package ru.university.taskcalendar

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import androidx.core.content.edit
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import ru.university.taskcalendar.databinding.OptionsBinding

class CalendarOptions : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val model = ViewModelProvider(requireActivity())[TaskViewModel::class.java]
        val ui = OptionsBinding.inflate(android.view.LayoutInflater.from(requireContext()))
        val prefs = requireContext().getSharedPreferences("calendar", Context.MODE_PRIVATE)
        ui.night.isChecked = prefs.getBoolean("dark", false)
        ui.sort.check(when (model.order.value) {
            SortMode.BY_DATE -> R.id.chronological
            SortMode.BY_TITLE -> R.id.alphabet
            SortMode.UNDONE_FIRST -> R.id.pending
        })
        return MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.options)
            .setView(ui.root)
            .setNegativeButton(R.string.details_cancel, null)
            .setPositiveButton(R.string.apply) { _, _ ->
                model.sort(when (ui.sort.checkedRadioButtonId) {
                    R.id.alphabet -> SortMode.BY_TITLE
                    R.id.pending -> SortMode.UNDONE_FIRST
                    else -> SortMode.BY_DATE
                })
                val dark = ui.night.isChecked
                prefs.edit { putBoolean("dark", dark) }
                // Завершить диалог до пересоздания Activity при смене темы.
                val root = requireActivity().window.decorView
                dismiss()
                root.post { CalendarApp.applyTheme(dark) }
            }.create()
    }
}
