/*
 *  This file is part of Player Analytics (Plan).
 *
 *  Plan is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU Lesser General Public License v3 as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  Plan is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU Lesser General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public License
 *  along with Plan. If not, see <https://www.gnu.org/licenses/>.
 */
package com.djrapitops.plan.delivery.web.resolver.request;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Keeps browser credentials and short-lived authorization grants out of diagnostics. */
public final class RequestLogSanitizer {
    private RequestLogSanitizer() {}

    public static String uri(String uri) {
        if (uri == null) return "non-HTTP request, missing URI";
        int query = uri.indexOf('?');
        if (query >= 0 && uri.substring(0, query).contains("/auth/")) return uri.substring(0, query);
        return uri;
    }

    public static Map<String, String> headers(Map<String, String> headers) {
        Map<String, String> safe = new LinkedHashMap<>();
        headers.forEach((key, value) -> {
            String lower = key.toLowerCase(Locale.ROOT);
            safe.put(key, "cookie".equals(lower) || "authorization".equals(lower) || "proxy-authorization".equals(lower)
                    || "set-cookie".equals(lower) ? "[redacted]" : value);
        });
        return safe;
    }
}
