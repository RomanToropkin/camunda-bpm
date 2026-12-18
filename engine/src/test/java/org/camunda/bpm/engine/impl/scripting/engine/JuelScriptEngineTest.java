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
package org.camunda.bpm.engine.impl.scripting.engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import javax.script.ScriptContext;
import javax.script.ScriptEngine;
import javax.script.SimpleScriptContext;

import org.junit.Test;

public class JuelScriptEngineTest {

  @Test
  public void shouldRegisterAndUseLangImportWithoutSecurityManager() throws Exception {
    ScriptEngine engine = new JuelScriptEngine();
    ScriptContext context = new SimpleScriptContext();

    engine.eval("${1}", context);

    Object importMethod = context.getAttribute("lang:import", ScriptContext.ENGINE_SCOPE);
    assertNotNull("lang:import must be registered", importMethod);
    assertEquals(Method.class, importMethod.getClass());

    ((Method) importMethod).invoke(null, context, "math", Math.class);

    Object result = engine.eval("${math:max(2, 5)}", context);
    assertEquals(5.0, ((Number) result).doubleValue(), 0.0);
  }

  @Test
  public void shouldNotUseRemovedSecurityManagerApi() throws IOException {
    String classFile;
    try (InputStream input = JuelScriptEngine.class.getClassLoader()
        .getResourceAsStream("org/camunda/bpm/engine/impl/scripting/engine/JuelScriptEngine.class")) {
      assertNotNull("Missing JuelScriptEngine class file", input);
      classFile = new String(input.readAllBytes(), StandardCharsets.ISO_8859_1);
    }

    assertFalse("JuelScriptEngine must not use System.getSecurityManager", classFile.contains("getSecurityManager"));
    assertFalse("JuelScriptEngine must not reference SecurityManager", classFile.contains("SecurityManager"));
  }
}
