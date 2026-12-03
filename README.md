# Legacy Pearl Engine — starter 0.1.0
Client-only Fabric mod for Minecraft 1.21.11. Press P to open settings (rebind in Controls). Shows horizontal direction toward up to three newest observed pearls. Purple = in flight, yellow = estimated disappearance location, not a confirmed collision. The server may not expose ownership; unknown pearls can be hidden, but may include your own when enabled. No trajectory physics prediction or exact teleport confirmation. Only use on servers that permit this HUD.

Build using the supplied GitHub Actions workflow (Java 21, Gradle 9.2.1). The output is `build/libs/legacy-pearl-engine-0.1.0.jar`. Install Fabric Loader 0.18.2 or newer and Fabric API for 1.21.11. Source is an uncompiled starter; verify Actions and test locally before distributing.
