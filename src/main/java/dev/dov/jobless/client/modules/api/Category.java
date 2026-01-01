package dev.dov.jobless.client.modules.api;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

public enum Category {
    COMBAT("\uEA01"),
    MOVEMENT("\uEA03"),
    WORLD("\uEA06"),
    MISC("\uEA02"),
    VISUAL("\uEA05");

    @Getter
    private final String icon;
    Category(String icon){
        this.icon = icon;
    }
    public static String getSearchIcon(){
        return "\uEA04";
    }

    @Override
    public String toString(){
        return StringUtils.capitalize(name().toLowerCase());
    }
}
