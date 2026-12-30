dependencies {
    compileOnly("com.github.MilkBowl:VaultAPI:1.7") {
        exclude(group = "*", module = "*")
    }
    compileOnly("org.black_ixx:playerpoints:3.2.6")
    compileOnly("su.nightexpress.excellenteconomy:ExcellentEconomy:2.8.0")
    compileOnly("su.nightexpress.nightcore:main:2.16.4")
    compileOnly("com.github.Emibergo02:RedisEconomy:4.3.19")
    // UltraEconomy and RoyaleEconomy come from lib/
}
