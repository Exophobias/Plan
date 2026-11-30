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
package com.djrapitops.plan.referrals;

import java.util.UUID;

/** Only joins observed prospectively while collection is admitted can enter the cohort roster. */
public final class ReferralMemberTransaction extends ReferralTables.Tx {
    private final String server, player;
    private final long firstJoin;
    private final ReferralCapture.State gate;
    public ReferralMemberTransaction(UUID server, UUID player, long firstJoin) {
        this.server = server.toString(); this.player = player.toString(); this.firstJoin = firstJoin;
        this.gate = ReferralCapture.state();
    }
    @Override protected void performReferralOperations() {
        if (gate.paused() || firstJoin < gate.changedAt() || ReferralCapture.state().generation() != gate.generation()
                || deleted(player)) return;
        Long existing = one("SELECT first_join FROM " + ReferralTables.MEMBERS + " WHERE server_uuid=? AND uuid=?",
                r -> r.getLong(1), null, server, player);
        if (existing == null) sql("INSERT INTO " + ReferralTables.MEMBERS + " (server_uuid,uuid,first_join) VALUES (?,?,?)", server, player, firstJoin);
        else if (firstJoin < existing) sql("UPDATE " + ReferralTables.MEMBERS + " SET first_join=? WHERE server_uuid=? AND uuid=?", firstJoin, server, player);
    }
}
