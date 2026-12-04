package com.takahome.installer

import java.nio.file.Path

/*

目录

端口

时区

网络代理

 */
interface InstallUserInputIfc {

    /*
    缺省值自动寻找
        $HOME/takahome_xx


     */
    val homeDir: Path

    /*
    缺省值自动寻找

     */
    val port: Int

    /*

    缺省值来自env
        如果配置https-proxy 使用之
        如果配置http-proxy 使用之
        否则缺省为null


     */
    val httpProxy: String


     val lang:LangItemObj


    /*

    缺省值来自当前system 时区


     */
    val zoneId: String
}