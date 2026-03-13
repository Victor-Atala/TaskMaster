// presentation/tasks/list/TaskAdapter.kt
package com.taskmaster.presentation.tasks.list

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.taskmaster.domain.model.Priority
import com.taskmaster.domain.model.Task
import com.taskmaster.databinding.ItemTaskBinding

class TaskAdapter(
    private val onComplete: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onClick: (Task) -> Unit
) : ListAdapter<Task, TaskAdapter.TaskViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        TaskViewHolder(ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) =
        holder.bind(getItem(position))

    inner class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.tvTitle.text = task.title
            binding.tvDescription.text = task.description
            binding.tvCategory.text = task.category
            binding.tvPriority.text = task.priority.label

            // Color de prioridad
            val priorityColor = when (task.priority) {
                Priority.HIGH   -> 0xFFE53935.toInt()
                Priority.MEDIUM -> 0xFFFB8C00.toInt()
                Priority.LOW    -> 0xFF43A047.toInt()
            }
            binding.viewPriorityBar.setBackgroundColor(priorityColor)

            // Tachado si completada
            binding.tvTitle.paintFlags = if (task.isCompleted)
                binding.tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            else
                binding.tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

            binding.btnComplete.isEnabled = !task.isCompleted
            binding.btnComplete.alpha = if (task.isCompleted) 0.4f else 1f

            binding.root.setOnClickListener { onClick(task) }
            binding.btnComplete.setOnClickListener { onComplete(task) }
            binding.btnDelete.setOnClickListener { onDelete(task) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Task>() {
            override fun areItemsTheSame(a: Task, b: Task) = a.id == b.id
            override fun areContentsTheSame(a: Task, b: Task) = a == b
        }
    }
}
