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
package com.djrapitops.plan.community;

import java.util.UUID;

/** Explicit erasure also suppresses pending snapshots; ordinary upkeep does not call this. */
public final class CommunityEraseTransaction extends CommunityTables.Tx {
    private final String player;
    public CommunityEraseTransaction(UUID player) { this.player = player.toString(); }
    @Override protected void performCommunityOperations() {
        if (!deleted(player)) sql("INSERT INTO " + CommunityTables.DELETED + " (uuid) VALUES (?)", player);
        sql("DELETE FROM " + CommunityTables.ACTIVITY + " WHERE uuid=?", player);
        sql("DELETE FROM " + CommunityTables.MEMBERS + " WHERE uuid=?", player);
    }
}
