
function checkConn
    set -l site $argv[1]

    if curl -sS --max-time 5 -o /dev/null $site
        echo "$site connect ok"
        sleep 1s
        return 0
    else
        echo "WARN!! $site connect failure!! "
        sleep 3s
#         exit 0
        return 1
    end
end


checkConn http://192.168.0.219:8015
checkConn https://www.baidu.com
checkConn https://www.google.com
checkConn https://www.youtube.com

sleep 3s

if false

    if curl -sS --max-time 5 -o /dev/null https://www.baidu.com
        echo "www.baidu.com connect ok"
        sleep 1s
    else
        echo "WARN!! www.baidu.com connect failure!! "
        sleep 10s
        exit 0
    end


    if curl -sS --max-time 5 -o /dev/null http://192.168.0.219:8015
        echo "192.168.0:219 connect ok"
        sleep 1s
    else
        echo "WARN!! 192.168.0.219 connect failure!! "
        sleep 10s
        exit 0
    end

end

