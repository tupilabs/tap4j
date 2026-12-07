# tap4j

```{container} landing-hero
**Test Anything Protocol for Java**

Produce, parse, and process TAP streams with a small open-source Java library.
Share test results in a simple, and human-readable format.

[Install tap4j](download.md) · [Get started](getting-started.md) · [Browse the documentation](documentation.md)
```

## A Java Library for the Test Anything Protocol

The [Test Anything Protocol](https://testanything.org/) (TAP) describes test
results as plain text. A producer writes a stream, and a consumer reads it:

```text
1..3
ok 1 - Input file opened
not ok 2 - Data is valid
ok 3 - File closed
```

tap4j supports both sides of that exchange, along with TAP features such as
directives, subtests, and YAMLish diagnostics.

## Explore tap4j

- [TAP Consumer](tapconsumer.md) — read and inspect TAP results.
- [TAP Producer](tapproducer.md) — write test results as TAP.
- [Documentation](documentation.md) — explore protocol features and integrations.

## Presentations

### JCertif - Make your tests speak TAP

Bruno P. Kinoshita, September 2011, Brazzaville, Republic of Congo.

[JCertif](https://web.archive.org/web/20221124173329/https://www.jcertif.com/)

tap4j is available under the [MIT license](https://github.com/tupilabs/tap4j/blob/master/LICENSE).
Contributions and discussion are welcome on [GitHub](https://github.com/tupilabs/tap4j).

```{toctree}
:hidden:
:maxdepth: 2

Home <self>
Installation <download>
Getting Started <getting-started>
Documentation <documentation>
```
