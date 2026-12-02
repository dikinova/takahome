
#编译ts 并将产物拷贝到java项目之中。

#这个配置文件将编译为lib
cp vite.config.js.lib vite.config.js

npm run build

#生成编译日期的文件
rm -rf ./dist/20*
touch ./dist/`date -Is`


tdir=../../src/main/resources/static/my_player
rm -rf $tdir/*
cp -r ./dist/* $tdir

rm vite.config.js









