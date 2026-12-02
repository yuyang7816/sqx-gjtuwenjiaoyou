import codecs, io
src = r"spjygj-admin(视频一对一交友-国际版-管理端)/src/views/user/userDetail.vue"
with io.open(src, encoding="utf-8") as f:
    lines = f.readlines()
# write first 340 lines with BOM so Read tool detects UTF-8
with io.open(r"spjygj-admin(视频一对一交友-国际版-管理端)/src/views/user/_head_first_tab.txt", "w", encoding="utf-8-sig") as f:
    f.writelines(lines[:340])
print("total lines:", len(lines))
print("wrote first 340 lines")
