package com.example.laba12

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest
import com.example.laba12.databinding.FragmentTaskListBinding
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date


class TaskListFragment : Fragment() {

    companion object {
        private const val ARG_FILTER = "filter"

        const val FILTER_ALL = "ALL"
        const val FILTER_COMPLETED = "COMPLETED"
        const val FILTER_UNCOMPLETED = "UNCOMPLETED"
        const val FILTER_WORK = "WORK"
        const val FILTER_STUDY = "STUDY"
        const val FILTER_PERSONAL = "PERSONAL"

        fun newInstance(filter: String): TaskListFragment {
            val fragment = TaskListFragment()
            fragment.arguments = Bundle().apply {
                putString(ARG_FILTER, filter)
            }
            return fragment
        }
    }

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: TaskAdapter
    private var currentFilter: String = FILTER_ALL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentFilter = arguments?.getString(ARG_FILTER) ?: FILTER_ALL
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = TaskAdapter(
            items = emptyList(),
            onItemClick = { task ->
                openTaskDetails(task.id)
            }
        )

        binding.rvTasks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTasks.adapter = adapter

        val dao = AppDatabase.getInstance(requireContext()).taskDao()

        viewLifecycleOwner.lifecycleScope.launch {
            val flow = when (currentFilter) {
                FILTER_COMPLETED -> dao.getCompletedTasks()
                FILTER_UNCOMPLETED -> dao.getUncompletedTasks()
                FILTER_WORK -> dao.getTasksByCategory("Робота")
                FILTER_STUDY -> dao.getTasksByCategory("Навчання")
                FILTER_PERSONAL -> dao.getTasksByCategory("Особисте")
                else -> dao.getAllTasks()
            }
            flow.collectLatest { tasks ->
                val sorted = sortByDeadline(tasks)
                adapter.setItems(sorted)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        (requireActivity() as MainActivity).setDrawerEnabled(true)
    }

    private fun sortByDeadline(tasks: List<TaskEntity>): List<TaskEntity> {
        val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

        return tasks.sortedBy { task ->
            val dateTimeStr = "${task.date} ${task.time}"
            sdf.parse(dateTimeStr) ?: Date(Long.MAX_VALUE)
        }
    }

    private fun openTaskDetails(taskId: Int) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, DetailTaskFragment.newInstance(taskId))
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}