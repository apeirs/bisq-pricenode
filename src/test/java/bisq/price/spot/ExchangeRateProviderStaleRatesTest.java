/*
 * This file is part of Bisq.
 *
 * Bisq is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or (at
 * your option) any later version.
 *
 * Bisq is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE. See the GNU Affero General Public
 * License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with Bisq. If not, see <http://www.gnu.org/licenses/>.
 */

package bisq.price.spot;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.StandardEnvironment;

import java.time.Duration;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ExchangeRateProviderStaleRatesTest {

    @Test
    public void maybeClearStaleRates_removesStaleAndZeroTimestampRates() {
        ExchangeRateProvider provider = new ExchangeRateProvider(new StandardEnvironment(),
                "TEST", "test", Duration.ofMinutes(1)) {
            @Override
            public Set<ExchangeRate> doGet() {
                return Set.of();
            }
        };
        long now = System.currentTimeMillis();
        ExchangeRate fresh = new ExchangeRate("USD", 100000, now, "TEST");
        ExchangeRate stale = new ExchangeRate("EUR", 90000, now - Duration.ofHours(1).toMillis(), "TEST");
        ExchangeRate zeroTimestamp = new ExchangeRate("GBP", 80000, 0L, "TEST");
        provider.put(Set.of(fresh, stale, zeroTimestamp));

        provider.maybeClearStaleRates();

        assertEquals(Set.of(fresh), provider.get());
    }
}
