dependencies {
    compileOnly(project(":eco-modules:menus"))
    compileOnly(project(":eco-modules:progression"))
    compileOnly(project(":eco-modules:particles"))
    compileOnly("dev.romainguy:kotlin-math:1.6.0")
    compileOnly("com.github.MilkBowl:VaultAPI:1.7") {
        exclude(group = "*", module = "*")
    }
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.15")
    compileOnly("com.gmail.nossr50.mcMMO:mcMMO:2.2.049") {
        exclude(group = "com.sk89q.worldedit", module = "worldedit-core")
        exclude(group = "com.sk89q.worldedit", module = "worldedit-legacy")
    }
    compileOnly("com.ticxo.modelengine:ModelEngine:R4.0.4")
    compileOnly("io.github.toxicity188:bettermodel-bukkit-api:2.2.0") {
        exclude("*", "kotlin-stdlib")
    }
    compileOnly("net.william278.huskclaims:huskclaims-bukkit:1.5.10")
    compileOnly("net.william278.husktowns:husktowns-bukkit:3.1.4")
    compileOnly("com.intellectualsites.plotsquared:plotsquared-core:7.6.0") {
        isTransitive = false
    }
    compileOnly("com.intellectualsites.plotsquared:plotsquared-bukkit:7.6.0") {
        isTransitive = false
    }
    compileOnly("com.github.Zrips:CMI-API:9.8.6.4") {
        exclude("*", "*")
    }
    compileOnly("com.github.Zrips:CMILib:1.5.8.1") {
        exclude("*", "*")
    }
    compileOnly("com.github.angeschossen:LandsAPI:7.23.1")
    compileOnly("com.github.LoneDev6:API-ItemsAdder:2.4.7")
    compileOnly("com.nexomc:nexo:1.19.1") {
        exclude(group = "*", module = "*")
    }
    compileOnly("io.lumine:Mythic:5.11.1")
    compileOnly("io.lumine:LumineUtils:1.21-SNAPSHOT")
    compileOnly("com.github.NuVotifier:NuVotifier:2.7.2")
    compileOnly("dev.aurelium:auraskills-api-bukkit:2.3.3")
    compileOnly("com.github.Zrips:Jobs:v5.2.6.3") {
        exclude(group = "com.bgsoftware", module = "WildStackerAPI")
    }
    compileOnly("net.momirealms:custom-crops:3.6.29")
    compileOnly("net.momirealms:custom-fishing:2.3.20")
    compileOnly("com.artillexstudios:AxTrade:1.21.1")
    compileOnly("com.artillexstudios.axenvoy:AxEnvoy:2.2.1")
    compileOnly("com.github.No-Not-Jaden:NotBounties:1.22.36") {
        isTransitive = false
    }
    compileOnly("net.luckperms:api:5.5")
    compileOnly("com.phoenixplugins.phoenixnpcs:api:1.3.4")
    compileOnly("net.skinsrestorer:skinsrestorer-api:15.11.0")

    // Whole plugins rather than APIs, so only the artifact itself is wanted
    listOf(
        "org.mvplugins.multiverse.inventories:multiverse-inventories:5.0.0",
        "io.th0rgal:oraxen:1.185.0",
        "de.oliver:FancyNpcs:2.4.1",
        "dev.rosewood:rosestacker:1.5.41",
        "com.nisovin.shopkeepers:ShopkeepersAPI:2.26.1",
        "com.sk89q.worldedit:worldedit-bukkit:7.3.10",
        "com.sk89q.worldedit:worldedit-core:7.3.10"
    ).forEach { compileOnly(it) { isTransitive = false } }
}

