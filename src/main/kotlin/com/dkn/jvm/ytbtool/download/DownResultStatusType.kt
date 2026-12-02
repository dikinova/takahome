package com.dkn.jvm.ytbtool.download

enum class DownResultStatusType {

    /*


     */

    Ok,

//    Err,

    Err09AccountInvalid,
    Err10SignIn,

    Err12JoinChannel,

/*
ERROR: [youtube] oFpn7ZigStY: Requested format is not available. Use --list-formats for a list of available formats

 */
    Err14FormatNotAvailable,

    Err16Http403,
    Err18VideoNotAvailable,

    //--------------下面是特殊用途的err类型
    Err90Dummy,

    Err92OtherDownloaded,


    /*
    Err99原来名称是ErrEtc 后来增加编号
     */
    Err99Etc,


}