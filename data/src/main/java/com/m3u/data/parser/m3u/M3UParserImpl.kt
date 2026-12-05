package com.m3u.data.parser.m3u

import android.util.Base64
import dev.oxyroid.parser.m3u.M3UPlaylistParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flowOn
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.nio.charset.StandardCharsets
import javax.inject.Inject

internal class M3UParserImpl @Inject constructor() : M3UParser {
    override fun parse(input: InputStream) = M3UPlaylistParser
        .parse(decodificarSiEsNecesario(input))
        .asFlow()
        .flowOn(Dispatchers.Default)

    private fun decodificarSiEsNecesario(input: InputStream): InputStream {
        val rawBytes = input.readBytes()
        val texto = String(rawBytes, StandardCharsets.UTF_8).trim()
        if (texto.startsWith("#EXTM3U", ignoreCase = true) || texto.startsWith("#EXTINF", ignoreCase = true)) {
            return ByteArrayInputStream(rawBytes)
        }
        return try {
            val limpio = texto.replace("\\s".toRegex(), "")
            val decoded = Base64.decode(limpio, Base64.DEFAULT)
            ByteArrayInputStream(decoded)
        } catch (_: Exception) {
            ByteArrayInputStream(rawBytes)
        }
    }
}
