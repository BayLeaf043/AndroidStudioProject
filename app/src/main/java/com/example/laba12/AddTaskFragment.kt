package com.example.laba12

import androidx.fragment.app.Fragment
import com.example.laba12.databinding.FragmentAddTaskBinding
import android.view.LayoutInflater
import android.view.ViewGroup
import android.os.Bundle
import android.view.View
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.widget.ArrayAdapter
import java.util.Calendar
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch


class AddTaskFragment : Fragment() {

    private var _binding: FragmentAddTaskBinding? = null
    private val binding get() = _binding!!

    private var selectedDate: String = ""
    private var selectedTime: String = ""


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val fab = requireActivity().findViewById<FloatingActionButton>(R.id.fabAdd)
        fab.visibility = View.GONE

        setupCategoryDropdown()
        setupDatePicker()
        setupTimePicker()
        setupAddButton()
        setupBackButton()
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as MainActivity).setDrawerEnabled(false)
    }

    private fun setupCategoryDropdown() {
        val categories = listOf("Робота", "Навчання", "Особисте")
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            categories
        )
        binding.etCategory.setAdapter(adapter)
    }

    private fun setupDatePicker() {
        binding.btnPickDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val dialog = DatePickerDialog(
                requireContext(),
                { _, y, m, d ->
                    selectedDate = String.format("%02d.%02d.%04d", d, m + 1, y)
                    binding.btnPickDate.text = selectedDate
                },
                year, month, day
            )
            dialog.show()
        }
    }

    private fun setupTimePicker() {
        binding.btnPickTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            val dialog = TimePickerDialog(
                requireContext(),
                { _, h, m ->
                    selectedTime = String.format("%02d:%02d", h, m)
                    binding.btnPickTime.text = selectedTime
                },
                hour, minute, true
            )
            dialog.show()
        }
    }

    private fun setupAddButton() {
        binding.btnAddTask.setOnClickListener {
            val title = binding.etTitle.text?.toString()?.trim() ?: ""
            val description = binding.etDescription.text?.toString()?.trim()
            val category = binding.etCategory.text?.toString()?.trim() ?: ""

            var hasError = false

            if (title.isEmpty()) {
                binding.tilTitle.error = "Введіть назву"
                hasError = true
            } else {
                binding.tilTitle.error = null
            }

            if (selectedDate.isEmpty()) {
                Toast.makeText(requireContext(), "Оберіть дату", Toast.LENGTH_SHORT).show()
                hasError = true
            }

            if (selectedTime.isEmpty()) {
                Toast.makeText(requireContext(), "Оберіть час", Toast.LENGTH_SHORT).show()
                hasError = true
            }

            if (category.isEmpty()) {
                Toast.makeText(requireContext(), "Оберіть категорію", Toast.LENGTH_SHORT).show()
                hasError = true
            }

            if (hasError) return@setOnClickListener

            // створюємо Entity для бази
            val taskEntity = TaskEntity(
                title = title,
                description = description,
                date = selectedDate,
                time = selectedTime,
                isCompleted = false,
                category = category
            )

            // вставляємо в Room у корутині
            viewLifecycleOwner.lifecycleScope.launch {
                val db = AppDatabase.getInstance(requireContext())
                db.taskDao().insertTask(taskEntity)

                Toast.makeText(requireContext(), "Завдання додано", Toast.LENGTH_SHORT).show()

                // повертаємось до попереднього фрагмента
                parentFragmentManager.popBackStack()
            }
        }
    }

    private fun setupBackButton(){
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()

        val fab = requireActivity().findViewById<FloatingActionButton>(R.id.fabAdd)
        fab.visibility = View.VISIBLE
        _binding = null
    }

}