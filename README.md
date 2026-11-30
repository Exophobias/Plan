> November 29 Patriam integration through official `8f762485` brings extension flags,
> statistic and death-cause fixes, request executor isolation and dashboard fixes.
> Use the distinct fork API `5.9-R1.4-patriam.9` for Economy and NamelessBridge.
> The fork keeps functional legacy player containers, signed-in UUID checks across
> player views and data routes, and its existing proxy trust and forwarded-address
> rate limiter. Flag data and its cleanup coexist with the fork’s stored graph history
> and both database patches. See `AccessControlTest`, `ProxyModeHttpsTest`,
> `ActivePlaytimeSnapshotTest` and `ExtensionFlagsDatabaseTest`.

> Patriam integration through official `29787c601` (November 19, 2026) retains protected
> forum login, Referrals/Store/Reports, uncapped history and active-playtime snapshots.
> The fork API is independently versioned `5.9-R1.3-patriam.8`; Economy and NamelessBridge
> must use that coordinate. Deprecated extractor entry points remain for binary compatibility.
> Incoming datapoints, timeframe presets and asynchronous preference saves are included.
> SQLite registration migration now detects the username index by its actual column and
> preserves rows plus code uniqueness; repeated migration is a no-op. The contributor-image
> publication workflow runs only in the official upstream repository.
> Permission-filtered command help/denial, cookie clearing on disable and configured-offset
> historical dates remain authoritative. Browser-local DST is not applied to server history.
> Header-based access identity continues to use the configured X-Forwarded-For contract;
> accepting CF-Connecting-IP first requires a separately verified trusted-proxy configuration.

![Player Analytics](https://raw.githubusercontent.com/plan-player-analytics/drawio-diagrams-storage/master/image/header/main-header-Plan.jpg)

[![CI](https://github.com/plan-player-analytics/Plan/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/plan-player-analytics/Plan/actions/workflows/ci.yml)
[![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=com.djrapitops%3APlan&metric=alert_status)](https://sonarcloud.io/dashboard?id=com.djrapitops%3APlan)  
![Java](https://custom-icon-badges.demolab.com/badge/⮞-red?logo=java-white)
[![Lines of Code](https://sonarcloud.io/api/project_badges/measure?project=com.djrapitops%3APlan&metric=ncloc)](https://sonarcloud.io/dashboard?id=com.djrapitops%3APlan)
[![Code coverage](https://sonarcloud.io/api/project_badges/measure?project=com.djrapitops%3APlan&metric=coverage)](https://sonarcloud.io/dashboard?id=com.djrapitops%3APlan)  
![React](https://custom-icon-badges.demolab.com/badge/⮞-blue?logo=react-white)
[![Lines of Code](https://sonarcloud.io/api/project_badges/measure?project=plan-player-analytics_Plan&metric=ncloc)](https://sonarcloud.io/summary/overall?id=plan-player-analytics_Plan)

[Documentation & Tutorials](https://github.com/plan-player-analytics/Plan/wiki) | [Releases](https://github.com/plan-player-analytics/Plan/releases) | [DEV builds](https://github.com/plan-player-analytics/Plan/actions/workflows/ci.yml?query=branch%3Amaster) | [Issues & Suggestions](https://github.com/plan-player-analytics/Plan/issues)

Player Analytics is a fully-fledged solution for the analytics needs of your Minecraft server. A built-in webserver displays insights into different aspects of the server such as Online activity, Playerbase, and how these change over time.

Plan supports multiple different platforms and versions; Spigot, Paper, Fabric, Sponge, SpongeForge, Bungeecord, Velocity, Folia & all derivatives - One jar for all platforms.

This Patriam fork's public API adds
`CommonQueries.fetchActivePlaytimeSnapshot(playerUUID, serverUUID)` for trusted reward eligibility.
It counts completed, pending-storage and online sessions once, subtracts AFK time, and withholds
the current idle gap until an action confirms activity. A per-player session generation guards the
database aggregate against join/logout/storage races; retries and unavailable storage never report
a fabricated zero. Consumers must scope the query to their current server and treat exceptions as
unavailable data. It adds no operator settings and leaves the existing raw-playtime API unchanged.

- [Version 5 Release trailer on Youtube](https://www.youtube.com/watch?v=BS_Ti9zkoRc)

## API

- [Javadocs](https://plan-player-analytics.github.io/Plan/)
- [API documentation](https://github.com/plan-player-analytics/Plan/wiki/APIv5)

[![](https://jitpack.io/v/plan-player-analytics/Plan.svg)](https://jitpack.io/#plan-player-analytics/Plan)

```xml
<repository>
    <id>jitpack</id>
    <url>https://jitpack.io</url>
</repository>

<dependency>
    <groupId>com.github.plan-player-analytics</groupId>
    <artifactId>Plan</artifactId>
    <version>{jitpack version}</version>
    <scope>provided</scope>
</dependency>
```

## Building

You can build the project by running the following in the repository root:
```
cd Plan
./gradlew build
```

- [More information about setting up the project](https://github.com/plan-player-analytics/Plan/wiki/Project-Setup)

## Used Libraries

- **[SBAdmin 2 Template](https://github.com/BlackrockDigital/startbootstrap-sb-admin-2)** | [MIT License](https://opensource.org/licenses/MIT)
- **[Bootstrap](https://getbootstrap.com/)** | [MIT License](https://v4-alpha.getbootstrap.com/about/license/)
- **[HighCharts](https://www.highcharts.com/)** | [Free for non-commercial](https://www.highcharts.com/products/highcharts/#non-commercial)
- **[FullCalendar](https://github.com/fullcalendar/fullcalendar)** | [MIT License](https://datatables.net/license/mit)
- **[Font Awesome Icons](http://fontawesome.io/icons/)** | [SIL Open Font License](http://scripts.sil.org/cms/scripts/page.php?site_id=nrsi&id=OFL)
- **[MaxMind GeoIP2 Country](https://www.maxmind.com/en/geoip2-country-database)** | [MaxMind End User License Agreement (EULA)](https://www.maxmind.com/en/end-user-license-agreement)
- **[Dagger](https://dagger.dev/)** | [Apache-2.0 License](https://github.com/google/dagger/blob/master/LICENSE.txt)
- **[DependencyDownload](https://github.com/Vankka/DependencyDownload)** | [MIT License](https://github.com/Vankka/DependencyDownload/blob/main/LICENSE)

## License

Player Analytics is licensed under LGPL-3 (GNU Lesser General Public License)

- [License](https://github.com/plan-player-analytics/Plan/blob/master/LICENSE)
