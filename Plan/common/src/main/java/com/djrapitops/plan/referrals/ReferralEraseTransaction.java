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

import com.djrapitops.plan.storage.database.queries.QueryStatement;
import java.sql.*;
import java.util.*;
import static com.djrapitops.plan.referrals.ReferralAnalyticsService.Event;

/** Explicit player removal, separate from inactive raw-data upkeep. Tombstones prevent feed resurrection. */
public final class ReferralEraseTransaction extends ReferralTables.Tx {
    private final String player;
    public ReferralEraseTransaction(UUID player) { this.player = player.toString(); }
    @Override protected void performReferralOperations() {
        List<Row> rows = query(new QueryStatement<List<Row>>("SELECT server_uuid,sequence_value,record_json FROM " + ReferralTables.EVENTS) {
            @Override public void prepare(PreparedStatement statement) { }
            @Override public List<Row> processResults(ResultSet results) throws SQLException {
                List<Row> rows = new ArrayList<>();
                while (results.next()) rows.add(new Row(results.getString(1), results.getLong(2), ReferralJournal.JSON.fromJson(results.getString(3), Event.class)));
                return rows;
            }
        });
        Set<String> claims = new HashSet<>();
        for (Row row : rows) if (row.event.claim != null && row.event.claim.newcomerUUID.toString().equals(player)) claims.add(row.event.claim.claimId);
        for (Row row : rows) {
            String claim = row.event.claim != null ? row.event.claim.claimId : row.event.award.claimId;
            if (claims.contains(claim)) sql("DELETE FROM " + ReferralTables.EVENTS + " WHERE server_uuid=? AND sequence_value=?", row.server, row.sequence);
            if (claims.contains(claim)) sql("DELETE FROM " + ReferralTables.LATEST + " WHERE server_uuid=? AND entity_key=?", row.server,
                    row.event.claim != null ? "c:" + claim : "a:" + row.event.award.awardId);
        }
        tombstone(player); claims.forEach(claim -> tombstone("claim:" + claim));
        sql("DELETE FROM " + ReferralTables.MEMBERS + " WHERE uuid=?", player);
        sql("DELETE FROM " + ReferralTables.ACTIVITY + " WHERE uuid=?", player);
    }
    private void tombstone(String value) {
        if (!deleted(value)) sql("INSERT INTO " + ReferralTables.DELETED + " (uuid) VALUES (?)", value);
    }
    private record Row(String server, long sequence, Event event) { }
}
