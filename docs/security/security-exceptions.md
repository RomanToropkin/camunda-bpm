# Security Exceptions and Accepted Risks

This document records security findings that are knowingly accepted instead of remediated in code or dependencies.

## EXC-2026-001: AngularJS 1.x in webapps/frontend

- **Status:** Accepted
- **Owner:** Camunda Platform maintenance team
- **Review date:** 2027-06-18
- **Scan date:** 2026-12-18 (refreshed 2026-12-23)
- **Affected component:** `angular@1.8.2`, `angular-animate@1.8.2`, `angular-cookies@1.8.2`, `angular-loader@1.8.3`, `angular-mocks@1.8.3`, `angular-resource@1.8.2`, `angular-route@1.8.2`, `angular-sanitize@1.8.2`, `angular-touch@1.8.2` (`webapps/frontend/package.json`, `webapps/frontend/package-lock.json`)
- **Findings:**
  - `CVE-2022-25844`, `CVE-2023-26116`, `CVE-2023-26117`, `CVE-2023-26118` (Moderate)
  - `CVE-2024-21490` (High)
  - `CVE-2024-8372`, `CVE-2024-8373` (Moderate)
  - `CVE-2026-11998`, `CVE-2026-155758`, `CVE-2026-155759` (High)
  - `CVE-2025-2336`, `CVE-2025-4690` (Moderate, `angular-sanitize`)
  - `GHSA-4w4v-5hc9-xrr2-angular`, `GHSA-7x27-g8rg-x87w-angular` (High)

### Decision

AngularJS 1.x is not upgraded as part of this remediation. AngularJS is end-of-life and there is no publicly available patched release. The HeroDevs/XLTS Never-Ending Support build is a commercial, proprietary fork; the standard subscription permits internal use only and requires a separate distribution agreement for redistribution in the public Camunda Community Edition. Upgrading the other AngularJS companion packages without AngularJS itself does not remove these findings.

### Compensating measures

- Camunda web applications remain protected by the existing authentication and authorization model.
- The existing web security header filter, including Content Security Policy, remains enabled.
- Deployment of process applications and web resources is restricted to trusted administrators.
- The exception and the underlying advisories are reviewed at the review date, or earlier if a public AngularJS patch becomes available or the distribution/licensing situation changes.

## EXC-2026-002: BPMN shell task command execution

- **Status:** Accepted (by design)
- **Owner:** Camunda Platform maintenance team
- **Review date:** 2027-06-18
- **Scan date:** 2026-12-18
- **Affected component:** `engine/src/main/java/org/camunda/bpm/engine/impl/bpmn/behavior/ShellActivityBehavior.java`
- **Finding:** `java.lang.security.audit.command-injection-process-builder.command-injection-process-builder` (High)

### Decision

`ShellActivityBehavior` intentionally executes the command and arguments configured in a BPMN process model. The finding is suppressed inline because removing the behavior would break the documented BPMN shell task feature and its public behavior.

### Compensating measures

- Access to deploy BPMN models and process applications must be restricted to trusted users.
- Operators are responsible for reviewing process models before deployment, as with script tasks and other executable BPMN constructs.
- The finding is suppressed only at the specific `ProcessBuilder` construction line.

## EXC-2026-003: Bootstrap 3.4.1 in webapps/frontend

- **Status:** Accepted
- **Owner:** Camunda Platform maintenance team
- **Review date:** 2027-06-18
- **Scan date:** 2026-12-23
- **Affected component:** `bootstrap@3.4.1` (`webapps/frontend/package.json`, `webapps/frontend/package-lock.json`)
- **Findings:**
  - `CVE-2024-6484` (Moderate)
  - `CVE-2024-6485` (Moderate)
  - `CVE-2025-1647` (Moderate)

### Decision

Bootstrap 3.4.1 is the last public open-source 3.x release on the npm registry. There is no fixed public 3.x release containing the patches for these advisories. The Bootstrap 3.x fixes are distributed only through the commercial HeroDevs/XLTS support channel, which is subject to the same proprietary licensing and redistribution restrictions as the AngularJS XLTS build rejected in EXC-2026-001. Upgrading to Bootstrap 5 is not a drop-in replacement for the legacy AngularJS/Less-based webapp and is out of scope for this security remediation round.

### Compensating measures

- The existing web security header filter, including Content Security Policy and XSS protection headers, remains enabled.
- Deployment of process applications and web resources is restricted to trusted administrators.
- The exception is reviewed at the review date, or earlier if a public Bootstrap 3.x patch becomes available or the licensing situation changes.

## EXC-2026-004: Legacy QA migration fixtures

- **Status:** Accepted (intentional historical test fixtures)
- **Owner:** Camunda Platform maintenance team
- **Review date:** 2027-06-18
- **Scan date:** 2026-12-23
- **Affected components:**
  - `qa/test-db-instance-migration/test-fixture-*`
  - `qa/test-db-instance-migration/test-migration` (OpenJPA test dependency brings `commons-lang:2.6`)
  - `qa/test-db-util`
  - `qa/test-db-rolling-update/*` (`create-old-engine`, `rolling-update-util`, `test-old-engine`)
  - `qa/test-old-engine`
