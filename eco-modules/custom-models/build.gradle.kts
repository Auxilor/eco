dependencies {
    compileOnly("com.ticxo.modelengine:ModelEngine:R4.0.4")
    compileOnly("io.github.toxicity188:bettermodel-bukkit-api:2.2.0") {
        exclude("*", "kotlin-stdlib")
    }
}
