package com.takahome.server.p33download.config

import com.alibaba.fastjson2.JSON
import com.alibaba.fastjson2.JSONWriter
import com.dkn.common.acommon.*
import com.dkn.jvm.bcommon.toJsonStringPretty_fastjson2
import com.dkn.jvm.dcommon.AT2
import com.dkn.jvm.dcommon.ATAssert
import com.dkn.z_taka_etc.p42etc.book.IDkSingleBookBuilder
import com.takahome.installer.EnvWrapperIfc
import com.takahome.server.jcommon.etc.EnvParserUtil
import com.takahome.server.p30service.pgsql.JdbcPara
import com.takahome.server.p30service.redis.AppRedisConfig
import com.takahome.server.p33download.starter.v元数据查询损耗
import com.takahome.server.p33download.user_data.config.UserConfigJson
import com.takahome.server.p33download.user_data.zdkn.VideoResolutionType.Companion.toVideoResType
import com.takahome.server.p35parser.meili.MeiliParaIfc
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

/*
这个类是对应配置文件。这些参数在prod下直接修改配置文件就可以在启动时读入。

目前没有自动刷新读取的功能。只在启动阶段的时候读取一次。
所以如果有改动需要生效，需要重启程序。

为了方便配置 字段规范 使用 下划线分割。camel-style.

在解析配置文件的时候 出现不能识别的字段 将抛出异常。



 */


