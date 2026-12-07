package com.goflash.api.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "goflash")
public class AppProperties {
    private String appUrl = "http://localhost:8080";
    private String uploadDir = "uploads";
    private boolean runSeed = true;
    private SuperAdmin superAdmin = new SuperAdmin();
    private Smtp smtp = new Smtp();
    private Google google = new Google();
    private Coupon coupon = new Coupon();

    @Data
    public static class SuperAdmin {
        private String username = "admin";
        private String password = "123456aA$";
    }

    @Data
    public static class Smtp {
        private String from = "";
    }

    @Data
    public static class Google {
        private String clientId = "";
        private String clientSecret = "";
    }

    @Data
    public static class Coupon {
        private double value = 15;
        private double register = 15;
        private double consume = 10;
    }
}
