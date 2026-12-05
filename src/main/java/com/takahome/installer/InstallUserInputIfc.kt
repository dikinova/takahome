package com.takahome.installer

import java.nio.file.Path

/*


密码问题 todo 是否一定需要输入密码？
    如果是重新启动db volume 那么就会使用之前的密码 如此后续的就无法连接了。
    因此 如果存在volume
        提供直接删除的方法 （输入yes）
        否则将停止 退出安装


目录

端口




时区

网络代理
    输入1 则直接使用当前系统的https-proxy配置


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