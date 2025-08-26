package org.apache.dolphinscheduler.plugin.task.partitionsensor;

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

import org.apache.hadoop.hive.conf.HiveConf;
import org.apache.hadoop.hive.metastore.HiveMetaStoreClient;
import org.apache.hadoop.hive.metastore.api.NoSuchObjectException;
import org.apache.hadoop.hive.metastore.api.Partition;

import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class PartitionSensorTask extends AbstractTask {

    private PartitionSensorParameters PartitionSensorParameters;

    private final TaskExecutionContext taskExecutionContext;

    @Override
    public void init() {
        log.info("S3Sensor task params {}", taskExecutionContext.getTaskParams());

        PartitionSensorParameters =
                JSONUtils.parseObject(taskExecutionContext.getTaskParams(), PartitionSensorParameters.class);

        if (!PartitionSensorParameters.checkParameters()) {
            throw new TaskException("HiveOperator task params is not valid");
        }
    }

    public PartitionSensorTask(TaskExecutionContext taskExecutionContext) {
        super(taskExecutionContext);
        this.taskExecutionContext = taskExecutionContext;
    }

    @Override
    public void handle(TaskCallBack taskCallBack) throws TaskException {
        final Map<String, Property> paramsMap = taskExecutionContext.getPrepareParamsMap();
        HiveConf conf = new HiveConf();
        HiveMetaStoreClient client = null;
        String database;
        String table;
        String partition;
        final String emrUri = PartitionSensorParameters.getEmrUri();
        final List<String> partition_paths = PartitionSensorParameters.getPartitions();
        conf.set("hive.metastore.uris", emrUri);
        try {
            client = new HiveMetaStoreClient(conf);
            for (String partition_elem : partition_paths) {
                String partition_path =
                        ParameterUtils.convertParameterPlaceholders(partition_elem, ParameterUtils.convert(paramsMap));
                try {
                    String[] partition_info = partition_path.split("\\.", 2);
                    database = partition_info[0];
                    log.info("Database: " + database + "!");
                    String[] table_info = partition_info[1].split("\\/", 2);
                    table = table_info[0];
                    log.info("Table: " + table + "!");
                    partition = table_info[1];
                    log.info("Partition: " + partition + "!");
                    try {
                        Partition part = client.getPartition(database, table, partition);
                        log.info("Hive partition found: " + part.getValues());
                        setExitStatusCode(EXIT_CODE_SUCCESS);
                    } catch (NoSuchObjectException e) {
                        setExitStatusCode(TaskExecutionStatus.DELAY_EXECUTION.getCode());
                        throw new InterruptedException("Waiting Hive Partition: " + partition_path);
                    }
                } catch (ArrayIndexOutOfBoundsException e) {
                    setExitStatusCode(EXIT_CODE_FAILURE);
                    throw new InterruptedException("Error Partition Path: " + partition_path + "!");
                }

            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("The current PartitionsSensor task has been interrupted", e);
        } catch (Exception e) {
            log.error("PartitionsSensor task error", e);
            setExitStatusCode(EXIT_CODE_FAILURE);
            throw new TaskException("Execute PartitionsSensor task error", e);
        } finally {
            if (client != null) {
                client.close();
            }
        }
    }

    @Override
    public AbstractParameters getParameters() {
        return PartitionSensorParameters;
    }

    @Override
    public void cancel() throws TaskException {
        // cancel process
    }

}
