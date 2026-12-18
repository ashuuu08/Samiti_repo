package com.samiti.app.utils;

import android.content.Context;
import android.content.res.Configuration;
import java.util.Locale;

public class LocaleHelper {
    public static Context applyLocale(Context context) {
        String lang = new SessionManager(context).getLanguage();
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Configuration config = new Configuration(context.getResources().getConfiguration());
        config.setLocale(locale);
        return context.createConfigurationContext(config);
    }

    public static void toggleLanguage(Context context) {
        SessionManager session = new SessionManager(context);
        String current = session.getLanguage();
        session.setLanguage("hi".equals(current) ? "en" : "hi");
    }
}
