package com.example.laba12

import androidx.recyclerview.widget.RecyclerView
import android.view.View
import android.widget.TextView
import android.view.ViewGroup
import android.view.LayoutInflater

// відображення списку завдань у RecyclerView
class TaskAdapter (private var items: List<TaskEntity>,
                   private val onItemClick: (TaskEntity) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        val tvDateTime: TextView = itemView.findViewById(R.id.tvDateTime)
        val tvCategory: TextView = itemView.findViewById(R.id.tvCategory)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.fragment_item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = items[position]

        holder.tvTitle.text = task.title
        holder.tvDateTime.text = "${task.date} • ${task.time}"
        holder.tvCategory.text = task.category

        val context = holder.itemView.context
        val card = holder.itemView as com.google.android.material.card.MaterialCardView

        // колір рамки за категоріями
        val strokeColor = when (task.category) {
            "Робота" -> context.getColor(R.color.category_work)
            "Навчання" -> context.getColor(R.color.category_study)
            "Особисте" -> context.getColor(R.color.category_personal)
            else -> context.getColor(R.color.white)
        }

        // Стилі для виконаних
        if (task.isCompleted) {

            card.setStrokeColor(context.getColor(R.color.task_completed_stroke))
            card.alpha = 0.5f
            val grey = context.getColor(R.color.task_completed_text)

            holder.tvTitle.setTextColor(grey)
            holder.tvDateTime.setTextColor(grey)
            holder.tvCategory.setTextColor(grey)

        } else {

            card.setStrokeColor(strokeColor)
            card.alpha = 1f
            val white = context.getColor(android.R.color.white)

            holder.tvTitle.setTextColor(white)
            holder.tvDateTime.setTextColor(white)
            holder.tvCategory.setTextColor(white)
        }

        holder.itemView.setOnClickListener {
            onItemClick(task)
        }
    }

    fun setItems(newItems: List<TaskEntity>) {
        items = newItems
        notifyDataSetChanged()
    }

}