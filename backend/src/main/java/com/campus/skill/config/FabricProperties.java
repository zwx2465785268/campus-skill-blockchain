package com.campus.skill.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "fabric")
public class FabricProperties {
    private boolean enabled;
    private String connectionProfilePath;
    private String walletPath;
    private String orgMsp;
    private String identity;
    private String channelName;
    private String chaincodeName;
}
