dependencies {
    // Provided by the server
    compileOnly("com.google.code.gson:gson:2.13.2")

    // The ledger tests run against the sqlite bookkeeping store too.
    testImplementation("org.xerial:sqlite-jdbc:3.51.0.0")
    testImplementation("com.zaxxer:HikariCP:7.0.2")
}
