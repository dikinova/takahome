package solr.test

import com.dkn.common.acommon.SysBaseIfc
import com.dkn.jvm.dcommon.AT3
import com.dkn.jvm.dcommon.build_atsys_demo_jvm
import java.io.File


/*

测试目标和测试内容


如何准备测试环境？





 */
fun main() {


    SysBaseIfc.curr = SysBaseIfc.build_atsys_demo_jvm()
    AT3._tmp_dir = File("/tmp")


    test_solr100()


//    test_qparser100()
}



