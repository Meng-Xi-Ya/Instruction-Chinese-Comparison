"""Build either 1.6.2 variant with Java 21 and an intermediary compile classpath."""
import argparse
import json
from pathlib import Path
import subprocess
from tempfile import TemporaryDirectory
from zipfile import ZipFile, ZIP_DEFLATED

ROOT = Path(__file__).resolve().parent
VARIANTS = {
    'legacy': ('1.21-1.21.5', '>=1.21 <=1.21.5', '0.16.10'),
    'modern': ('1.21.6-1.21.11', '>=1.21.6 <=1.21.11', '0.18.4'),
}


def build(variant, classpath, javac):
    label, versions, loader = VARIANTS[variant]
    output = ROOT / f'zh-command-hints-1.6.2-mc{label}.jar'
    with TemporaryDirectory() as temporary:
        work = Path(temporary)
        classes = work / 'classes'
        sources = []
        for source in sorted(ROOT.glob('*.java')):
            if variant == 'legacy' and source.name == 'CommandListMixin.java':
                original = source.read_text(encoding='utf-8')
                legacy = work / source.name
                legacy.write_text(original.replace('Ljava/lang/String;III)V', 'Ljava/lang/String;III)I')
                                  .replace('private void zhcommandhints$draw', 'private int zhcommandhints$draw')
                                  .replace('        context.method_27535', '        return context.method_27535'),
                                  encoding='utf-8')
                source = legacy
            sources.append(str(source))
        subprocess.run([javac, '--release', '21', '-encoding', 'UTF-8', '-proc:none',
                        '-cp', classpath, '-d', str(classes), *sources], check=True)
        metadata = json.loads((ROOT / 'fabric.mod.json').read_text(encoding='utf-8'))
        metadata['version'] = '1.6.2'
        metadata['depends'].update(minecraft=versions, fabricloader=f'>={loader}')
        with ZipFile(output, 'w', ZIP_DEFLATED) as package:
            package.writestr('fabric.mod.json', json.dumps(metadata, ensure_ascii=False, indent=2))
            for resource in [ROOT / 'zhcommandhints.mixins.json', ROOT / 'zhcommandhints-profile.properties',
                             *(ROOT / 'assets').rglob('*')]:
                if resource.is_file():
                    package.write(resource, resource.relative_to(ROOT).as_posix())
            for compiled in sorted(classes.rglob('*.class')):
                package.write(compiled, compiled.relative_to(classes).as_posix())
    print(output)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('variant', choices=VARIANTS)
    parser.add_argument('--classpath', required=True, help='Intermediary Minecraft, Mod Menu, Mixin and game libraries')
    parser.add_argument('--javac', default='javac')
    args = parser.parse_args()
    build(args.variant, args.classpath, args.javac)
