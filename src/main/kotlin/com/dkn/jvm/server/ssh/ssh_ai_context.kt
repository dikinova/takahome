package com.dkn.jvm.server.ssh

/*

java平台下用kotlin语言开发函数，实现功能如下：
通过ssh连接到远程主机上执行命令。用密码方式登录。
    每个命令有唯一id
    首先将命令保存到远程主机的目录A=/tmp/abc/$id 之下的临时脚本文件中
    然后执行之
    执行的命令会在远程主机的目录B=/tmp/data/$id 之下产生数据文件
    将目录B之下的所有文件都传送会客户端本地目录C=/tmp/client/$id 之下
    删除目录A 和目录B
    同时函数返回：是否成功执行

    采取suspend函数的形式，可以实时的传回stdout stderr等数据流。


后续总结
    函数参数很多，应该改成接口。

    应该主动给出参数接口和返回数据对象。每个字段给出详细设计，然后如同上面的函数功能给出详细说明。
        其中给出logger:slf4j.ILogger
        并对其中的日志提出要求。



理解了区别后，一个稳健的最佳实践是：在连接前显式调用 session.setTimeout() 来设置一个基础超时，之后再调用 connect()。
这样做既能控制连接超时，也能避免后续的数据读取操作永久阻塞。

不完全是一个意思。虽然它们都叫"超时"，但控制的是连接建立过程中的两个不同阶段，可以理解为总开关和细分控制的关系。
简单来说：
session.setTimeout()：设置一个全局的超时时间，同时影响建立连接和数据传输。
session.connect(timeout)：仅用于设置建立连接这个特定阶段的超时时间。


#!/bin/bash
# 当脚本接收到 EXIT, HUP, INT, TERM 等信号时，杀死所有子进程
trap 'kill $(jobs -p) 2>/dev/null' EXIT HUP INT TERM

# 在后台启动你的程序
#python3 your_program.py &
sleep 101s &

# 等待程序运行结束
wait


ssh user@remote_ip "bash -s" < run_and_cleanup.sh


ssh dknova@192.168.0.143 "bash -s" <  run_and_cleanup.sh


 */