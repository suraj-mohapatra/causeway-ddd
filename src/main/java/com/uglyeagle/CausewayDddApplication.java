package com.uglyeagle;

import org.apache.causeway.core.config.presets.CausewayPresets;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;


@SpringBootApplication
@Import(AppManifest.class)
public class CausewayDddApplication {

    public static void main(final String[] args) {
        CausewayPresets.prototyping();
        SpringApplication.run(CausewayDddApplication.class, args);
    }
}