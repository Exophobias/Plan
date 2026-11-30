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
package com.djrapitops.plan.delivery.webserver.resolver.json;

import com.djrapitops.plan.delivery.web.resolver.request.*;
import com.djrapitops.plan.delivery.webserver.http.WebServer;
import com.djrapitops.plan.identification.*;
import com.djrapitops.plan.referrals.ReferralAnalyticsSvc;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReferralsJSONResolverTest {
    private final WebServer web = mock(WebServer.class);
    private final Identifiers identifiers = mock(Identifiers.class);
    private final ReferralAnalyticsSvc service = mock(ReferralAnalyticsSvc.class);
    private final ReferralsJSONResolver resolver = new ReferralsJSONResolver(identifiers,service,() -> web);
    private Request request(String... grants) {
        return new Request("GET","/v1/referrals?server=1",new WebUser("staff",UUID.randomUUID(),"staff",List.of(grants)),Map.of());
    }
    @Test void publicModeRejectsEvenExplicitPermissionsWhenResolveCalledDirectly() {
        when(web.isAuthRequired()).thenReturn(false);
        assertEquals(403,resolver.resolve(request("page.server.referrals","access.server")).orElseThrow().getCode());
        verifyNoInteractions(service);
    }
    @Test void anonymousSelfAndParentPagePermissionsDoNotGrantReferralAccess() {
        when(web.isAuthRequired()).thenReturn(true);
        for (Request req : List.of(request("page","access.server"),request("page.server","access.server"),request("page.player","access.player.self"),
                new Request("GET","/v1/referrals?server=1",null,Map.of()))) {
            assertEquals(403,resolver.resolve(req).orElseThrow().getCode());
        }
        verifyNoInteractions(service);
    }
    @Test void explicitReferralPermissionStillRequiresServerAccess() {
        when(web.isAuthRequired()).thenReturn(true);
        assertEquals(403,resolver.resolve(request("page.server.referrals")).orElseThrow().getCode());
    }
    @Test void authenticatedResponseKeepsNullsPrivateAndCorrectServerScope() {
        when(web.isAuthRequired()).thenReturn(true); UUID server = UUID.randomUUID();
        when(identifiers.getServerUUID(any(Request.class))).thenReturn(ServerUUID.from(server));
        Map<String,Object> output = new HashMap<>(); output.put("rate",null);
        when(service.report(server)).thenReturn(output);
        var response = resolver.resolve(request("page.server.referrals","access.server")).orElseThrow();
        assertEquals(200,response.getCode()); assertEquals("{\"rate\":null}",response.getAsString());
        assertEquals("private, no-store",response.getHeaders().get("Cache-Control"));
        verify(service).report(server);
    }
    @Test void unknownServerCannotFallBackToAnotherServersCachedData() {
        when(web.isAuthRequired()).thenReturn(true); UUID server = UUID.randomUUID();
        when(identifiers.getServerUUID(any(Request.class))).thenReturn(ServerUUID.from(server));
        when(service.report(server)).thenThrow(new IllegalArgumentException());
        assertEquals(400,resolver.resolve(request("page.server.referrals","access.server")).orElseThrow().getCode());
    }
    @Test void collectionFailureDoesNotReturnConvincingZeroMeasurements() {
        when(web.isAuthRequired()).thenReturn(true); UUID server = UUID.randomUUID();
        when(identifiers.getServerUUID(any(Request.class))).thenReturn(ServerUUID.from(server));
        when(service.report(server)).thenThrow(new IllegalStateException());
        assertEquals(503,resolver.resolve(request("page.server.referrals","access.server")).orElseThrow().getCode());
    }
}
