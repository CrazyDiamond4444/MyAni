package com.example.myani.data.response

data class StaffCharactersEdge(
    val id: Int,
    val node: StaffCharactersNode,
    val characters: List<StaffCharactersCharacter>
)
