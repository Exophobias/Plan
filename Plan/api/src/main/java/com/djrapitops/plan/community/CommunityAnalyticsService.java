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

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.CompletionStage;

/** Trusted fixture isolation for general community activity, independent of referrals. */
public interface CommunityAnalyticsService {
    static CommunityAnalyticsService getInstance() {
        return Optional.ofNullable(Holder.service.get()).orElseThrow(
                () -> new IllegalStateException("Community analytics is not available"));
    }

    /** Immediate observation pause; fixture and recovery intervals remain unknown in reports. */
    void setCollectionPaused(boolean paused);

    /** Called only after the platform confirms a real server shutdown; await before pausing/closing storage. */
    CompletionStage<Void> prepareServerShutdown();

    final class Holder {
        private static final AtomicReference<CommunityAnalyticsService> service = new AtomicReference<>();
        private Holder() { }
        public static void set(CommunityAnalyticsService value) { service.set(value); }
    }
}