- **Representative findings:** historical Spring Framework (`3.1.2.RELEASE`, `3.2.18.RELEASE`, `5.2.x`, `5.3.x`, `6.2.4`), Jackson (`2.6.3` through `2.15.2`), MyBatis (`3.2.8`, `3.4.4`, `3.5.3`), Jetty `11.0.14`, JUnit `4.12`, and `commons-lang:2.6` dependencies declared by these fixtures.

### Decision

These modules intentionally pin older Camunda Platform and third-party dependencies so that instance-migration and rolling-update tests can build databases, deploy processes, and exercise upgrade paths from historical Camunda releases. They are not shipped in any distribution and are not production runtime dependencies. Updating their pinned historical dependencies would invalidate the migration scenarios and is excluded from this remediation round; shared properties used by current runtime modules were updated separately.

### Compensating measures

- The modules are test-only QA sources and are excluded from release artifacts.
- Migration QA jobs run only in isolated CI environments against ephemeral databases.
- Findings are re-evaluated when a historical fixture version is retired.

## EXC-2026-005: Residual WildFly application-server dependencies

- **Status:** Accepted (no fixed stable upstream release; provided scope)
- **Owner:** Camunda Platform maintenance team
- **Review date:** 2027-06-18
- **Scan date:** 2026-12-23
- **Affected component:** `distro/wildfly/subsystem/pom.xml` (transitive dependencies of WildFly `42.0.1.Final` / WildFly Core `34.0.1.Final`)
- **Remaining findings:**
  - `org.wildfly.core:wildfly-controller:34.0.1.Final` ? `CVE-2026-151763`
  - `io.undertow:undertow-core:2.4.4.Final` ? `CVE-2026-114370`
  - `org.jboss:jboss-vfs:3.3.2.Final` ? `CVE-2026-147584`
  - `org.jgroups:jgroups:5.5.8.Final` ? `CVE-2026-152760`

### Decision

These artifacts are declared with `provided` scope and are supplied by the WildFly application server at runtime; they are not bundled into Camunda artifacts. At the scan date, the versions above (or the latest stable upstream versions available in Maven Central) are still flagged by the scanner. No fixed stable upstream release is available for Undertow, JGroups, or JBoss VFS; the WildFly Core controller fix is only available in a WildFly Core beta line, which is not adopted for a production distribution. The remaining actionable dependencies in this module were updated (`wildfly-deployment-repository` to `34.0.1.Final`, Hibernate Validator to `9.2.0.Final`, Commons Lang/Codec, HttpClient, Plexus Utils and `commons-lang3`).

### Compensating measures

- WildFly deployments should be upgraded to a WildFly release containing the upstream fixes as soon as a fixed stable release is published.
- The subsystem remains a `provided`-scope integration layer; deployment and server configuration are restricted to trusted administrators.
- This exception is reviewed at the review date, or earlier when a fixed WildFly/Core stable release becomes available.

## EXC-2026-006: Dev-only npm build tooling transitive advisories

- **Status:** Accepted (build-time only, no shipped runtime code)
- **Owner:** Camunda Platform maintenance team
- **Review date:** 2027-06-18
- **Scan date:** 2026-12-23
- **Affected component:** `webapps/frontend` build tooling in `devDependencies`
- **Remaining npm audit findings:**
  - `html-loader@5.1.0` ? `parse5@7.1.2` (`GHSA-wp8c-jm64-5g84`, High)
  - `html-webpack-plugin@5.6.8` ? `pretty-error` / `renderkid` ? `css-select` / `css-what` / `domutils` / `htmlparser2` (`GHSA-42h4-gpjh-8xhf` and related advisories, High/Moderate)
  - `karma-webpack@5.0.1` ? `minimatch@9.0.9` (`GHSA-g3hv-75wg-m249`, `GHSA-c859-jr93-m5j4`, Moderate)

### Decision

These packages run only during local/CI frontend builds and are not included in the shipped webapp bundle. The available fixed versions (`parse5@8.1.1`, `css-select@7.0.0`, `css-what@8.1.0`, `domutils@4.1.2`, `htmlparser2@11+`, `minimatch@11+`) are ESM-only and/or require Node.js >= 20.19, while this project's Maven frontend toolchain pins Node.js 20.14.0 and the current CJS loader chain requires readable CJS modules. Forcing those versions breaks the production build on the supported toolchain. The direct frontend dependencies flagged by the dependency scan (`dompurify`, `fast-xml-parser`, `moment`, `superagent`, `@babel/core`, and related Babel packages) were updated to fixed versions and the production frontend build passes.

### Compensating measures

- Only trusted repository code and lockfiles are built in CI; pull requests are reviewed before building.
- The frontend production build is executed in CI with the pinned toolchain, and these advisories are re-evaluated when the Node.js baseline and webpack loader chain are upgraded.
