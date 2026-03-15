package com.github.virenkeswani.codescraper.model

data class ClassNode(
    val name: String,
    val type: String,
    val filePath: String,
    val methods: List<MethodNode>
){
    override fun toString(): String {
        return "$name [$type]"
    }
}