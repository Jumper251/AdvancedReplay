# Contributing
All Contributions are welcome!

For code style, refer to the Google Java Style Guide:  
https://google.github.io/styleguide/javaguide.html  
Generally, you can use IntelliJ's default formatting (Ctrl+Alt+L).

## Development server
`./gradlew runServer` builds the plugin and starts a Paper server from `./run` with the plugin
and ProtocolLib installed. The EULA is accepted automatically by the task.

Pass `-PrunServerMinecraftVersion=<version>` to test another Minecraft version,
`-PrunServerJava=<path>` to choose the Java installation used for the server and
`-PrunServerProtocolLibJar=<path>` to use a specific ProtocolLib build.
