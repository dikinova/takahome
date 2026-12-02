可以。对于你这种**浏览器端 JS 压缩 + 混淆**的需求，我比较推荐把“压缩”和“混淆”分开处理。

### 1. 只压缩：Terser

安装：

```bash
npm install -g terser
```

最简单：

```bash
terser input.js -c -m -o output.min.js
```

其中：

* `-c`：压缩代码
* `-m`：变量/函数名混淆
* `-o`：输出文件

例如：

```bash
terser app.js -c -m -o app.min.js
```

Terser 官方 CLI 同时支持压缩、变量名 mangling、source map 等功能。([Terser][1])

---

### 2. 保持指定函数名不变

**可以。**

例如你有：

```javascript
function fixVideoPoster() {
    // ...
}

function reverseBits8(value) {
    // ...
}

function internalFunction() {
    // ...
}
```

希望：

```text
fixVideoPoster   ← 保持
reverseBits8     ← 保持
internalFunction ← 可以混淆
```

可以：

```bash
terser app.js \
    -c \
    -m reserved='["fixVideoPoster","reverseBits8"]' \
    -o app.min.js
```

Terser 的 `mangle.reserved` 就是用来指定**不要被改名的标识符**。([Terser][1])

---

### 3. 更推荐：只保持特定函数名

如果你有很多函数，可以用正则形式。

例如所有以 `public` 开头的函数都保留：

```bash
terser app.js \
    -c \
    -m keep_fnames='/^public/' \
    -o app.min.js
```

不过这里有一个区别：

```text
reserved
```

是**指定名字不能被 mangling**；

而：

```text
keep_fnames
```

是让函数的**函数名本身保持不变**，Terser 同时会避免因为压缩而丢掉函数名。Terser 官方文档明确支持 `keep_fnames` 的布尔值和正则表达式形式。([Terser][2])

---

### 4. 如果函数是给 HTML / 外部 JS 调用的

例如你的 HTML：

```html
<script src="app.min.js"></script>

<script>
    fixVideoPoster();
</script>
```

那么：

```javascript
function fixVideoPoster() {
}
```

最好确保它不会被改名。

可以：

```bash
terser app.js \
    -c \
    -m reserved='["fixVideoPoster"]' \
    -o app.min.js
```

如果函数还需要作为全局 API 使用，我会更建议显式挂到 `window`：

```javascript
function fixVideoPoster() {
    // ...
}

window.fixVideoPoster = fixVideoPoster;
```

然后让 Terser 压缩。

这样外部调用的是：

```javascript
window.fixVideoPoster();
```

---

### 5. 如果还希望压缩对象属性名

Terser 还有：

```bash
--mangle-props
```

例如：

```bash
terser app.js -c -m --mangle-props -o app.min.js
```

但是这个要**非常谨慎**。

比如：

```javascript
const obj = {
    userName: "abc"
};

console.log(obj.userName);
```

属性名可能被改成：

```javascript
const obj={o:"abc"};
console.log(obj.o);
```

如果你的代码存在：

```javascript
obj["userName"]
```

或者 HTML、其他 JS、服务器端代码依赖 `"userName"`，就可能出问题。

Terser 官方也特别警告 property mangling 可能破坏代码，并提供 `reserved`、`regex` 等限制方式。([Terser][1])

---

### 对你目前这个浏览器 JS，我建议

如果你的代码里面有几个需要从 HTML 调用的入口函数，例如：

```javascript
fixVideoPoster()
checkUserPwd()
```

可以采用：

```bash
terser app.js \
    -c passes=2 \
    -m reserved='["fixVideoPoster","checkUserPwd"]' \
    -o app.min.js
```

这样：

```text
源代码
   ↓
Terser compress
   ↓
删除无用代码、缩短表达式
   ↓
Terser mangle
   ↓
内部变量/函数名缩短
   ↓
保留 fixVideoPoster
保留 checkUserPwd
   ↓
app.min.js
```

`passes=2` 可以让 Terser 进行两轮压缩，有时还能进一步减小体积，但会增加构建时间。([Terser][3])

如果你的目标是**“尽可能压缩，同时让几个指定函数可以从 HTML/其他 JS 正常调用”**，我会优先使用 Terser，而不是单纯追求所谓“强混淆”。

[1]: https://terser.org/docs/cli-usage/?utm_source=chatgpt.com "CLI Usage | Terser"
[2]: https://terser.org/docs/api-reference/?utm_source=chatgpt.com "API Reference | Terser"
[3]: https://terser.org/docs/options/?utm_source=chatgpt.com "Options | Terser"



