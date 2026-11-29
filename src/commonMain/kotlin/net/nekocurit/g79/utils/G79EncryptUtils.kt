package net.nekocurit.g79.utils

import korlibs.crypto.AES
import korlibs.crypto.CipherMode.Companion.CBC
import korlibs.crypto.CipherPadding.Companion.NoPadding
import korlibs.crypto.with
import net.nekocurit.utils.nextString
import kotlin.random.Random

object G79EncryptUtils {

    const val KEY_FLAG = 0x0C
    const val RANDOM_TAIL_LENGTH = 16
    const val RANDOM_CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"

    val keys = arrayOf(
        "60F1E0D1FD635362430747215CF1C2FF",
        "EA5B62D27D0338374852C4B9469D7AC6",
        "17238D55501C5F020B155FB3303591E6",
        "8C5CEAE0F443E006A050266F73ADD5B0",
        "1C02CE22FB22F0E72060217418F351F3",
        "9A01773FEBB0CFE0EBDBF37F4D23C27F",
        "43F32300BF252CC320E2572ACE766367",
        "07F161011B3101F1ED0301735631E734",
        "0454E7707A5F37565601E100406060AF",
        "647554BAD3100C43C16660F002CC10F3",
        "E157213170F842382032564265B0B043",
        "914FC59311B04151393EF6896A847636",
        "0710C0205D224237025323265C145FA1",
        "054E6F01165267025C3111F562A921E9",
        "722D1789E792E2CA0D5322211FD0F5AE",
        "91F7C751FCF671F34943430772341799",
    )
        .map { hex ->
            hex
                .chunked(2)
                .map { it.toInt(16).toByte() }
                .toByteArray()
        }
        .toTypedArray()

    fun httpEncrypt(body: String) = (body.encodeToByteArray() + Random.nextString(RANDOM_TAIL_LENGTH, RANDOM_CHARS).encodeToByteArray())
        .let { input ->
            val keyIndex = (Random.nextInt(keys.size))

            val iv = Random.nextString(16, RANDOM_CHARS).encodeToByteArray()
            val encrypted = AES(keys[keyIndex])
                .with(CBC, NoPadding, iv)
                .encrypt(input + ByteArray((input.size + 15) / 16 * 16 - input.size))

            iv + encrypted + byteArrayOf(((keyIndex shl 4) or KEY_FLAG).toByte())
        }
        .toHexString()

    fun httpDecrypt(payload: ByteArray): String = payload
        .decodeToString()
        .filterNot { it.isWhitespace() }
        .hexToByteArray()
        .let { decryptRaw(it) }
        .let { extractJsonObject(it) }


    fun httpDecrypt(payload: String): String = httpDecrypt(payload.encodeToByteArray())

    // 下为AI生成代码
    private fun decryptRaw(payload: ByteArray): String {
        require(payload.size >= 18) { "payload too short: ${payload.size}" }
        val cipherLength = payload.size - 17
        require(cipherLength > 0 && cipherLength % 16 == 0) { "invalid ciphertext length: $cipherLength" }

        val keyIndex = (payload.last().toInt() ushr 4) and 0x0F
        require(keyIndex < keys.size) { "invalid key index: $keyIndex" }

        val iv = payload.copyOfRange(0, 16)
        val ciphertext = payload.copyOfRange(16, payload.size - 1)
        val decrypted = AES(keys[keyIndex])
            .with(CBC, NoPadding, iv)
            .decrypt(ciphertext)

        val end = decrypted.indexOfLast { it != 0.toByte() }
        if (end < 0) return ""

        // 只去掉零填充; 末尾 16 字节随机串交给 extractJsonObject 按花括号裁掉,
        // 服务端填充不一定是零, 定长裁剪可能切掉 JSON 尾部。
        return decrypted.copyOfRange(0, end + 1).decodeToString()
    }

    fun extractJsonObject(text: String): String {
        val start = text.indexOf('{')
        if (start < 0) return text

        var depth = 0
        var inString = false
        var escaped = false

        for (index in start until text.length) {
            val char = text[index]
            when {
                escaped -> escaped = false
                char == '\\' && inString -> escaped = true
                char == '"' -> inString = !inString
                inString -> Unit
                char == '{' -> depth++
                char == '}' -> {
                    depth--
                    if (depth == 0) return text.substring(start, index + 1)
                }
            }
        }
        return text.substring(start)
    }
}