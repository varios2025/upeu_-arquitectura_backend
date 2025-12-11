package com.example.lambfinancial.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "keycloak")
public class KeycloakProperties {

    private String serverUrl;
    private String realm;
    private String realmMaster;
    private String clientIdAdmin;
    private String username;
    private String password;
    private String clientSecret;

    // Getters y Setters
    public String getServerUrl() {
        return serverUrl;
    }

    public void setServerUrl(String serverUrl) {
        this.serverUrl = serverUrl;
    }

    public String getRealm() {
        return realm;
    }

    public void setRealm(String realm) {
        this.realm = realm;
    }

    public String getRealmMaster() {
        return realmMaster;
    }

    public void setRealmMaster(String realmMaster) {
        this.realmMaster = realmMaster;
    }

    public String getClientIdAdmin() {
        return clientIdAdmin;
    }

    public void setClientIdAdmin(String clientIdAdmin) {
        this.clientIdAdmin = clientIdAdmin;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }
}
