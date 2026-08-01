package com.practicemate.app.feature.metronome

import android.content.res.Resources
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal fun Resources.readLittleEndianPcm16(resourceId: Int): ShortArray {
    val bytes = openRawResource(resourceId).use { it.readBytes() }
    require(bytes.size % Short.SIZE_BYTES == 0) { "PCM 资源长度必须为偶数" }

    val samples = ShortArray(bytes.size / Short.SIZE_BYTES)
    ByteBuffer.wrap(bytes)
        .order(ByteOrder.LITTLE_ENDIAN)
        .asShortBuffer()
        .get(samples)
    return samples
}
