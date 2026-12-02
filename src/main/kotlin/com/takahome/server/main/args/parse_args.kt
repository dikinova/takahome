package com.takahome.server.main.args

import net.sourceforge.argparse4j.ArgumentParsers
import net.sourceforge.argparse4j.impl.Arguments
import net.sourceforge.argparse4j.inf.ArgumentParserException
import net.sourceforge.argparse4j.inf.Namespace

fun parse_args_demo(args: Array<String>): Namespace? {


    // 1. 创建主解析器
    val parserMain = ArgumentParsers.newFor("takahome")
        .build()
        .defaultHelp(true)
        .description("ytb video downloader")

    parserMain.addArgument("--prod").help(". xxxx")
        .action(Arguments.storeTrue())

    parserMain.addArgument("--dev").help(". xxxx")
        .action(Arguments.storeTrue())


    // 2. 添加子命令系统
    val subparsers = parserMain.addSubparsers()
        .help("可用的子命令")
        .dest("command") // 将子命令名存储到 "command" 属性中


    // 3. 定义 "add" 子命令
    val addParser = subparsers.addParser("add")
        .help("添加一个新项目")
    addParser.addArgument("item")
        .help("要添加的项目名称")
        .nargs("+") // 接受一个或多个参数


    // 4. 定义 "remove" 子命令
    val removeParser = subparsers.addParser("remove")
        .help("移除一个现有项目")
    removeParser.addArgument("item")
        .help("要移除的项目名称")

    // 4. 定义 "remove" 子命令
    val downloadParser = subparsers.addParser("download")
        .help("download")

//    downloadParser.addArgument("item")
//        .help("要移除的项目名称")

    val parser=downloadParser


//    val parser = ArgumentParsers
//        .newFor("takahome")
//        .build()
//        .defaultHelp(true)
//        .description(
//            "app\nbbb"s
//
//
//        )
//        .epilog(
//            "SIZE:\n"
//                    + "KB 1000, K 1024, "
//        )



//    parser.addArgument("--download").help(". xxxx")
//        .action(Arguments.storeTrue())

    parser.addArgument("--gui").help(". xxxx")
        .action(Arguments.storeTrue())

    parser.addArgument("--wasm").help(". xxxx")
        .action(Arguments.storeTrue())






    try {
        val res: Namespace = parser.parseArgs(args)
        println("res: $res ")
        return res
    } catch (e: ArgumentParserException) {
        parser.handleError(e)
        return null
    }
}


fun main(args: Array<String>){


//    val args= listOf("--help","--gui").toTypedArray()
    val args2: Array<String> = listOf("add").toTypedArray()

    parse_args_demo(args2)

//    try {
//        val res: Namespace = parser.parseArgs(args)
//        println("res: $res ")
//        return res
//    } catch (e: ArgumentParserException) {
//        parser.handleError(e)
//        return null
//    }
}

fun Namespace.faa(){

}

fun args_devgui(): Array<String> {
    return listOf("--gui", "--dev").toTypedArray()
}


