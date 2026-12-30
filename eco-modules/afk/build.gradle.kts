dependencies {
    compileOnly("net.essentialsx:EssentialsX:2.21.2") {
        exclude(group = "*", module = "*")
    }
    compileOnly("com.github.Zrips:CMI-API:9.8.6.4") {
        exclude("*", "*")
    }
    compileOnly("com.github.Zrips:CMILib:1.5.8.1") {
        exclude("*", "*")
    }
}
