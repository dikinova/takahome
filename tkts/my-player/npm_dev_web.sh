
rm -f vite.config.js.bak
cp vite.config.js vite.config.js.bak
rm -f vite.config.js

# 缺省web将用 main-ts作为入口

npm run dev -- --host 0.0.0.0


