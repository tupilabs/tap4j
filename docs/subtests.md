# Subtests


Subtests are test sets nested within individual test results. They allow you to
organise related tests hierarchically, providing an organisational structure
similar to test suites in frameworks such as JUnit and TestNG.

Consider the following example:

```text
  1..3
  ok 1 - First test
      1..2
      ok 1 - No subtest here
        1..2
        ok 1 - This is a subtest
        ok 2 - So is this
      ok 2 - But this test has a subtest (above)
  ok 2 - An example subtest (above)
  ok 3 - Third test
```

In this example, the top-level test set contains three tests. The second test
contains a subtest set with two tests. The first test within that subtest set
also contains another nested subtest set, which contains two tests.

Subtests can be nested to multiple levels, allowing you to represent complex
test hierarchies within a single TAP stream.

**Indentation is important**: it determines which test set a test belongs to
and establishes the nesting relationship between parent tests and their
subtests.

Support for subtests was introduced in tap4j 3.0.
