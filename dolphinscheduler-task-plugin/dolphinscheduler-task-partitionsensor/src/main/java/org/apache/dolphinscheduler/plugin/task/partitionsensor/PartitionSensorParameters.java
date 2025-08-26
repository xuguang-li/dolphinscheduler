package org.apache.dolphinscheduler.plugin.task.partitionsensor;

import org.apache.dolphinscheduler.plugin.task.api.parameters.AbstractParameters;

import java.util.List;

import lombok.Data;

@Data
public class PartitionSensorParameters extends AbstractParameters {

    private List<String> partitions;
    private String emrUri;

    @Override
    public boolean checkParameters() {
        if (partitions != null && !partitions.isEmpty() && emrUri != null) {
            return true;
        } else {
            return false;
        }
    }
}
