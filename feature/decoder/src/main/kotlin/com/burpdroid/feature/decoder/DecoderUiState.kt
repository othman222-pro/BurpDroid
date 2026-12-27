package com.burpdroid.feature.decoder

data class DecoderUiState(
    val input: String = "",
    val output: String = "",
    val error: String? = null,
    val mode: String = "URL"
)
