package solr.test

import com.dkn.common.acommon.ISysBase
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.build_atsys_demo1
import java.io.File


/*

测试目标和测试内容


如何准备测试环境？





 */
fun main() {


    ISysBase.curr = ISysBase.build_atsys_demo1()
    AT3._tmp_dir = File("/tmp")


    test_solr100()


//    test_qparser100()
}



