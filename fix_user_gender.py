import os
import glob

for filename in glob.iglob('src/main/java/**/*.java', recursive=True):
    with open(filename, 'r') as f:
        content = f.read()

    content = content.replace("com.roomsync.user.domain.Gender", "com.roomsync.user.Gender")

    with open(filename, 'w') as f:
        f.write(content)
