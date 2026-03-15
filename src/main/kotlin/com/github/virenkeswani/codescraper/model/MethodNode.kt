package com.github.virenkeswani.codescraper.model


data class MethodNode(
    val name: String,
    val requestType: String,
    val filePath: String,
    val lineNumber: Int,
    val calls: List<CallNode>
){
    override fun toString(): String {
        return "$name()"
    }
}