# AI Empires SMP — V0.1 Foundation

**Target:** Minecraft Java 1.21.11 · Fabric · Java 21

This is the first source prototype for TheSilentDemon's AI Empires SMP project.
It is a singleplayer-first foundation with multiplayer-safe server-side chat routing.

## Included in this prototype

- Ordinary Minecraft chat addressing: `Yassine, ...`, `My Empire, ...`, `My Civilization, ...`, `My Great Army, ...`.
- The original chat message remains visible to nearby players. Only the addressed persona replies.
- Nearby players in the same dimension can hear the AI reply; conversation lines are stored as shared context.
- Optional OpenRouter chat completion. The API key is read locally from `config/ai-empires.json`.
- A world-save JSON file for recent chat memory, chronicle entries and wanted-star state.
- Autonomous diplomatic/relationship chronicle events on a configurable interval.
- Wanted-star state, decay timer and a small upper-left HUD display foundation.
- GitHub Actions workflow that builds a remapped mod JAR on push or manual run.

## Important prototype limits

This is **not yet the complete promised civilization simulation**. V0.1 does not yet spawn persistent physical NPC citizens, build cities, create dimensions, navigate NPCs to destinations, execute gathering/building tasks, or implement full diplomacy/economy. The chat AI is explicitly instructed not to pretend those actions have happened. The wanted service is a state/UI foundation; gameplay crime triggers and patrol behavior are future work.

The initial autonomous events are lightweight chronicle events, not full autonomous AI agents. The next milestones are physical NPCs and leaders, task execution, civilization state machines, structures/world generation, map/travel UI, and more complete scenario tools.

## Build

Use Java 21 and Gradle 8.14.3:

```bash
gradle build
```

The remapped JAR is generated under `build/libs/`.

The GitHub Actions workflow in `.github/workflows/build.yml` builds the JAR automatically. No local Gradle installation is required if the source is pushed to GitHub and Actions are enabled.

## OpenRouter setup

Start the game once, then edit `config/ai-empires.json`:

```json
{
  "openrouter_api_key": "",
  "model": "openai/gpt-4o-mini",
  "ai_enabled": true,
  "chat_cooldown_seconds": 4,
  "listener_radius_blocks": 48,
  "side_story_interval_ticks": 12000,
  "wanted_decay_minutes": 8
}
```

Keep your API key private. Do not paste it into public chat, GitHub commits, screenshots, or videos.

## Chat examples

```text
Yassine, what happened at the council?
My Empire, we need a trade agreement.
My Civilization, remember what the envoy said.
My Great Army, gather for a meeting.
```

The last example is treated as a group-addressed conversation in this prototype; it does not physically move or command units yet. Nearby listeners receive the addressed reply as context, but they do not all generate replies.

## Orbital+ is optional and separate

Orbital+ is not bundled and is not required by AI Empires. If you want its own remotes, cannons/strikes, and related systems, install the Orbital+ JAR separately in the same Fabric `mods` folder. AI Empires will not take over or modify Orbital+ controls. See `docs/ORBITAL_PLUS.md`. Compatibility in a real game instance still needs testing.

## Realm design seed

`src/main/resources/realms.json` describes original Overworld civilizations and separate Nether/End ruling realms. It is a configuration/design seed for later world generation; V0.1 does not yet spawn their rulers or build their capitals. Your first-episode story remains optional and does not define the generated sandbox.

## Design direction

The world is intended to be newly generated and original, with multiple Overworld civilizations plus distinct Nether and End realms. Unstable Kingdoms is a reference for ideas such as a compact wanted HUD, travel/map presentation, and kingdom identity; its ARR code/assets are not bundled. Orbital+ is also ARR and is not bundled. VexBot is not yet integrated in this prototype; its PvP-focused behavior needs separate compatibility and scope review before any integration decision.

## License

This prototype's original source is MIT licensed. Third-party mods and assets are not included.

## Starter realm concepts

`src/main/resources/civilizations.json` contains the original initial realm concepts: three Overworld civilizations, one Nether realm, and one End realm. These are design seeds for the upcoming world-generation and NPC milestones; V0.1 does not yet place their capitals or rulers into the world.

## Wanted system scope in V0.1

The compact five-star HUD, saved wanted state, and gradual decay foundation are included. The API method `WantedService.addHeat(...)` is ready for future reputation/crime hooks. V0.1 does not yet detect player actions or spawn pursuers. Future enforcement is planned as non-violent patrol/escort gameplay rather than combat.
