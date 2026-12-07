<!--
The MIT License

Copyright (c) 2010-2026 tap4j team (see AUTHORS)

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in
all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
THE SOFTWARE.
-->

# tap4j

[![Build status](https://github.com/tupilabs/tap4j/actions/workflows/main.yml/badge.svg)](https://github.com/tupilabs/tap4j/actions/workflows/main.yml)
[![codecov](https://codecov.io/gh/tupilabs/tap4j/graph/badge.svg?token=QdiuxQXrqR)](https://codecov.io/gh/tupilabs/tap4j)
[![Maven artifact](docs/_static/badges/maven-artifact.svg)](https://central.sonatype.com/artifact/org.tap4j/tap4j)
[![License](docs/_static/badges/license-mit.svg)](LICENSE)

tap4j – Simple implementation of the [Test Anything Protocol](http://www.testanything.org) (TAP) for Java.
The documentation is available at <https://tupilabs.github.io/tap4j/>.

tap4j was created in 2010 with the intention of implementing a producer and a
consumer for TAP in Java.

    1..2
    not ok 1 - Something went wrong
      ---
      timestamp: 2012-12-10-20:31:01:021sss
      extensions: 
        files: 
          apache.err.log:
            File-Type: text/plain
            File-Content: <Base64-Encoded>
            File-Size: 685
            File-Name: apache.err.log
      ...
    ok 2 # SKIP skipping due to previous errors

## Test Anything Protocol

TAP is a test protocol that can be used to report test execution. It has been
created with Perl 1, around 1988 and is the main format in Perl. A test
harness executes tests and generates TAP, in the same way that a test harness
can execute tests and generate other formats such as TestNG, JUnit or SubUnit.

TAP can be extended, which is not true with TestNG and JUnit.
There is a specification for the protocol where, by using YAML(ish), you can
include extra information about your tests, such as attachments.

## Changelog

See [CHANGES.md](CHANGES.md).

## Building documentation

Install the documentation dependencies in a Python virtual environment:

```sh
python3 -m venv docs/venv
. docs/venv/bin/activate
python -m pip install -r docs/requirements.txt
```

Run `./mvnw site` to build the Sphinx HTML site in `target/site`, or
`make -C docs html` to build it in `target/site/html`. With the virtual
environment inactive, use `./mvnw site -Dsphinx.build=docs/venv/bin/sphinx-build`
or `make -C docs html SPHINXBUILD=venv/bin/sphinx-build`.

## License

See [LICENSE](LICENSE).

## Security

See [SECURITY.md](SECURITY.md).

## Projects using tap4j

* [Jenkins TAP Plug-in](https://github.com/jenkinsci/tap-plugin/)
* [Jenkins TestLink Plug-in](https://github.com/jenkinsci/testlink-plugin/)
* [JinFeng](https://web.archive.org/web/20130130055516/http://www.sqaopen.net/blog/en/?p=63)

## Authors and licensing

See [AUTHORS](AUTHORS) or [pom.xml](pom.xml) for information regarding the authors and LICENSE
or pom.xml for Licensing.

## Sponsors

<p align="center">
    <a href="https://tupilabs.github.io/">
        <img src="./docs/_static/logos/tupilabs.png" alt="TupiLabs" width="50%" />
    </a>
</p>

For commercial support, please get contact us via [@tupilabs](https://bsky.app/profile/tupilabs.com).

