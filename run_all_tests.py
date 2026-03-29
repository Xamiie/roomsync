import sys
import subprocess

result = subprocess.run(['mvn', 'test', '-q'], capture_output=True, text=True)
if result.returncode != 0:
    print(result.stdout)
    print(result.stderr)
else:
    print("ALL TESTS PASS")
