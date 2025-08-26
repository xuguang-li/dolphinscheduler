package org.apache.dolphinscheduler.plugin.task.hiveoperator;

import org.apache.dolphinscheduler.plugin.task.api.model.ResourceInfo;
import org.apache.dolphinscheduler.plugin.task.api.parameters.AbstractParameters;

import org.apache.commons.lang3.StringUtils;

import java.util.List;

import lombok.Data;

@Data
public class HiveOperatorParameters extends AbstractParameters {

    /**
     * 用HiveOperator执行,最简单的方式就是将所有SQL全部贴进去即可,所以我们只需要一个SQL参数
     */
    private String hiveSqlScript;

    private String emrUri;

    // private String HiveOperatorTaskExecutionType;

    // private String HiveOperatorOptions;

    private List<ResourceInfo> resourceList;

    @Override
    public boolean checkParameters() {
        // if (!StringUtils.isNotEmpty(HiveOperatorTaskExecutionType)) {
        // return false;
        // }

        // if (HiveOperatorConstants.TYPE_SCRIPT.equals(HiveOperatorTaskExecutionType)) {
        // return StringUtils.isNotEmpty(HiveSqlScript) || StringUtils.isNotEmpty(EmrUri);
        // } else if (HiveOperatorConstants.TYPE_FILE.equals(HiveOperatorTaskExecutionType)) {
        // return (resourceList != null) && (resourceList.size() > 0);
        // } else {
        // return false;
        // }
        if (StringUtils.isNotEmpty(emrUri) && StringUtils.isNotEmpty(hiveSqlScript)) {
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
