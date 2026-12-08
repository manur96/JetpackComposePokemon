package com.plcoding.jetpackcomposepokedex.data.remote.response

data class GenerationDetail(
    val abilities: List<AbilityX>,
    val id: Int,
    val main_region: MainRegion,
    val moves: List<MoveX>,
    val names: List<GenerationName>,
    val name: String,
    val pokemon_species: List<Species>,
    val types: List<TypeX>,
    val version_groups: List<VersionGroup>,
)

data class MainRegion(
    val name: String,
    val url: String,
)

data class GenerationName(
    val name: String,
    val language: Language,
)

data class Language(
    val name: String,
    val url: String,
)
