
那就很有意思了：**你的检测代码本身是正确的**：

```javascript
if (!window.MediaSource) {
    alert("浏览器不支持 MediaSource");
    throw new Error("MediaSource not supported");
}
```

如果 iPhone 上真的进入这个分支，说明当时：

```javascript
window.MediaSource === undefined
```

而不是 codec 不支持的问题。

我查了一下当前的兼容性资料：**iOS 的 MediaSource API 确实仍属于“部分支持”**；而且 Apple 在 iOS 上还提供了另一套 **Managed Media Source (`ManagedMediaSource`)**。([Can I Use][1])

所以你现在很可能遇到的是 **iPhone 上普通 `MediaSource` 不可用，但 `ManagedMediaSource` 可用**的情况。

尤其 Apple 从 iOS 17.1 开始提供了 `ManagedMediaSource`，这是专门针对移动设备媒体流场景设计的 API。([WebKit][2])

你可以在 iPhone 上直接测试：

```javascript
console.log("MediaSource:", window.MediaSource);
console.log("ManagedMediaSource:", window.ManagedMediaSource);
```

如果得到类似：

```text
MediaSource: undefined
ManagedMediaSource: function ...
```

那么就解释通了。

### 你的代码可以改成

如果你的程序需要兼容 iPhone：

```javascript
const MediaSourceClass =
    window.MediaSource ||
    window.ManagedMediaSource;

if (!MediaSourceClass) {
    alert("浏览器不支持 MediaSource");
    throw new Error("MediaSource not supported");
}

const mediaSource = new MediaSourceClass();
```

后面的：

```javascript
mediaSource.addSourceBuffer(...)
```

等操作还需要根据具体 API 做兼容处理。

---

**不过这里还有一个关键点：**

如果你现在的 iPhone 是比较新的 iOS，我建议你在控制台执行下面这段，把结果告诉我：

```javascript
console.log({
    userAgent: navigator.userAgent,
    isSecureContext: window.isSecureContext,
    MediaSource: typeof window.MediaSource,
    ManagedMediaSource: typeof window.ManagedMediaSource,
    MediaSourceSupported: window.MediaSource
        ? MediaSource.isTypeSupported(
            'video/mp4; codecs="avc1.42C01E,mp4a.40.2"'
        )
        : "N/A",
    ManagedSupported: window.ManagedMediaSource
        ? ManagedMediaSource.isTypeSupported(
            'video/mp4; codecs="avc1.42C01E,mp4a.40.2"'
        )
        : "N/A"
});
```

这样基本就能确定你这个 iPhone 到底是：

```text
① MediaSource 不存在
② MediaSource 存在但 codec 不支持
③ MediaSource 不存在，但 ManagedMediaSource 存在
④ HTTP/安全上下文导致相关 API 不可用
```

**特别是第 ③ 种，我认为现在非常值得检查。**

[1]: https://caniuse.com/mdn-api_mediasource?utm_source=chatgpt.com "MediaSource API | Can I use... Support tables for HTML5, CSS3, etc"
[2]: https://webkit.org/blog/14735/webkit-features-in-safari-17-1/?utm_source=chatgpt.com "WebKit Features in Safari 17.1 | WebKit"



