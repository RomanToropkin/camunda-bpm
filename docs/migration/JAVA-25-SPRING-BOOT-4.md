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

# Миграция Camunda Platform 7.24 на Java 25, Jakarta EE 11 и Spring Boot 4.2

Этот репозиторий был мигрирован в виде единой линии, поддерживающей только Jakarta, на следующий базовый уровень:

| Компонент | Целевая версия |
|---|---|
| Java | 25 (`--release 25`) |
| Maven | 3.10.2 (Maven Wrapper обновлён) |
| Spring Framework | 7.1.0 |
| Spring Boot | 4.2.0 |
| Jakarta EE | 11.0.0 |
| Jackson (Camunda API, Spin, REST) | 2.21.8 |
| Jackson (Spring Boot 4) | 3.1.8 через `tools.jackson.*` |
| Hibernate ORM | 7.4.15.Final |
| Apache Tomcat | 11.0.27 |
| WildFly | 42.0.1.Final |
| Quarkus | 4.0.2 |
| Jersey / RESTEasy | 4.0.3 / 7.0.7.Final |
| Groovy / GraalJS | 5.1.3 / 25.6.5.1 |
| Testcontainers / Selenium | 2.0.5 / 4.51.0 |

Схема базы данных остаётся совместимой с Camunda Platform 7.24: в ходе этой миграции DDL не изменялся, а фикстуры обновления/миграции проверяют существующие базы данных версий с 7.2 по 7.24. Пути публичного REST API и контракты Spin JSON не изменились.

Полный список удалённых артефактов, изменений API и изменений сборки/конфигурации см. в [BREAKING_CHANGES.md](BREAKING_CHANGES.md).

## Требования к сборке

- Собирайте и запускайте на **JDK 25**. `version.java=25` и компилятор `--release 25` заданы в родительской сборке.
- Используйте Maven Wrapper (Maven **3.10.2**) из корня репозитория.
- `.mvn/jvm.config` добавляет `--add-opens=java.base/java.util=ALL-UNNAMED`, `--add-opens=java.base/java.lang=ALL-UNNAMED` и `-Duser.timezone=UTC`, чтобы исторические QA-фикстуры и зависящие от часового пояса тесты детерминированно работали на JDK 25.
- Исторические фикстуры миграции в `qa/test-db-instance-migration` и модули old-engine для rolling-update сохраняют закреплённые устаревшие версии движка. Их классы фикстур компилируются явно с Java 11 и представляют собой изолированные исключения из правила release 25.

## Изменения артефактов и координат

| Удалённая / старая координата | Замена |
|---|---|
| `org.camunda.bpm:camunda-engine-spring` (Spring 5/javax) | `org.camunda.bpm:camunda-engine-spring-7` |
| `org.camunda.bpm:camunda-engine-spring-6` | `org.camunda.bpm:camunda-engine-spring-7` |
| `org.camunda.bpm:camunda-engine-cdi` | `org.camunda.bpm:camunda-engine-cdi-jakarta` |
| `org.camunda.bpm:camunda-engine-rest-core` | `org.camunda.bpm:camunda-engine-rest-core-jakarta` |
| `org.camunda.bpm:camunda-engine-rest` | `org.camunda.bpm:camunda-engine-rest-jakarta` |
| `org.camunda.bpm.javaee:camunda-ejb-client` | `org.camunda.bpm.javaee:camunda-ejb-client-jakarta` |
| `org.camunda.bpm.webapp:camunda-webapp` | `org.camunda.bpm.webapp:camunda-webapp-jakarta` |
| `org.camunda.spin:camunda-spin-dataformat-xml-dom` | `org.camunda.spin:camunda-spin-dataformat-xml-dom-jakarta` |
| `org.camunda.bpm.example:camunda-example-invoice` | `org.camunda.bpm.example:camunda-example-invoice-jakarta` |

`camunda-only-bom` публикует координаты Jakarta/Spring 7 вместо артефактов javax и Spring 5/6. Устаревшие javax-модули, `distro/wildfly26`, конфигурация Tomcat 9 в `distro/tomcat` и инфраструктура сборки Eclipse Transformer удалены.

