# YAMLish (diagnostics)


tap4j supports a YAML-based format called **[YAML](http://www.yaml.org)ish**.
It is a subset of YAML that allows you to associate structured diagnostic
information with individual test results.

Diagnostic information extends test results with additional details, such as
error messages, execution metadata, screenshots, and other file attachments.

For example, the following test result includes an image attachment:

```text
  1..3
  ok 1 - Running Selenium Login Test
  ok 2 - Typing Values
  ok 3 - Hitting Enter
    ---
    extensions:
      Files:
        login.jpg:
          File-Title: login.jpg
          File-Description: Login Screenshot
          File-Size: 1612
          File-Name: login.jpg
          File-Type: image/jpeg
          File-Content: <Base64-encoded file content>
    ...
```

The **File-Content** entry contains the Base64-encoded content of the
attachment. Alternatively, you can use **File-Location** to reference a file
on the filesystem instead of embedding its content in the TAP stream.

**Creating YAMLish diagnostics programmatically**

You can create YAMLish diagnostics programmatically by creating a
`java.util.Map` and associating it with a `TestResult` using the
`setDiagnostic()` method.

For example:

```text
TestResult testResult = new TestResult(StatusValues.OK, 1);
testResult.setDescription("- no error");
testSet.addTestResult(testResult);

Map<String, Object> yamlish = new HashMap<String, Object>();
yamlish.put("name", "neo");

testResult.setDiagnostic(yamlish);
```

tap4j takes care of associating the diagnostic information with the
corresponding test result when producing or parsing TAP streams.
