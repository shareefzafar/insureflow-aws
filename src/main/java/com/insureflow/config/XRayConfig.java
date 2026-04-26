package com.insureflow.config;

import com.amazonaws.xray.AWSXRay;
import com.amazonaws.xray.AWSXRayRecorderBuilder;
import com.amazonaws.xray.jakarta.servlet.AWSXRayServletFilter;
import jakarta.servlet.Filter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.logging.Logger;

@Configuration(proxyBeanMethods = false)
public class XRayConfig {

    private static final Logger log =
            Logger.getLogger(XRayConfig.class.getName());

    static {
        try {
            AWSXRayRecorderBuilder builder =
                    AWSXRayRecorderBuilder.standard();
            AWSXRay.setGlobalRecorder(builder.build());
            log.info("X-Ray recorder initialized");
        } catch (Exception e) {
            log.warning("X-Ray init warning: "
                    + e.getMessage());
        }
    }

    @Bean
    public Filter xRayFilter() {
        return new AWSXRayServletFilter("InsureFlow");
    }
}