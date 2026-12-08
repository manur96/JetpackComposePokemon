package com.plcoding.jetpackcomposepokedex.pokemonquiz.viewmodels

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.plcoding.jetpackcomposepokedex.data.remote.response.GenerationDetail
import com.plcoding.jetpackcomposepokedex.data.remote.response.Pokemon
import com.plcoding.jetpackcomposepokedex.data.remote.response.Species
import com.plcoding.jetpackcomposepokedex.repository.PokemonRepository
import com.plcoding.jetpackcomposepokedex.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class GenerationQuizViewModel @Inject constructor(
    private val repository: PokemonRepository
) : ViewModel() {

    private val _genInfo = mutableStateOf<Resource<GenerationDetail>>(Resource.Loading())
    val genInfo: State<Resource<GenerationDetail>> = _genInfo

    private val _targetPokemon = mutableStateOf<Resource<Pokemon>>(Resource.Loading())
    val targetPokemon: State<Resource<Pokemon>> = _targetPokemon

    private val _canClick = mutableStateOf(true)
    val canClick: State<Boolean> = _canClick

    private val _isCorrectState = mutableStateOf<Boolean?>(null)
    val isCorrectState: State<Boolean?> = _isCorrectState

    private val _randomPokemon = mutableStateOf<List<Species>>(emptyList())
    val randomPokemon: State<List<Species>> = _randomPokemon

    private val _pokemonStates = mutableStateOf<Map<String, Boolean?>>(emptyMap())
    val pokemonStates: State<Map<String, Boolean?>> = _pokemonStates

    private val _gensGuessed = mutableIntStateOf(0)
    val gensGuessed: State<Int> = _gensGuessed

    private val _gensCount = mutableIntStateOf(0)
    val gensCount: State<Int> = _gensCount

    private var currentCorrectPokemon: Species? = null

    init {
        fetchRandomGeneration()
    }

    fun checkIfCorrectPokemon(selectedPokemonName: String): Boolean? {
        if (!_canClick.value) return null
        _canClick.value = false

        val isCorrect = selectedPokemonName == currentCorrectPokemon?.name
        _pokemonStates.value = _pokemonStates.value.toMutableMap().apply {
            put(selectedPokemonName, isCorrect)
        }
        _isCorrectState.value = isCorrect

        if (isCorrect) {
            _gensGuessed.intValue += 1
        }
        _gensCount.intValue += 1

        return isCorrect
    }

    fun fetchNextGeneration() {
        fetchRandomGeneration()
    }

    private fun fetchRandomGeneration() {
        viewModelScope.launch {
            _canClick.value = true
            _isCorrectState.value = null
            _pokemonStates.value = emptyMap()

            val generationCount = getGenerationCount()
            if (generationCount <= 0) return@launch

            val randomNumber = Random.nextInt(1, generationCount + 1)
            val genResult = getGenerationDetailWithNumber(randomNumber.toString())
            _genInfo.value = genResult

            if (genResult is Resource.Success) {
                val generation = genResult.data
                val speciesList = generation?.pokemon_species ?: emptyList()

                if (speciesList.isNotEmpty()) {
                    val correctSpecies = speciesList.random()
                    currentCorrectPokemon = correctSpecies

                    val pokemonIdOrName = correctSpecies.url.trimEnd('/').split("/").last()
                    _targetPokemon.value = repository.getPokemonInfoWithNumber(pokemonIdOrName)

                    setupPokemonOptions(correctSpecies)
                }
            }
        }
    }

    private fun setupPokemonOptions(correctSpecies: Species) {
        viewModelScope.launch {
            val allSpeciesResource = repository.getPokemonSpecies()
            if (allSpeciesResource is Resource.Success) {
                val allSpecies = allSpeciesResource.data?.results ?: emptyList()
                val incorrectSpecies = allSpecies.filter { it.name != correctSpecies.name }

                if (incorrectSpecies.size >= 3) {
                    val selectedIncorrect = incorrectSpecies.shuffled().take(3)
                    val options = (selectedIncorrect + correctSpecies).shuffled()
                    _randomPokemon.value = options
                }
            }
        }
    }

    private suspend fun getGenerationDetailWithNumber(genNumber: String): Resource<GenerationDetail> {
        return repository.getGenerationDetailWithNumber(genNumber)
    }

    private suspend fun getGenerationCount(): Int {
        return repository.getGenerationCount().data ?: 0
    }

    fun showCorrectPokemon() {
        val correctName = currentCorrectPokemon?.name
        if (correctName != null) {
            _pokemonStates.value = _pokemonStates.value.toMutableMap().apply {
                put(correctName, true)
            }
        }
    }

    fun addCorrectAnswer() {
        _gensGuessed.intValue += 1
    }

    fun addGenerationCount() {
        _gensCount.intValue += 1
    }
}
