#!/usr/bin/env bash
#使用 source xxx.sh的方式运行才能对终端持续生效。可以被fish或者bash兼容。

export http_proxy="http://192.168.0.80:7894"
export https_proxy="$http_proxy"
export HTTP_PROXY="$http_proxy"
export HTTPS_PROXY="$https_proxy"

echo "Proxy enabled: $http_proxy"

