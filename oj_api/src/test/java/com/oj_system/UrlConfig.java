package com.oj_system;

import org.aeonbits.owner.ConfigFactory;

public class UrlConfig {
    private static class Handle{
        private static final PropertiesConfig config = ConfigFactory.create(PropertiesConfig.class);
    }
    public static PropertiesConfig handle(){
        return Handle.config;
    }
}
