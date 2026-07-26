package com.example.data.remote

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<ContentRequest>,
    val systemInstruction: ContentRequest? = null
)

@JsonClass(generateAdapter = true)
data class ContentRequest(
    val role: String? = null,
    val parts: List<PartRequest>
)

@JsonClass(generateAdapter = true)
data class PartRequest(
    val text: String? = null,
    val inlineData: InlineDataRequest? = null
)

@JsonClass(generateAdapter = true)
data class InlineDataRequest(
    val mimeType: String,
    val data: String
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<CandidateResponse>? = null,
    val error: ErrorResponse? = null
)

@JsonClass(generateAdapter = true)
data class CandidateResponse(
    val content: ContentResponse? = null
)

@JsonClass(generateAdapter = true)
data class ContentResponse(
    val parts: List<PartResponse>? = null
)

@JsonClass(generateAdapter = true)
data class PartResponse(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class ErrorResponse(
    val code: Int? = null,
    val message: String? = null
)
