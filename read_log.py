import sys
with open('output.log') as f:
    lines = f.readlines()

found = False
for i, line in enumerate(lines):
    if 'Violations' in line or 'Errors:' in line or 'ERROR' in line:
        found = True
        with open('error_summary.txt', 'w') as out:
            out.write("".join(lines[i:i+40]))
        break

if not found:
    with open('error_summary.txt', 'w') as out:
        out.write("SUCCESS")
