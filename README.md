# Jewish Survival (Fabric, Minecraft 1.21.11)

Survival mechanics inspired by Jewish practice. Every rule is optional and configurable; each player picks their own level of observance.

## Build
Requires Java 25 to run Gradle 9 (the mod itself targets Java 21).

    ./gradlew build        # jar appears in build/libs/jewish-survival-1.0.0.jar

Or push to GitHub: the included workflow builds it and uploads the jar as an artifact (Actions tab).
Install: put the jar and Fabric API 0.141.7+1.21.11 in `.minecraft/mods` (Fabric Loader 0.18+).

## Play
- You get an **Observance Journal** on first join (right-click, or `/jewish`). Tabs: Today, Settings, Progress.
- **Calendar**: real Hebrew calendar rules, one Minecraft day = one calendar day. Days begin at sunset (tick 12000); Shabbat and festivals end at nightfall (tick 13000 by default). The world starts on 18 Elul 5786 (`startDate` in the config).
- **Shabbat / festivals**: restrictions depend on your *difficulty*: Off, Gentle (crafting, smelting), Traditional (+ mining, building, fire, farming), Strict (everything incl. redstone, hunting, fishing, trading) or Custom (toggle each rule in the journal). Creative players are exempt. **Protecting life overrides everything**: low health, burning, drowning or hostile mobs nearby lift restrictions. Cooking food is allowed on festivals (not Shabbat or Yom Kippur), as in tradition. Study, eating, walking and opening chests are always allowed.
- **Kosher**: tags `jewishsurvival:meat`, `dairy`, `not_kosher`, `chametz` (datapack-editable). Modes: Off, Track, Sickness (default), Prevent. Meat and dairy need a waiting time between them. Hover any food to see its classification, or use the **Inspection Lens** (lens in one hand, food in the other). Fish is pareve.
- **Holidays** (use `/jewish jump <holiday>` as an operator to test):
  - Rosh Hashanah: shofar + apple and honey
  - Yom Kippur: fast until nightfall (eating when hungry or hurt is exempt), tzedakah counts double
  - Sukkot: eat inside a sukkah (schach roof within 4 blocks above, walls on 3 sides), shake lulav and etrog
  - Hanukkah: menorah (flint and steel, after sunset; lights = night number), dreidel, sufganiyot; light all 8 nights for the advancement
  - Purim: read the Megillah, give hamantaschen to a villager
  - Passover: chametz is refused; eat matzah on the first night
  - Shavuot: study on the holiday, dairy foods
  - Shabbat: candles before sunset, challah, kiddush cup, Havdalah (relight candles after Shabbat)
- **Observance level**: points from observed days, kosher meals, holidays and tzedakah give Curious, Learner, Practitioner, Steadfast, Devoted. There are 13 advancements.

## Configuration
`config/jewishsurvival.json`: startDate, dayOffset, diaspora (two-day festivals), nightfallDelayTicks, reminders, allowPlayerSettings, lockSettingsOnRestDays, giveJournalOnFirstJoin, defaultDifficulty, defaultKosherMode, meatToDairyTicks, dairyToMeatTicks.
Commands: `/jewish`, `/jewish status`, `/jewish level <off|gentle|traditional|strict|custom>`, `/jewish kosher <off|track|sickness|prevent>`, `/jewish jump <shabbat|holiday>` (op).

## Notes
Blocks, items and recipes are in `ModContent` and `src/main/resources/data`. Assets are generated simple textures; replace the PNGs freely.
