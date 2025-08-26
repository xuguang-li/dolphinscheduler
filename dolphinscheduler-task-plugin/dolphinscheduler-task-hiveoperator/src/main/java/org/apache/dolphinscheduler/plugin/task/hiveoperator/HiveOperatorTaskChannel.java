package org.apache.dolphinscheduler.plugin.task.hiveoperator;

import org.apache.dolphinscheduler.common.utils.JSONUtils;
import org.apache.dolphinscheduler.plugin.task.api.TaskChannel;
import org.apache.dolphinscheduler.plugin.task.api.TaskExecutionContext;
import org.apache.dolphinscheduler.plugin.task.api.parameters.AbstractParameters;
import org.apache.dolphinscheduler.plugin.task.api.parameters.ParametersNode;
import org.apache.dolphinscheduler.plugin.task.api.parameters.resource.ResourceParametersHelper;

public class HiveOperatorTaskChannel implements TaskChannel {

    // protected final Logger logger =
    // LoggerFactory.getLogger(String.format(TaskConstants.TASK_LOG_LOGGER_NAME_FORMAT, getClass()));

    @Override
    public void cancelApplication(boolean status) {

    }

    // @Override
    // public AbstractTask createTask(TaskExecutionContext taskExecutionContext) {
    // return new HiveOperatorTask(taskExecutionContext);
    // }
    @Override
    public HiveOperatorTask createTask(TaskExecutionContext taskExecutionContext) {

        return new HiveOperatorTask(taskExecutionContext);
    }

    @Override
    public AbstractParameters parseParameters(ParametersNode parametersNode) {
        return JSONUtils.parseObject(parametersNode.getTaskParams(), HiveOperatorParameters.class);
    }

    @Override
    public ResourceParametersHelper getResources(String parameters) {
        // System.out.println("aaaaaaaaaaaaaa-----------------aaaaaaaaaaaaaa------------------");
        // return JSONUtils.parseObject(parameters, HiveOperatorParameters.class).getResources();
        //// logger.info("aaaaaaaaaaaaaaaaa");
        return null;
    }
}
