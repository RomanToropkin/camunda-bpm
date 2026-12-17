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
package org.camunda.bpm.spring.boot.starter.rest;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import java.io.ByteArrayInputStream;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import my.own.custom.spring.boot.project.SampleCamundaRestApplication;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.camunda.bpm.engine.runtime.VariableInstance;
import org.camunda.bpm.spring.boot.starter.property.CamundaBpmProperties;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.json.JsonMapper;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = SampleCamundaRestApplication.class, webEnvironment = RANDOM_PORT)
public class SampleCamundaRestApplicationIT {

  @LocalServerPort
  private int port;

  @Autowired
  private RuntimeService runtimeService;

  @Autowired
  private CamundaBpmProperties camundaBpmProperties;

  @Autowired
  private ObjectMapper jackson2ObjectMapper;

  @Autowired
  private JsonMapper jackson3JsonMapper;

  private RestClient restClient() {
    return RestClient.create("http://localhost:" + port);
  }

  @Test
  public void restApiIsAvailable() {
    ResponseEntity<String> entity = restClient().get().uri("/engine-rest/engine/").retrieve().toEntity(String.class);
    assertEquals(HttpStatus.OK, entity.getStatusCode());
    assertEquals("[{\"name\":\"testEngine\"}]", entity.getBody());
  }

  @Test
  public void startProcessInstanceByCustomResource() {
    ResponseEntity<String> entity = restClient().post().uri("/engine-rest/process/start").retrieve().toEntity(String.class);
    assertEquals(HttpStatus.OK, entity.getStatusCode());
    assertNotNull(entity.getBody());

    String id = JsonPath.read(entity.getBody(), "$.id");
    String definitionId = JsonPath.read(entity.getBody(), "$.definitionId");
    String definitionKey = JsonPath.read(entity.getBody(), "$.definitionKey");
    assertNotNull(id);
    assertNotNull(definitionId);
    assertEquals("TestProcess", definitionKey);
    assertFalse((Boolean) JsonPath.read(entity.getBody(), "$.ended"));
    assertFalse((Boolean) JsonPath.read(entity.getBody(), "$.suspended"));

    // find the process instance
    final ProcessInstance processInstance = runtimeService.createProcessInstanceQuery().processInstanceId(id).singleResult();
    assertEquals(processInstance.getProcessInstanceId(), id);
  }

  @Test
  public void processDefinitionJsonContract() {
    String body = restClient().get()
      .uri("/engine-rest/engine/{enginename}/process-definition/key/TestProcess/", camundaBpmProperties.getProcessEngineName())
      .retrieve()
      .body(String.class);

    assertNotNull(JsonPath.read(body, "$.id"));
    assertEquals("TestProcess", JsonPath.read(body, "$.key"));
    assertEquals("TestProcess", JsonPath.read(body, "$.name"));
    assertEquals(Integer.valueOf(1), JsonPath.read(body, "$.version"));
    assertTrue(((String) JsonPath.read(body, "$.resource")).endsWith("test.bpmn"));
    assertNotNull(JsonPath.read(body, "$.deploymentId"));
    assertEquals(Integer.valueOf(5), JsonPath.read(body, "$.historyTimeToLive"));
    assertEquals(Boolean.FALSE, JsonPath.read(body, "$.suspended"));
  }

  @Test
  public void bootJackson3AndCamundaJackson2Coexist() {
    assertNotNull(jackson2ObjectMapper);
    assertNotNull(jackson3JsonMapper);
    assertEquals(2, jackson2ObjectMapper.version().getMajorVersion());
    assertEquals(3, jackson3JsonMapper.version().getMajorVersion());
  }

  @Test
  public void multipartFileUploadCamundaRestIsWorking() throws Exception {
    final String variableName = "testvariable";
    ProcessInstance processInstance = runtimeService.startProcessInstanceByKey("TestProcess");
    LinkedMultiValueMap<String, Object> map = new LinkedMultiValueMap<>();
    map.add("data", new ClassPathResource("/bpmn/test.bpmn"));
    map.add("valueType", "File");
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.MULTIPART_FORM_DATA);
    headers.setContentDispositionFormData("data", "test.bpmn");

    HttpEntity<LinkedMultiValueMap<String, Object>> requestEntity = new HttpEntity<>(map, headers);
    ResponseEntity<String> exchange = new RestTemplate().exchange(
        "http://localhost:" + port + "/engine-rest/engine/{enginename}/process-instance/{id}/variables/{variableName}/data",
        HttpMethod.POST, requestEntity, String.class, camundaBpmProperties.getProcessEngineName(), processInstance.getId(), variableName);

    assertEquals(HttpStatus.NO_CONTENT, exchange.getStatusCode());

    VariableInstance variableInstance = runtimeService.createVariableInstanceQuery().processInstanceIdIn(processInstance.getId()).variableName(variableName)
        .singleResult();
    ByteArrayInputStream byteArrayInputStream = (ByteArrayInputStream) variableInstance.getValue();
    assertTrue(byteArrayInputStream.available() > 0);
  }

  @Test
  public void fetchAndLockExternalTaskWithLongPollingIsRunning() throws Exception {

    String requestJson = "{"
      + "  \"workerId\":\"aWorkerId\","
      + "  \"maxTasks\":2,"
      + "  \"topics\":"
      + "      [{\"topicName\": \"aTopicName\","
      + "      \"lockDuration\": 10000"
      + "      }]"
      + "}";
    ResponseEntity<String> entity = restClient().post()
      .uri("/engine-rest/engine/{enginename}/external-task/fetchAndLock", camundaBpmProperties.getProcessEngineName())
      .contentType(MediaType.APPLICATION_JSON)
      .body(requestJson)
      .retrieve()
      .toEntity(String.class);
    assertEquals(HttpStatus.OK, entity.getStatusCode());
    assertEquals("[]", entity.getBody());
  }

}
