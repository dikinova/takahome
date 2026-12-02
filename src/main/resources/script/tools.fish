


function file_type_stat

    function __doc__

    递归统计所有 regular file
    是否跟随 symlink?
        使用 find -L 模式
    按扩展名分类
    统计文件数量
    统计总大小
    文件名包含空格、Tab、中文、换行等特殊字符也不会影响统计
    最后按总大小从大到小排序

    end


    if test (count $argv) -ne 1
        echo "Usage: file_type_stat <directory>" >&2
        return 1
    end

    set root $argv[1]

    if not test -d "$root"
        echo "Not a directory: $root" >&2
        return 1
    end

    set tmp (mktemp)

    if test $status -ne 0
        echo "Cannot create temporary file" >&2
        return 1
    end

    # find:
    #   %s = file size
    #   %p = full path
    #   \0 = NUL
    #
    # Output:
    #   size\0path\0size\0path...
    #
    # No newline/tab/space is used as a separator.
    find -L "$root" -type f -printf '%s\0%p\0' |
    awk -v RS='\0' '
        NR % 2 == 1 {
            size = $0
            next
        }

        {
            path = $0

            # Extract basename without invoking basename.
            name = path
            sub(/^.*\//, "", name)

            # Extension rules:
            #
            #   file.mp4       -> .mp4
            #   a.tar.gz       -> .gz
            #   file           -> [no extension]
            #   .bashrc        -> [no extension]
            #   .config.json   -> .json
            #
            if (name !~ /\./ || name ~ /^\.[^.]+$/) {
                ext = "[no extension]"
            } else {
                ext = name
                sub(/^.*\./, "", ext)
                ext = "." ext
            }

            count[ext]++
            total[ext] += size
        }

        END {
            for (ext in count) {
                printf "%s\t%d\t%d\n", ext, count[ext], total[ext]
            }
        }
    ' > "$tmp"

    if test $status -ne 0
        rm -f "$tmp"
        return 1
    end

    printf "%-20s %12s %16s\n" \
        "Extension" "Files" "Total Size"

    printf "%-20s %12s %16s\n" \
        "--------------------" \
        "------------" \
        "----------------"

    sort -t (printf '\t') -k3,3nr "$tmp" |
    while read -l line
        set fields (string split \t -- "$line")

        set ext $fields[1]
        set count $fields[2]
        set size $fields[3]

        printf "%-20s %12s %16s\n" \
            "$ext" \
            "$count" \
            (numfmt --to=iec-i --suffix=B "$size")
    end

    rm -f "$tmp"
end