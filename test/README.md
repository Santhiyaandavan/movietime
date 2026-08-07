# Unit tests

JUnit 5 suite for the Swing forms and the JDBC factories.

```bash
tools/run-tests.sh          # compile, run, report
tools/run-tests.sh -t fast  # extra arguments go to the JUnit console launcher
```

The script downloads the JUnit console launcher and JaCoCo into
`~/.cache/movietime-test-libs` on first use, compiles `src/` and `test/` into `build/junit/`
and writes a coverage report to `build/junit/coverage/index.html`.

Notes on the setup:

- The forms are `JFrame`s, so the suite needs a display. `tools/run-tests.sh` uses the exported
  `DISPLAY` when there is one and falls back to `xvfb-run`; tests that need Swing skip themselves if
  neither is available.
- The tests never talk to MySQL. They exercise the screens with no database reachable, which is the
  path every handler takes when `connection*.getConnection()` returns `null`.
- `test/net/proteanit/sql/DbUtils.java` is a test-only stand-in for `rs2xml.jar`, which the
  application sources import but which is not published to any public repository.
- `deletemovie`'s Delete handler opens a modal confirmation dialog before touching the database, so
  it cannot be driven from a unit test; only its wiring is asserted.
