package net.nekocurit.g79.utils

import kotlin.io.encoding.Base64

/**
 * `pe-authentication` 请求签名
 *
 * 对应官方客户端里对 `versionMessage` 做的一轮自定义摘要运算, 结果用于 `sign` 字段。
 * 全部按 32 位无符号运算实现, Kotlin 的 `Int` 溢出环绕正好等价。
 *
 * @param signProfile 轮密钥与移位的分组下标, 官方客户端取 4
 * @param transformRounds 状态变换的轮数, 官方客户端取 7
 */
object G79SignUtils {

    @Suppress("SpellCheckingInspection")
    private val ROUND_KEY_BYTES = intArrayOf(
        98, 37, 30, 246, 64, 179, 64, 192, 81, 90,
        94, 38, 170, 199, 182, 233, 68, 234, 190, 164,
        169, 207, 222, 75, 96, 75, 187, 246, 112, 188,
        191, 190, 195, 89, 91, 101, 146, 204, 12, 143,
        125, 244, 239, 255, 209, 93, 132, 133, 198, 126,
        155, 40, 250, 39, 161, 234, 133, 48, 239, 212,
        5, 29, 136, 4, 230, 205, 225, 33, 214, 7,
        55, 195, 135, 13, 213, 244, 237, 20, 90, 69,
    )

    private val ROTATIONS = intArrayOf(
        1, 6, 10, 13, 2, 5, 9, 14, 4, 7,
        11, 3, 3, 8, 11, 5, 1, 7, 11, 14,
    )

    /** 补位用的固定字, 2882398599u */
    private const val FILLER_WORD = -1412568697

    fun peAuthSign(value: String, signProfile: Int = 4, transformRounds: Int = 7): String {
        require(signProfile >= 0 && transformRounds > 0) { "invalid sp/tr parameters" }
        require(16 * signProfile + 16 <= ROUND_KEY_BYTES.size) { "invalid sp/tr parameters" }
        require(4 * signProfile + 4 <= ROTATIONS.size) { "invalid sp/tr parameters" }

        val source = if (value.length % 4 != 0) value + "0".repeat(4 - value.length % 4) else value
        val input = source.encodeToByteArray()

        val words = ArrayList<Int>(input.size / 4 + 1)
        var index = 0
        while (index < input.size) {
            words.add(
                ((input[index].toInt() and 0xFF) shl 24) or
                        ((input[index + 1].toInt() and 0xFF) shl 16) or
                        ((input[index + 2].toInt() and 0xFF) shl 8) or
                        (input[index + 3].toInt() and 0xFF)
            )
            index += 4
        }
        while (words.size % 64 != 0) words.add(FILLER_WORD)

        val roundKeys = IntArray(4) { i ->
            val offset = 16 * signProfile + i * 4
            (ROUND_KEY_BYTES[offset] and 0xFF) or
                    ((ROUND_KEY_BYTES[offset + 1] and 0xFF) shl 8) or
                    ((ROUND_KEY_BYTES[offset + 2] and 0xFF) shl 16) or
                    ((ROUND_KEY_BYTES[offset + 3] and 0xFF) shl 24)
        }
        val rotation0 = ROTATIONS[4 * signProfile]
        val rotation1 = ROTATIONS[4 * signProfile + 1]
        val rotation2 = ROTATIONS[4 * signProfile + 2]
        val rotation3 = ROTATIONS[4 * signProfile + 3]

        var stateA = 1732584193
        var stateB = 0xEFCDAB89.toInt()
        var stateC = 0x98BADCFE.toInt()
        var stateD = 0x10325476

        repeat(transformRounds) {
            index = 0
            while (index < words.size) {
                val word = words[index]

                val stepA = stateA + ((stateB and stateC) or (stateB.inv() and stateD))
                stateA = stateB + ((stepA + word + roundKeys[0]) shl rotation0)

                val stepB = stateA + ((stateB and stateD) or (stateD.inv() and stateC))
                stateB += (stepB + word + roundKeys[1]) shl rotation1

                val stepC = stateA + (stateB xor stateC xor stateD)
                stateC = stateB + ((stepC + word + roundKeys[2]) shl rotation2)

                val stepD = stateC xor (stateB or stateD)
                stateD = stateB + ((stateA + stepD + word + roundKeys[3]) shl rotation3)

                index += 4
            }
        }

        val signature = ByteArray(16)
        fun putLittleEndian(value: Int, offset: Int) {
            signature[offset] = value.toByte()
            signature[offset + 1] = (value ushr 8).toByte()
            signature[offset + 2] = (value ushr 16).toByte()
            signature[offset + 3] = (value ushr 24).toByte()
        }
        putLittleEndian(stateA, 0)
        putLittleEndian(stateB, 4)
        putLittleEndian(stateC, 8)
        putLittleEndian(stateD, 12)

        return Base64.encode(signature)
    }
}