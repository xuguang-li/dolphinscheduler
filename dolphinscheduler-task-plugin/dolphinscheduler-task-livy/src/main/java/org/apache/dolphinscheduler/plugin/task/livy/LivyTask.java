package org.apache.dolphinscheduler.plugin.task.livy;

import static org.apache.dolphinscheduler.plugin.task.api.TaskConstants.EXIT_CODE_FAILURE;
import static org.apache.dolphinscheduler.plugin.task.api.TaskConstants.EXIT_CODE_SUCCESS;

import org.apache.dolphinscheduler.common.utils.JSONUtils;
import org.apache.dolphinscheduler.plugin.task.api.AbstractTask;
import org.apache.dolphinscheduler.plugin.task.api.TaskCallBack;
import org.apache.dolphinscheduler.plugin.task.api.TaskException;
import org.apache.dolphinscheduler.plugin.task.api.TaskExecutionContext;
import org.apache.dolphinscheduler.plugin.task.api.model.Property;
import org.apache.dolphinscheduler.plugin.task.api.parameters.AbstractParameters;
import org.apache.dolphinscheduler.plugin.task.api.utils.ParameterUtils;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;

import org.json.JSONObject;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Slf4j
public class LivyTask extends AbstractTask {

    private LivyParameters LivyParameters;

    private final TaskExecutionContext taskExecutionContext;

    @Override
    public void init() {
        log.info("LIVY task params {}", taskExecutionContext.getTaskParams());

        LivyParameters =
                JSONUtils.parseObject(taskExecutionContext.getTaskParams(), LivyParameters.class);

        if (!LivyParameters.checkParameters()) {
            throw new TaskException("Livy task params is not valid");
        }
    }

    public LivyTask(TaskExecutionContext taskExecutionContext) {
        super(taskExecutionContext);
        this.taskExecutionContext = taskExecutionContext;
    }

