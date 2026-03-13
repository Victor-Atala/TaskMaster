package com.taskmaster.presentation.tasks.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.taskmaster.R
import com.taskmaster.databinding.FragmentTaskListBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TaskListFragment : Fragment() {

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TaskListViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = TaskAdapter(
            onComplete = { task -> viewModel.onCompleteTask(task) },
            onDelete   = { task ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Eliminar tarea")
                    .setMessage("¿Seguro que quieres eliminar \"${task.title}\"?")
                    .setPositiveButton("Eliminar") { _, _ -> viewModel.onDeleteTask(task) }
                    .setNegativeButton("Cancelar", null)
                    .show()
            },
            onClick = { task ->
                val action = TaskListFragmentDirections.actionTaskListToDetail(task.id)
                findNavController().navigate(action)
            }
        )
        binding.recyclerTasks.adapter = adapter

        binding.fabAddTask.setOnClickListener {
            findNavController().navigate(R.id.action_taskListFragment_to_taskDetailFragment)
        }

        binding.swipeRefresh.setOnRefreshListener { viewModel.sync() }

        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_logout) { viewModel.logout(); true } else false
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.submitList(state.tasks)
                    binding.swipeRefresh.isRefreshing = state.isSyncing
                    binding.emptyView.visibility = if (state.isEmpty) View.VISIBLE else View.GONE
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    when (event) {
                        is TaskListEvent.TaskCompleted ->
                            Snackbar.make(binding.root, "✅ \"${event.title}\" completada", Snackbar.LENGTH_SHORT).show()
                        is TaskListEvent.TaskDeleted ->
                            Snackbar.make(binding.root, "Tarea eliminada", Snackbar.LENGTH_SHORT).show()
                        is TaskListEvent.Error ->
                            Snackbar.make(binding.root, event.message, Snackbar.LENGTH_LONG).show()
                        is TaskListEvent.LoggedOut ->
                            findNavController().navigate(R.id.action_taskListFragment_to_loginFragment)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
