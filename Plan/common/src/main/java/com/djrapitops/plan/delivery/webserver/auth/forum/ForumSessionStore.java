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

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

public interface ForumSessionStore {
    record Session(ForumIdentity identity, String configHash, long expires) {}
    Optional<Session> find(String cookieHash) throws IOException;
    void save(String cookieHash, Session session) throws IOException;
    void remove(String cookieHash) throws IOException;
    void removeAll() throws IOException;
    default String playerName(UUID uuid) throws IOException { return uuid.toString(); }
    /** Empty means no linked local account; ambiguous or invalid mappings must throw. */
    default Optional<ForumPermissions> linkedPermissions(UUID uuid) throws IOException { return Optional.empty(); }
    /** Empty means the configured group is missing; invalid or ambiguous groups must throw. */
    default Optional<ForumPermissions> groupPermissions(String group) throws IOException { return Optional.empty(); }
}
