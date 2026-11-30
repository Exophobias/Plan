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
package com.djrapitops.plan.delivery.webserver.auth.forum;

import java.util.UUID;

/** Verified identity returned only by the configured forum's authenticated backchannel. */
public record ForumIdentity(String issuer, String subject, UUID minecraftUUID, String revision,
                            long authTime, int expiresIn, int checkAfter) {
    public boolean sameAccount(ForumIdentity other) {
        return issuer.equals(other.issuer) && subject.equals(other.subject)
                && minecraftUUID.equals(other.minecraftUUID) && revision.equals(other.revision);
    }
}
