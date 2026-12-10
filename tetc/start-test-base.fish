function __doc

cd ../takahome &&\
fish ./tetc/start_test_base.fish

end

if not sudo podman network exists testdb-net
    #如果不判断 而是简单的重复创建 将报告错误
    sudo podman network create testdb-net
    or exit 16
end

set pwd "$PWD"

cd ./tetc
and mkdir -p ./test/base
and cp -r ../example/simple/base/* ./test/base/
and cp ./test_database.env ./test/database.env
and cd ./test/base && bash ./restart.sh && bash ./init.sh
and cd "$pwd"
and echo "start test base all ok"