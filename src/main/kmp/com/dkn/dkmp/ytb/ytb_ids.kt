package com.dkn.dkmp.ytb


data class ChannelPojo(val chanId: String, val key: String)


val ChannelId_MissSweet = "UC2PfMJ_Ll5P7wqGqmPH1aDQ"
val ChannelName_MissSweet = "misssweet-video"

val ChannelId_MyMelodyMuse = "UCAPQ1Je5zwacpnoEU0dfDJw"
val ChannelName_MyMelodyMuse = "MyMelodyMuse"


val Channel100_Dasheng by lazy {

    /*

    https://www.youtube.com/@dashengmedia

     */

    val ChannelId_100_Dasheng = "UC7FLWk8SH7UJ2zmeLXbE2LA"
    val ChannelName_100_Dasheng = "dashengmedia"


    return@lazy ChannelPojo(
        chanId = ChannelId_100_Dasheng,
        key = ChannelName_100_Dasheng,
    )
}


val Channel110_VintageByJim by lazy {

    /*

    https://www.youtube.com/@VintageByJim-MY

    Vintage by Jim | 阿吉经典

    每一首歌，都是一段被珍藏的时光。

    这里有旧唱片的沙沙声、爵士酒吧里的微醺气息，以及那些陪伴无数人青春岁月的旋律。

    愿这些音乐，带你回到那个慢一点、暖一点、浪漫一点的年代。

    我们专注于复古音乐与经典旋律重现。

    让旧时光，再唱一遍。
    Let the old days sing once more.

    Vintage music • Retro vibes • Timeless memories

     */

    return@lazy ChannelPojo(
        chanId = "UCLxwtQXqpmbrPwfWHtvUfQw",
        key = "VintageByJim-MY"
    )
}


val Channel120_ABCNews by lazy {

    /*

    https://www.youtube.com/@ABCNews


     */

    val ChannelId_ABCNews = "UCBi2mrWuNuyYy4gbM6fU18Q"
    val ChannelName_ABCNews = "ABCNews"

    return@lazy ChannelPojo(
        chanId = ChannelId_ABCNews,
        key = ChannelName_ABCNews,
    )
}


val ChannelName_ABCNews get() = Channel120_ABCNews.key

//val ChannelId_TheTimes = "TheTimes"
//val ChannelName_TheTimes = "TheTimes"


val PListId_LordOfTheFlies = "PLBGvkFXrXQwfZmtA0RRRBJenw-HGI6Nhu"

val UC_Boiling_Rocket by lazy {
    //cid=UClMwn9d20HwqdCYRfECxtyQ,cname=Boiling Rocket,atid=@Boiling_Rocket
    "UClMwn9d20HwqdCYRfECxtyQ"
}







