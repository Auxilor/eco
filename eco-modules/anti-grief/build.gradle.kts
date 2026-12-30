dependencies {
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.15")
    compileOnly("com.palmergames.bukkit.towny:towny:0.102.0.9") {
        exclude(group = "com.zaxxer", module = "HikariCP")
    }
    compileOnly("com.bgsoftware:SuperiorSkyblockAPI:2025.2.1")
    compileOnly("net.william278.huskclaims:huskclaims-bukkit:1.5.10")
    compileOnly("net.william278.husktowns:husktowns-bukkit:3.1.4")
    compileOnly("com.intellectualsites.plotsquared:plotsquared-core:7.6.0") {
        isTransitive = false
    }
    compileOnly("com.intellectualsites.plotsquared:plotsquared-bukkit:7.6.0") {
        isTransitive = false
    }
    compileOnly("dev.kitteh:factions:4.4.0")
    compileOnly("com.github.Zrips:Residence:6.0.2.3") {
        exclude(group = "*", module = "*")
    }
    compileOnly("com.github.angeschossen:LandsAPI:7.23.1")

    // Whole plugins rather than APIs, so only the artifact itself is wanted
    listOf(
        "com.github.GriefPrevention:GriefPrevention:16.18.4",
        "com.iridium:IridiumSkyblock:4.1.5",
        "me.chancesd.pvpmanager:pvpmanager:4.0.30",
        "com.sk89q.worldedit:worldedit-bukkit:7.3.10",
        "com.sk89q.worldedit:worldedit-core:7.3.10"
    ).forEach { compileOnly(it) { isTransitive = false } }
}
