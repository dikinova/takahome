#!/usr/bin/env python3

import sys
import os
import subprocess
import tempfile


MIN_QUALITY = 20
QUALITY_STEP = 5
TARGET_SIZE = 20 * 1024


def find_largest_webp(directory: str) -> str | None:
    """
    递归查找 directory 下最大的 webp 文件。
    返回文件路径；找不到返回 None。
    """
    largest = None
    largest_size = -1

    for root, _, files in os.walk(directory):
        for name in files:
            if not name.lower().endswith(".webp"):
                continue

            path = os.path.join(root, name)

            try:
                size = os.path.getsize(path)
            except OSError:
                continue

            if size > largest_size:
                largest_size = size
                largest = path

    return largest

idx=0

def generate_thumbnail(fn: str, fd: str) -> bool:
    """
    在 fd 目录中找到最大的 webp，
    生成 fn 指定名称的缩略图。

    quality:
        50 -> 45 -> 40 -> 35 -> 30 -> 25 -> 20

    当输出文件 <= 20KB 时停止。
    如果 ffmpeg 失败，则尝试下一个 quality。
    最终返回是否成功。
    """
    global idx
    idx +=1
    print(f"{idx} dir: {fd} tfile: {fn}")

    if not os.path.isdir(fd):
        print(f"step76182 目录不存在: {fd}", file=sys.stderr)
        return False

    input_file = find_largest_webp(fd)

    if input_file is None:
        print(f"step26826 没有找到 webp: {fd}", file=sys.stderr)
        return False

    input_size = os.path.getsize(input_file)

    output_file = os.path.join(fd, fn)

    if os.path.isfile(output_file):
        print(f"step31495 输出文件已经存在 {output_file}")
        return True

    print(f"输入: {input_size} {input_file} ")
    print(f"输出: {output_file}")

    # 使用临时文件，避免 ffmpeg 失败时破坏已有的目标文件。
    temp_file = None

    try:
        # 临时文件放在目标目录中，避免跨文件系统 rename。
        with tempfile.NamedTemporaryFile(
            suffix=".webp",
            prefix=".thumbnail_",
            dir=fd,
            delete=False,
        ) as f:
            temp_file = f.name

        success = False

        for quality in range(75, MIN_QUALITY - 1, -QUALITY_STEP):
            print(f"  quality={quality}")

            # 每次重新生成，因此必须先删除上一次的结果。
            try:
                os.remove(temp_file)
            except FileNotFoundError:
                pass

            command = [
                "ffmpeg",
                "-y",
                "-i", input_file,
                "-vf", "scale=480:-1",
                "-c:v", "libwebp",
                "-quality", str(quality),
                temp_file,
            ]

            result = subprocess.run(
                command,
                stdout=subprocess.DEVNULL,
                stderr=subprocess.PIPE,
                text=True,
                encoding="utf-8",
                errors="replace",
            )

            if result.returncode != 0:
                print(
                    f"  ffmpeg失败 quality={quality}",
                    file=sys.stderr,
                )
                continue

            try:
                size = os.path.getsize(temp_file)
            except OSError:
                continue

            print(f"  size={size} bytes")

            success = True

            # 达到目标大小就停止。
            if size <= TARGET_SIZE:
                break

        if not success:
            print(f"  step76957 生成失败: {fd}", file=sys.stderr)
            return False

        # 最终结果覆盖目标文件。
        os.replace(temp_file, output_file)
        temp_file = None

        print(f"  end: {output_file}")

        return True

    except Exception as e:
        print(f"  step97742 处理失败: {fd}: {e}", file=sys.stderr)
        return False

    finally:
        if temp_file is not None:
            try:
                os.remove(temp_file)
            except OSError:
                pass


def main():
    # 明确使用 UTF-8 读取 stdin
    stdin = sys.stdin

    failed = []

    for line_number, line in enumerate(stdin, 1):
        line = line.rstrip("\r\n")

        if not line:
            continue

        # 只按照第一个逗号分割。
        # 这样即使目录路径后面意外包含逗号，也不会被拆成多个字段。
        try:
            fn, fd = line.split(",", 1)
        except ValueError:
            print(
                f"第 {line_number} 行格式错误，应该是 fn,fd: {line}",
                file=sys.stderr,
            )
            failed.append(line)
            continue

        fn = fn.strip()
        fd = fd.strip()

        if not fn or not fd:
            print(
                f"第 {line_number} 行数据为空: {line}",
                file=sys.stderr,
            )
            failed.append(fd or line)
            continue

        if not generate_thumbnail(fn, fd):
            failed.append(fd)

    print()
    print("========== 生成失败的目录 ==========")

    if failed:
        for fd in failed:
            print(fd)
    else:
        print("(无)")


if __name__ == "__main__":
    main()