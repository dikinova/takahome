FROM takahome_base:latest

#如果 Dockerfile 中有多個 RUN 都需要 Bash，可以在前面設定： run命令的管道中遇到任何错误则退出。
SHELL ["/bin/bash", "-o", "pipefail", "-c"]


RUN echo "step61201 takahome image build begin. in build."
RUN env | grep -i proxy || true

#YtdlpVersion变量只是一个docker build的时候强制刷新 对ytdlp重新安装最新版本的控制参数 没有其他意义。
#The default dependency group includes the yt-dlp-ejs package.
RUN apt-get update && \
    YtdlpVersion=20261126 \
      python3 -m pip install -U "yt-dlp[default]" --break-system-packages && \
    rm -rf /var/lib/apt/lists/*

#----------------------------------------

# 2. 设置环境变量
ENV LANG=C.UTF-8
ENV LC_ALL=C.UTF-8

ENV UMASK=0022

# node安装路径是 /usr/bin/node
ENV PATH="/app/bin:/usr/bin:${PATH}"

#如果 TKUSER 只在 Dockerfile 構建期間使用，可以使用 ARG：
ARG TKUSER=1000


ENV JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8 \
    -XX:ErrorFile=/takahome/err_hs_pid%p.log \
    -XX:+HeapDumpOnOutOfMemoryError \
    -XX:HeapDumpPath=/takahome/err_oom_dump.hprof \
    -Dsun.jnu.encoding=UTF-8"


# 将hs_err* oom_dump*文件的路径名称的存在写入状态报告

#java -XX:ErrorFile=/app/logs/hs_err_pid%p.log -jar app.jar
#-XX:RAMPercentage=70.0

#sun.jnu.encoding=UTF-8

#这个命令的作用是删除 APT 包管理器的本地缓存索引文件。


#因为是root用户 所以这些第三方依赖都是安装在root用户的目录之下
# 1. 先拷贝 Gradle Wrapper 相关文件（赋予执行权限）
#COPY gradlew .
#COPY gradle gradle
#RUN chmod +x gradlew
#
## 2. 拷贝依赖配置文件
#COPY build.gradle.kts settings.gradle.kts gradle.properties ./

#dependencies 任务：运行 ./gradlew dependencies 会强制 Gradle 解析并下载 build.gradle 中定义的所有依赖库到镜像内的 $USER_HOME/.gradle/caches 目录中。

# 3. 核心步骤：运行一个仅下载依赖的任务 运行的时候没有任何输出？
# --no-daemon 防止启动守护进程占用资源
# goOffline 会尝试下载所有依赖，或者运行一个无意义的 help 任务触发下载
# 但是 后来发现这些下载还是没有用上。后续仍然需要下载。因此功能是没有正常运作 配置失败。暂时注释掉。
# RUN ./gradlew --no-daemon dependencies || true

# 将 Gradle 生成的应用目录复制到镜像中
# 注意：源路径通常为 build/compose/binaries/main/app/
COPY build/compose/binaries/main/app/takahome/ /app/

COPY ./example /app/example

RUN mkdir -p /app/conf

#COPY ./tetc/config.json /app/conf/
# 添加这行来查看复制结果
#RUN ls -R -lah /takahome/download && ls -lah /takahome/download/bin

RUN chmod +x /app/bin/takahome

#这是用来测试gc状态的目录。
RUN #mkdir -p /takahome/file/gc

RUN chown -R $TKUSER:$TKUSER /app

RUN mkdir /takahome && cd /takahome && \
    mkdir -p file file/gc repo user work work/log work/tmp work/report_backup

RUN mkdir -p /ytb_video_data /ytb_video/tmp

RUN chown -R $TKUSER:$TKUSER /takahome /ytb_video /ytb_video_data

#Dockerfile 中的 USER 指令會修改後續指令使用的預設用戶身份，直到再次遇到另一個 USER 指令。
#這對 RUN、CMD、ENTRYPOINT 都有影響。Podman build 同樣遵循這個 Dockerfile 規則
USER $TKUSER:$TKUSER

# 设置工作目录
WORKDIR /takahome/work

#RUN set -x &&/takahome/bin/takahome --help 2>&1 || true

# 方法4：先输出调试信息
#RUN echo "=== Running takahome --help ===" && \
#    /takahome/bin/takahome --help 2>&1 && \
#    echo "=== Command completed ==="


#下面执行help的命令 往往在docker build的时候出错139？ 暂时注释掉 看是否可以跳过
#RUN /takahome/download/bin/takahome --help




# 定义入口点，直接运行应用目录内的可执行脚本
# 脚本名称通常是你的应用名，例如 my-compose-app
ENTRYPOINT ["/app/bin/takahome"]

## 安装 Samba 和相关工具
#RUN apt-get update && \
#    apt-get install -y \
#    samba \
#    samba-common \
#    smbclient \
#    avahi-daemon \
#    avahi-utils \
#    supervisor \
#    procps
#
#
## 创建必要的目录
#RUN mkdir -p \
#    /var/lib/samba \
#    /var/log/samba \
#    /var/run/samba \
#    /etc/avahi/services \
#    /data/public \
#    /data/private
#
## 创建 Samba 用户
#RUN groupadd -g 1000 sambauser && \
#    useradd -u 1000 -g sambauser -m -s /bin/bash sambauser && \
#    echo "sambauser:changeme" | chpasswd
#
## 复制配置文件
#COPY smb.conf /etc/samba/smb.conf
#COPY avahi-service.xml /etc/avahi/services/samba.service
#COPY supervisord.conf /etc/supervisor/conf.d/supervisord.conf
#
## 设置权限
#RUN chown -R sambauser:sambauser /data/private && \
#    chmod 755 /data/public && \
#    chmod 750 /data/private
#
## 暴露端口
#EXPOSE 137/udp 138/udp 139 445 5353/udp
#
## 健康检查
#HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
#    CMD smbclient -L localhost -N || exit 1


