package com.sschoi.inmaeknote.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sschoi.inmaeknote.data.model.BusinessCard
import com.sschoi.inmaeknote.data.model.EventRecord
import com.sschoi.inmaeknote.data.repository.BusinessCardRepository
import com.sschoi.inmaeknote.util.AlarmScheduler
import com.sschoi.inmaeknote.util.NetworkUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainViewModel(private val repository: BusinessCardRepository) : ViewModel() {

    private val _allCards = MutableStateFlow<List<BusinessCard>>(emptyList())
    val allCards: StateFlow<List<BusinessCard>> = _allCards.asStateFlow()

    private val _allEvents = MutableStateFlow<List<EventRecord>>(emptyList())
    val allEvents: StateFlow<List<EventRecord>> = _allEvents.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    init {
        viewModelScope.launch {
            repository.allCards.collectLatest {
                _allCards.value = it
            }
        }
        viewModelScope.launch {
            repository.allEvents.collectLatest {
                _allEvents.value = it
            }
        }
    }

    fun selectTab(index: Int) {
        _selectedTab.value = index
    }

    fun syncDataIfConnected(context: Context) {
        if (NetworkUtils.isNetworkAvailable(context)) {
            viewModelScope.launch {
                repository.syncUnsyncedCards()
            }
        }
    }

    fun searchCards(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            repository.searchCards(query).collectLatest {
                _allCards.value = it
            }
        }
    }

    // Card Operations
    fun insertCard(card: BusinessCard) {
        viewModelScope.launch {
            repository.insertCard(card)
        }
    }

    fun deleteCard(card: BusinessCard) {
        viewModelScope.launch {
            repository.deleteCard(card)
        }
    }

    fun updateCard(card: BusinessCard) {
        viewModelScope.launch {
            repository.updateCard(card)
        }
    }

    // Event Operations
    fun insertEvent(context: Context, event: EventRecord) {
        viewModelScope.launch {
            val id = repository.insertEvent(event)
            val savedEvent = event.copy(id = id)
            if (savedEvent.reminderTime != null) {
                AlarmScheduler.scheduleEventAlarm(context, savedEvent)
            }
        }
    }

    fun deleteEvent(context: Context, event: EventRecord) {
        viewModelScope.launch {
            AlarmScheduler.cancelEventAlarm(context, event)
            repository.deleteEvent(event)
        }
    }

    fun updateEvent(context: Context, event: EventRecord) {
        viewModelScope.launch {
            repository.updateEvent(event)
            if (event.reminderTime != null) {
                AlarmScheduler.scheduleEventAlarm(context, event)
            } else {
                AlarmScheduler.cancelEventAlarm(context, event)
            }
        }
    }
}

class MainViewModelFactory(private val repository: BusinessCardRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