    private void waitForLivyJobToComplete(String endpoint) throws IOException, InterruptedException {
        int sleepMillis = 5000;
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            while (true) {
                HttpGet get = new HttpGet(endpoint);
                try (CloseableHttpResponse response = client.execute(get)) {
                    String body = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                    JSONObject json = new JSONObject(body);
                    String state = json.getString("state");
                    log.info(json.toString());

                    if (isTerminalState(state)) {
                        if ("success".equalsIgnoreCase(state) || "available".equalsIgnoreCase(state)) {
                            log.info("Job" + " completed:" + state);
                        } else {
                            Thread.currentThread().interrupt();
                            throw new IOException("Job " + " failed. Final state: " + state);
                        }
                        break;
                    }
                }
                Thread.sleep(sleepMillis);
            }
        }
    }
    private boolean isTerminalState(String state) {
        return "success".equalsIgnoreCase(state)
                || "available".equalsIgnoreCase(state)
                || "dead".equalsIgnoreCase(state)
                || "error".equalsIgnoreCase(state)
                || "killed".equalsIgnoreCase(state);
    }

    @Override
    public void handle(TaskCallBack taskCallBack) throws TaskException {
        final Map<String, Property> paramsMap = taskExecutionContext.getPrepareParamsMap();
        final String task_type = LivyParameters.getSparkType();
        String livyUri = LivyParameters.getLivyUri();
        String endpoint = livyUri + "/sessions";;
        log.info("Task Type Is: " + task_type);
        String payload = "";
        Map conf = LivyParameters.getConf();
        String Sql = ParameterUtils.convertParameterPlaceholders(LivyParameters.getSparkSql(),
                ParameterUtils.convert(paramsMap));
        String pyCode = ParameterUtils.convertParameterPlaceholders(LivyParameters.getPyCode(),
                ParameterUtils.convert(paramsMap));
        log.info("PyCode:  " + pyCode);
        log.info("Sql: " + Sql);
        log.info("conf: " + conf);
        Map<String, Object> postPayload = new HashMap<>();
        if (task_type.equals("sql")) {
            log.info("Task Type Is: " + task_type);
            postPayload.put("kind", "sql");
            postPayload.put("conf", conf);
        } else if (task_type.equals("spark")) {
            endpoint = livyUri + "/batches";
            log.info("Task Type Is: " + task_type);
            String[] args = LivyParameters.getSparkArgs();
            log.info("args: " + args);
            String[] jars = LivyParameters.getJars();
            log.info("jars: " + jars);
            String MainJar = LivyParameters.getSparkMainJar();
            log.info("MainJar: " + MainJar);
            String className = LivyParameters.getSparkMainClass();
            log.info("className: " + className);
            // postPayload.put("kind", "spark");
            postPayload.put("file", MainJar);
            postPayload.put("className", className);
            postPayload.put("jars", jars);
            postPayload.put("args", args);
            postPayload.put("conf", conf);
        } else if (task_type.equals("pyspark")) {
            log.info("Task Type Is: " + task_type);
            postPayload.put("kind", "pyspark");
        }

        payload = JSONUtils.toJsonString(postPayload);
        HttpPost post = new HttpPost(endpoint);
        post.setHeader("Content-Type", "application/json");
        ObjectMapper mapper = new ObjectMapper();
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            post.setEntity(new StringEntity(payload));
            try (CloseableHttpResponse response = client.execute(post)) {
                int status = response.getStatusLine().getStatusCode();
                String responseString = EntityUtils.toString(response.getEntity());

                if (status != 201 && status != 200) {
                    log.error("Livy job submission failed. Status: {}, Response: {}", status, responseString);
                    return;
                }

                log.info("Livy job submitted successfully. Response: {}", responseString);
                JsonNode json = mapper.readTree(responseString);
                int batchId = json.get("id").asInt();
                log.info("Submitted Livy batch ID: {}", batchId);
                endpoint = livyUri + "/batches/" + batchId + "/state";
                if (!task_type.equals("spark")) {
                    while (true) {
                        HttpGet get = new HttpGet(livyUri + "/sessions/" + batchId + "/state");
                        String state;
                        try (CloseableHttpResponse resp = client.execute(get)) {
                            String body = EntityUtils.toString(resp.getEntity(), StandardCharsets.UTF_8);
                            json = mapper.readTree(body);
                            state = json.has("state") ? json.get("state").asText() : json.path("status").asText();
                        }

                        if ("idle".equalsIgnoreCase(state))
                            break;
                        if (isTerminalState(state))
                            throw new IOException("Session failed: " + state);
                        Thread.sleep(3000);
                    }

                    HttpPost post_code = new HttpPost(livyUri + "/sessions/" + batchId + "/statements");
                    post_code.setHeader("Content-Type", "application/json");

                    List<Map<String, Object>> postCodes = new ArrayList<>();
                    if (task_type.equals("sql")) {
                        String[] sqls = Sql.split(";");
                        for (String sql : sqls) {
                            Map<String, Object> codeMap = new HashMap<>();
                            codeMap.put("code", sql);
                            postCodes.add(codeMap);
                        }
                    } else {
                        Map<String, Object> codeMap = new HashMap<>();
                        codeMap.put("code", pyCode);
                        postCodes.add(codeMap);
                    }
                    for (Map<String, Object> postcode : postCodes) {
                        post_code.setEntity(new StringEntity(JSONUtils.toJsonString(postcode)));
                        CloseableHttpResponse res = client.execute(post_code);
                        json = mapper.readTree(EntityUtils.toString(res.getEntity()));
                        log.info(json.toString());
                        int state_id = json.get("id").asInt();
                        log.info("Polling job state for batch " + batchId + ": " + state_id);
                        endpoint = livyUri + "/sessions/" + batchId + "/statements/" + state_id;
                        waitForLivyJobToComplete(endpoint);
                    }
                    HttpDelete deleteSession = new HttpDelete(livyUri + "/sessions/" + batchId);
                    try (CloseableHttpResponse delResp = client.execute(deleteSession)) {
                        log.info("Closed Livy session {}. Status: {}", batchId,
                                delResp.getStatusLine().getStatusCode());
                    }

                } else {
                    waitForLivyJobToComplete(endpoint);
                    HttpDelete deleteBatch = new HttpDelete(livyUri + "/batches/" + batchId);
                    try (CloseableHttpResponse delResp = client.execute(deleteBatch)) {
                        log.info("Closed Livy batch {}. Status: {}", batchId, delResp.getStatusLine().getStatusCode());
                    }
                }
                setExitStatusCode(EXIT_CODE_SUCCESS);

            }
        } catch (IOException | InterruptedException e) {
            setExitStatusCode(EXIT_CODE_FAILURE);
            log.error("Exception occurred during Livy job submission.", e);
        }
    }

    @Override
    public AbstractParameters getParameters() {
        return LivyParameters;
    }

    @Override
    public void cancel() throws TaskException {
        // cancel process
    }

}
