package org.apache.dolphinscheduler.plugin.task.partitionsensor;

import org.apache.dolphinscheduler.plugin.task.api.TaskChannel;
import org.apache.dolphinscheduler.plugin.task.api.TaskChannelFactory;
import org.apache.dolphinscheduler.spi.params.base.PluginParams;

import java.util.List;

import com.google.auto.service.AutoService;

@AutoService(TaskChannelFactory.class)
public class PartitionSensorTaskChannelFactory implements TaskChannelFactory {

    @Override
    public String getName() {
        return "PARTITIONSENSOR";
    }

    @Override
    public List<PluginParams> getParams() {
        return null;
    }

    @Override
    public TaskChannel create() {
        return new PartitionSensorTaskChannel();
    }
}
