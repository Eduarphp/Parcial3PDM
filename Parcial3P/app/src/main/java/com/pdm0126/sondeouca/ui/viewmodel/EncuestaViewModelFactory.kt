package com.pdm0126.sondeouca.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pdm0126.sondeouca.data.repository.EncuestaRepository

class EncuestaViewModelFactory(
    private val repository: EncuestaRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EncuestaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EncuestaViewModel(repository) as T
        }
        throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
