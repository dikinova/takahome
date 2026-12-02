package com.takahome.server.p35parser.etc.etc03


fun faaaaa() {
    /*
低分辨率图片的生成问题
    对性能完全没有要求

    找到mp4 fsitem

        select path
        from fsitem
        where ext='mp4'

    看看是否需要生成图片，到特定目录下查找

        list files in dir
                file/video/xxxx/
                是否有 webp 并且length<20KB

     扫描db和fs-dir
     将集合中的数据，分别保存到两个文本文件，不用排序。
     然后使用linux工具进行排序和计算差集。
     然后获得需要工作的集合

     然后逐个工作，直到时间用尽，或者工作做完。




    没有找到，就找到原始文件，然后生成

    再找到webp 通过sql 搜索
        看size>100k

    再生成webp
        如果目录下有符合length<LMT的文件 而跳过。
        否则生成图片。
        file/video/xxxx/xxx_axb_1.webp

如果有两个文件a 文件b
都是一行一个单词 大概数百万行 每行20个字符
希望计算集合差集 a-b 并将结果保存到文件c中
如何做呢？有没有非常节省内存的方案？



     */


}