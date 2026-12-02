"""
標準輸入是多行文本 每行一個文件 寫一個脚本 將這些文件全部刪除

"""

#!/usr/bin/env python3

import sys
import os

for line in sys.stdin:
    path = line.rstrip("\r\n")

    if not path:
        continue

    try:
        os.remove(path)
        print(f"deleted: {path}")
    except FileNotFoundError:
        print(f"not found: {path}", file=sys.stderr)
    except OSError as e:
        print(f"failed: {path}: {e}", file=sys.stderr)

