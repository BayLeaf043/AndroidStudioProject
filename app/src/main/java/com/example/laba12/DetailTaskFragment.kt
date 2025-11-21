package com.example.laba12

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.laba12.databinding.FragmentDetailTaskBinding
import com.google.android.material.floatingactionbutton.FloatingActionButton
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar

class DetailTaskFragment : Fragment() {
    private var _binding: FragmentDetailTaskBinding? = null
    private val binding get() = _binding!!
    private var taskId: Int = 0
    private var currentTask: TaskEntity? = null

    companion object {
        private const val ARG_TASK_ID = "task_id"

        fun newInstance(id: Int): DetailTaskFragment {
            val f = DetailTaskFragment()
            f.arguments = Bundle().apply {
                putInt(ARG_TASK_ID, id)
            }
            return f
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        taskId = requireArguments().getInt(ARG_TASK_ID)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requireActivity().findViewById<FloatingActionButton>(R.id.fabAdd).visibility = View.GONE

        loadTask()
        setupButtons()
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as MainActivity).setDrawerEnabled(false)
    }

    private fun loadTask() {
        val dao = AppDatabase.getInstance(requireContext()).taskDao()

        viewLifecycleOwner.lifecycleScope.launch {
            val task = dao.getTaskById(taskId)
            currentTask = task
            if (task != null) {
                bindTask(task)
            }
        }
    }

    private fun bindTask(task: TaskEntity) {
        binding.tvTitle.text = task.title
        binding.tvDateTime.text = "${task.date} • ${task.time}"
        binding.tvCategory.text = "Категорія: ${task.category}"
        binding.tvDescription.text =
            if (task.description.isNullOrBlank()) "Без опису" else task.description
        binding.tvStatus.text =
            if (task.isCompleted) "Статус: Виконане" else "Статус: Незавершене"

        val card = binding.cardTask
        val ctx = requireContext()

        // колір рамки
        val strokeColor = if (task.isCompleted) {
            ContextCompat.getColor(ctx, R.color.task_completed_stroke)
        } else {
            when (task.category) {
                "Робота" -> ContextCompat.getColor(ctx, R.color.category_work)
                "Навчання" -> ContextCompat.getColor(ctx, R.color.category_study)
                "Особисте" -> ContextCompat.getColor(ctx, R.color.category_personal)
                else -> ContextCompat.getColor(ctx, R.color.white)
            }
        }
        card.strokeColor = strokeColor

        // Відображення виконаних
        if (task.isCompleted) {
            card.alpha = 0.6f
            val greyText = ContextCompat.getColor(ctx, R.color.task_completed_text)
            binding.tvTitle.setTextColor(greyText)
            binding.tvDateTime.setTextColor(greyText)
            binding.tvCategory.setTextColor(greyText)
            binding.tvStatus.setTextColor(greyText)
            binding.tvDescription.setTextColor(greyText)

            binding.btnMarkDone.isEnabled = false
            binding.btnMarkDone.text = "Вже виконане"
        } else {
            card.alpha = 1f
            val white = ContextCompat.getColor(ctx, android.R.color.white)
            binding.tvTitle.setTextColor(white)
            binding.tvDateTime.setTextColor(white)
            binding.tvCategory.setTextColor(white)
            binding.tvStatus.setTextColor(white)
            binding.tvDescription.setTextColor(white)

            binding.btnMarkDone.isEnabled = true
            binding.btnMarkDone.text = "Позначити як виконане"
        }
    }

    private fun setupButtons() {
        val dao = AppDatabase.getInstance(requireContext()).taskDao()

        // Позначити як виконане
        binding.btnMarkDone.setOnClickListener {
            val task = currentTask ?: return@setOnClickListener
            if (task.isCompleted) return@setOnClickListener

            val updated = task.copy(isCompleted = true)

            viewLifecycleOwner.lifecycleScope.launch {
                dao.updateTask(updated)
                currentTask = updated
                bindTask(updated)
                Snackbar.make(binding.root, "Позначено як виконане", Snackbar.LENGTH_SHORT).show()
            }
        }

        // Видалити
        binding.btnDelete.setOnClickListener {
            Snackbar.make(requireView(), "Видалити завдання?", Snackbar.LENGTH_LONG)
                .setAction("ТАК") {
                    viewLifecycleOwner.lifecycleScope.launch {
                        dao.deleteById(taskId)
                        requireActivity().onBackPressedDispatcher.onBackPressed()
                    }
                }
                .setActionTextColor(requireContext().getColor(android.R.color.holo_red_light))
                .show()
        }

        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        requireActivity().findViewById<FloatingActionButton>(R.id.fabAdd).visibility = View.VISIBLE
        _binding = null
    }
}