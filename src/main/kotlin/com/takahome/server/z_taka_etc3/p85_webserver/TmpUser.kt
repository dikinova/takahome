package com.takahome.server.z_taka_etc3.p85_webserver

// models/User.kt
data class TmpUser(
    val id: Int,
    val name: String,
    val email: String
)

data class TmpProduct(
    val id: Int,
    val name: String,
    val price: Double
)

data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String? = null
)


// 模拟数据处理函数
fun getUserById(id: Int): TmpUser? {
    val users = listOf(
        TmpUser(1, "张三", "zhangsan@example.com"),
        TmpUser(2, "李四", "lisi@example.com"),
        TmpUser(3, "王五", "wangwu@example.com")
    )
    return users.find { it.id == id }
}

fun getAllUsers(): List<TmpUser> {
    return listOf(
        TmpUser(1, "张三", "zhangsan@example.com"),
        TmpUser(2, "李四", "lisi@example.com"),
        TmpUser(3, "王五", "wangwu@example.com")
    )
}

fun createUser(user: TmpUser): TmpUser {
    // 模拟创建用户，实际应用中会保存到数据库
    return user.copy(id = (1..1000).random())
}

fun updateUser(id: Int, user: TmpUser): TmpUser {
    // 模拟更新用户
    return user.copy(id = id)
}

fun deleteUser(id: Int) {
    // 模拟删除用户
    println("删除用户: $id")
}

fun searchProducts(keyword: String, page: Int, size: Int): List<TmpProduct> {
    val allProducts = listOf(
        TmpProduct(1, "笔记本电脑", 5999.0),
        TmpProduct(2, "智能手机", 3999.0),
        TmpProduct(3, "平板电脑", 2999.0),
        TmpProduct(4, "智能手表", 1999.0)
    )

    return allProducts
        .filter { it.name.contains(keyword, ignoreCase = true) }
        .drop((page - 1) * size)
        .take(size)
}

fun getProductById(id: Int): TmpProduct? {
    val products = listOf(
        TmpProduct(1, "笔记本电脑", 5999.0),
        TmpProduct(2, "智能手机", 3999.0),
        TmpProduct(3, "平板电脑", 2999.0)
    )
    return products.find { it.id == id }
}

fun getProductsByCategory(category: String): List<TmpProduct> {
    return when (category.lowercase()) {
        "electronics" -> listOf(
            TmpProduct(1, "笔记本电脑", 5999.0),
            TmpProduct(2, "智能手机", 3999.0)
        )

        "accessories" -> listOf(
            TmpProduct(3, "智能手表", 1999.0)
        )

        else -> listOf(
            TmpProduct(1, "笔记本电脑", 5999.0),
            TmpProduct(2, "智能手机", 3999.0),
            TmpProduct(3, "智能手表", 1999.0)
        )
    }
}

