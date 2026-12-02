#!/usr/bin/env python3

from pathlib import Path
import re
import sys


pattern_jsexport = re.compile(r"^(\s*)//(@JsExport\s*)$")

imp_jse = "//import kotlin.js.JsExport"


def process_file(path: Path):
    try:
        text = path.read_text(encoding="utf-8")
    except UnicodeDecodeError:
        print(f"跳过非 UTF-8 文件: {path}")
        return

    lines = text.splitlines(keepends=True)
    changed = False
    new_lines = []

    for line in lines:
        # 匹配：
        # //@JsExport
        #     //@JsExport
        # 等
        m = pattern_jsexport.match(line)

        if m:
            # 保留缩进，只去掉 //
            line = m.group(1) + m.group(2) + line[m.end() :]
            changed = True

        elif line.strip() == imp_jse:
            line = line[2:]
            changed = True

        new_lines.append(line)

    if changed:
        path.write_text("".join(new_lines), encoding="utf-8")
        print(f"修改: {path}")


def main():
    if len(sys.argv) != 2:
        print(f"用法: {sys.argv[0]} <目录>")
        sys.exit(1)

    root = Path(sys.argv[1])

    if not root.is_dir():
        print(f"不是有效目录: {root}")
        sys.exit(1)

    for path in root.rglob("*.kt"):
        if path.is_file():
            process_file(path)


if __name__ == "__main__":
    main()
