# Build and Run

## Requirements

- JDK 21 or newer
- Gradle 9

## Build

From the repository root:

```
gradle build
```

This compiles `ipmanager-core` and `ipmanager-application`. The other modules
are not part of the build yet.

## Clean

```
gradle clean
```

Build output goes to each module's `build/` folder and is ignored by git.

## Core utilities

- `IPAddress` and `MacAddress` parse and normalize addresses and throw
  `InvalidAddressException` on bad input.
- `CidrUtils` works with blocks such as `192.168.1.0/24`: network and broadcast
  address, usable host count, and whether an address is inside the block.
- `Validators` checks IPv4 strings and domain names.
