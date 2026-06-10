package com.example.yod_bet_finalpoject.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yod_bet_finalpoject.models.Table
import com.example.yod_bet_finalpoject.repository.TableRepository
import kotlinx.coroutines.launch

class TableMapViewModel : ViewModel() {
    private val repository = TableRepository()

    private val _tables = MutableLiveData<List<Table>>()
    val tables: LiveData<List<Table>> get() = _tables

    private val _sections = MutableLiveData<List<String>>()
    val sections: LiveData<List<String>> get() = _sections

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error

    fun loadTables(token: String) {
        viewModelScope.launch {
            _isLoading.postValue(true)
            try {
                val response = repository.getTables(token)
                if (response.isSuccessful) {
                    _tables.postValue(response.body())
                } else {
                    _error.postValue("Failed to load tables")
                }
            } catch (e: Exception) {
                _error.postValue(e.message ?: "Unknown error")
            } finally {
                _isLoading.postValue(false)
            }
        }
    }

    fun loadSections(token: String) {
        viewModelScope.launch {
            try {
                val response = repository.getSections(token)
                if (response.isSuccessful) {
                    _sections.postValue(response.body())
                }
            } catch (e: Exception) {
                // Ignore silent error for sections
            }
        }
    }

    fun updateTableStatus(token: String, tableId: Int, status: String) {
        viewModelScope.launch {
            try {
                val response = repository.updateTableStatus(token, tableId, status)
                if (response.isSuccessful) {
                    loadTables(token)
                } else {
                    _error.postValue("Failed to update table status")
                }
            } catch (e: Exception) {
                _error.postValue(e.message ?: "Unknown error")
            }
        }
    }
}
