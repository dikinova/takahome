
if curl -sS --max-time 15 -o /dev/null https://www.baidu.com
    echo "baidu connect ok"
else
    echo "baidu connect failure"
    exit 6
end

