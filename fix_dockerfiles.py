import os
import glob

for filepath in glob.glob('backend/*/Dockerfile'):
    with open(filepath, 'r') as f:
        content = f.read()
    if 'ai-copilot-service' not in content:
        content = content.replace(
            'COPY notification-service/pom.xml notification-service/',
            'COPY notification-service/pom.xml notification-service/\nCOPY ai-copilot-service/pom.xml ai-copilot-service/'
        )
        with open(filepath, 'w') as f:
            f.write(content)
        print(f"Fixed {filepath}")
