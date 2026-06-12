package com.itsm.common.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.List;
import java.util.Locale;

/**
 * Locale resolution for internationalization (i18n).
 * <p>
 * Resolves the user's locale from multiple sources in priority order:
 * user profile preference, Accept-Language header, tenant default,
 * and finally the system default.
 * </p>
 */
public final class LocaleUtils {

    private static final Locale FALLBACK_LOCALE = Locale.ENGLISH;
    private static final AcceptHeaderLocaleResolver HEADER_RESOLVER =
            new AcceptHeaderLocaleResolver();

    static {
        HEADER_RESOLVER.setSupportedLocales(List.of(
                Locale.ENGLISH, Locale.JAPANESE, Locale.GERMAN,
                Locale.FRENCH, Locale.SIMPLIFIED_CHINESE, new Locale("es"),
                new Locale("pt"), new Locale("ko"), new Locale("ar")));
        HEADER_RESOLVER.setDefaultLocale(FALLBACK_LOCALE);
    }

    private LocaleUtils() {
    }

    /**
     * Resolves the best locale from the given sources, returning the
     * first non-null, supported locale.
     *
     * @param userPreference locale stored in the user profile (may be null)
     * @param tenantDefault  locale from the tenant configuration (may be null)
     * @param request        the current HTTP request (may be null)
     * @return a non-null Locale
     */
    public static Locale resolve(String userPreference,
                                  String tenantDefault,
                                  HttpServletRequest request) {
        // 1. User profile preference
        if (userPreference != null && !userPreference.isBlank()) {
            Locale loc = Locale.forLanguageTag(userPreference);
            if (isSupported(loc)) return loc;
        }

        // 2. Accept-Language header
        if (request != null) {
            Locale headerLocale = HEADER_RESOLVER.resolveLocale(request);
            if (headerLocale != null && isSupported(headerLocale)) {
                return headerLocale;
            }
        }

        // 3. Tenant default
        if (tenantDefault != null && !tenantDefault.isBlank()) {
            Locale loc = Locale.forLanguageTag(tenantDefault);
            if (isSupported(loc)) return loc;
        }

        // 4. System / fallback
        return FALLBACK_LOCALE;
    }

    /**
     * Convenience overload when no user preference is available.
     */
    public static Locale resolveFromTenant(String tenantDefault,
                                            HttpServletRequest request) {
        return resolve(null, tenantDefault, request);
    }

    private static boolean isSupported(Locale locale) {
        return HEADER_RESOLVER.getSupportedLocales().contains(locale)
                || locale.getLanguage().equals("en");
    }
}
