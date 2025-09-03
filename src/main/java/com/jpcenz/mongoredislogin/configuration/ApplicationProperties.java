package com.jpcenz.mongoredislogin.configuration;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Component
@Getter
@Setter
@NoArgsConstructor
@ConfigurationProperties(prefix = "application")
public class ApplicationProperties {
    // Configuration properties can be added here if needed in the future

    private EncryptionProperties encryption;

    @Getter
    @Setter
    public static class EncryptionProperties {
        private String key;
    }
}