@Suppress("PropertyName")
@Serializable
class AppConfigJson(

    val version: String? = null,

    val database: JdbcPara? = null,

    val redis: AppRedisConfig,

    val solr_url: String = "http://localhost:8983/solr",

    val solr_core: String = "taka_video",

    val solr_search_max_rows: Int = 333,

    val site_prefix: String = "/takahome",

    val resolution: Int = 480,

    /*
    下载视频的最大文件大小。 比如 100M 5G 等等。
     */
    val video_size_limit: String = "3G",


    /*
    每轮下载循环的开始时刻。hour数值，0-23范围。
     */
    val loop_start: Int,

    /*

    原来使用socks5 proxy
    后来发现不能良好的支持dns
    改为http proxy 如此可以内置对dns的支持。

     */
    val http_proxy: AppProxyConfig? = null,

    var ssh: List<AppSSHConfig>? = emptyList(),

    val ip: String? = null,

    val port: Int = -1,

    //每日最大的错误数量限制
    val max_daily_errors: Int = 50,

    //每日下载字节数量配额
    val daily_download_quota: String = (size_1GB * 5).toString(),

    val down_max_rate: String = (size_1KB * 500).toString(),

    /*
    用户可以不设置这个值。此时将等于max rate。
     */
    val down_min_rate: String = "0",// (size_1KB * 500).toString(),

    /*
    从ff书签中通过tag排除特定的url
     */
//    val ffbk_exlucde_tags: Set<String> = setOf("L-audio"),


//    val takahome_url_prefix: String = "/takahome",


    val web_server_port: Int = 8080,

    //下载文件 >= from分辨率 则自动生成 to-resolution分辨率的视频。
    val resolution_gen_small_from: Int = 480,

    val resolution_gen_small_to: Int = 360,


//    val http_js_dummy_allocate: Int = 256,//MB

    override val meili_host_url: String = "http://192.168.0.142:7700",
    override val meili_host_apikey: String = "hellomeili",

    /*

    todo check: 结尾不要包括/字符

     */
    val url_public_prefix: String = "",

    /*
    这是什么作用？

    目前并没有用到。使用的缺省值。

     */
    val url_lan_prefix: String = "",

    /*
    搜索页面的最多项目。（目前没有支持分页）。
     */
    val search_page_max_lmt: Int = 300,

    val search_page_max_lmt_public: Int = 55,

    var read_core_cache: Boolean = false,

    val cache_maxbytes_tmp_video: Long = size_1GB * 20,

    val cache_maxbytes_tmp_tmp: Long = size_1GB * 5,


    //-------------------下面是sys级别的参数 不要轻易改动-----------------
    //在正式版本中 这些参数必须完全使用默认值。
    val sys_allow_write_repo: Boolean = false,

    val sys_fsctt_sizeLMT: Long = size_1KB * 64,


    val sys_update_ytdlp_cmd: String = run {
        /*
        已经内置 yt-dlp-ejs的安装
         */
        """  python3 -m pip install -U "yt-dlp[default]" --break-system-packages """
    },

    val sys_para_jsruntimes_node: String = run {
        /*
        据说 node没有缺省启用 需要用参数打开对node的支持
        缺省是支持deno
        ubuntu apt可以直接安装node 故选择使用node
        ubuntu24 nodejs version v24.18.0

        https://github.com/yt-dlp/yt-dlp/wiki/EJS

         */

        " --no-js-runtimes --js-runtimes node:/usr/bin/node "
    },

//    val sys_para_ssh_export_path_default: String = run {
//        val b = $$""" export PATH=/home/$USER/.local/bin:/home/$USER/.deno/bin:$PATH """.trim()
//        b
//    },

    val sys_para_export_path_env_default: String = run {
        val usrBin = "/usr/bin"
        val placeholder = usrBin

        //20261126 暂时不再使用deno 从path中移除
        val denoEle = if (false) $$"$HOME/.deno/bin" else placeholder

        $$"""export PATH=$$usrBin:$HOME/.local/bin:$$denoEle:$PATH""".trim()
    },


    val sys_para_use_cookies_from_firefox: Boolean = run {
        /*
        在docker容器内是用ytdlp 会因为找不到firefox对应的目录而出错。
        后来在docker中安装了firefox 不知道是否可行。暂时关闭该选项。

        20261210 运行 DownTest100的时候 最好打开cookie 否则容易出错。
         */

        true
    },

    val sys_para_check_oversea_urls: List<String> = listOf(
        "https://1.1.1.1",
        "https://1.0.0.1",
        "https://8.8.8.8",
        "https://8.8.4.4",
        "https://9.9.9.9",
        "https://94.140.14.14",
        "https://185.222.222.222",
        "https://www.youtube.com",
        "https://www.google.com",
        "https://www.bing.com",
        "https://www.baidu.com",
    ),

    val sys_para_limit_download_bytes_perday: Long = size_1GB * 15,

    val sys_para_limit_download_rate: Long = size_1MB * 1,

    val sys_para_ytdlp_verbose: Boolean = true,

    //span下载时间的开始时刻 小时
    val sys_para_span_star_default: Int = 3,

    val sys_recent_video_keep_number: Int = 10,

    //-----------------下面是一些dev 等临时使用的控制参数 -------------------
    //在正式版本中 这些参数应该完全使用默认值。

    /*
    确保这些yvid必然存在。要么是mp4文件 要么是失败目录的形式存在。
     */
    val dev_para_check_yvid: List<String> = emptyList(),


    val dev_para_ffbk_direct_download: Boolean = true,

    val dev_para_write_sfijfiles: Boolean = false,

    val dev_para_main_node: Boolean = false,


    val dev_para_run_downloader: Boolean = true,


    val dev_para_run_parser: Boolean = true,

    val dev_para_static_path: String? = null,

    //开发调试使用。video数据是否编码。
    val dev_para_http_video_encoded: Boolean = true,

    val dev_para_http_transfer_encoded: Boolean = true,

    val dev_para_auto_force_fullgc: Boolean = false,

    //dangerous! if True, will truncat all database tables!
    val dev_para_clear_db_when_start: Boolean = false,

    /*
    是否将ytbid写入到排除目录之下的txt文件之中。提供排除目录的绝对路径。
     */
    val dev_para_write_exclude_dir: Boolean = false,


    /*
    超过这个时间的yvidlog将不会读入。
    使用double是方便进行设置。单位是小时。
    实际使用的时候会转化为ms
    如果将这个数值改成0 那么将不会读入任何的yvidlog的数据。

     */
    val dev_para_yvidlog_keep_span_hours: Double = 36.0,


    //-------------------------- 下面这些属性已经废除。

    //-----------------------------------------------
    val _i_vJ_xxx_start_day: String = "",// = "",// "20251022",
    val _i_vJ_xxx_start_book_title: String = "",// = "",// IDkBookSingleBuilder.dkbm_AChristmasCarol.book_title,
    val _i_vF_xxx_start_day: String = "",//= "",// "20251022",
    val _i_vF_xxx_start_book_title: String = "",// = "",// "20251020",
    //---------------------------

    //------------------------------------------
    val _i_jkj_videoRatio: Double = 5.0,
    val _i_jkj_keepDays: Int = 3,

    //----------------------------------------


) : MeiliParaIfc, Cloneable {

    /*

     */


    public override fun clone(): AppConfigJson {
        try {
            return super.clone() as AppConfigJson
        } catch (e: CloneNotSupportedException) {
            throw AssertionError(e)
        }
    }

    fun videoResType() = resolution.toVideoResType()


    fun nginx_port() = port
    fun nginx_ip() = ip


    fun check() {
        val msga = "app config.json error."
        ATAssert(version == "0.1") { "err77296 $msga only support version 0.1. " }
    }


    fun copyNoPassword(): AppConfigJson {

        val cfg = this.clone()
        cfg.ssh = (cfg.ssh ?: emptyList()).map { it.copy(password = "") }
        return cfg
    }


    companion object {

        val ENVKEY_password = "TKH_PASSWORD"
        val ENVKEY_host_ip = "TKH_HOST_IP"

        val ENVKEY_TKH_HTTP_PROXY = "TKH_HTTP_PROXY"
        val ENVKEY_TKH_JobPeriodRatio: String
            get() {
                //用于调试时加速的变量 加速某些job的等待时间的。缺省值1. 很少用到。
                return "TKH_JOBPERIOD_RATIO"
            }

        val docker_hostip_default = "host.docker.internal"


        fun getEnvNN(vk: String): String {
            return EnvWrapperIfc.getPropOrEnv(vk)
                .NN("err55649 env not exists. vk:$vk")
        }

        fun getEnvPassword() = getEnvNN(ENVKEY_password)


        fun getEnvJobspanRatio(): Double {
            val k = ENVKEY_TKH_JobPeriodRatio
            return getEnvStr(k, "1.0").toDouble()
        }


        fun getEnvStr(
            name: String,
            defaultValue: String,
        ): String {
            return EnvWrapperIfc.getPropOrEnv(name)
                ?.takeIf { it.trimToNull() != null }
                ?: defaultValue
        }

        fun getEnv_Tkh_host_ip(): String? = getEnvStr(ENVKEY_host_ip, "").trimToNull()


        val user_json_pretty = Json {
            isLenient = true           // 允许宽松的 JSON 语法
            ignoreUnknownKeys = true   // 忽略未知字段
            allowTrailingComma = true  // 允许尾随逗号
            allowComments = true       // 允许注释
            prettyPrint = true
        }

        val config_json_pretty = Json {
            /*
            AppConfigJson
                对于不认识的字段直接抛出错误。
             */
            ignoreUnknownKeys = false   // 不允许未知字段

            isLenient = true           // 允许宽松的 JSON 语法
            allowTrailingComma = true  // 允许尾随逗号
            allowComments = true       // 允许注释
            prettyPrint = true
        }


        fun String.removeJavaComments(): String {
            /*
            这个并不是完备的写法。只是一个简化的写法。
             */
            val json5 = this
            val cleaned: String = json5.replace("(?s)//.*?\n|/\\*.*?\\*/", "")
            return cleaned
        }

        fun String.replaceEnv(): String {
            return EnvParserUtil.replaceEnv(this).trim()
        }


        val conf_dbname_default = "takahome"

        fun loadUserConfigJson(udir: File): UserConfigJson {
//            val udir = app_ctx.userdata_service.curr_user_dir()
            val f = File(udir, "User.config.json")
            AT2.assert_(f.exists()) { "err62087 file not exists. $udir ${f.name}" }
            AT2.assert_(f.length() > 0) { "err62088 bad config.json file. $f" }
            val para = user_json_pretty.decodeFromString<UserConfigJson>(f.readText())
            return para

        }

        fun load_default_prod_2025(): AppConfigJson {
            /*
            rate=1.5MB month=800GB*0.7 大概每日19GB 这样的下载量似乎是没有问题的。
                持续一周进行测试，验证这个配置没有问题？ 这个是没有问题的。

            rate=1.5MB month=800GB 大概每日27GB 这样的下载量是否有问题？20251026
                这个配置没有问题。实际上每日下载量没有太大，大概只有12gb左右。

            rate=2MB month=800GB 有没有问题？ 20251030 没有问题。实际下载量每日可以接近19GB。

             */
            return AppConfigJson(
                resolution = 480,
                video_size_limit = "200M",
                loop_start = 22,
                redis = AppRedisConfig._dummy,
                ssh = listOf(
                    AppSSHConfig(
                        host = "192.168.8.31",
                        port = 22,
                        username = "dknova",
                        password = "pwdzh",
                        exportPath = "",
                    )
                ),
                daily_download_quota = faaa(size_1GB * 800.0).toString(),
                down_max_rate = (size_1MB * 1.5).toLong().toString(),
                down_min_rate = (size_1MB * 1.5).toLong().toString(),
                _i_vJ_xxx_start_day = "20251022",


                _i_vJ_xxx_start_book_title = IDkSingleBookBuilder.dkbm_Eng_AChristmasCarol.book_title,
                _i_vF_xxx_start_day = "20251020",
                _i_vF_xxx_start_book_title = IDkSingleBookBuilder.dkbm_诡秘之主_AVZE.book_title,
                _i_jkj_keepDays = 5,
            )
            /*


             */
        }

        fun load_default_local_dev_2025(): AppConfigJson {
            return AppConfigJson(
                resolution = 480,
                video_size_limit = "200M",
                loop_start = 22,
                redis = AppRedisConfig._dummy,
                ssh = listOf(
                    AppSSHConfig(
                        host = "192.168.8.31",
                        port = 22,
                        username = "dknova",
                        password = "pwdzh",
                        exportPath = "",
                    )
                ),

                daily_download_quota = faaa(size_1GB * 1.0).toString(),
                down_max_rate = (size_1KB * 220.0).toLong().toString(),
                down_min_rate = (size_1KB * 200.0).toLong().toString(),
                _i_vJ_xxx_start_day = "20251022",

                _i_vJ_xxx_start_book_title = IDkSingleBookBuilder.dkbm_Eng_AChristmasCarol.book_title,
                _i_vF_xxx_start_day = "20251020",
                _i_vF_xxx_start_book_title = IDkSingleBookBuilder.dkbm_诡秘之主_AVZE.book_title,

            )
        }

        fun faaa(vUrls下载每月限额: Double = size_1GB * 30.0): Long {
//            val vUrls下载每月限额: Double = if (true) size_1GB * (1000 * 0.8) else size_1GB * (1000 * 0.8)
            var vn = vUrls下载每月限额 * v元数据查询损耗 / (30)
            return vn.toLong()
        }

        fun demo_str() {
            val ap = load_default_prod_2025()
            val str = JSON.toJSONString(ap, JSONWriter.Feature.PrettyFormat)
            println(str)

        }


    }
}


val AppConfigJson.sshN get() = this.ssh ?: emptyList()

fun main() {

    run {
        val obj = AppConfigJson.load_default_prod_2025()
        val jstr = obj.toJsonStringPretty_fastjson2()// JSON.toJSONString(obj, JSONWriter.Feature.PrettyFormat)
        println("prod")
        println(jstr)
        val jstr2 = AppConfigJson.user_json_pretty.encodeToString(obj)
        println(jstr2)
    }

    if (false) {
        val obj = AppConfigJson.load_default_local_dev_2025()
        val jstr = obj.toJsonStringPretty_fastjson2()// JSON.toJSONString(obj, JSONWriter.Feature.PrettyFormat)
        println("dev")
        println(jstr)
    }

}


