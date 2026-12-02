package com.takahome.server.main.args

import com.takahome.server.main.AppStarterSubcmd
import net.sourceforge.argparse4j.ArgumentParsers
import net.sourceforge.argparse4j.impl.Arguments
import net.sourceforge.argparse4j.inf.ArgumentParserException
import net.sourceforge.argparse4j.inf.Namespace

@Suppress("UsePropertyAccessSyntax")
object TakaAppParser {
    /*

    -v add file1.txt file2.txt

     */
    @JvmStatic
    fun parse_args(args: Array<String>): Namespace? {
        // 1. 创建主解析器


        val argsOK2 = "--prod --dev download".split(" ").toTypedArray()
        val argsOK3 = "-v -c xyz add file1.txt file2.txt".split(" ").toTypedArray()

        val argsOK1 = listOf("--prod", "download").toTypedArray()
//        val args=listOf("-v","-c","add","file1.txt","file2.txt",).toTypedArray()

        val parser = ArgumentParsers.newFor("takahome")
            .build()
            .defaultHelp(true)
            .description("一个支持全局选项和子命令的示例CLI工具。")

        // 2. 添加主命令的全局选项（在所有子命令之前生效）
        parser.addArgument("-v", "--verbose")
            .help("启用详细输出模式")
            .action(Arguments.storeTrue()) // 布尔标志，不需要参数

        parser.addArgument("--prod")
            .help("启用详细输出模式")
            .action(Arguments.storeTrue()) // 布尔标志，不需要参数
            .setDefault(true)

        parser.addArgument("--dev")
            .help("启用详细输出模式")
            .action(Arguments.storeTrue()) // 布尔标志，不需要参数

        parser.addArgument("-c", "--config")
            .help("指定配置文件路径")
            .setDefault("default.conf") // 设置默认值

        if (false) {
            parser.addArgument("--color")
                .choices<String?>("auto", "always", "never")
                .setDefault("auto")
                .help("设置输出颜色模式")
        }

        // 3. 添加子命令系统
        val subparsers = parser.addSubparsers()
            .help("可用的子命令")
            .dest("command") // 将子命令名存储到 "command" 字段

        // 4. 定义 "add" 子命令
        val addParser = subparsers.addParser("add")
            .help("添加一个新项目")
        addParser.addArgument("item")
            .help("要添加的项目名称")
            .nargs("+")

        // 5. 定义 "remove" 子命令
        val removeParser = subparsers.addParser("remove")
            .help("移除一个现有项目")
        removeParser.addArgument("item")
            .help("要移除的项目名称")

        //hello
        val helloParser = subparsers.addParser(AppStarterSubcmd.hello.name)
            .help("hello")

        //check
        val checkParser = subparsers.addParser(AppStarterSubcmd.check.name)
            .help("check")

        //download
        val downloadParser = subparsers.addParser("download")
            .help("移除一个现有项目")

        //parser
        val parseParser = subparsers.addParser("parser")
            .help("解析视频数据")

        //test100
        val test100Parser = subparsers.addParser("test100")
            .help("移除一个现有项目")



        if (false) {

            downloadParser.addArgument("--gui").help(". xxxx")
                .action(Arguments.storeTrue())

            downloadParser.addArgument("--wasm").help(". xxxx")
                .action(Arguments.storeTrue())

            downloadParser.addArgument("item")
                .help("要移除的项目名称")
        }


        try {
            val res: Namespace = parser.parseArgs(args)
            println("res: $res ")
            return res
        } catch (e: ArgumentParserException) {
            println("error: $e")
            parser.handleError(e)
            return null
        }


        // 6. 解析命令行参数
        var ns: Namespace? = null
        try {
            ns = parser.parseArgs(args)


            // 7. 获取全局选项的值
            val verbose = ns.getBoolean("verbose")
            val configFile = ns.getString("config")
            val colorMode = ns.getString("color")

            if (verbose) {
                println("[详细模式] 正在处理...")
                println("[详细模式] 配置文件: " + configFile)
                println("[详细模式] 颜色模式: " + colorMode)
            }


            // 8. 获取子命令并执行相应逻辑
            val command = ns.getString("command")
            if ("add" == command) {
                println("执行添加操作...")
                println("项目: " + ns.getList<Any?>("item"))
            } else if ("remove" == command) {
                println("执行移除操作...")
                println("项目: " + ns.getString("item"))
            } else {
                // 没有子命令时，显示帮助
                parser.printHelp()
            }
        } catch (e: ArgumentParserException) {
            parser.handleError(e)
            System.exit(1)
        }
    }
}

