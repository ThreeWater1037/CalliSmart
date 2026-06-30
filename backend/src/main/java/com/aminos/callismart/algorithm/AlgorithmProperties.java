package com.aminos.callismart.algorithm;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "callismart.algorithm")
public class AlgorithmProperties {
    private String python = "python";
    private String script = "../algorithm/evaluate_cli.py";
    private int timeoutSeconds = 60;
    private String workDir = "../algorithm/.work";
}
