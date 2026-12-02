"""

标准输入是多行文本，每行都是一个目录路径（可能有中文或者空格等）文本采用utf8编码
写一个python脚本
功能是从stdin读入目录列表
然后在每个目录中 找到所有的webp文件 然后保留一个length最大的webp文件 将其余的webp文件都删除


cat dirs.txt | python3 clean_webp.py

"""

#!/usr/bin/env python3

import sys
import os


def clean_webp(directory: str):
    if not os.path.isdir(directory):
        print(f"目录不存在: {directory}", file=sys.stderr)
        return

    max_file = None
    max_size = -1

    files = []

    # 递归扫描
    for root, _, filenames in os.walk(directory):
        for name in filenames:
            if name.lower().endswith(".webp"):
                path = os.path.join(root, name)

                try:
                    size = os.path.getsize(path)
                except OSError as e:
                    print(f"无法读取: {path}: {e}", file=sys.stderr)
                    continue

                files.append(path)

                if size > max_size:
                    max_size = size
                    max_file = path

    if not files:
        return

    print(f"目录: {directory}")
    print(f"保留: {max_file} ({max_size} bytes)")

    # 删除其他文件
    for path in files:
        if path != max_file:
            try:
                print(f"删除: {path} ({os.path.getsize(path)} bytes)")
                os.remove(path)
            except OSError as e:
                print(f"删除失败: {path}: {e}", file=sys.stderr)


def main():
    for line in sys.stdin:
        directory = line.rstrip("\n")

        # 跳过空行
        if not directory:
            continue

        clean_webp(directory)


if __name__ == "__main__":
    main()


