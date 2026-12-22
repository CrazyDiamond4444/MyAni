package com.example.myani.data.response

data class NodeStudio(
    val id: Int,
    val name: String,
    val isAnimationStudio: Boolean
){
    fun getAnimationStudio(): String{
        if (isAnimationStudio) {
            return name
        }
        else{
            return "N/A"
        }
    }
}
