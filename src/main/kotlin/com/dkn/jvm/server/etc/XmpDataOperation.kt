@file:Suppress("JoinDeclarationAndAssignment")

package com.dkn.jvm.server.etc

import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.OutputKeys
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult


/*
todo
完成这个函数。功能是将操作数据更新或者添加到xmpfile之中。
如果xmpfile文件不存在，则创建该文件。如果文件存在，则在已经存在的文件之中更新其中元素。

 */


class XmpDataOperation(
    /*
    如果字段非null，则更新到 dc:description
     */
    val description: String? = null,
    /*
    在更新的时候，如果字段非null，则更新到特定语言之中。否则更新到x-default
     */
    val description_lang: String? = null,
    /*
    创建日期和时间。如果非null 更新到 xmp:CreateDate
     */
    val createDate: String? = null,

    /*
    标签集合。如果非null 添加到 digiKam:TagsList
     */
    val tags: List<String>? = null,

    /*
    分数评估。如果非null 设置到 xmp:Rating
     */
    val rating: Int? = null,
) {
    companion object {
        // 定义 XML 命名空间
        private const val NS_RDF = "http://www.w3.org/1999/02/22-rdf-syntax-ns#"
        private const val NS_XMP = "http://ns.adobe.com/xap/1.0/"
        private const val NS_DC = "http://purl.org/dc/elements/1.1/"
        private const val NS_DIGIKAM = "http://www.digikam.org/ns/1.0/"
        
        @JvmStatic
        fun update_xmp_file(xmpfile: File, oper: XmpDataOperation) {
            val doc: Document
            
            // 第一步：加载或创建 XML 文档
            doc = when {
                xmpfile.exists() && xmpfile.length() > 0 -> {
                    // 文件存在且非空，加载现有文件
                    try {
                        val dbFactory = DocumentBuilderFactory.newInstance().apply {
                            isNamespaceAware = true
                        }
                        val dBuilder = dbFactory.newDocumentBuilder()
                        dBuilder.parse(xmpfile).also { it.documentElement?.normalize() }
                    } catch (e: Exception) {
                        // 解析失败则创建新文档
                        createNewXmpDocument()
                    }
                }
                else -> {
                    // 文件不存在或为空，创建新文档
                    createNewXmpDocument()
                }
            }
            
            // 第二步：获取或创建 RDF 根节点
            val rdfRoot = getOrCreateRdfRoot(doc)
            
            // 第三步：获取或创建 Description 节点
            // 优先使用现有的 xmpmeta 结构，如果没有则创建
            val description = getOrCreateDescription(doc, rdfRoot)
            
            // 第四步：应用所有需要更新的字段
            oper.description?.let { updateDescription(doc, description, it, oper.description_lang) }
            oper.createDate?.let { updateCreateDate(doc, description, it) }
            oper.rating?.let { updateRating(doc, description, it) }
            oper.tags?.let { updateTagsList(doc, description, it) }
            
            // 第五步：保存文档
            saveDocument(doc, xmpfile)
        }
        
        /**
         * 创建新的 XMP 文档结构
         */
        private fun createNewXmpDocument(): Document {
            val dbFactory = DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = true
            }
            val dBuilder = dbFactory.newDocumentBuilder()
            val doc = dBuilder.newDocument()
            
            // 创建 x:xmpmeta 根元素
            val xmpmeta = doc.createElementNS("adobe:ns:meta/", "x:xmpmeta")
            xmpmeta.setAttribute("xmlns:x", "adobe:ns:meta/")
            
            // 创建 rdf:RDF 元素
            val rdf = doc.createElementNS(NS_RDF, "rdf:RDF")
            rdf.setAttribute("xmlns:rdf", NS_RDF)
            
            xmpmeta.appendChild(rdf)
            doc.appendChild(xmpmeta)
            
            return doc
        }
        
        /**
         * 获取或创建 rdf:RDF 根节点
         */
        private fun getOrCreateRdfRoot(doc: Document): Element {
            // 查找现有的 rdf:RDF
            val rdfNodes = doc.getElementsByTagNameNS(NS_RDF, "RDF")
            if (rdfNodes.length > 0) {
                return rdfNodes.item(0) as Element
            }
            
            // 如果没有，创建新的
            val xmpmeta = doc.documentElement
            val rdf = doc.createElementNS(NS_RDF, "rdf:RDF")
            xmpmeta.appendChild(rdf)
            return rdf
        }
        
        /**
         * 获取或创建 Description 节点
         */
        private fun getOrCreateDescription(doc: Document, rdfRoot: Element): Element {
            // 查找现有的 Description 节点
            val descNodes = rdfRoot.getElementsByTagNameNS(NS_RDF, "Description")
            if (descNodes.length > 0) {
                return descNodes.item(0) as Element
            }
            
            // 创建新的 Description
            val description = doc.createElementNS(NS_RDF, "rdf:Description")
            description.setAttributeNS(NS_RDF, "rdf:about", "")
            rdfRoot.appendChild(description)
            return description
        }
        
        /**
         * 更新 dc:description 字段
         */
        private fun updateDescription(doc: Document, description: Element, value: String, lang: String?) {
            // 查找或创建 dc:description 元素
            var dcDesc = findChildElementByTagName(description, "dc:description")
            if (dcDesc == null) {
                dcDesc = doc.createElementNS(NS_DC, "dc:description")
                description.appendChild(dcDesc)
            }
            
            // 查找或创建 rdf:Alt
            var rdfAlt = findChildElementByTagName(dcDesc, "rdf:Alt")
            if (rdfAlt == null) {
                rdfAlt = doc.createElementNS(NS_RDF, "rdf:Alt")
                dcDesc.appendChild(rdfAlt)
            }
            
            // 查找特定语言的 li 项
            val langToUse = lang ?: "x-default"
            val liNodes = rdfAlt.getElementsByTagNameNS(NS_RDF, "li")
            
            // 尝试找到匹配语言的项
            var found = false
            for (i in 0 until liNodes.length) {
                val li = liNodes.item(i) as Element
                val xmlLang = li.getAttribute("xml:lang")
                if (xmlLang == langToUse || (lang == null && xmlLang == "x-default")) {
                    li.textContent = value
                    found = true
                    break
                }
            }
            
            // 如果没有找到，创建新的
            if (!found) {
                val newLi = doc.createElementNS(NS_RDF, "rdf:li")
                newLi.setAttribute("xml:lang", langToUse)
                newLi.textContent = value
                rdfAlt.appendChild(newLi)
            }
        }
        
        /**
         * 更新 xmp:CreateDate 字段
         */
        private fun updateCreateDate(doc: Document, description: Element, value: String) {
            // 查找或创建 xmp:CreateDate
            var createDate = findChildElementByTagName(description, "xmp:CreateDate")
            if (createDate == null) {
                createDate = doc.createElementNS(NS_XMP, "xmp:CreateDate")
                description.appendChild(createDate)
            }
            createDate.textContent = value
        }
        
        /**
         * 更新 xmp:Rating 字段
         */
        private fun updateRating(doc: Document, description: Element, value: Int) {
            // 验证 Rating 值是否有效（-1 或 0-5）
            if (value !in -1..5) {
                println("Warning: Rating value $value is invalid. Must be -1 or 0-5.")
                return
            }
            
            // 查找或创建 xmp:Rating
            var rating = findChildElementByTagName(description, "xmp:Rating")
            if (rating == null) {
                rating = doc.createElementNS(NS_XMP, "xmp:Rating")
                description.appendChild(rating)
            }
            rating.textContent = value.toString()
        }
        
        /**
         * 更新 digiKam:TagsList 字段
         */
        private fun updateTagsList(doc: Document, description: Element, tags: List<String>) {
            if (tags.isEmpty()) return
            
            // 查找或创建 digiKam:TagsList
            var tagsList = findChildElementByTagName(description, "digiKam:TagsList")
            if (tagsList == null) {
                tagsList = doc.createElementNS(NS_DIGIKAM, "digiKam:TagsList")
                description.appendChild(tagsList)
            }
            
            // 查找或创建 rdf:Seq
            var rdfSeq = findChildElementByTagName(tagsList, "rdf:Seq")
            if (rdfSeq == null) {
                rdfSeq = doc.createElementNS(NS_RDF, "rdf:Seq")
                tagsList.appendChild(rdfSeq)
            } else {
                // 如果存在，先清空所有现有的 li 项
                val existingLis = rdfSeq.getElementsByTagNameNS(NS_RDF, "li")
                for (i in existingLis.length - 1 downTo 0) {
                    rdfSeq.removeChild(existingLis.item(i))
                }
            }
            
            // 添加新的标签项
            tags.forEach { tag ->
                val li = doc.createElementNS(NS_RDF, "rdf:li")
                li.textContent = tag
                rdfSeq.appendChild(li)
            }
        }
        
        /**
         * 根据标签名查找子元素（不考虑命名空间）
         */
        private fun findChildElementByTagName(parent: Element, tagName: String): Element? {
            val children = parent.childNodes
            for (i in 0 until children.length) {
                val node = children.item(i)
                if (node.nodeType == Node.ELEMENT_NODE) {
                    val element = node as Element
                    // 检查本地名称（不考虑前缀）
                    if (element.localName == tagName.substringAfter(':')) {
                        return element
                    }
                }
            }
            return null
        }
        
        /**
         * 保存文档到文件
         */
        private fun saveDocument(doc: Document, file: File) {
            // 确保父目录存在
            file.parentFile?.mkdirs()
            
            val transformerFactory = TransformerFactory.newInstance()
            val transformer = transformerFactory.newTransformer().apply {
                setOutputProperty(OutputKeys.ENCODING, "UTF-8")
                setOutputProperty(OutputKeys.INDENT, "yes")
                setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2")
            }
            
            val source = DOMSource(doc)
            val result = StreamResult(file)
            transformer.transform(source, result)
        }
    }
}