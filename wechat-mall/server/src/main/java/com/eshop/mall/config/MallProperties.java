package com.eshop.mall.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mall")
public class MallProperties {

    private final Jwt jwt = new Jwt();
    private String publicBaseUrl = "http://127.0.0.1:8080";

    public Jwt getJwt() {
        return jwt;
    }

    public String getPublicBaseUrl() {
        return publicBaseUrl;
    }

    public void setPublicBaseUrl(String publicBaseUrl) {
        this.publicBaseUrl = publicBaseUrl;
    }

    public static class Jwt {
        private String secret = "";
        private long expireHours = 168;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getExpireHours() {
            return expireHours;
        }

        public void setExpireHours(long expireHours) {
            this.expireHours = expireHours;
        }
    }
}
