package org.apache.dolphinscheduler.plugin.task.livy;

import org.apache.dolphinscheduler.plugin.task.api.parameters.AbstractParameters;

import java.util.Map;

import lombok.Data;

@Data
public class LivyParameters extends AbstractParameters {

    private String livyUri;
    private String sparkType;
    private String pyCode;
    private String sparkSql;
    private String[] jars;
    private String sparkMainJar;
    private String sparkMainClass;
    private String[] sparkArgs;
    private Map<String, String> conf;

    @Override
    public boolean checkParameters() {
        return livyUri != null && !livyUri.isEmpty();
    }
}
