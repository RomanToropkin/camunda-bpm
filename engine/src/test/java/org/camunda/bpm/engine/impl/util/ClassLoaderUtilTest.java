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
package org.camunda.bpm.engine.impl.util;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;

import org.junit.Test;

public class ClassLoaderUtilTest {

  @Test
  public void shouldGetAndSetContextClassLoader() {
    ClassLoader original = Thread.currentThread().getContextClassLoader();
    ClassLoader replacement = new ClassLoader(original) {};

    try {
      ClassLoaderUtil.setContextClassloader(replacement);
      assertSame(replacement, ClassLoaderUtil.getContextClassloader());
    } finally {
      ClassLoaderUtil.setContextClassloader(original);
    }
  }

  @Test
  public void shouldGetClassLoaderOfClass() {
    assertSame(ClassLoaderUtilTest.class.getClassLoader(), ClassLoaderUtil.getClassloader(ClassLoaderUtilTest.class));
    assertNull(ClassLoaderUtil.getClassloader(String.class));
  }

  @Test
  public void shouldGetServletContextClassLoader() {
    ClassLoader contextClassLoader = new ClassLoader(getClass().getClassLoader()) {};
    ServletContext servletContext = (ServletContext) Proxy.newProxyInstance(
        getClass().getClassLoader(),
        new Class<?>[] { ServletContext.class },
        (proxy, method, args) -> "getClassLoader".equals(method.getName()) ? contextClassLoader : null);
    ServletContextEvent event = new ServletContextEvent(servletContext);

    assertSame(contextClassLoader, ClassLoaderUtil.getServletContextClassloader(event));
    assertSame(contextClassLoader, JakartaClassLoaderUtil.getServletContextClassloader(event));
  }

  @Test
  public void shouldNotUseRemovedSecurityManagerApi() throws IOException {
    assertNoSecurityManagerReferences(ClassLoaderUtil.class);
    assertNoSecurityManagerReferences(JakartaClassLoaderUtil.class);
    assertNotNull(JakartaClassLoaderUtil.class.getAnnotation(Deprecated.class));
  }

  private void assertNoSecurityManagerReferences(Class<?> type) throws IOException {
    String classFile;
    try (InputStream input = type.getClassLoader().getResourceAsStream(type.getName().replace('.', '/') + ".class")) {
      assertNotNull("Missing class file for " + type.getName(), input);
      classFile = new String(input.readAllBytes(), StandardCharsets.ISO_8859_1);
    }

    assertFalse(type.getName() + " must not use System.getSecurityManager", classFile.contains("getSecurityManager"));
    assertFalse(type.getName() + " must not use AccessController", classFile.contains("AccessController"));
    assertFalse(type.getName() + " must not use PrivilegedAction", classFile.contains("PrivilegedAction"));
  }
}
