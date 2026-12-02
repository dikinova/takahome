#!/usr/bin/env fish

set current (yt-dlp --version)

set latest (curl -fsSL \
    https://api.github.com/repos/yt-dlp/yt-dlp/releases/latest \
    | string match -r '"tag_name":\s*"([^"]+)"' \
    | string replace -r '^.*"([^"]+)"$' '$1')

if test -z "$latest"
    echo "无法获取 yt-dlp 最新版本"
    exit 1
end

if test "$current" = "$latest"
    echo "version ok: $current"
    exit 0
end

echo "yt-dlp version update available"
echo "current: $current"
echo "latest:  $latest"

# 有新版本
exit -1


# 寫一個脚本判斷yt-dlp是否有比當前運行的版本更新的版本發佈

# 在0.142上执行升级
# python3 -m pip install -U yt-dlp --break-system-packages

