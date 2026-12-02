package com.takahome.server.p35parser.meili.etc

//import net.jpountz.xxhash.XXHashFactory
//
//object Hash64Utils {
//    // 获取最快实例（如果有 native 库会优先使用 JNI，否则自动降级为 Unsafe/纯 Java 实现）
//    private val factory = XXHashFactory.fastestInstance()
//    // 固定的 seed，保持全网一致
//    private const val SEED = 0x97379b06L
//
//    fun xxHash64(input: String): Long {
//        val bytes = input.toByteArray(Charsets.UTF_8)
//        val hash64 = factory.hash64()
//
//        // 返回 64 位 Long 数字
//        return hash64.hash(bytes, 0, bytes.size, SEED)
//    }
//}
//
//fun com.takahome.installer.main() {
//    val hash = Hash64Utils.xxHash64("hello world")
//    println(hash) // 输出 64 位 Long 整数
//}