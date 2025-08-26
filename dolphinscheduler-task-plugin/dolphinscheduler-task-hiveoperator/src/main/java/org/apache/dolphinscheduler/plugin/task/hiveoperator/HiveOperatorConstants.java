package org.apache.dolphinscheduler.plugin.task.hiveoperator;

import lombok.experimental.UtilityClass;

@UtilityClass
public class HiveOperatorConstants {
    // public static final String TYPE_SCRIPT = "SCRIPT";

    // public static final String TYPE_FILE = "FILE";

    public static final String HiveOperator_EXECUTE_FILE = "beeline -u jdbc:hive2://\"%s\" -f";

    public static final String HiveOperator_EXECUTE_SCRIPT = "beeline -u jdbc:hive2://\"%s\" -e \"%s\"";
}
