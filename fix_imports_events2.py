import os
import glob

for filename in glob.iglob('src/main/java/**/*.java', recursive=True):
    with open(filename, 'r') as f:
        content = f.read()

    content = content.replace("import com.roomsync.user.application.UserCreatedEvent;", "import com.roomsync.user.UserCreatedEvent;")
    content = content.replace("import com.roomsync.user.application.UserProfileUpdatedEvent;", "import com.roomsync.user.UserProfileUpdatedEvent;")

    with open(filename, 'w') as f:
        f.write(content)
