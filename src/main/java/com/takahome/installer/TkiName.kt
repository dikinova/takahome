package com.takahome.installer

enum class TkiName {
    /*
                  "tki_proxy" to "",
                "tki_port" to "2222",
                "tki_password" to "HelloHarry345",
                "tki_home_dir" to "/home/dkadmin/tmp/taka-work-dir",
                "tki_save_dir" to "/home/dkadmin/tmp/taka-save-dir",

                                set -l branch "$tki_git_branch"
    set -l git_url "http://192.168.0.219:9450/dknova/takahome.git"
    set -l git_proxy ""
    tki_home_dir_tmp
     */

    tki_proxy,
    tki_port,
    tki_password,
    tki_home_dir,
    tki_save_dir,

    /*
    用来持有目录和文件的owner
    userid
     */
    tki_user,

    tki_tz,

    tki_git_branch,
    tki_git_url,
    tki_git_proxy,

    tki_subcmd,


}