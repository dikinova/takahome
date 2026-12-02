with open("dirs2.txt", "r", encoding="utf-8") as f:
    for line in f:
        if "NQnrHWOarkk" in line:
            print(repr(line))
            fn, fd = line.rstrip("\r\n").split(",", 1)
            print("fn =", repr(fn))
            print("fd =", repr(fd))