package com.sportcam.live.streaming.model

import com.sportcam.live.streaming.StreamType

data class StreamConfig(
    val type: StreamType,
    val url: String = "",
    val streamKey: String = ""
)

