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

# tap4j changelog

<!-- changelog:next-release -->
## 5.0.0 (unreleased)

- Upgraded JUnit from 4.x to 6.x.
- Fixed Spotbugs issues (ignored, mainly).
- Bumped dependencies.
- Bumped Java to 25.
- Bump com.github.spotbugs:spotbugs-maven-plugin from 4.10.3.0 to 4.10.5.0 #84
- Bump org.apache.maven:apache-maven from 3.10.2 to 3.10.3 #98
- Bump org.apache.maven.doxia:doxia-module-markdown from 2.1.0 to 2.2.0 #85
- Bump org.apache.maven.plugins:maven-compiler-plugin from 3.15.0 to 3.16.0
- Bump org.apache.maven.plugins:maven-surefire-plugin from 3.6.0-M1 to 3.7.0 #99
- Bump org.apache.maven.wrapper:maven-wrapper from 3.3.4 to 3.4.0 #102
- Bump org.junit.jupiter:junit-jupiter from 6.1.2 to 6.1.3
- Bump org.yaml:snakeyaml from 2.6 to 2.7
- Fixed RAT issues.
- Added CHANGES.md file.
- Updated links and information in README.md.
- **tap4j TAP 13 parser was rewritten from a regex-based, line-oriented, to a event-driven, state-machine**
  line-oriented parser #89
- Maven plug-ins versions updated and CheckStyle issues fixed #89
- Codecov coverage enabled using JaCoCo #89
- Replaced Apache Maven Site plug-in by Sphinx #89
- Added coverage, Apache Maven, Licence badges to README.md #90
- Restructured website content #97
- Bump org.apache.maven:apache-maven from 3.9.9 to 3.10.2 #96
- Bump org.codehaus.mojo:exec-maven-plugin from 3.5.0 to 3.8.0 #94
- Update pydata-sphinx-theme requirement from ==0.19.* to ==0.25.* in /docs #95 #100
- Update sphinx requirement from ==8.1.* to ==9.2.* in /docs #93
- Update myst-parser requirement from ==4.0.* to ==5.2.* in /docs #92
- Added a test case that parses all files under `parser/valid-files` and expects them to pass #101
