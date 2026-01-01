package dev.dov.jobless.client.modules.api.settings.impl;

import dev.dov.jobless.client.modules.api.BaseModule;
import dev.dov.jobless.client.modules.api.settings.BaseSetting;

public class BooleanSetting  extends BaseSetting<Boolean,BooleanSetting> {

    public BooleanSetting(BaseModule owner, String name, Boolean value) {
        super(owner, name, value);
    }
}
