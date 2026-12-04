package com.takahome.installer.etc
import java.time.ZoneId
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import java.time.format.TextStyle



/*

获取当前系统时区
    val zoneId = ZoneId.systemDefault()
    println(zoneId.id)




 */
object TimeZoneUtils {

    /**
     * 验证时区是否合法。
     */
    fun isValid(id: String): Boolean {
        return try {
            ZoneId.of(id.trim())
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * 获取标准化时区 ID。
     *
     * 例如：
     * Asia/Shanghai -> Asia/Shanghai
     * UTC+08:00     -> UTC+08:00
     */
    fun normalize(id: String): String {
        return ZoneId.of(id.trim()).id
    }

    /**
     * 获取 ZoneId 对象。
     */
    fun getZoneId(id: String): ZoneId {
        return ZoneId.of(id.trim())
    }

    /**
     * 获取指定时间的 UTC 偏移量。
     *
     * 夏令时会根据指定时间自动计算。
     */
    fun getOffset(
        id: String,
        instant: Instant = Instant.now()
    ): ZoneOffset {
        return getZoneId(id)
            .rules
            .getOffset(instant)
    }

    /**
     * 获取本地化的时区名称。
     */
    fun getDisplayName(
        id: String,
        locale: Locale = Locale.getDefault()
    ): String {
        return getZoneId(id)
            .getDisplayName(TextStyle.FULL, locale)
    }

    /**
     * 获取所有可用的 IANA 时区 ID。
     */
    fun getAvailableTimeZones(): Set<String> {
        return ZoneId.getAvailableZoneIds()
    }

    /**
     * 获取 Linux TZ 环境变量值。
     *
     * 对于 IANA 地区时区，直接返回其 ID。
     */
    fun toLinuxTZ(id: String): String {
        return normalize(id)
    }



}