## Изменения API Jakarta EE 11

- Замените импорты `javax.servlet.*`, `javax.ejb.*`, `javax.transaction.*`, `javax.persistence.*`, `javax.ws.rs.*`, `javax.annotation.*`, `javax.inject.*` и `javax.enterprise.*` на их эквиваленты `jakarta.*`.
- `ServletProcessApplication`, `ServletProcessApplicationDeployer`, `EjbProcessApplication` и связанные типы движка теперь напрямую используют Jakarta API. Классы с префиксом `Jakarta*` остаются устаревшими псевдонимами.
- `ClassLoaderUtil.getServletContextClassloader` принимает `jakarta.servlet.ServletContextEvent`. Обработка `SecurityManager`/`AccessController` удалена.
- XML-маппинги Spin и формат XML-данных внешнего клиента задач используют Jakarta XML Bind (`jakarta.xml.bind.*`), Jakarta XML Bind 4.0.5 и Jakarta Activation 2.1.4.
- REST-провайдеры и ресурсы — канонические Jakarta-исходники, использующие Jakarta REST 4.0 / Jakarta Servlet 6.1. REST-профиль `wildfly-compatibility` использует RESTEasy 7.0.7.Final.
- Интеграция CDI использует Jakarta CDI 4.1 и Weld 6.0.5.Final в тестах. `CdiResolver` возвращает `null` для удалённого в Jakarta EL 6 делегатного метода `getFeatureDescriptors`, а `BeanManagerLookup` предпочитает webapp-scoped BeanManager, предоставленный CDI-расширением, перед откатом к JNDI.
- EJB-клиент использует дескрипторы Jakarta EE 11 (EJB 4.0, Servlet 6.0, CDI 4.0), а `camunda-jobexecutor-ra` использует Jakarta Connectors 2.1. `javax.transaction.xa.XAResource` остаётся типом JDK `java.transaction.xa`, поскольку Jakarta Transactions не переносит этот пакет Java SE.

## Jackson 2 и Jackson 3

API Camunda Platform, Spin и REST API продолжают использовать **Jackson 2.21.8** (`com.fasterxml.jackson.*`) для сохранения JSON-контрактов и аннотаций. Spring Boot 4.2 использует **Jackson 3.1.8** (`tools.jackson.*`) и управляет поддержкой Jackson 2 через модульную зависимость `spring-boot-jackson2`.

- При использовании `camunda-bpm-spring-boot-starter` сохраняйте зависимости форматов данных Jackson 2 (например, `camunda-spin-dataformat-json-jackson`) и не заменяйте `ObjectMapper` Jackson 2 в Camunda на маппер Jackson 3.
- Приложениям Boot 4, которым нужна авто-конфигурация Jackson 2, следует объявлять `spring-boot-jackson2` (starter объявляет её как опциональную там, где это необходимо).
- `camunda-bpm-spring-boot-starter-rest` использует `org.springframework.boot.jersey.autoconfigure.JerseyAutoConfiguration` и `JerseyApplicationPath` из Boot 4 с Jersey 4.0.3 и Jakarta REST-провайдером Jackson 2. Бины Jackson 2 и Jackson 3 могут сосуществовать в одном контексте приложения.

## Изменения Spring Boot 4.2

Spring Boot 4 разделяет авто-конфигурацию на модули. Эта миграция использует модульные зависимости вместо удалённых монолитных классов:

- Авто-конфигурация JDBC перенесена в `spring-boot-jdbc` (`org.springframework.boot.jdbc.autoconfigure.*`). Основной starter зависит от `spring-boot-jdbc`, а не от `spring-boot-starter-jdbc`, чтобы не навязывать HikariCP.
- `spring-boot-hibernate`, `spring-boot-health`, `spring-boot-jackson2`, `spring-boot-jersey`, `spring-boot-webmvc-test`, `spring-boot-restclient` и `spring-boot-resttestclient` используются там, где это требуется.
- Упорядочивание Hibernate использует `@AutoConfigureAfter(name = "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration")`, чтобы starter компилировался без опционального Hibernate в classpath.
- Индикаторы состояния используют `org.springframework.boot.health.contributor.*`; health JSON вкладывает детали индикаторов в `details`.
- Авто-конфигурация безопасности использует `org.springframework.boot.security.autoconfigure.*`; `SecurityProperties.DEFAULT_FILTER_ORDER` заменён на `SecurityFilterProperties.DEFAULT_FILTER_ORDER`, а условие OAuth2-клиента использует `@ConditionalOnOAuth2ClientRegistrationProperties`.
- `@MockBean` заменён на `@MockitoBean` из Spring Test; использования удалённого `TestRestTemplate` переведены на `RestClient`/`RestTemplate` (или `org.springframework.boot.resttestclient.TestRestTemplate` из Boot 4 с `@AutoConfigureTestRestTemplate`, где применимо).
- `server.error.include-message` перенесено в `spring.web.error.include-message`. Редиректы Spring Security 7 используют относительные заголовки `Location` для OAuth2-авторизации и корневого редиректа webapp.
- `distro/run` использует Nimbus JOSE JWT 10.9.1 для совместимости со Spring Security 7.2 и рассматривает неустановленный `camunda.deploymentDir` как допустимое значение по умолчанию в Windows.

## Обновление зависимостей приложений

1. Переведите сборку на JDK 25 и Maven 3.10.2 (или более новый совместимый инструментарий 3.10.x).
2. Замените координаты javax и старых версий Spring согласно таблице артефактов выше; удалите зависимости от модулей, которые больше не существуют.
3. Обновите импорты на `jakarta.*`; не полагайтесь на вывод Eclipse Transformer.
4. Используйте BOM Spring Framework 7.1.0 / Spring Boot 4.2.0 и модульные зависимости Boot 4, необходимые вашему приложению.
5. Оставляйте Camunda/Spin/REST на Jackson 2.21.8 и переводите JSON-код, управляемый Boot, на Jackson 3.1.8 только там, где это уместно.
6. Повторно проверьте REST-клиенты, сериализаторы Spin, авто-конфигурацию Spring Boot и все дескрипторы контейнеров (Servlet 6.0+, серверы Jakarta EE 11, такие как WildFly 42 или Tomcat 11).

## Изменения тестирования и QA

- Запускайте QA-интеграционные тесты с профилями Jakarta/Tomcat 11, например:
  - `./mvnw -f qa/pom.xml -Ptomcat,engine-integration-jakarta,h2 clean verify`
  - `./mvnw -f qa/pom.xml -Ptomcat,h2,webapps-integration clean verify`
- Задачи миграции базы данных запускаются с `-Pinstance-migration,<database>`; исторические фикстуры проверяются на H2 и PostgreSQL. Профили Testcontainers доступны через `-Ptestcontainers` и профили настроек в `settings/maven/nexus-settings.xml`.
- Selenium-тесты используют Selenium 4.51 с Selenium Manager; профили загрузки Chromedriver удалены.
- Текущие модули используют WireMock 3.13.2; в `qa/test-old-engine` сохраняется историческая фиксация WireMock 2.27.2.
- `qa/performance-tests-engine` использует Jackson 2 и HikariCP вместо Jackson 1 и Tomcat JDBC 7; модуль `qa/large-data-tests` по-прежнему доступен для проверки больших объёмов данных.
- `distro/tomcat`, `distro/wildfly` и `distro/jboss` ориентированы на Tomcat 11 / WildFly 42 / дескрипторы Jakarta EE 11. Модули и QA-профили WildFly 26 и Tomcat 9 удалены.
- Базы данных H2 в QA используют `WRITE_DELAY=0`, чтобы коммиты очистки при purge сохранялись при остановке управляемых экземпляров Tomcat; QA-контексты Tomcat отключают сканирование TLD/classpath для детерминированного и более быстрого выполнения тестов.
- QA-runtime серверов Tomcat и WildFly отключают очистку истории (`historyCleanupEnabled=false`), чтобы фоновая вечно живущая задача очистки не мешала точным проверкам количества задач; в production-дистрибутивах очистка истории остаётся включённой.

## Связанная документация

- [Несовместимые изменения](BREAKING_CHANGES.md)
- [Руководство по тестированию](../../TESTING.md)
- [README проекта](../../README.md)
