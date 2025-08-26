package org.apache.dolphinscheduler.plugin.task.s3sensor;

import static org.apache.dolphinscheduler.plugin.task.api.TaskConstants.EXIT_CODE_FAILURE;
import static org.apache.dolphinscheduler.plugin.task.api.TaskConstants.EXIT_CODE_SUCCESS;

import org.apache.dolphinscheduler.common.utils.JSONUtils;
import org.apache.dolphinscheduler.plugin.task.api.AbstractTask;
import org.apache.dolphinscheduler.plugin.task.api.TaskCallBack;
import org.apache.dolphinscheduler.plugin.task.api.TaskException;
import org.apache.dolphinscheduler.plugin.task.api.TaskExecutionContext;
import org.apache.dolphinscheduler.plugin.task.api.enums.TaskExecutionStatus;
import org.apache.dolphinscheduler.plugin.task.api.model.Property;
import org.apache.dolphinscheduler.plugin.task.api.parameters.AbstractParameters;
import org.apache.dolphinscheduler.plugin.task.api.utils.ParameterUtils;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;

import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class S3SensorTask extends AbstractTask {

    private S3SensorParameters S3SensorParameters;

    private final TaskExecutionContext taskExecutionContext;

    @Override
    public void init() {
        log.info("S3Sensor task params {}", taskExecutionContext.getTaskParams());

        S3SensorParameters =
                JSONUtils.parseObject(taskExecutionContext.getTaskParams(), S3SensorParameters.class);

        if (!S3SensorParameters.checkParameters()) {
            throw new TaskException("HiveOperator task params is not valid");
        }
    }

    public S3SensorTask(TaskExecutionContext taskExecutionContext) {
        super(taskExecutionContext);
        this.taskExecutionContext = taskExecutionContext;
    }

    @Override
    public void handle(TaskCallBack taskCallBack) throws TaskException {
        final Map<String, Property> paramsMap = taskExecutionContext.getPrepareParamsMap();
        final S3Client s3Client;
        final Region region = Region.of(S3SensorParameters.getRegion());
        final List<String> s3paths = S3SensorParameters.getS3Paths();
        try {
            s3Client = S3Client.builder()
                    .region(region)
                    .build();
            for (String s3path_elem : s3paths) {
                String s3path =
                        ParameterUtils.convertParameterPlaceholders(s3path_elem, ParameterUtils.convert(paramsMap));
                final String[] parts = s3path.split("\\/\\/")[1].split("\\/", 2);
                log.info("S3 Bucket: " + parts[0]);
                log.info("S3 Key: " + parts[1]);
                System.out.print(parts[0]);
                final String bucket = parts[0];
                final String key = parts[1];
                if (key.endsWith("/")) {
                    ListObjectsV2Request request = ListObjectsV2Request.builder()
                            .bucket(bucket)
                            .prefix(key)
                            .maxKeys(1)
                            .build();
                    ListObjectsV2Response response = s3Client.listObjectsV2(request);
                    if (response.keyCount() > 0) {
                        setExitStatusCode(EXIT_CODE_SUCCESS);
                    } else {
                        setExitStatusCode(TaskExecutionStatus.DELAY_EXECUTION.getCode());
                        throw new InterruptedException("Waiting S3 File:" + s3path);
                    }

                } else {
                    try {
                        s3Client.headObject(HeadObjectRequest.builder()
                                .bucket(bucket)
                                .key(key)
                                .build());
                        setExitStatusCode(EXIT_CODE_SUCCESS);
                    } catch (Exception e) {
                        setExitStatusCode(TaskExecutionStatus.DELAY_EXECUTION.getCode());
                        throw new InterruptedException("Waiting S3 File:" + s3path);
                    } finally {
                        if (s3Client != null) {
                            s3Client.close();
                        }
                    }

                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("The current S3Sensor task has been interrupted", e);
        } catch (Exception e) {
            log.error("S3Sensor task error", e);
            setExitStatusCode(EXIT_CODE_FAILURE);
            throw new TaskException("Execute shell task error", e);
        }
    }

    @Override
    public AbstractParameters getParameters() {
        return S3SensorParameters;
    }

    @Override
    public void cancel() throws TaskException {
        // cancel process
    }

}
