package org.apache.dolphinscheduler.plugin.task.s3sensor;

import org.apache.dolphinscheduler.plugin.task.api.TaskChannel;
import org.apache.dolphinscheduler.plugin.task.api.TaskChannelFactory;
import org.apache.dolphinscheduler.spi.params.base.PluginParams;

import java.util.List;

import com.google.auto.service.AutoService;

@AutoService(TaskChannelFactory.class)
public class S3SensorTaskChannelFactory implements TaskChannelFactory {

    @Override
    public String getName() {
        return "S3SENSOR";
    }

    @Override
    public List<PluginParams> getParams() {
        return null;
    }

    @Override
    public TaskChannel create() {
        return new S3SensorTaskChannel();
    }
}
