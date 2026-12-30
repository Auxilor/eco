dependencies {
    // Tests mock eco, whose API references the Bukkit audiences eco provides at runtime.
    testImplementation("net.kyori:adventure-platform-bukkit:4.4.1")
}

tasks {
    test {
        maxHeapSize = "1g"
    }
}
