package com.xiuxin.app.domain.time

import kotlinx.coroutines.flow.StateFlow

interface TimeTickSource {
    val ticks: StateFlow<Long>
    fun pulse()
}
