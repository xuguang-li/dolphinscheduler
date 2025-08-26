package org.apache.dolphinscheduler.plugin.task.s3sensor;

import org.apache.dolphinscheduler.plugin.task.api.model.ResourceInfo;
import org.apache.dolphinscheduler.plugin.task.api.parameters.AbstractParameters;

import java.util.List;

import lombok.Data;

@Data
public class S3SensorParameters extends AbstractParameters {

    private List<String> s3Paths;
    private String region;

    private List<ResourceInfo> resourceList;

    @Override
    public boolean checkParameters() {
        if (s3Paths != null && !s3Paths.isEmpty()) {
            return true;
        } else {
            return false;
        }
    }

    @Override
    public List<ResourceInfo> getResourceFilesList() {
        return this.resourceList;
    }
}
