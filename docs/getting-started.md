# Getting Started

First, [install tap4j](download.md) in your Java project. You can then use a
TAP consumer to parse a stream and inspect its results:

```java
TapConsumer consumer = TapConsumerFactory.makeTap13Consumer();
TestSet testSet = consumer.load(
    "1..2\n" +
    "ok 1 - no error\n" +
    "not ok 2 - io error\n"
);

System.out.println("Number of tests found: " + testSet.getNumberOfTestResults());
System.out.println("Test Set failed? " + testSet.containsNotOk());
```

Learn more about [reading TAP](tapconsumer.md), [producing TAP](tapproducer.md),
or browse the full [documentation](documentation.md).
