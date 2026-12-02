import os
from typing import Iterator, List

def search_files_content(
    root_dir: str,
    extensions: List[str],
    search_patterns: List[str],
    max_results: int = 1000  # 新增：最大返回行数限制
) -> Iterator[str]:
    """
    遍历目录树，搜索指定后缀文件中包含特定字符串的行。

    :param root_dir: 根目录路径
    :param extensions: 需要检查的文件后缀列表
    :param search_patterns: 需要匹配的字符串列表
    :param max_results: 限制输出的总行数，达到该值后停止
    :return: 结果字符串迭代器
    """

    exts = [ext if ext.startswith('.') else f".{ext}" for ext in extensions]
    current_count = 0  # 计数器

    for root, _, files in os.walk(root_dir):
        for file in files:
            if any(file.endswith(ext) for ext in exts):
                file_path = os.path.join(root, file)

                try:
                    # 使用 errors='ignore' 容错处理
                    with open(file_path, 'r', encoding='utf-8', errors='ignore') as f:
                        for line_num, content in enumerate(f, 1):
                            clean_line = content.strip()
                            if any(pattern in clean_line for pattern in search_patterns):
                                yield f"[{file_path}] Line {line_num}: {clean_line}"

                                current_count += 1
                                # 检查是否达到上限
                                if current_count >= max_results:
                                    return # 终止生成器，停止输出

                except (PermissionError, OSError):
                    # 忽略无法访问的文件
                    continue

# --- 使用示例 ---
if __name__ == "__main__":
    target_dir = "/media/f/UDIKIB/etc/vlib/src/main/kotlin/com/dkn/jtakahome/p80ui"  # 你的代码目录
    file_types = ["java", "kt","txt"]
    keywords = ["java.", "com.dkn.jtk.","abcdefg"][:]
    limit = 50 # 假设只想要前50条匹配结果

    # 获取迭代器
    result_iterator = search_files_content(target_dir, file_types, keywords, max_results=limit)

    for match in result_iterator:
        print(match)