package com.takahome.server.script.search_template

import com.dkn.common.acommon.ytb.KtTemplateCategory
import com.dkn.common.acommon.ytb.KtTemplateItem
import com.takahome.server.script.IPlugin.Companion.splitLinesSimpleA
import com.takahome.server.script.IPlugin.Companion.toSolrDayInt
import java.time.LocalDate

fun tpl_category_demo_01(): List<KtTemplateCategory> {
    fun daysBefore(d: Int): Int {
        require(d >= 0) { "d must be >= 0" }
        val sevenDaysAgo: LocalDate = LocalDate.now().minusDays(d.toLong())
        return sevenDaysAgo.toSolrDayInt()
        /*
        优先使用 java.time，Date/Calendar 已过时。
        注意“7 日之前”指的是自然日，minusDays(7) 会精确减去 7 天，不受时分秒影响（对 LocalDate 而言）。
        // 7 天前的日期
        // 7 个月/年之前同理
        //        val sevenMonthsAgo = LocalDate.now().minusMonths(7)
        //        val sevenYearsAgo  = LocalDate.now().minusYears(7)

         */
    }

    val daysBefore07days = daysBefore(7)
    val daysBefore30days = daysBefore(30)

    val albumDurLmt18 = 18

    val mysearches01: MutableList<KtTemplateCategory> = run {

        val cats = mutableListOf<KtTemplateCategory>()

        /*
        用 / 划分为3个部分。
        第三个部分 query 会传入solr
        query使用&进行关键字划分

        注意关键字严格区分大小写 比如 AND OR NOT TO

         */


        fun String.split_space(): List<String> {
            return this.trim()
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() }
        }


        val conTitle10_english =
            """
                    (title:music OR title:songs OR title:playlist OR title:hits OR tag:music OR tag:L-audio) 
                    
                """.trimMargin().trim()

        val conTitle10_中文 =
            """
                    (title:音乐 OR title:歌曲 OR title:歌单 OR title:专辑 OR tag:music OR tag:L-audio) 
                    
                """.trimMargin().trim()

        val conGoodAlbum_base3000 =
            """
            ( duration:[ $albumDurLmt18 TO *] AND likec:[ 3000 TO *] )

                """.trimMargin().trim()

        val conGoodAlbum_base1000 =
            """
            ( duration:[ $albumDurLmt18 TO *] AND likec:[ 1000 TO *] )

                """.trimMargin().trim()

        val conGoodAlbum_base0500 =
            """
            ( duration:[ $albumDurLmt18 TO *] AND likec:[ 500 TO *] )

                """.trimMargin().trim()

        fun music_artists(): String {
            val zhns_中文: List<String> =
                """
                蔡琴 崔健 罗大佑 黄家驹 刀郎 张惠妹 齐秦 王菲                    
                """.trimIndent().trim().split_space()

            val stylecats: List<String> = """ 
                
                 """.trimIndent().split_space()

            val stylecats_b: List<String> = """ 
                 pop classical morning  work Jazz playlist relaxing blues
                 """.trimIndent().split_space()

            val ns: List<String> = listOf(
                "Norah Jones",
                "Michael Jackson",
                "Tracy Chapman",
                "Santana",
                "Beatles",
                "Eagles"
            )

            return listOf(stylecats, stylecats_b, zhns_中文, ns)
                .flatten()
                .map { name ->
                    when {

                        name in stylecats_b -> {
                            """ music/$name/duration:[ $albumDurLmt18 TO *] AND $conTitle10_english AND title:"$name"  """.trim()
                        }

                        name in zhns_中文 -> {
                            """ music/$name/duration:[ $albumDurLmt18 TO *] AND $conTitle10_中文 AND title:"$name"  """.trim()
                        }

                        else -> {
                            """ music/$name/duration:[ $albumDurLmt18 TO *] AND $conTitle10_english AND title:"$name" """.trim()

                        }
                    }
                }
                .joinToString("\n")
        }


        val ss = """
            


recent/recent_1days/ud:[ ${daysBefore(1)} TO *]
recent/recent_2days/ud:[ ${daysBefore(2)} TO *]
recent/recent_3days/ud:[ ${daysBefore(3)} TO *]
recent/recentLastWeek/ud:[ ${daysBefore07days} TO *]
recent/goodLastWeek/ud:[ ${daysBefore07days} TO *] AND likec:[ 1000 TO *]
recent/recentLastMonth/ud:[ ${daysBefore30days} TO *]
recent/goodLastMonth/ud:[ ${daysBefore30days} TO *] AND likec:[ 1000 TO *]

recent/dd_recent_0days/dd:[ ${daysBefore(0)} TO *]
recent/dd_recent_1days/dd:[ ${daysBefore(1)} TO *]
recent/dd_recent_2days/dd:[ ${daysBefore(2)} TO *]
recent/dd_recent_3days/dd:[ ${daysBefore(3)} TO *]
recent/dd_recent_7days/dd:[ ${daysBefore(7)} TO *]
recent/dd_recent_30days/dd:[ ${daysBefore(30)} TO *]

recent/AllDocs/*:*

//--------------------------------------------------

//music/music01/tag:L-audio AND likec:[ 3000 TO *]
//music/music02/tag:L-audio AND (star:3 OR star:4 OR star:5)
//music/music03/(tag:L-audio OR music) AND likec:[5000 TO *]    

//之所以用30分钟 而不是album常用的45分钟 因为网上很多歌单视频是30分钟之上。
music/GoodAlbum_0500a/$conGoodAlbum_base0500 AND ( $conTitle10_english OR $conTitle10_中文 )
music/GoodAlbum_0500b/( duration:[ $albumDurLmt18 TO *] AND likec:[ 100 TO *] ) AND (tag:music) AND ( score:[388 TO *] OR likec:[3000 TO *] )

music/GoodAlbum_1000b/$conGoodAlbum_base1000 AND ( $conTitle10_english OR $conTitle10_中文 )

music/GoodAlbum_3000a/$conGoodAlbum_base3000 AND (title:music OR title:songs OR title:playlist OR tag:L-audio OR tag:music)
music/GoodAlbum_3000b/$conGoodAlbum_base3000 AND ( $conTitle10_english OR $conTitle10_中文 )
music/GoodAlbum_3000c/$conGoodAlbum_base3000 AND ( tag:music )
music/GoodAlbum_3000d/$conGoodAlbum_base3000 AND ( tag:music AND tag:L-388 )
music/GoodAlbum_3000e/$conGoodAlbum_base3000 AND ( tag:music AND score:[350 TO *] )


${music_artists()}


//--------------------------------------------------
todo/star5todo/star:5 AND tag:todo
todo/star4todo/star:4 AND tag:todo
todo/todo01/tag:todo AND (star:4 OR star:5)


//--------------------------------------------------
etc/EnglishGood01/likec:[ 5000 TO *] AND tag:english

etc/girlsG4G5/tag:G-4 OR tag:G-5 
etc/girlsG5/tag:G-4 OR tag:G-5 

etc/AllHighLike01/likec:[10000 TO *]
etc/AllHighLike02/likec:[10000 TO *] OR star:5 OR (star:4 AND tag:todo)

etc/AudioNotMusic01/$conGoodAlbum_base0500 AND tag:L-audio AND (NOT tag:music)

            
        """.trimIndent().trim().splitLinesSimpleA()

        ss.forEach { ln ->

            val sps = ln.split("/", limit = 3)
                .map { it.trim() }

            val item = KtTemplateItem(
                id = sps[1],
                title = sps[1],
                content = sps[2],
            )

            val catid = sps[0]
            if (cats.firstOrNull { it.id == catid } == null) {
                val cat = KtTemplateCategory(
                    id = catid,
                    title = catid,
                    items = mutableListOf(
                        item
                    )
                )
                cats.add(cat)
            } else {
                cats.first { it.id == catid }.items.add(item)
            }


        }

        return@run cats


    }

    return mysearches01

}


