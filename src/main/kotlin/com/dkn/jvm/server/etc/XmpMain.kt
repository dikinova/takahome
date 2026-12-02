package com.dkn.jvm.server.etc

import java.io.File

fun main() {
    val xmpFile = File("tmp.video.xmp")
    
    // 创建操作对象，包含要更新的字段
    val operation = XmpDataOperation(
        description = "这是一个测试视频，拍摄于云南大理",
        description_lang = "zh-CN",
        createDate = "2026-03-17T14:30:00+08:00",
        tags = listOf(
            "地点",
            "地点/国内",
            "地点/国内/云南",
            "地点/国内/云南/大理",
            "活动",
            "活动/旅行"
        ),
        rating = 4
    )
    
    // 执行更新
    XmpDataOperation.update_xmp_file(xmpFile, operation)
    
    println("XMP 文件更新完成: ${xmpFile.absolutePath}")


}

/*

<?xml version="1.0" encoding="UTF-8" standalone="no"?>
<x:xmpmeta xmlns:x="adobe:ns:meta/">
  <rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#">
    <rdf:Description rdf:about="">
      <dc:description xmlns:dc="http://purl.org/dc/elements/1.1/">
        <rdf:Alt>
          <rdf:li xml:lang="zh-CN">这是一个测试视频，拍摄于云南大理</rdf:li>
        </rdf:Alt>
      </dc:description>
      <xmp:CreateDate xmlns:xmp="http://ns.adobe.com/xap/1.0/">2026-03-17T14:30:00+08:00</xmp:CreateDate>
      <xmp:Rating xmlns:xmp="http://ns.adobe.com/xap/1.0/">4</xmp:Rating>
      <digiKam:TagsList xmlns:digiKam="http://www.digikam.org/ns/1.0/">
        <rdf:Seq>
          <rdf:li>地点</rdf:li>
          <rdf:li>地点/国内</rdf:li>
          <rdf:li>地点/国内/云南</rdf:li>
          <rdf:li>地点/国内/云南/大理</rdf:li>
          <rdf:li>活动</rdf:li>
          <rdf:li>活动/旅行</rdf:li>
        </rdf:Seq>
      </digiKam:TagsList>
    </rdf:Description>
  </rdf:RDF>
</x:xmpmeta>



 */