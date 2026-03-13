package com.taskmaster.presentation.tasks.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.taskmaster.databinding.FragmentTaskDetailBinding
import com.taskmaster.domain.model.Priority
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TaskDetailFragment : Fragment() {

    private var _binding: FragmentTaskDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TaskDetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.toolbar.title = if (viewModel.isEditMode) "Editar tarea" else "Nueva tarea"
        binding.toolbar.setNavigationOnClickListener { findNavController().popBackStack() }

        val priorities = Priority.entries.map { it.label }
        binding.spinnerPriority.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            priorities
        ).also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        binding.btnSave.setOnClickListener {
            viewModel.saveTask(
                title       = binding.etTitle.text.toString().trim(),
                description = binding.etDescription.text.toString().trim(),
                priority    = Priority.entries[binding.spinnerPriority.selectedItemPosition],
                category    = binding.etCategory.text.toString().trim().ifBlank { "General" }
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    if (state.title.isNotEmpty()) {
                        binding.etTitle.setText(state.title)
                        binding.etDescription.setText(state.description)
                        binding.etCategory.setText(state.category)
                        binding.spinnerPriority.setSelection(state.priority.ordinal)
                    }
                    binding.progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                    state.error?.let { Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show() }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { event ->
                    when (event) {
                        TaskDetailEvent.Saved -> {
                            Snackbar.make(binding.root, "Tarea guardada ✅", Snackbar.LENGTH_SHORT).show()
                            findNavController().popBackStack()
                        }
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
