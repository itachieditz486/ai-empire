# Orbital+ compatibility decision

Orbital+ is intentionally NOT bundled into AI Empires SMP and is NOT a required dependency.

Install Orbital+ separately in the Minecraft `mods` folder when you want its own Orbital systems, remotes, cannons/strikes, and related features. AI Empires is designed to run without it. This avoids duplicating Orbital+ functionality, avoids coupling the civilization simulation to an unrelated combat/tool mod, and lets the player configure Orbital+ independently.

The uploaded Orbital+ build identifies itself as Fabric `fabric-1.4-mc1.21.11`, requires Minecraft `~1.21.11`, Java 21+, Fabric Loader `>=0.19.5`, and Fabric API. Compatibility must still be tested in the same instance with the exact Fabric API and loader versions used by the player.

AI Empires will not copy Orbital+ code or assets. Its license is ARR. The project only documents optional coexistence and will not alter Orbital+ settings or grant special remotes automatically.
