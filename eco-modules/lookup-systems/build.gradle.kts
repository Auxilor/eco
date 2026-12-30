dependencies {
    compileOnly("com.github.LoneDev6:API-ItemsAdder:2.4.7")
    compileOnly("com.nexomc:nexo:1.19.1") {
        exclude(group = "*", module = "*")
    }
    compileOnly("net.momirealms:craft-engine-core:26.6.2")
    compileOnly("net.momirealms:craft-engine-bukkit:26.6.2")
    compileOnly("net.momirealms:custom-fishing:2.3.20")
    compileOnly("com.arcaniax:HeadDatabase-API:1.3.2")
    compileOnly("io.lumine:Mythic:5.11.1")
    compileOnly("io.lumine:LumineUtils:1.21-SNAPSHOT")
    compileOnly("com.github.jojodmo:ItemBridge:b0054538c1")

    // Whole plugins rather than APIs, so only the artifact itself is wanted
    listOf(
        "io.th0rgal:oraxen:1.185.0"
    ).forEach { compileOnly(it) { isTransitive = false } }
}
