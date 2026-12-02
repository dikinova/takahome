package com.takahome.server.z_demo.etc;

import net.sourceforge.argparse4j.ArgumentParsers;
import net.sourceforge.argparse4j.inf.*;

public class CLIWithSubcommands {
    public static void main(String[] args) {
        // 1. 创建主解析器
        ArgumentParser parser = ArgumentParsers.newFor("mycli")
                .build()
                .defaultHelp(true)
                .description("一个支持子命令的示例CLI工具。");

        // 2. 添加子命令系统
        Subparsers subparsers = parser.addSubparsers()
                .help("可用的子命令")
                .dest("command"); // 将子命令名存储到 "command" 属性中

        // 3. 定义 "add" 子命令
        Subparser addParser = subparsers.addParser("add")
                .help("添加一个新项目");
        addParser.addArgument("item")
                .help("要添加的项目名称")
                .nargs("+"); // 接受一个或多个参数

        // 4. 定义 "remove" 子命令
        Subparser removeParser = subparsers.addParser("remove")
                .help("移除一个现有项目");
        removeParser.addArgument("item")
                .help("要移除的项目名称");

        // 5. 解析命令行参数
        Namespace ns = null;
        try {
            ns = parser.parseArgs(args);
            
            // 6. 根据解析出的子命令执行不同逻辑
            String command = ns.getString("command");
            if ("add".equals(command)) {
                System.out.println("执行添加操作...");
                System.out.println("项目: " + ns.getList("item"));
            } else if ("remove".equals(command)) {
                System.out.println("执行移除操作...");
                System.out.println("项目: " + ns.getString("item"));
            }
            
        } catch (ArgumentParserException e) {
            parser.handleError(e);
            System.exit(1);
        }
    }
}