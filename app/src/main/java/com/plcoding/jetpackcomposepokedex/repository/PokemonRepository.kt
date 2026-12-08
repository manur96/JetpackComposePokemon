package com.plcoding.jetpackcomposepokedex.repository

import com.plcoding.jetpackcomposepokedex.data.remote.PokeAPI
import com.plcoding.jetpackcomposepokedex.data.remote.response.Generation
import com.plcoding.jetpackcomposepokedex.data.remote.response.GenerationDetail
import com.plcoding.jetpackcomposepokedex.data.remote.response.GenerationResponse
import com.plcoding.jetpackcomposepokedex.data.remote.response.Pokemon
import com.plcoding.jetpackcomposepokedex.data.remote.response.PokemonList
import com.plcoding.jetpackcomposepokedex.data.remote.response.PokemonSpeciesResponse
import com.plcoding.jetpackcomposepokedex.data.remote.response.Species
import com.plcoding.jetpackcomposepokedex.data.remote.response.SpeciesList
import com.plcoding.jetpackcomposepokedex.util.Resource
import dagger.hilt.android.scopes.ActivityScoped
import javax.inject.Inject

@ActivityScoped
class PokemonRepository @Inject constructor(
    private val api: PokeAPI
) {
    suspend fun getPokemonList(limit: Int, offset: Int): Resource<PokemonList> {
        val response = try {
            api.getPokemonList(limit, offset)
        } catch (e: Exception) {
            return Resource.Error("An unknown error occurred.")
        }
        return Resource.Success(response)
    }

    suspend fun getPokemonInfoWithName(pokemonName: String): Resource<Pokemon> {
        val response = try {
            api.getPokemonInfoWithName(pokemonName)
        } catch (e: Exception) {
            return Resource.Error("An unknown error occurred while fetching pokemon ${pokemonName}.")
        }
        return Resource.Success(response)
    }

    suspend fun getPokemonInfoWithNumber(pokemonNumber: String): Resource<Pokemon> {
        val response = try {
            api.getPokemonInfoWithNumber(pokemonNumber)
        } catch (e: Exception) {
            return Resource.Error("An unknown error occurred while fetching pokemon ${pokemonNumber}.")
        }
        return Resource.Success(response)
    }

    suspend fun getPokemonSpeciesCount(): Resource<Int> {
        val response = try {
            api.getPokemonSpecies().count
        } catch (e: Exception) {
            return Resource.Error("An unknown error occurred while fetching pokemon count.")
        }
        return Resource.Success(response)
    }

    suspend fun getPokemonSpecies(): Resource<SpeciesList> {
        val response = try {
            api.getPokemonSpecies()
        } catch (e: Exception) {
            return Resource.Error("An unknown error occurred while fetching pokemon species list.")
        }
        return Resource.Success(response)
    }


    suspend fun getPokemonGeneration(pokemonNumber: String): Resource<PokemonSpeciesResponse> {
        val response = try {
            api.getPokemonSpeciesInfo(pokemonNumber)
        } catch (e: Exception) {
            return Resource.Error("An unknown error occurred while fetching the generation of the pokemon ${pokemonNumber}.")
        }
        return Resource.Success(response)
    }
    suspend fun getAllGenerations(): Resource<GenerationResponse> {
        return try {
            val response = api.getAllGenerations()
            Resource.Success(response)
        } catch (e: Exception) {
            Resource.Error("An unknown error occurred while fetching all generations.")
        }
    }

    suspend fun getGenerationCount(): Resource<Int> {
        val response = try {
            api.getAllGenerations().results.count()
        } catch (e: Exception) {
            return Resource.Error("An unknown error occurred while fetching generation count.")
        }
        return Resource.Success(response)
    }

    suspend fun getGenerationDetailWithNumber(genNumber: String): Resource<GenerationDetail> {
        val response = try {
            api.getGenerationsInfoWithId(genNumber)
        } catch (e: Exception) {
            return Resource.Error("An unknown error occurred while fetching generation ${genNumber}.")
        }
        return Resource.Success(response)
    }
}