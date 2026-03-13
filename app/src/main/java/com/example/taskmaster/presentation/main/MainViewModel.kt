package com.taskmaster.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmaster.R
import com.taskmaster.domain.usecase.IsLoggedInUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val isLoggedIn: IsLoggedInUseCase
) : ViewModel() {

    private val _startDestination = MutableStateFlow(R.id.loginFragment)
    val startDestination = _startDestination.asStateFlow()

    init {
        viewModelScope.launch {
            _startDestination.value =
                if (isLoggedIn()) R.id.taskListFragment else R.id.loginFragment
        }
    }
}
