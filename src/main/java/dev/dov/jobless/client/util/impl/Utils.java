package dev.dov.jobless.client.util.impl;

import lombok.experimental.UtilityClass;

import java.util.Comparator;

@UtilityClass
public class Utils {
    public <T> T min(T a, T b, Comparator<T> cmp) {
        return cmp.compare(a, b) <= 0 ? a : b;
    }

    public <T> T max(T a, T b, Comparator<T> cmp) {
        return cmp.compare(a, b) >= 0 ? a : b;
    }

}
