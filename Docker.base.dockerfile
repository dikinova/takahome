
# 构建阶段

#FROM rust:1.75-slim AS j5j-builder
#RUN cargo install --locked j5j
#RUN /usr/local/cargo/bin/j5j --version


# 使用 Ubuntu LTS 基础镜像（更稳定）
# 这个hash使用的是 amd64平台的版本。正式版本中应该去掉hash以适用不同的平台。这个版本大约是20260916发布的。
#FROM ubuntu:24.04@sha256:69cecf4bbf72d2d44a9eef1b71fb98c7fb973d78af11399deccef19beb008ad9
FROM ubuntu:24.04

#docker run --rm <基础镜像名> whoami , docker run --rm ubuntu:24.04 whoami
# 可以看到缺省用户是root

# 避免交互式安装提示
ENV DEBIAN_FRONTEND=noninteractive

#如果 Dockerfile 中有多個 RUN 都需要 Bash，可以在前面設定： run命令的管道中遇到任何错误则退出。
SHELL ["/bin/bash", "-o", "pipefail", "-c"]

#COPY --from=j5j-builder /usr/local/cargo/bin/j5j /takahome/bin/j5j
#RUN /takahome/bin/j5j --version

# 查看当前源配置
# RUN cat /etc/apt/sources.list.d/ubuntu.sources
# 更新索引并搜索 openjdk-21
# RUN apt-get update && apt-cache search openjdk-21
# RUN sed -i 's/archive.ubuntu.com/mirrors.aliyun.com/g' /etc/apt/sources.list.d/ubuntu.sources


#RUN sed -i \
#    's|http://archive.ubuntu.com/ubuntu|https://archive.ubuntu.com/ubuntu|g' \
#    /etc/apt/sources.list.d/ubuntu.sources
#
#RUN sed -i \
#    's|http://security.ubuntu.com/ubuntu|https://security.ubuntu.com/ubuntu|g' \
#    /etc/apt/sources.list.d/ubuntu.sources

RUN echo "step89113 base image build begin. in build."
RUN env | grep -i proxy || true

RUN apt-get clean && \
    rm -rf /var/lib/apt/lists/* && \
    apt-get update && \
    apt-get install -y \
      curl && \
    rm -rf /var/lib/apt/lists/*

RUN #curl -fsSL https://www.google.com | head -11

# 1. 安装 locales 包并生成 UTF-8 环境
RUN apt-get update && \
    apt-get install -y --no-install-recommends locales && \
    locale-gen C.UTF-8 && \
    update-locale LANG=C.UTF-8 && \
    rm -rf /var/lib/apt/lists/*

RUN apt-get update && \
    apt-get install -y \
      rsync ffmpeg &&\
    rm -rf /var/lib/apt/lists/*

RUN apt-get clean && \
    rm -rf /var/lib/apt/lists/* && \
    apt-get update && \
    apt-get install -y \
      openjdk-21-jdk-headless && \
    rm -rf /var/lib/apt/lists/*

#RUN apt-get update && \
#    apt-get install -y \
#      openjdk-21-jdk-headless && \
#    rm -rf /var/lib/apt/lists/*

RUN apt-get update && \
    apt-get install -y \
      python3 python3-pip && \
    rm -rf /var/lib/apt/lists/*

# install: tail head? 这些是coreutils 似乎不需要安装
RUN apt-get update && \
    apt-get install -y \
      wget jq fish git less && \
    rm -rf /var/lib/apt/lists/*

# 下面这些安装的app对于普通用户其实是没有必要的。主要用于辅助开发者进行维护。
RUN apt-get update && \
    apt-get install -y \
      less nano vim && \
    rm -rf /var/lib/apt/lists/*

RUN apt-get update && \
    apt-get install -y \
      --no-install-recommends firefox && \
    rm -rf /var/lib/apt/lists/*

#不使用repo之中的nodejs 版本太低？
#RUN apt-get update && \
#    apt-get install -y \
#      --no-install-recommends nodejs && \
#    rm -rf /var/lib/apt/lists/*

RUN apt-get update && \
    apt-get install -y --no-install-recommends curl ca-certificates && \
    curl -fsSL https://deb.nodesource.com/setup_26.x | bash - && \
    apt-get install -y --no-install-recommends nodejs && \
    node --version && \
    npm --version && \
    rm -rf /var/lib/apt/lists/*

# yt-dlp
RUN apt-get update && \
    python3 -m pip install -U "yt-dlp[default]" --break-system-packages && \
    rm -rf /var/lib/apt/lists/*


#RUN apt-get update && \
#    apt-get install -y \
#      pipx && \
#    rm -rf /var/lib/apt/lists/*




# 这是安装 amd intel集成显卡的驱动。不包括nvidia显卡 的驱动。暂时用不上。考虑到驱动可能存在bug 暂时关闭。
#RUN apt-get update && \
#    apt-get install -y curl \
#      libva2 \
#      vainfo \
#      mesa-va-drivers && \
#    rm -rf /var/lib/apt/lists/*

#    && apt-get install -y --no-install-recommends nodejs \


#python3 -m pip install -U "yt-dlp[default]"


#================================================================





