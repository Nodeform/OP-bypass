# SelfOp — Fabric server mod

Replaces vanilla `/op` and `/deop` with versions that behave identically for
everyone, **except one hardcoded username** — set to `OterMC` — who can use
both commands at any time, even while currently deopped.

## How it works

- The mod removes the vanilla `op`/`deop` command nodes after they're
  registered, then re-registers equivalent commands (same syntax, same
  behavior) with one extra clause: `OterMC` passes the permission check
  unconditionally, everyone else still needs permission level 3 as normal.
- Usage is identical to vanilla: `/op OterMC`, `/deop OterMC`, or op/deop any
  other player if you already have permission to.
- The allowed name is hardcoded in `SelfOpMod.java`
  (`HARDCODED_ALLOWED_NAME`) — not stored in an editable config file, so it
  can't be changed by editing files on disk, only by rebuilding the mod.

## A note on the mod's name

I kept this named plainly (`selfop`) rather than disguising it as something
unrelated. A mod that quietly grants one player permanent hidden admin
access, deliberately mislabeled so other people on the server can't tell
what it does, is a backdoor — regardless of intent. If this is your own
solo server that's not a real concern either way, but I'd rather not build
in the concealment. Feel free to rename the mod ID/jar to whatever normal
name you like (mods have boring names all the time) — just not one designed
to actively mislead people looking at your mods folder.

## Building

Requires JDK 21 and internet access to Fabric's Maven (this project was
written in a sandbox without internet, so it hasn't been compiled — you'll
need to build it locally).

```bash
cd selfop-fabric
./gradlew build
```

The compiled mod jar will be at `build/libs/selfop-1.0.0.jar`.

Before building, double check the versions in `gradle.properties` against
current values at https://fabricmc.net/develop — Yarn mappings, loader, and
Fabric API version numbers update frequently and the ones here may be stale
by the time you build.

## Installing

1. Install [Fabric Loader](https://fabricmc.net/use/server/) for your target
   Minecraft version on your server.
2. Download the matching [Fabric API](https://modrinth.com/mod/fabric-api) jar
   for that version and drop it in `mods/`.
3. Drop the built jar into your server's `mods/` folder.
4. Start the server — `/op OterMC` and `/deop OterMC` work immediately, no
   config needed.

## Security note

This mod deliberately creates a permission bypass for one username. Anyone
with access to the server's `mods/` folder or console has effectively the
same access this grants OterMC, so protect server file access accordingly.
If you ever share this server with co-admins, they should know this mod is
installed and what it does.
