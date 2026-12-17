<!--
  Copyright Camunda Services GmbH and/or licensed to Camunda Services GmbH
  under one or more contributor license agreements. See the NOTICE file
  distributed with this work for additional information regarding copyright
  ownership. Camunda licenses this file to you under the Apache License,
  Version 2.0; you may not use this file except in compliance with the License.
  You may obtain a copy of the License at

  http://www.apache.org/licenses/LICENSE-2.0

  Unless required by applicable law or agreed to in writing, software
  distributed under the License is distributed on an "AS IS" BASIS,
  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
  See the License for the specific language governing permissions and
  limitations under the License.
-->

# Breaking Changes — Java 25 / Jakarta EE 11 / Spring Boot 4.2

This document records removed artifacts, API/package changes, and configuration changes introduced by the migration of Camunda Platform 7.24 to Java 25, Jakarta EE 11, and Spring Boot 4.2.

## Удалённые артефакты

- `org.camunda.spin:camunda-spin-dataformat-xml-dom` (javax) removed; use `org.camunda.spin:camunda-spin-dataformat-xml-dom-jakarta`. `camunda-spin-dataformat-all` now shades the Jakarta variant.
- javax REST artifacts `org.camunda.bpm:camunda-engine-rest-core` and `org.camunda.bpm:camunda-engine-rest` were removed; use `camunda-engine-rest-core-jakarta` and `camunda-engine-rest-jakarta`.
- javax CDI artifact `org.camunda.bpm:camunda-engine-cdi` was removed; use `camunda-engine-cdi-jakarta`.
- `org.camunda.bpm:camunda-engine-spring` (Spring 5/javax) and `camunda-engine-spring-6` (Spring 6) were removed; use `camunda-engine-spring-7` on Spring Framework 7.1 and Jakarta EE 11. Public packages `org.camunda.bpm.engine.spring.*` are unchanged.

## Изменения API/пакетов

- `org.camunda.bpm.application.impl.ServletProcessApplication` and `ServletProcessApplicationDeployer` now implement the Jakarta Servlet API (`jakarta.servlet.ServletContextListener` / `jakarta.servlet.ServletContainerInitializer`); `EjbProcessApplication` and `EjbProcessApplicationReference` use `jakarta.ejb.*`; engine JTA classes use `jakarta.transaction.*`.
- `JakartaServletProcessApplication`, `JakartaServletProcessApplicationDeployer`, `JakartaEjbProcessApplication`, `JakartaEjbProcessApplicationReference`, and `JakartaClassLoaderUtil` are deprecated aliases; use the non-prefixed types, which are now Jakarta-only.
- `ClassLoaderUtil.getServletContextClassloader` now accepts `jakarta.servlet.ServletContextEvent`. `SecurityManager`/`AccessController` handling was removed from `ClassLoaderUtil` and `JakartaClassLoaderUtil`; `JuelScriptEngine` always registers `lang:import`.
- Spin XML mappings and the external task client XML data format use Jakarta XML Bind (`jakarta.xml.bind.*`) annotations/API instead of `javax.xml.bind.*`.
- REST API resources and providers are canonical Jakarta sources (`jakarta.ws.rs.*`, `jakarta.servlet.*`); Jakarta REST 4.0, Jakarta Servlet 6.1, Jersey 4.0.3, and RESTEasy 7.0.7.Final. The `wildfly-compatibility` profile now uses the same RESTEasy 7.0.7.Final line.
- CDI integration is canonical Jakarta CDI 4.1 (`jakarta.enterprise.*`, `jakarta.inject.*`); `CdiResolver` returns `null` for the EL 6 removed `getFeatureDescriptors` delegate while still satisfying Camunda JUEL's abstract resolver contract.
- `camunda-engine-spring-7` is Jakarta-only: `SpringServletProcessApplication` and `SpringProcessApplicationElResolver` use `jakarta.servlet.ServletContext`, and the module depends on Spring Framework 7.1.0 / Jakarta EE 11.

## Конфигурация

