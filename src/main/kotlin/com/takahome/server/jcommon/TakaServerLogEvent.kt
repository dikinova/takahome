@file:Suppress("EnumEntryName")

package com.takahome.server.jcommon

enum class TakaServerLogEvent {
    //-----------------------------------------
    v1000_JobStart,
    v1004_JobEndOk,
    v1006_JobEndErr,

    v1010_JobPhrase,


    v1050_CatchAllRunnableErr,

    v1072_InvokeFullGC,

    v1075_WebErr,


    //-----------------------------------------------
    /*
    v1xxxx downloader模块使用
     */

    v2030_StateWriteBegin,
    v2030_StateWriteEnd,


    v2120_CheckProxy,

    v2121_JobVideoChannelSearchBegin,
    v2124_DirectURLDownloadBegin,
    v2125_JobVideoSampleDownloadBegin,
    v2130_DownVideoBegin,
    v2130_DownVideoOk,
    v2130_DownVideoErr,
    v2130_DownVideoOkBytes,
    v2130_DownVideoErrBytes,

    v2133_LastDownVideoOk,

    v2135_DownVideoCopyError,
    v2137_DownVideoWebpError,
    v2138_DownVideoFFmpegError,
    v2139_DownVideoFileError,


    v2140_DownVideoGenMd5Error,
    v2141_RepoMetajsonError,
    v2143_JkjFFmpegError,

    v2145_DownPListEmpty,
    v2146_DownPListOk,

    v2147_DownVideoTimeLimit,
    v2148_DownVideoErrsLimit,

    //总额度达到限制
    v2149_DownVideoTotalLimit,

    v2151_AcrossSpecifiedHour,

    v2161_DownDirectUrlVideoOk,

    v2164_DownChannelSampleVideoOk,
    v2166_DownChannelSearchVideoOk,

    /*
    当搜索频道 获取video列表之后 计数一次。
     */
    v2167_ChannelSearchVideoOk,

    v2170_VideoOtherDownloaded,
    v2172_vphrasestart,

    v2173_NoMoreResource,
    v2173_NoMoreWork,

    v2180_LockTry,
    v2180_LockGet,
    v2180_LockTimeout,

    v2186_NotifyFetch,




//    ----------------
    /*
    v2xxx parser 模块使用
 */




    v2210_ParserLoopStart,
    v2211_ParserLoopEnd,
    v2212_ParserLoopErr,

    v2216_UpdateMeiliVideo,
    v2217_UpdateSolrVideo,

    v2218_QueryLoopStart,
    v2218_QueryLoopNotEmpty,
    v2218_QueryLoopEmpty,

    //-----------------

    v2220_AutoTestStart,
    v2222_AutoTestOk,
    v2224_AutoTestError,

    v2230_DownErr09AccountInvalid,
    v2230_DownErr10SignIn,
    v2230_DownErr12JoinChannel,
    v2230_DownErr14Format,
    v2230_DownErr16Http403,
    v2230_DownErr18VideoNotAvailable,
    v2230_DownErr99Etc,





    //---------------


    v2250_WebVideoEncodedBegin,

    v2251_FfbkYtbIds,


    v2255_CalIndexVideo,
    v2255_CopyLogFile,
    v2255_RefreshDownloaded,
    v2255_WriteReportAll,
    v2255_YvidLogWriteRead,
    v2255_UpdateFsctt,

    v2260_DBFsiSave,

    v2262_DBFsiRepo,

    v2264_DBFscttJob_Begin,
    v2264_DBFscttJob_End,
    v2264_DBFscttJob_Empty,

    v2266_DBSaveYidRefreshEnd,


    v2269_CheckVideoDir,
    v2270_FileVideoSoftLinks,


    v2271_SaveGenSmallMp4,
    v2272_GenMp4,


    v2290_CheckDirAllSynced,



    //------------------------------
    v2320_Cache100Begin,
    v2320_Cache100End,

    v2330_Cache110Begin,
    v2330_Cache110End,

    v2332_SolrAddOrUpdate,
    v2332_SolrDelete,
    v2332_SolrQueryId,
    v2332_SolrQueryIdFull,

    v2334_SolrUpdate,

    v2334_SolrFull,

    v2335_Solr,

    v2336_YtdlpVersionErr,



    //-------------------------


    v2420_PubHtmlBegin,
    v2422_PubM4sBegin,


    //----------------------------------------------
    /*
    这些已经废弃
 */
    v3117_NasJKJCopyStart,
    v3119_JkjZqdsCopyStart,


    ;

    operator fun plus(a: String): String {
        return this.name + a
    }

    companion object {


    }


}