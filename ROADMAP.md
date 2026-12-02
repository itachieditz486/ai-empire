# AI Empires SMP development status

## V0.1 foundation currently in source
- Fabric mod entrypoints for Minecraft 1.21.11 / Java 21.
- Normal-chat addressing for Yassine and group phrases such as `My Empire` and `My Great Army` (no slash command for conversation).
- Optional OpenRouter response path; API key is read from the local config file, never embedded in source.
- World-save JSON for shared chat memory, chronicle entries and wanted stars.
- Lightweight autonomous chronicle events.
- Compact wanted-star HUD foundation and gradual star decay.
- GitHub Actions workflow to build and upload the remapped JAR.

## Not implemented yet (do not treat as working features)
- Persistent physical VexBot NPC spawning and navigation/task execution.
- Autonomous city generation, building, gathering, economy and full civilization simulation.
- Independent Nether/End world-generation and rulers in the actual game. `realms.json` is currently a design seed only.
- Crime detection, law patrol spawning, wanted-tier reinforcements and arrests.
- Travel Book, compass, world map and dialogue UI screens.
- In-game config screen and automatic VexBot API integration.

## Planned milestones
1. Compile and launch V0.1 on a clean Fabric 1.21.11 instance; fix API/build errors.
2. Add reliable natural-chat intent routing, dimension-scoped memory and listener context.
3. Add leader/citizen NPC entities and VexBot integration after API compatibility tests.
4. Add command-to-action task system (follow, travel, escort, gather, guard, report).
5. Add autonomous diplomacy, rivalries, betrayals, wars and persistent chronicles.
6. Add new-world civilization placement and original structures.
7. Add wanted crime hooks, UI and tiered non-graphic law-enforcement encounters.
8. Add map, compass, travel book and dialogue UI.

## Build validation
The current workspace has Java 21 but no local Gradle installation and no network access to download Gradle or Minecraft/Fabric dependencies. Therefore a local JAR build has not yet been verified. Use the included GitHub Actions workflow to compile it; treat the resulting Actions artifact as the first build candidate, then test it in Minecraft before calling it playable.
