

Files.isSymbolicLink 函数
    普通文件 目录 或者完全不存在 返回false
    存在一个symlink（无论target是否存在） 返回true

                 link 本身
                    │
          ┌─────────┴─────────┐
          │                   │
      symlink              非 symlink
          │                   │
       true                 false
          │
    target 存不存在
       不重要



| 情况                                    | `exists()` |
| ------------------------------------- | ---------- |
| symlink 存在，target 存在                  | `true`     |
| symlink 存在，target 不存在（broken symlink） | `false`    |
| symlink 不存在                           | `false`    |



缺省情况下，不会。Files.delete(path) 不会 follow symbolic link。


要判断symlink本身是否存在
    smallfile 这个路径是不是已经有 symlink，不管 target 是否存在
Files.exists(
smallfile.toPath(),
LinkOption.NOFOLLOW_LINKS
)

如果想进一步确认它是不是 symlink：
val isLink = Files.isSymbolicLink(smallfile.toPath())


仅仅是删除symlink文件 不论target是否存在 只是删除 symlink
Files.deleteIfExists(smallfile.toPath())


如果你要的是 symlink 指向的 target 的 absolute path，最快直接这样：
val target = link.parent.resolve(Files.readSymbolicLink(link)).normalize()

