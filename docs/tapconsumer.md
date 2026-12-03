# TAP Consumer


A **TAP Consumer** interprets the output of a TAP Producer to determine
how many tests were executed, which tests succeeded or failed, and what
diagnostic information is available.

In tap4j, consumers are created using the
[TapConsumerFactory](http://tap4j.sourceforge.net/apidocs/org/tap4j/consumer/TapConsumerFactory.html)
class.

The factory provides different consumer implementations depending on
the TAP features you want to support:

```text
TapConsumer consumer = TapConsumerFactory.makeTap13Consumer();
```

Creates a standard TAP 13 consumer.

```text
TapConsumer consumer = TapConsumerFactory.makeTap13YamlConsumer();
```

Creates a TAP 13 consumer with support for YAMLish diagnostics.

```text
TapConsumer consumer = TapConsumerFactory.makeTap13YamlConsumerWithoutSubtests();
```

Creates a TAP 13 consumer with YAMLish diagnostics support but without
subtest processing.

The consumer parses a TAP stream and transforms it into a
[TestSet](http://tap4j.sourceforge.net/apidocs/org/tap4j/model/TestSet.html)
object.

A TAP stream represents a test set, which consists of test results
and a test plan. A test set can contain zero or more test results.
The test plan describes the expected number of tests.

Once parsed, the TestSet object provides methods to inspect the
execution results, including the number of tests and whether any
tests failed.

For example:

```text
TapConsumer consumer = TapConsumerFactory.makeTap13Consumer();

TestSet testSet = consumer.load(
    "1..2\n" +
    "ok 1 - no error\n" +
    "not ok 2 - io error\n"
);

System.out.println("Number of tests found: "
    + testSet.getNumberOfTestResults());

System.out.println("Test Set failed? "
    + testSet.containsNotOk());
```

The output is:

```text
Number of tests found: 2
Test Set failed? true
```

For more information, see
[Reading TAP using a TAP Consumer](http://testanything.org/wiki/index.php/Testing_with_Java#Reading_TAP_using_a_TAP_Consumer)
from the [Test Anything Protocol Wiki](http://testanything.org/).
