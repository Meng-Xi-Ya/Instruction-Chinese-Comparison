"""Run offline Java tests without launching Minecraft."""
import os
from pathlib import Path
import subprocess
import shutil
from uuid import uuid4

root = Path(__file__).resolve().parents[1]
sources = ['CommandProfile', 'AmsNames', 'CommandSources', 'CommandTree', 'RowPages', 'CustomLabels']
tests = sorted((root / 'tests').glob('*Test.java'))
java = root / 'src/main/java/local/zhcommandhints'
classpath = str(root / 'src/main/resources')
if os.getenv('ZH_BRIGADIER'):
    classpath += os.pathsep + str(Path(os.environ['ZH_BRIGADIER']).resolve())
    sources.extend(['CommandScope', 'RowRanges'])
    tests.append(root / 'tests/brigadier/CommandScopeTest.java')
else:
    print('Skipped CommandScopeTest: set ZH_BRIGADIER to a Brigadier JAR')
bin_dir = Path(os.environ['JAVA_HOME']) / 'bin' if 'JAVA_HOME' in os.environ else Path()
(root / '.build').mkdir(exist_ok=True)
directory = root / '.build' / ('unit-' + uuid4().hex)
directory.mkdir()
work = str(directory)
try:
    subprocess.run([str(bin_dir / 'javac'), '--release', '21', '-encoding', 'UTF-8', '-proc:none',
                    '-cp', classpath, '-d', work, *(java / (name + '.java') for name in sources), *tests], check=True, cwd=root)
    for test in tests:
        subprocess.run([str(bin_dir / 'java'), '-ea', '-Djava.io.tmpdir=' + work,
                        '-cp', work + os.pathsep + classpath, 'local.zhcommandhints.' + test.stem],
                       check=True, cwd=work)
finally:
    shutil.rmtree(directory)
