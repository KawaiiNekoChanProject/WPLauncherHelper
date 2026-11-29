package net.nekocurit.g79.utils

import korlibs.crypto.AES
import korlibs.crypto.CipherMode.Companion.CBC
import korlibs.crypto.CipherPadding.Companion.NoPadding
import korlibs.crypto.with
import net.nekocurit.utils.nextString
import kotlin.random.Random

object G79EncryptUtils {

    const val KEY_FLAG = 0x0C
    const val RANDOM_TAIL_LENGTH_REQUEST = 16
    const val RANDOM_TAIL_LENGTH_RESPONSE = 128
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

    fun httpEncrypt(body: String) = (body.encodeToByteArray() + Random.nextString(RANDOM_TAIL_LENGTH_REQUEST, RANDOM_CHARS).encodeToByteArray())
        .let { input ->
            val keyIndex = (Random.nextInt(keys.size))

            val iv = Random.nextString(RANDOM_TAIL_LENGTH_REQUEST, RANDOM_CHARS).encodeToByteArray()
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
        .let { raw ->
            AES(keys[(raw.last().toInt() ushr 4) and 0x0F])
                .with(CBC, NoPadding, raw.copyOfRange(0, 16))
                .decrypt(raw.copyOfRange(16, raw.size - 1))
        }
        .let { decrypted ->
            val end = decrypted.indexOfLast { it != 0.toByte() }
            decrypted.copyOfRange(0, end + 1 - RANDOM_TAIL_LENGTH_RESPONSE)
        }
        .decodeToString()
}