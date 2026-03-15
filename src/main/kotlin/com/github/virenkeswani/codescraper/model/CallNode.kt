package com.github.virenkeswani.codescraper.model

data class CallNode(
    val className: String,
    val methodName: String,
    val type: String, // Service / Repository
    val filePath: String?,
    val lineNumber: Int,
    val children: MutableList<CallNode> = mutableListOf()
) {
    override fun toString(): String {
        return "$className.$methodName()"
    }
}