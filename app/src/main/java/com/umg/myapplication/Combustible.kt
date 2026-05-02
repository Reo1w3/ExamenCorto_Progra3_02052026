package com.umg.myapplication

data class Combustible (
    val tipo: String, //Regular, Super, Diesel
    val precio: Double,
    val fecha: String,
    val notas: String = ""

){

}