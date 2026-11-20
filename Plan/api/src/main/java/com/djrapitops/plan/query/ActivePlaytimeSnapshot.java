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
package com.djrapitops.plan.query;

/** Immutable observation. Durations and observedAt are milliseconds; UUIDs are supplied to the query. */
public final class ActivePlaytimeSnapshot {
    private final long activePlaytime;
    private final long observedAt;
    private final boolean online;
    public ActivePlaytimeSnapshot(long activePlaytime, long observedAt, boolean online) {
        if (activePlaytime < 0 || observedAt <= 0) throw new IllegalArgumentException("Invalid activity snapshot");
        this.activePlaytime = activePlaytime;
        this.observedAt = observedAt;
        this.online = online;
    }
    public long activePlaytime() { return activePlaytime; }
    public long observedAt() { return observedAt; }
    public boolean online() { return online; }
}
