package com.company.trackingagent.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ConfigurationProperties(prefix = "tracking")
public class TrackingProperties {

    private String serverUrl;

    private String employeeCode;

    private String agentVersion;

    private Sync sync = new Sync();

    private Activity activity = new Activity();

    @Getter
    @Setter
    public static class Sync {

        private boolean enabled = true;

        private int batchSize = 100;

        private long shutdownTimeoutSeconds = 20;

        private long retentionDaysAfterSync = 4;
    }

    @Getter
    @Setter
    public static class Activity {

        private long idleThresholdSeconds = 300;

        private long longSessionMaxSeconds = 900;
    }
}
