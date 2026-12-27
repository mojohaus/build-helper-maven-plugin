# Agent guide for build-helper-maven-plugin

## Layout

- One module. Each goal is a `*Mojo` class in `org.codehaus.mojo.buildhelper`; the shared logic of
  related goals is in the `Abstract*Mojo` classes beside them (resource, define-property, regex
  and up-to-date goals). Version parsing is in `versioning`.
- The goals are documented in the Javadoc of the mojos, which the plugin site renders, and in
  `src/site`.

## Build gates

- Main code must use the Java 8 API: mojo-parent sets `maven.compiler.release` to 8.
- On JDK 17+, `process-sources` formats Java (palantir-java-format) and Markdown locally and checks them when `CI` is set. Run `mvn spotless:apply` after Markdown edits.
- The plugin compiles against Maven 3.9.16 (`mavenVersion`) and declares a literal
  `<prerequisites><maven>3.9.0</maven>`; keep the two apart, so raising `mavenVersion` does not
  raise the prerequisite. Building the plugin itself needs Maven 3.9 (`minimalMavenBuildVersion`).
- `.github/workflows/maven.yml` calls the MojoHaus `maven-verify.yml` workflow in `mojohaus/.github`.
  Branches in this repository build under the push event.

## Unit tests

For changes to project state, check the value a later goal sees in the same build. Name the goal and
lifecycle phase.

- JUnit 5 only, in `src/test/java`. `FixtureUtils` creates files with given modification times from
  a `fixture.properties`, for the up-to-date goals.
- Prefer a unit test. Add an integration test only for what needs a real Maven build: reactors,
  `rootlocation` in submodules, or a goal bound into the lifecycle.

## Integration tests

- They live in `src/it`, one directory per test, and run through the `run-its` profile. The invoker
  installs the plugin into `target/local-repo` and builds with `src/it/settings.xml`.
- Run a subset:

  ```shell
  mvn -P run-its verify -Dinvoker.test='parse-version,reserve-ports'
  ```
- Keep fixtures independent. Invoker runs one test per core (`invoker.parallelThreads` 1C).
- The forked builds get `JAVA_TOOL_OPTIONS=-XX:TieredStopAtLevel=1 -XX:+UseSerialGC`, so every JVM
  prints a `Picked up JAVA_TOOL_OPTIONS` line on stderr.
- Write `verify.groovy` as `assert` statements. Invoker fails a script whose last expression is
  anything other than `true` or `null`, so a trailing `list.each { }` fails the test; use a `for`
  loop, or end the script with `return true`.

## Dependencies

- Deliberate pins in `.github/dependabot.yml`: Maven artifacts stay below 3.10.0, the Maven 3.9.x
  line being the plugin baseline; Maven Resolver below 2.0 and SLF4J below 2.0, because the 2.x
  releases target Maven 4 and need an `SLF4JServiceProvider` that the Maven 3 runtime does not
  provide.

## Documentation updates

Update affected docs in the same PR for user or contributor changes. Internal refactors need no docs.

- A new goal, parameter or default: the mojo Javadoc, which becomes the goal page, and the goal
  list in `src/site/markdown/index.md`.
- New or changed usage: an example in `src/site/markdown/usage.md`. Only the first example
  carries a plugin version, written as `<version><!-- latest release --></version>`; the others
  leave it out, so no example goes stale.
- Update the menu in `src/site/site.xml` when pages change. Preserve published URLs.
- Keep requirements, build and release steps in `README.md`.
- Record new conventions, gates and fixtures here.

Check the result with `mvn site` and open `target/site/index.html`.

## Pull requests

- Squash or rebase only. Release Drafter uses PR titles and labels, so describe the change for users.

