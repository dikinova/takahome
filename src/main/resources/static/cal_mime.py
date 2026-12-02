import subprocess
import json


def get_mp4_mime(file_a):
    result = subprocess.run(
        [
            "ffprobe",
            "-v", "error",
            "-show_streams",
            "-of", "json",
            file_a
        ],
        capture_output=True,
        text=True,
        check=True
    )

    data = json.loads(result.stdout)

    codecs = []

    for stream in data.get("streams", []):
        codec_name = stream.get("codec_name")

        # H.264
        if codec_name == "h264":
            profile = stream.get("profile")
            level = stream.get("level")

            profile_idc = {
                "Baseline": "42",
                "Main": "4D",
                "High": "64"
            }.get(profile)

            if profile_idc is None:
                raise ValueError(
                    f"不支持的 H.264 Profile: {profile}"
                )

            if level is None:
                raise ValueError("ffprobe 没有返回 H.264 level")

            # level 是十进制的 level_idc
            level_hex = f"{int(level):02X}"

            # profile_compatibility
            # 对你目前的这些文件，使用 0x40
            profile_compatibility = "40"

            codecs.append(
                f"avc1.{profile_idc}"
                f"{profile_compatibility}"
                f"{level_hex}"
            )

        # AAC
        elif codec_name == "aac":
            # AAC-LC = AudioSpecificConfig audioObjectType 2
            codecs.append("mp4a.40.2")

    if not codecs:
        raise ValueError("没有找到支持的音视频编码")

    return f'video/mp4; codecs="{",".join(codecs)}"'



if __name__ =="__main__":
    infile="demo4_b.mp4"
    mime = get_mp4_mime(infile)
    print(infile)
    print(mime)


"""

demo3_b.mp4
video/mp4; codecs="avc1.4D4015,mp4a.40.2"

demo2_b.mp4
video/mp4; codecs="avc1.42C01E,mp4a.40.2"




"""