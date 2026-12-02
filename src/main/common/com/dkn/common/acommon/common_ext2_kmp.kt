package com.dkn.common.acommon

fun Iterable<Int>.accumulateSum(): List<Int> {
    /*
numbers = [1, 2, 3, 4, 5]

# 默认累积（加法）
result = list(itertools.accumulate(numbers))
print("累积结果:", result)  # [1, 3, 6, 10, 15]

 */
    val result = mutableListOf<Int>()
    var sum = 0
    for (x in this) {
        sum += x
        result.add(sum)
    }
    return result
}


val regx_allpuncs = """ \p{P} """.trim().toRegex()
fun String.remove_all_puncts(): String {
    /*
    最推荐的正则表达式：
\\p{P} - 移除所有标点符号（包括Unicode）

\\p{Punct} - 移除ASCII标点符号
     */
//            // 方法2: 使用 \\p{P} 匹配所有标点符号（包括Unicode）
    return this.replace(regx_allpuncs, "")

    /*

public class RemovePunctuation {
    public static void com.takahome.installer.main(String[] args) {
        String text = "Hello, World! This is a p95test-string; with 'various' punctuation.";

        // 方法1: 使用 \\p{Punct} 匹配所有标点符号
        String result1 = text.replaceAll("\\p{Punct}", "");
        System.out.println("方法1: " + result1);

        // 方法2: 使用 \\p{P} 匹配所有标点符号（包括Unicode）
        String result2 = text.replaceAll("\\p{P}", "");
        System.out.println("方法2: " + result2);

        // 方法3: 自定义标点符号字符类
        String result3 = text.replaceAll("[,!;:'\".?-]", "");
        System.out.println("方法3: " + result3);
    }
}


 */


}


fun <T> T.alsoAssure(msg: String? = null, p: (T) -> Boolean): T {
    if (!p(this)) {
        throw RuntimeException("assure err1104 $msg")
    }
    return this
}

fun String.assureNoDoubleQuote(): String {
    return this.alsoAssure { !it.contains('"') }
}


fun <T> Sequence<T>.toLinkedHashSet(): LinkedHashSet<T> {
    /*
    注意 这个函数是不需要的 缺省的toSet就已经是 LinkedHashset
    包括 toMap 缺省实现就是 LinkedHashmap
     */
    return LinkedHashSet(this.toList())
}


open class MyBaseExp(e: String?) : RuntimeException(e)

class MyReloadException(e: String) : MyBaseExp(e)


fun List<Any>.printLines(): String {
    return "\n" + this.joinToString(separator = "\n") + "\n"
}

fun <T> List<T>.takeIfNotEmpty(): List<T>? {
    return this.takeIf { it.isNotEmpty() }
}

fun <T> interleaveByIndex(vararg iterators: Iterator<T>): Sequence<T> = sequence {
    var index = 0
    while (true) {
        var hasAny = false
        for (it in iterators) {
            if (it.hasNext()) {
                hasAny = true
                yield(it.next())
            }
        }
        if (!hasAny) break
        index++
    }
}

fun test_interleaveByIndex() {
    val it1 = listOf(1, 2, 3).iterator()
    val it2 = listOf(10, 20).iterator()
    val it3 = listOf(100, 200, 300, 400).iterator()

    val result = interleaveByIndex(it1, it2, it3).toList()
    println(result)
//    [1, 10, 100, 2, 20, 200, 3, 300, 400]
}