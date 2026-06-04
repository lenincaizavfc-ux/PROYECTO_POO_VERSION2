package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Lugar
import com.example.data.PuntoInteres
import com.example.data.QuitoRepository
import com.example.utils.LocationHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class Language {
    ES, EN, FR
}

class QuitoViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = QuitoRepository(database)

    // Language state
    private val _currentLanguage = MutableStateFlow(Language.ES)
    val currentLanguage: StateFlow<Language> = _currentLanguage

    // Search query & category filter
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory

    // Saved places list (Favorites)
    val savedPlaceIds: StateFlow<Set<Int>> = repository.lugares
        .map { list -> list.filter { it.favorito == 1 }.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // Location state exposed from LocationHelper
    val userLocation = LocationHelper.userCoordinates

    // Selected place for bottom sheet or map details
    private val _selectedLugarOnMap = MutableStateFlow<Lugar?>(null)
    val selectedLugarOnMap: StateFlow<Lugar?> = _selectedLugarOnMap

    init {
        viewModelScope.launch {
            repository.populateOnDemand()
        }
        // Automatically set a starting selected place on the map to populated the bottom sheet cleanly like the mockup
        viewModelScope.launch {
            repository.lugares.collect { list ->
                if (list.isNotEmpty() && _selectedLugarOnMap.value == null) {
                    // Start with La Ronda or Basílica
                    _selectedLugarOnMap.value = list.find { it.id == 6 } ?: list.first()
                }
            }
        }
    }

    // Main listing flow combining searches and category filters
    val lugaresList: StateFlow<List<Lugar>> = combine(
        repository.lugares,
        _searchQuery,
        _selectedCategory
    ) { list, query, category ->
        var filtered = list
        if (category != null) {
            filtered = filtered.filter { it.categoria.equals(category, ignoreCase = true) }
        }
        if (query.isNotBlank()) {
            filtered = filtered.filter {
                it.nombre.contains(query, ignoreCase = true) ||
                it.descripcion_es.contains(query, ignoreCase = true) ||
                it.descripcion_en.contains(query, ignoreCase = true)
            }
        }
        filtered
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All available places (non-filtered)
    val allLugares: StateFlow<List<Lugar>> = repository.lugares
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Get points of interest for a specific place
    fun getPuntosDeInteres(lugarId: Int): Flow<List<PuntoInteres>> {
        return repository.getPuntosDeInteres(lugarId)
    }

    fun setLanguage(language: Language) {
        _currentLanguage.value = language
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun selectLugarOnMap(lugar: Lugar) {
        _selectedLugarOnMap.value = lugar
    }

    fun toggleSavePlace(id: Int) {
        viewModelScope.launch {
            val currentFavoritos = savedPlaceIds.value
            val isCurrentlySaved = currentFavoritos.contains(id)
            repository.updateFavorito(id, !isCurrentlySaved)
        }
    }

    fun isSaved(id: Int): Boolean {
        return savedPlaceIds.value.contains(id)
    }

    // Helper to request a simulated GPS jump, making proximity checking fully testable!
    fun requestLocationUpdates() {
        LocationHelper.requestLocationUpdates(getApplication())
    }
}
