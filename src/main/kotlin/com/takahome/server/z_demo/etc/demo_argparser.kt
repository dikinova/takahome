import com.jayway.jsonpath.internal.function.numeric.Sum
import net.sourceforge.argparse4j.ArgumentParsers
import net.sourceforge.argparse4j.impl.Arguments
import net.sourceforge.argparse4j.impl.Arguments.storeTrue
import net.sourceforge.argparse4j.inf.ArgumentParserException
import net.sourceforge.argparse4j.inf.Namespace

fun testbbb(args: Array<String>) {
    val parser = ArgumentParsers
        .newFor("app")
        .build()
        .defaultHelp(true)
        .description(
            "FILE に関する情報を一覧表示します (デフォルトは現在のディレクトリ)。\n"
                    + "-cftuvSUX または --sort が指定されない限り、要素はアルファベット順で並べ替えられます。"
        )
        .epilog(
            "SIZE は次のうちの一つです (整数の後に付加されるかもしれません):\n"
                    + "KB 1000, K 1024, MB 1000*1000, M 1024*1024, その他 G, T, P, E, Z, Y など。"
        )

    parser.addArgument("-a", "--all").help(". で始まる要素を無視しない")
        .action(storeTrue())
    parser.addArgument("-A", "--almost-all").help(". および .. を一覧表示しない")
        .action(storeTrue())
    parser.addArgument("--author").help("-l と合わせて使用した時、各ファイルの作成者を表示する")
        .action(storeTrue())
    parser.addArgument("-b", "--escape")
        .help("表示不可能な文字の場合に C 形式のエスケープ文字を表示する").action(storeTrue())

    parser.addArgument("--block-size")
        .type<Int?>(Int::class.java)
        .metavar("SIZE")
        .help(
            ("SIZE の倍数として表示する。例: `--block-size=M' は"
                    + "表示する時に 1,048,576 バイトの倍数としてサイズを"
                    + "表示する。SIZE の形式は以下を参照)")
        )
    parser.addArgument("-B", "--ignore-backups").help("~ で終了する要素を一覧表示しない")
        .action(storeTrue())
    parser.addArgument("-c")
        .help(
            ("-lt と使用した場合: ctime (ファイル状態情報を変更した時間)で並べ替えて表示する\n"
                    + "-l と使用した場合: 名前で並べ替えて ctime を表示する\n"
                    + "それ以外: ctime で新しい順に並べ替える)")
        ).action(storeTrue())
    parser.addArgument("-C").help("要素を列ごとに並べる").action(storeTrue())
    parser.addArgument("--color")
        .nargs("?")
        .choices<String?>("always", "never", "auto")
        .metavar("WHEN")
        .setDefault("always")
        .help(
            "カラー出力をする。 WHEN のデフォルト値は `always'、"
                    + "`never' または `auto'。詳細は下部を参照)"
        )
    parser.addArgument("file").nargs("*")
    val res: Namespace?
    try {
        res = parser.parseArgs(args)
        println(res)
    } catch (e: ArgumentParserException) {
        parser.handleError(e)
        System.exit(1)
    }
}


fun parse_args22(args: Array<String>) {
    val parser = ArgumentParsers.newFor("prog").build()
        .description("Process some integers.")
    parser.addArgument("integers")
        .metavar("N")
        .type<Int?>(Int::class.java)
        .nargs("+")
        .help("an integer for the accumulator")

    parser.addArgument("--sum")
        .dest("accumulate")
        .action(Arguments.storeConst())
        .setConst(Sum())
//        .setDefault<Any?>(Max())
        .help("sum the integers (default: find the max)")
    try {
        val res: Namespace = parser.parseArgs(args)
//        System.out.println(
//            (res.get("accumulate") as Accumulate)
//                .accumulate(res.get("integers"))
//        )
    } catch (e: ArgumentParserException) {
        parser.handleError(e)
    }
}
