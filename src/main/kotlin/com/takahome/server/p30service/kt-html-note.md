


// 核心：使用 unsafe { +字符串 } 插入原始 HTML 文本
                unsafe {
                    +rawHtmlSnippet
                }



# video poster属性

对于 HTML 的 `<video>` 标签，要实现在视频未播放（或未加载）时显示一张封面图片，只需要使用其自带的 **`poster` 属性**即可。

你只需要准备好封面的图片链接，然后将其添加到 `<video>` 标签中。

以下是修改后的代码示例：

```html
<!-- 在 video 标签中增加了 poster="图片地址" 属性 -->
<video width="640" height="360" controls poster="http://192.168.0.142:8080/api/ytb/image/ZEmOXDI2xp0.jpg">
  <source src="http://192.168.0.142:8080/api/ytb/video/ZEmOXDI2xp0.mp4" type="video/mp4">
  您的浏览器不支持 HTML5 video 标签。
</video>

```

### 关键点解析：

1. **`poster="URL"`**：这就是你要寻找的属性。将 URL 替换为你存放封面图片的实际网络地址。
2. **图片建议**：
* **尺寸一致**：为了获得最佳视觉效果，建议封面图片的宽高比（或分辨率）与视频本身保持一致（你的例子中是 640x360）。如果不一致，浏览器默认会采用 `object-fit: contain` 的方式拉伸或留黑边来适应 video 区域。
* **格式**：通常使用 JPG 或 PNG 格式。


3. **显示逻辑**：
* 该图片会在视频下载之前，或者用户点击播放按钮之前一直显示。
* 一旦用户点击播放，图片就会消失，显示视频内容。
* 如果视频播放完毕（且没有设置 `loop` 循环播放），在某些浏览器中可能会重新显示该封面。
