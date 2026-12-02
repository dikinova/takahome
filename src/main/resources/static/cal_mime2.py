

import subprocess
import json
import re


def get_mp4_mime(file_a):
    result = subprocess.run(
        [
            "ffprobe",
            "-v", "error",
            "-show_entries",
            "stream=codec_name,profile,level,extradata",
            "-show_data",
            "-of", "json",
            file_a
        ],
        capture_output=True,
        text=True,
        check=True
    )

    data = json.loads(result.stdout)

    codecs = []

    for stream in data["streams"]:
        codec_name = stream.get("codec_name")

        if codec_name == "h264":
            extradata = stream.get("extradata", "")

            # 找到第一行，例如：
            # 00000000: 014d 4015 ffe1 001c ...
            first_line = extradata.strip().splitlines()[0]

            # 去掉前面的地址：
            # 00000000:
            if ":" not in first_line:
                raise ValueError(
                    f"无法解析 H.264 extradata: {file_a}"
                )

            hex_part = first_line.split(":", 1)[1]

            # 去掉空格
            hex_part = re.sub(r"\s+", "", hex_part)

            if len(hex_part) < 8:
                raise ValueError(
                    f"H.264 extradata 数据不足: {file_a}"
                )

            # AVCDecoderConfigurationRecord:
            #
            # 01       configurationVersion
            # 4d       profile_idc
            # 40       profile_compatibility
            # 15       level_idc
            #
            avc = hex_part[2:8].upper()

            codecs.append(f"avc1.{avc}")

        elif codec_name == "av1":
            codecs.append("av01")

        elif codec_name == "aac":
            profile = stream.get("profile")

            if profile == "LC":
                codecs.append("mp4a.40.2")
            else:
                raise ValueError(
                    f"暂不支持 AAC profile: {profile}"
                )

    if not codecs:
        raise ValueError(
            f"没有找到支持的音视频编码: {file_a}"
        )

    return f'video/mp4; codecs="{",".join(codecs)}"'

if __name__ =="__main__":
    infile="demo4_b.mp4"
    mime = get_mp4_mime(infile)
    print(infile)
    print(mime)

