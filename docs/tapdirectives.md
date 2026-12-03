# TAP Directives


TAP directives provide additional information about individual test results.
They modify how a test result should be interpreted by a TAP consumer.

TAP defines two standard directives: **SKIP** and **TODO**.

## SKIP

The **SKIP** directive indicates that a test was skipped, usually because
a required dependency, module, or environmental condition is unavailable.

Skipped tests are not considered failures.

For example:

```text
ok 3 - # SKIP Module RPC::XML is not present
```

In this example, test 3 is reported as skipped because the RPC::XML module
is not available.

## TODO

The **TODO** directive indicates that a test represents functionality that
is not yet implemented or is expected to fail.

Unlike skipped tests, TODO tests are still considered part of the test
execution. A TODO test that fails as expected does not cause the test set
to fail. However, if a TODO test unexpectedly succeeds, the TAP consumer
may report it as an unexpected success.

For example:

```text
not ok 3 - # TODO install module RPC::XML
```

In this example, test 3 is expected to fail until the RPC::XML module
is installed.

## Case Sensitivity

Before tap4j 2.0.5, the parser recognized only uppercase SKIP and TODO
directives. Consequently, lowercase directives were not interpreted
correctly.

After an issue was raised in the
[Jenkins TAP Plug-in](https://plugins.jenkins.io/tap),
we revisited the TAP specification and discussed the matter on the
old tap-l mailing list.

As a result, tap4j 2.0.5 introduced support for both uppercase and
lowercase directives.

The following forms are therefore recognized:

```text
ok 3 - # SKIP Dependency unavailable
ok 3 - # skip Dependency unavailable

not ok 3 - # TODO Feature not implemented
not ok 3 - # todo Feature not implemented
```

## Acknowledgements

H. Merijn Brand, Steffen Schwigon, and
[Ovid](http://overseas-exile.blogspot.com/) contributed their thoughts
and suggestions regarding the interpretation of uppercase and lowercase
directives on the tap-l mailing list.

Thank you for your contributions!
