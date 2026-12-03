# tap4j

## Introduction

tap4j is a Java implementation of the **Test Anything Protocol (TAP)**.
It provides tools for producing, parsing, and processing TAP streams,
allowing Java applications and testing frameworks to exchange test
execution results using a simple, standardised text format.

TAP is a simple, human-readable, text-based protocol for describing
test execution results. It provides a common format that allows test
frameworks to produce test results and other tools to consume,
interpret, and report them.

TAP has two main components:

* **TAP Producer**: Responsible for generating a TAP stream containing
  test execution results.

* **TAP Consumer**: Responsible for reading and interpreting a TAP stream.

A TAP stream is usually written to a file and contains the results of
test execution. It can also be passed directly between applications.

Here is a simple example of a TAP stream:

```text
1..4
ok 1 - Input file opened
not ok 2
ok 3 - Read the rest of the file
# Yeah, you can comment your TAP stream
not ok 4 - Summarized correctly # TODO Not written yet
```

In this example:

* The first line (`1..4`) declares that the test plan contains
  four tests.

* Lines beginning with `ok` indicate successful tests.

* Lines beginning with `not ok` indicate failed tests.

* Lines beginning with `#` are comments and are ignored by TAP
  consumers.

* The `TODO` directive indicates a test that is not yet implemented
  or is expected to fail.

## Presentations

### JCertif - Make your tests speak TAP

Bruno P. Kinoshita, September 2011, Brazzaville, Republic of Congo.

[JCertif](https://web.archive.org/web/20221124173329/https://www.jcertif.com/)

## Documentation

```{toctree}
:maxdepth: 1

download
related-projects
tapconsumer
tapproducer
tapdirectives
subtests
yamlish
junit-support
testng-support
perl
```
