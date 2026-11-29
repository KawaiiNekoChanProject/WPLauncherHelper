package net.nekocurit.g79.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive
import net.nekocurit.g79.utils.G79EncryptUtils
import net.nekocurit.g79.utils.G79SignUtils
import net.nekocurit.utils.json
import net.nekocurit.utils.nextString
import net.nekocurit.utils.nextUuid
import net.nekocurit.x19.data.cookie.AbstractWPLauncherCookie
import kotlin.random.Random

@Suppress("SpellCheckingInspection")
@Serializable
data class RequestG79PeAuth(
    @SerialName("engine_version")
    val engineVersion: String,
    @SerialName("extra_param")
    val extraParam: String = "extra",
    val message: String,
    @SerialName("patch_version")
    val patchVersion: String,
    @SerialName("pay_channel")
    val payChannel: String,
    @SerialName("sa_data")
    val saData: String,
    @SerialName("sauth_json")
    val sauthJson: SauthJson,
    val seed: String,
    val sign: String,
) {
    @Suppress("SpellCheckingInspection")
    @Serializable
    data class SauthJson(
        @SerialName("aim_info")
        val aimInfo: String,
        @SerialName("app_channel")
        val appChannel: String,
        @SerialName("client_login_sn")
        val clientLoginSn: String,
        val deviceid: String,
        val gameid: String = "x19",
        @SerialName("gas_token")
        val gasToken: String = "",
        @SerialName("get_access_token")
        val getAccessToken: String = "1",
        val ip: String = "127.0.0.1",
        @SerialName("is_unisdk_guest")
        val isUnisdkGuest: Int = 0,
        @SerialName("login_channel")
        val loginChannel: String,
        val platform: String = "ad",
        @SerialName("sdk_version")
        val sdkVersion: String,
        val sdkuid: String,
        val sessionid: String,
        @SerialName("source_app_channel")
        val sourceAppChannel: String,
        @SerialName("source_platform")
        val sourcePlatform: String = "ad",
        val step: String,
        val step2: String,
        val udid: String,
    ) {
        companion object {
            const val DEFAULT_AIM_INFO = """{"aim":"127.0.0.1","country":"CN","tz":"+0800","tzid":"","celluar_ip":"","operator":"","is_vpn_enabled":"false"}"""
            const val STEP = "695616851"
            const val STEP2 = "2146985406"

            fun from(cookie: AbstractWPLauncherCookie): SauthJson {
                val raw = cookie.toCookie()
                fun field(name: String) = (raw[name] as? JsonPrimitive)?.content ?: ""

                val appChannel = field("app_channel").ifEmpty { "netease" }
                return SauthJson(
                    aimInfo = field("aim_info").ifEmpty { DEFAULT_AIM_INFO },
                    appChannel = appChannel,
                    clientLoginSn = Random.nextString(32, "0123456789ABCDEF"),
                    deviceid = field("deviceid"),
                    gameid = field("gameid").ifEmpty { "x19" },
                    gasToken = field("gas_token"),
                    loginChannel = field("login_channel").ifEmpty { appChannel },
                    sdkVersion = field("sdk_version").ifEmpty { "5.9.0" },
                    sdkuid = field("sdkuid"),
                    sessionid = field("sessionid"),
                    sourceAppChannel = field("source_app_channel").ifEmpty { appChannel },
                    step = STEP,
                    step2 = STEP2,
                    udid = field("udid"),
                )
            }
        }
    }

    @Suppress("SpellCheckingInspection")
    @Serializable
    data class SaData(
        @SerialName("app_channel")
        val appChannel: String,
        @SerialName("app_ver")
        val appVersion: String,
        @SerialName("core_num")
        val coreNum: String = "u0004",
        @SerialName("cpu_digit")
        val cpuDigit: String = "64",
        @SerialName("cpu_hz")
        val cpuHz: String = "2465600",
        @SerialName("cpu_name")
        val cpuName: String = "placeholder",
        @SerialName("device_height")
        val deviceHeight: String = "900",
        @SerialName("device_model")
        val deviceModel: String = "SAMSUNG#SM-G977N",
        @SerialName("device_width")
        val deviceWidth: String = "1600",
        val disk: String = "",
        val emulator: Int = 0,
        @SerialName("first_udid")
        val firstUdid: String,
        @SerialName("is_guest")
        val isGuest: Boolean = false,
        @SerialName("launcher_type")
        val launcherType: String = "PE_C++",
        @SerialName("mac_addr")
        val macAddress: String = "02:00:00:00:00:00",
        val network: String = "CHANNEL_UNKNOW",
        @SerialName("os_name")
        val osName: String = "android",
        @SerialName("os_ver")
        val osVersion: String = "5.1.1",
        val ram: String = "4294967296",
        val rom: String = "4294967296",
        val root: Boolean = false,
        @SerialName("sdk_ver")
        val sdkVersion: String = "5.2.0",
        @SerialName("start_type")
        val startType: String = "default",
        val udid: String,
    ) {
        companion object {
            const val DEFAULT_APP_VERSION = "3.3.15.268037"

            fun from(sauth: SauthJson) = SaData(
                appChannel = sauth.appChannel,
                appVersion = DEFAULT_APP_VERSION,
                firstUdid = sauth.udid.ifEmpty { "0000000000000000" },
                udid = sauth.udid.ifEmpty { "0000000000000000" },
            )
        }
    }

    companion object {
        const val ENGINE_VERSION = "3.8.15.292836"
        const val LIBRARY_HASH = "c50629910b3d5a1a32a1b47fe7a94bfa"
        const val SIGNATURE_HASH = "2b3e7ca013bb30a74d822579860c042b"
        const val PATCH_VERSION = "3.8.41.296398"
        const val PATCH_RESOURCES_HASH = "ef96df71f1c99d7c93d8d388d67771a8"
        const val PAY_CHANNEL = "dashen_cloudgame"

        fun from(
            cookie: AbstractWPLauncherCookie,
            engineVersion: String = ENGINE_VERSION,
            patchVersion: String = PATCH_VERSION,
            patchResourcesHash: String = PATCH_RESOURCES_HASH,
        ): RequestG79PeAuth {
            val sauth = SauthJson.from(cookie)
            val seed = Random.nextUuid().toString()

            // 引擎版本 + 库哈希 + 补丁版本 + 补丁哈希 + 签名哈希 + seed
            val message = engineVersion + LIBRARY_HASH + patchVersion + patchResourcesHash + SIGNATURE_HASH + seed
            val saData = SaData.from(sauth)

            return RequestG79PeAuth(
                engineVersion = engineVersion,
                message = message,
                patchVersion = patchVersion,
                payChannel = PAY_CHANNEL,
                saData = json.encodeToString(saData),
                sauthJson = sauth,
                seed = seed,
                sign = G79SignUtils.peAuthSign(message),
            )
        }
    }

    fun generateRequestBody() = G79EncryptUtils.httpEncrypt(json.encodeToString(this))
}