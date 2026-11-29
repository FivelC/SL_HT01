package config;

import reflection.config.ConfigProperty;

public class ShopConfig {
    private static final int DEFAULT_UNSOLD_MONTHS = 6;

    @ConfigProperty(propertyName = "shop.unsold.months")
    private int unsoldMonths = DEFAULT_UNSOLD_MONTHS;

    @ConfigProperty(propertyName = "shop.requests.autoClose")
    private boolean autoCloseRequests = true;

    public int getUnsoldMonths() {
        return unsoldMonths > 0 ? unsoldMonths : DEFAULT_UNSOLD_MONTHS;
    }

    public boolean isAutoCloseRequests() {
        return autoCloseRequests;
    }
}
