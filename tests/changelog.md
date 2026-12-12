# Unit tests: change log

This file records every merged pull request that changes the unit tests or how they are built and run.
Add a new entry **at the top** each time such a PR is merged.


## Summary

| Version | Date | PR | Title | Tests run | Failures | Errors |
|---|---|---|---|---:|---:|---:|
| 1.0.0 | 23/03/2022 | – | Tests skipped in Maven (`maven.test.skip=true`) | 0 | – | – |

---

## [1.0.0] – 2022-03-23 – Starting point

Commit `77506e47` ("Add a POM for Maven support", Curtis Rueden) added `maven.test.skip=true` with the comment `TEMP: Until unit tests errors are all resolved.` From then on, Maven and CI built ImageJ without compiling or running any test.

