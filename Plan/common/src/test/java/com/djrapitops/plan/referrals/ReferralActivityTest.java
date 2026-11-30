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

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ReferralActivityTest {
    @BeforeEach void enable() { ReferralCapture.pause(true,0); ReferralCapture.pause(false,0); }
    @AfterEach void reset() { ReferralCapture.pause(true,System.currentTimeMillis()); }
    @Test void intervalsKeepActualAfkBoundaries() {
        ReferralActivity activity = new ReferralActivity(0);
        activity.classified(50,true); activity.classified(100,false); activity.classified(150,true);
        assertEquals(2,activity.snapshot().intervals().size());
        assertEquals(new ReferralActivity.Interval(100,150),activity.snapshot().intervals().get(1));
    }
    @Test void briefPauseBetweenCollectorRunsCannotBackfillFixtureActivity() {
        ReferralActivity activity = new ReferralActivity(0);
        activity.classified(50,true); ReferralCapture.pause(true,60); ReferralCapture.pause(false,100);
        activity.classified(150,true);
        assertEquals(java.util.List.of(new ReferralActivity.Interval(0,50),new ReferralActivity.Interval(100,150)),activity.snapshot().intervals());
    }
    @Test void pausedCaptureIsEmptyAndRepeatedAdmissionDoesNotResetEpoch() {
        ReferralCapture.pause(true,10); ReferralActivity activity = new ReferralActivity(10); activity.classified(100,true);
        assertTrue(activity.snapshot().intervals().isEmpty());
        ReferralCapture.pause(false,100); long generation = ReferralCapture.state().generation(); ReferralCapture.pause(false,200);
        assertEquals(generation,ReferralCapture.state().generation()); assertEquals(100,ReferralCapture.state().changedAt());
    }
    @Test void boundedHistoryOverflowFailsClosed() {
        ReferralActivity activity = new ReferralActivity(0);
        for (int i=1;i<33000;i++) activity.classified(i,i%2==0);
        assertFalse(activity.snapshot().valid()); assertTrue(activity.snapshot().intervals().size()<=16384);
    }
    @Test void backwardClockDoesNotCreateActivity() {
        ReferralActivity activity = new ReferralActivity(100); activity.classified(99,true);
        assertFalse(activity.snapshot().valid()); assertTrue(activity.snapshot().intervals().isEmpty());
    }
}
