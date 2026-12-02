
if curl -sS --max-time 15 -o /dev/null https://registry-1.docker.io/v2/
    echo "docker.io 连接正常 registry-1.docker.io"
else
    echo "docker.io 连接失败 registry-1.docker.io"
    exit 6
end

