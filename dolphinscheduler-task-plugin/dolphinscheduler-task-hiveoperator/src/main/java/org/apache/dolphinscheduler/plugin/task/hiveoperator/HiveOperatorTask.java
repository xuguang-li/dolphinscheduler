package org.apache.dolphinscheduler.plugin.task.hiveoperator;

import static org.apache.dolphinscheduler.plugin.task.api.TaskConstants.EXIT_CODE_FAILURE;

import org.apache.dolphinscheduler.common.utils.JSONUtils;
import org.apache.dolphinscheduler.plugin.task.api.AbstractTask;
import org.apache.dolphinscheduler.plugin.task.api.ShellCommandExecutor;
import org.apache.dolphinscheduler.plugin.task.api.TaskCallBack;
import org.apache.dolphinscheduler.plugin.task.api.TaskException;
import org.apache.dolphinscheduler.plugin.task.api.TaskExecutionContext;
import org.apache.dolphinscheduler.plugin.task.api.model.Property;
import org.apache.dolphinscheduler.plugin.task.api.model.TaskResponse;
import org.apache.dolphinscheduler.plugin.task.api.parameters.AbstractParameters;
import org.apache.dolphinscheduler.plugin.task.api.shell.IShellInterceptorBuilder;
import org.apache.dolphinscheduler.plugin.task.api.shell.ShellInterceptorBuilderFactory;
import org.apache.dolphinscheduler.plugin.task.api.utils.ParameterUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HiveOperatorTask extends AbstractTask {

    private HiveOperatorParameters HiveOperatorParameters;

    private final ShellCommandExecutor shellCommandExecutor;

    private final TaskExecutionContext taskExecutionContext;

    public HiveOperatorTask(TaskExecutionContext taskExecutionContext) {
        super(taskExecutionContext);
        this.taskExecutionContext = taskExecutionContext;

        this.shellCommandExecutor = new ShellCommandExecutor(this::logHandle, taskExecutionContext);
    }

    // @Override
    // public List<String> getApplicationIds() throws TaskException {
    // return Collections.emptyList();
    // }

    @Override
    public void init() {
        log.info("HiveOperator task params {}", taskExecutionContext.getTaskParams());

        HiveOperatorParameters =
                JSONUtils.parseObject(taskExecutionContext.getTaskParams(), HiveOperatorParameters.class);

        if (!HiveOperatorParameters.checkParameters()) {
            throw new TaskException("HiveOperator task params is not valid");
        }
    }

    // todo split handle to submit and track
    @Override
    public void handle(TaskCallBack taskCallBack) throws TaskException {
        // try {
        // final TaskResponse taskResponse = shellCommandExecutor.run(buildCommand());
        // setExitStatusCode(taskResponse.getExitStatusCode());
        // setAppIds(taskResponse.getAppIds());
        // setProcessId(taskResponse.getProcessId());
        // setVarPool(shellCommandExecutor.getVarPool());
        // } catch (InterruptedException e) {
        // Thread.currentThread().interrupt();
        // logger.error("The current HiveOperator Task has been interrupted", e);
        // setExitStatusCode(EXIT_CODE_FAILURE);
        // throw new TaskException("The current HiveOperator Task has been interrupted", e);
        // } catch (Exception e) {
        // logger.error("HiveOperator task failure", e);
        // setExitStatusCode(EXIT_CODE_FAILURE);
        // throw new TaskException("run HiveOperator task error", e);
        // }

        try {
            // construct process
            // String command = buildCommand();
            IShellInterceptorBuilder<?, ?> shellActuatorBuilder = ShellInterceptorBuilderFactory.newBuilder()
                    .appendScript(buildCommand());
            final TaskResponse commandExecuteResult = shellCommandExecutor.run(shellActuatorBuilder, taskCallBack);
            setExitStatusCode(commandExecuteResult.getExitStatusCode());
            setAppIds(commandExecuteResult.getAppIds());
            setProcessId(commandExecuteResult.getProcessId());
            setTaskOutputParams(shellCommandExecutor.getTaskOutputParams());
            // HiveOperatorParameters.dealOutParam(shellCommandExecutor.getVarPool());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("The current Shell task has been interrupted", e);
            setExitStatusCode(EXIT_CODE_FAILURE);
            throw new TaskException("The current Shell task has been interrupted", e);
        } catch (Exception e) {
            log.error("shell task error", e);
            setExitStatusCode(EXIT_CODE_FAILURE);
            throw new TaskException("Execute shell task error", e);
        }
    }

    // @Override
    // public void submitApplication() throws TaskException {
    //
    // }

    // @Override
    // public void trackApplicationStatus() throws TaskException {
    //
    // }

    protected String buildCommand() {

        final List<String> args = new ArrayList<>();

        // final String type = HiveOperatorParameters.getHiveOperatorTaskExecutionType();

        // TODO: make sure type is not unknown
        // if (HiveOperatorConstants.TYPE_FILE.equals(type)) {
        // args.add(HiveOperatorConstants.HiveOperator_EXECUTE_FILE);
        // final List<ResourceInfo> resourceInfos = HiveOperatorParameters.getResourceList();
        // if (resourceInfos.size() > 1) {
        // logger.warn("more than 1 files detected, use the first one by default");
        // }

        // args.add(StringUtils.stripStart(resourceInfos.get(0).getResourceName(), "/"));
        // } else {
        final String url = HiveOperatorParameters.getEmrUri();
        final String script = HiveOperatorParameters.getHiveSqlScript();
        args.add(String.format(HiveOperatorConstants.HiveOperator_EXECUTE_SCRIPT, url, script));
        // }

        // final String HiveOperatorOptions = HiveOperatorParameters.getHiveOperatorOptions();
        // if (StringUtils.isNotEmpty(HiveOperatorOptions)) {
        // args.add(HiveOperatorOptions);
        // }

        final Map<String, Property> paramsMap = taskExecutionContext.getPrepareParamsMap();
        final String command =
                ParameterUtils.convertParameterPlaceholders(String.join(" ", args), ParameterUtils.convert(paramsMap));

        log.info("HiveOperator task command: {}", command);

        return command;

    }

    @Override
    public AbstractParameters getParameters() {
        return HiveOperatorParameters;
    }

    // @Override
    // public void cancelApplication() throws TaskException {
    // try {
    // shellCommandExecutor.cancelApplication();
    // } catch (Exception e) {
    // throw new TaskException("cancel application error", e);
    // }
    // }

    @Override
    public void cancel() throws TaskException {
        // cancel process
        try {
            shellCommandExecutor.cancelApplication();
        } catch (Exception e) {
            throw new TaskException("cancel application error", e);
        }
    }

}
