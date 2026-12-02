
# #根据需要设置网络代理。如果不需要代理，请将代理设置为空字符串。
# export http_proxy="http://192.168.8.80:7894" &&\
# export https_proxy=$http_proxy

# set tkh_port 8020


function port_used --description "Check whether a TCP port is occupied"

    function _ddd

#         if xxx 8080
#             echo "请更换端口"
#         else
#             echo "可以使用该端口"
#         end

    end




    if test (count $argv) -ne 1
        echo "Usage: port_used <port>"
        return 2
    end

    set -l port $argv[1]

    if not string match -rq '^[0-9]+$' -- $port
        echo "Invalid port: $port"
        return 2
    end

    if test $port -lt 1 -o $port -gt 65535
        echo "Port must be between 1 and 65535"
        return 2
    end

    if ss -H -ltn "sport = :$port" | grep -q .
        echo "TCP port $port is occupied"
        return 0
    else
        echo "TCP port $port is available"
        return 1
    end
end

function check_ports --description "Check 5 consecutive TCP ports"
    if test (count $argv) -ne 1
        echo "Usage: check_ports <start_port>"
        return 2
    end

    set -l start_port $argv[1]

    if not string match -rq '^[0-9]+$' -- $start_port
        echo "Invalid port: $start_port"
        return 2
    end

    if test $start_port -lt 1 -o $start_port -gt 65531
        echo "Start port must be between 1 and 65531"
        return 2
    end

    for port in (seq $start_port (math "$start_port + 4"))
        if port_used $port
            echo "Port range check failed"
            return 1
        end
    end

    echo "All 5 TCP ports are available"
    return 0
end


#     fish -c 'cd ./simple/base && bash ./restart.sh'
#     fish -c 'cd ./simple && bash ./restart.sh'



function __test01__

    set -l port 8080

    while not check_ports $port
        set port (math $port + 1)
    end

    echo "Available port range: $port - "(math "$port + 4")

end

function __test02__

    #设置环境变量 tki_proxy  tki_port tki_work_dir tki_save_dir

    export tki_proxy="http://192.168.8.80:7894"
    # export tki_port=

end

