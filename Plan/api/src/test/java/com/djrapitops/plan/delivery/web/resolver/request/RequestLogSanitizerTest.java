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

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class RequestLogSanitizerTest {
    @Test void authenticationUrisOmitQueriesButAnalyticsQueriesRemain() {
        assertEquals("/auth/forum/callback", RequestLogSanitizer.uri("/auth/forum/callback?code=secret&state=private"));
        assertEquals("https://plan.example/auth/login", RequestLogSanitizer.uri("https://plan.example/auth/login?password=secret"));
        assertEquals("/player/example?raw=true", RequestLogSanitizer.uri("/player/example?raw=true"));
    }

    @Test void requestDiagnosticsRedactCredentialsWithoutMutatingRequest() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Cookie", "auth=COOKIE_SECRET");
        headers.put("AUTHORIZATION", "Bearer BEARER_SECRET");
        headers.put("Accept", "application/json");
        Request request = new Request("GET", "/auth/forum/callback?code=CODE_SECRET&state=STATE_SECRET", null, headers);
        String diagnostic = request.toString();
        assertFalse(diagnostic.contains("COOKIE_SECRET"));
        assertFalse(diagnostic.contains("BEARER_SECRET"));
        assertFalse(diagnostic.contains("CODE_SECRET"));
        assertFalse(diagnostic.contains("STATE_SECRET"));
        assertTrue(diagnostic.contains("application/json"));
        assertEquals("auth=COOKIE_SECRET", request.getHeader("Cookie").orElseThrow(AssertionError::new));
    }
}
