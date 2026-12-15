#!/usr/bin/env python3
"""Keep the Java code samples in README.md identical to ReadmeExamplesTest.

The test marks each sample with
    // BEGIN README: <name>   ...   // END README: <name>
and README.md marks where it goes with
    <!-- snippet: <name> --> ... <!-- /snippet -->

usage:
    python3 scripts/readme_snippets.py          rewrite README.md from the test
    python3 scripts/readme_snippets.py --check  exit 1 if README.md is out of date
"""
import pathlib
import re
import sys
import textwrap

ROOT = pathlib.Path(__file__).resolve().parent.parent
TEST = ROOT / 'src/test/java/com/codewalker/dyn4j21/ReadmeExamplesTest.java'
README = ROOT / 'README.md'


def snippets():
    text = TEST.read_text()
    found = {}
    for m in re.finditer(r'// BEGIN README: ([\w-]+)\n(.*?)\n[ \t]*// END README: \1', text, re.S):
        found[m.group(1)] = textwrap.dedent(m.group(2).expandtabs(4)).strip('\n')
    return found


def render(readme, found):
    def replace(m):
        name = m.group(1)
        if name not in found:
            sys.exit('README.md references unknown snippet: ' + name)
        return '<!-- snippet: %s -->\n```java\n%s\n```\n<!-- /snippet -->' % (name, found[name])
    return re.sub(r'<!-- snippet: ([\w-]+) -->.*?<!-- /snippet -->', replace, readme, flags=re.S)


def main():
    readme = README.read_text()
    updated = render(readme, snippets())
    if '--check' in sys.argv:
        if updated != readme:
            sys.exit('README.md code samples differ from ReadmeExamplesTest; run: python3 scripts/readme_snippets.py')
        print('README.md code samples are up to date')
    elif updated != readme:
        README.write_text(updated)
        print('README.md updated')


if __name__ == '__main__':
    main()
