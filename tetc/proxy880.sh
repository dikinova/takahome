#!/usr/bin/env bash

export http_proxy="http://192.168.8.80:7894"
export https_proxy="$http_proxy"

export HTTP_PROXY="$http_proxy"
export HTTPS_PROXY="$https_proxy"

echo "Proxy enabled: $http_proxy"

