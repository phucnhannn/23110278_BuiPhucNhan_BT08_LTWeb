package vn.iotstar.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

@Data
@ConfigurationProperties("storage")
public class StorageProperties {
    private String location;

    public String getLocation() {
        return location;
    }

    // Added explicit setter so Spring's Binder can set the property even if Lombok isn't working
    public void setLocation(String location) {
        this.location = location;
    }
}