- Build baseline raised to Java 25 (`version.java=25`, compiler `--release 25`).
- Maven wrapper updated to Maven 3.10.2.
- Plugin baseline: compiler 3.16.0, surefire/failsafe 3.6.1, enforcer 3.6.3, resources 3.5.0, jar/war 3.5.1, javadoc 3.12.0, shade 3.6.2, source 3.4.0.
- Dependency baseline: Spring Boot 4.2.0, Spring Framework 7.1.0, Jakarta EE 11.0.0, Jackson 2.21.8 (Camunda API/Spin/REST; Jackson 3.1.8 reserved for Boot), Hibernate 7.4.15.Final, HikariCP 7.1.0, SLF4J 2.0.20, Logback 1.6.6, JUnit 4.13.2, JUnit Jupiter 6.1.3, Mockito 5.24.0, AssertJ 3.27.7, Groovy 5.1.3, GraalJS 25.6.5.1, Jersey 4.0.3, RESTEasy 7.0.7.Final, Quarkus 4.0.2, WildFly 42.0.1.Final, Tomcat 11.0.27, Testcontainers 2.0.5, Selenium 4.51.0.
- `jakarta.xml.bind-api` 4.0.5 and `jakarta.activation-api` 2.1.4 are managed explicitly in `camunda-core-internal-dependencies` because `jakarta.jakartaee-bom:11.0.0` no longer manages the XML Bind API and pins Activation to 2.1.3.
- Surefire/Failsafe `runOrder` changed from the removed `hourly` value to `balanced` for Surefire 3.6.1.
- ArchUnit baseline raised to 1.5.1 to read Java 25 class files.
- GraalJS 25.6.5.1 publishes `org.graalvm.js:js` as a POM aggregator; depend on it with `<type>pom</type>` alongside `org.graalvm.js:js-scriptengine`.
- `camunda-engine` uses Jakarta EE 11 provided APIs (`jakarta.servlet-api`, `jakarta.ejb-api`, `jakarta.transaction-api`) and no longer depends on JBoss JavaEE 6 or Geronimo JTA specs; OSGi imports use `jakarta.*`.
- Testcontainers 2.0.5 module artifacts use the `testcontainers-` prefix (`testcontainers-mysql`, `testcontainers-postgresql`, `testcontainers-mssqlserver`).
- JAXB runtime 4.0.5, Jakarta XML Bind API 4.0.5, and Jakarta Activation 2.1.4 are managed centrally. Spin/Connect tests use Mockito 5.24.0 and WireMock 2.27.2; PowerMock was removed from Spin, along with the obsolete `DataFormatLoadingTest` that was already excluded on Java 9+.
- REST integration tests run with RESTEasy Undertow (RESTEasy 7 no longer publishes `resteasy-netty4`) and with the test JVM timezone fixed to UTC.
- CDI tests run on Weld 6.0.5.Final with Arquillian Weld Embedded 4.0.1.Final and `arquillian-junit-container` 1.10.2.Final on JDK 25.
- `camunda-engine-spring-7` enforces JDK 25+, uses Spring Framework BOM 7.1.0, Jakarta EE 11 BOM, and Hibernate ORM 7.4.15.Final for tests; all source files are committed Jakarta sources without Eclipse Transformer.
- `camunda-bpm-spring-boot-starter` is migrated to Spring Boot 4.2.0, Spring Framework 7.1.0, and Jakarta EE 11.0.0 and now depends on `camunda-engine-spring-7`. It adds the modular `spring-boot-jdbc` auto-configuration (without HikariCP) and declares `spring-boot-jackson2`, `spring-boot-hibernate`, and `spring-boot-health` as optional dependencies.
- Boot 4 modular auto-configuration means `CamundaBpmAutoConfiguration` orders after Hibernate by name (`@AutoConfigureAfter(name = "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration")`); the minimal starter works without Hibernate, Jersey, Security, Web/Servlet, or Actuator on the classpath.
- Actuator health indicators now use `org.springframework.boot.health.contributor.*` (`HealthIndicator`, `AbstractHealthIndicator`, `Health`, `Status`) instead of `org.springframework.boot.actuate.health.*`; the Boot 4 health endpoint JSON nests indicator details under `details`.
- Obsolete `distro-starter` profiles were removed from `spring-boot-starter/pom.xml` and `spring-boot-starter/starter-qa/pom.xml`; the starter enforces JDK 25+ and uses Maven Failsafe 3.6.1 from the parent plugin management.
- The REST starter uses Spring Boot 4's modular Jersey auto-configuration (`org.springframework.boot.jersey.autoconfigure.JerseyAutoConfiguration` and `JerseyApplicationPath`) with Jersey 4.0.3, Jakarta REST 4.0, and the Jackson 2.21.8 Jakarta REST provider instead of the removed `org.springframework.boot.autoconfigure.jersey.*` and `org.springframework.boot.autoconfigure.web.servlet.JerseyApplicationPath` classes; Boot Jackson 3 (3.1.8) and Camunda Jackson 2 (2.21.8) coexist in the same context.
- `spring-boot-starter-rest` tests migrated from the removed `org.springframework.boot.test.web.client.TestRestTemplate` to `RestClient`/`RestTemplate`; JSON contract assertions cover engine discovery, process start, and process definition responses, and multipart upload works through the Jersey 4 endpoint.
- Spring Boot 4 moved JDBC auto-configuration to `org.springframework.boot.jdbc.autoconfigure.*` (`DataSourceAutoConfiguration`, `DataSourceTransactionManagerAutoConfiguration`) and removed `SecurityProperties.BASIC_AUTH_ORDER`; the webapp starter compiles against Boot 4.2.0 / Spring Framework 7.1.0 / embedded Tomcat 11.0.27 without source changes and its tests use `Ordered.LOWEST_PRECEDENCE - 20` for the equivalent filter order.
- Boot 4 replaced the deprecated error property `server.error.include-message` with `spring.web.error.include-message`; webapp tests set the new property so CSRF/session error responses still include the message, and redirect assertions resolve relative `Location` headers produced by Spring 7/Tomcat 11.
- The security starter is migrated to Spring Boot 4.2.0 / Spring Security 7.2.0: `SecurityProperties` moved to `org.springframework.boot.security.autoconfigure.SecurityProperties`, and `SecurityProperties.DEFAULT_FILTER_ORDER` was replaced by `org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterProperties.DEFAULT_FILTER_ORDER`.
- Boot 4's OAuth2 `ClientsConfiguredCondition` is package-private; Camunda now uses the public `@ConditionalOnOAuth2ClientRegistrationProperties` annotation for the OAuth2 auto-configuration and implements the inverse check in `ClientsNotConfiguredCondition` with the same `spring.security.oauth2.client.registration` binding logic.
- Security starter tests use Spring Test's `@MockitoBean` instead of the removed `@MockBean`, import `AutoConfigureMockMvc` from `org.springframework.boot.webmvc.test.autoconfigure` (`spring-boot-webmvc-test` test dependency), and expect Spring Security 7's relative `Location: /oauth2/authorization/<registrationId>` redirect.
- `camunda-bpm-spring-boot-starter-test` now declares JUnit 4 explicitly for its public helper classes (`AbstractProcessEngineRuleTest`, `ProcessEngineRuleRunner`) alongside the JUnit Jupiter 6.1.3 / Vintage 6.1.3 engines from Boot 4; the external task client starter tests use `@MockitoBean` instead of removed `@MockBean`.
- The Boot QA modules use Boot 4 modular dependencies: `integration-test-liquibase` requires `spring-boot-starter-liquibase` for Liquibase auto-configuration, and `integration-test-request-scope` declares GraalJS `org.graalvm.js:js` with `<type>pom</type>`. The legacy Selenium/Chromedriver `integration-test-webapp/runtime` profile was removed and replaced with a Boot 4/JUnit Jupiter `WebappRuntimeIT` smoke test that starts the invoice example on Tomcat 11 and verifies `/camunda/app/admin/`, `/camunda/app/cockpit/`, and `/engine-rest/engine/`.
- `distro/run` is migrated to Boot 4.2.0 and Java 25: `CamundaBpmRunRestConfiguration` uses `org.springframework.boot.jersey.autoconfigure.JerseyApplicationPath`, Nimbus JOSE JWT is aligned to 10.9.1 for Spring Security 7.2, GraalJS `js` uses `<type>pom</type>`, and an unset `camunda.deploymentDir` no longer throws on Windows. Its tests use Boot 4's `org.springframework.boot.resttestclient.TestRestTemplate` with `@AutoConfigureTestRestTemplate`; the packaged distribution starts on Tomcat 11 and serves `[{"name":"default"}]` at `/engine-rest/engine/` and the admin webapp on `/camunda/app/admin/`.
- `org.camunda.bpm.webapp:camunda-webapp` (`webapps/assembly`) was removed; `org.camunda.bpm.webapp:camunda-webapp-jakarta` is the canonical Jakarta webapp WAR with committed Jakarta sources and resources under `webapps/assembly-jakarta/src` (no Eclipse Transformer, copy/build-helper executions, or JBoss JavaEE/JAX-RS spec 1.x dependencies). It uses `camunda-engine-rest-core-jakarta`, Jakarta EE 11 APIs, Jackson 2.21.8, RESTEasy 7.0.7.Final in its `develop` profile, and Jetty 11 / Jersey 4.0.3 on the test/dev toolchain.
- `engine-rest-openapi` now uses `openapi-generator-maven-plugin` 7.13.0 with `useJakartaEe=true` and the `okhttp-gson` library, generating `jakarta.annotation.*` client code with okhttp 4.12.0, Gson 2.10.1, gson-fire 1.9.0, and `jackson-databind-nullable` 0.2.6; the obsolete `javax.annotation:jsr250-api`, `io.swagger:swagger-annotations` 1.5.22, and `jsr305` test dependencies were removed, and the openapi client tests run against WireMock 3.13.2 on Jetty 12 (`org.wiremock:wiremock-jetty12`).
- `org.camunda.bpm.javaee:camunda-ejb-client` was removed; `org.camunda.bpm.javaee:camunda-ejb-client-jakarta` is now the canonical Jakarta EJB client with committed sources/resources and Jakarta EE 11 descriptors (EJB 4.0 `ejb-jar.xml`, Servlet 6.0 `web-fragment.xml`, CDI 4.0 `beans.xml`). `camunda-ejb-service` uses `jakarta.annotation.*`, `jakarta.ejb.*`, and `jakarta.resource.*` APIs instead of the old GlassFish embedded Java EE 6 dependency. `camunda-jobexecutor-ra` uses `jakarta.resource.*` JCA APIs, and `camunda-jobexecutor-rar`'s `ra.xml` uses the Jakarta Connectors 2.1 namespace/version. `javax.transaction.xa.XAResource` remains from the JDK `java.transaction.xa` module because Jakarta Transactions does not relocate that Java SE package.
- WildFly distributions are upgraded to WildFly 42.0.1.Final / Jakarta EE 11: `distro/wildfly` uses the WildFly ZIP distribution, WildFly 42 subsystem/model descriptors and standalone configurations, `camunda-engine-spring-7`, and WildFly module descriptors for the modular GraalJS 25 artifacts; `distro/wildfly26` was removed. `distro/jboss` uses `camunda-webapp-jakarta` and Jakarta Servlet 6.0 descriptors. `distro/tomcat` uses Tomcat 11.0.27, RESTEasy 7.0.7.Final, Tomcat 11 server configuration, and the modular GraalJS 25 runtime jars. QA WildFly and Tomcat runtime configurations were updated to WildFly 42 / Tomcat 11 (and Weld 6); `qa/wildfly26-runtime`, `qa/tomcat9-runtime`, and their QA profiles were removed.
- The Quarkus extension is migrated to Quarkus 4.0.2 / JDK 25: `CamundaEngineRecorder` now receives `RuntimeValue<CamundaEngineConfig>` through constructor injection (replacing RUN_TIME config build-step parameters), the runtime declares `jakarta.el:jakarta.el-api` 6.0.1 and uses `AgroalDataSourceUtil`, and tests use `io.quarkus.test.QuarkusExtensionTest` instead of the removed `QuarkusUnitTest`. Quarkus test archives exclude CDI Full `@Specializes` classes because ArC rejects them, and add the shaded `camunda-juel` jar as an application archive/library to avoid the workspace `target/classes` verify error. The obsolete `jdk17-and-onwards` and `quarkus-tests` profiles and the Maven compiler plugin 3.8.1 override were removed, so Quarkus tests run by default.
