/*
 * Copyright Camunda Services GmbH and/or licensed to Camunda Services GmbH
 * under one or more contributor license agreements. See the NOTICE file
 * distributed with this work for additional information regarding copyright
 * ownership. Camunda licenses this file to you under the Apache License,
 * Version 2.0; you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.camunda.bpm.springboot.project.qa.simple;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

public class OptionalDependenciesAbsentIT {

  @Test
  public void shouldNotHaveOptionalStarterDependenciesOnClasspath() {
    assertClassNotPresent("org.springframework.boot.health.contributor.HealthIndicator");
    assertClassNotPresent("org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration");
    assertClassNotPresent("org.springframework.boot.jersey.autoconfigure.JerseyAutoConfiguration");
    assertClassNotPresent("org.springframework.boot.security.autoconfigure.SecurityProperties");
    assertClassNotPresent("org.springframework.web.servlet.DispatcherServlet");
    assertClassNotPresent("jakarta.servlet.ServletContext");
    assertClassNotPresent("org.glassfish.jersey.server.ResourceConfig");
    assertClassNotPresent("org.springframework.security.authentication.AuthenticationManager");
    assertClassNotPresent("com.zaxxer.hikari.HikariDataSource");
  }

  private static void assertClassNotPresent(String className) {
    assertThatThrownBy(() -> Class.forName(className))
      .as("optional dependency class %s", className)
      .isInstanceOf(ClassNotFoundException.class);
  }
}
