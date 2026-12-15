# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

The changelog starts with version 1.7.0.
Changes to prior versions can be found on the [Github release page](https://github.com/cryptomator/integrations-api/releases).

## [Unreleased](https://github.com/cryptomator/integrations-api/compare/1.11.0...HEAD)

No changes yet.


## [1.11.0](https://github.com/cryptomator/integrations-api/releases/tag/1.11.0) - 2026-12-15

### Changed
* The `cryptomator.updateMechanism` system property accepts a comma-separated list of class names; `UpdateMechanism.get()` returns the first one that is available
* `IntegrationsLoader.loadSpecific(...)` only returns a service provider that is supported on the current operating system and passes its `@CheckAvailability` checks
* Updated dependencies:
  - `com.fasterxml.jackson.core:jackson-databind` from `2.21.8` to `2.21.9`


## [1.10.1](https://github.com/cryptomator/integrations-api/releases/tag/1.10.1) - 2026-11-06

### Changed
* Updated dependencies:
  - `com.fasterxml.jackson.core:jackson-databind` from `2.21.7` to `2.21.8`

### Fixed
* `DownloadUpdateMechanism` reports a malformed asset digest as `UpdateFailedException` instead of `IllegalArgumentException`

### Security
* `DownloadUpdateMechanism` rejects assets whose name is not a plain file name, preventing the download from being written outside of its temporary working directory


## [1.10.0](https://github.com/cryptomator/integrations-api/releases/tag/1.10.0) - 2026-10-13

### Added
* Let providers report when a mount terminates, whether unmounted through the API or not, via `Mount#whenTerminated()` and `MountCapability.WHEN_TERMINATED` ([#105](https://github.com/cryptomator/integrations-api/pull/105))


## [1.9.1](https://github.com/cryptomator/integrations-api/releases/tag/1.9.1) - 2026-09-28

### Changed
* Updated dependencies:
  - (downgrade) `com.fasterxml.jackson.core:jackson-databind` from `2.22.0` to `2.21.6` (2.21.x is LTS)
  - `org.slf4j:slf4j-api` from `2.0.18` to `2.0.20`


## [1.9.0](https://github.com/cryptomator/integrations-api/releases/tag/1.9.0) - 2026-06-22

### Changed
* Cache the plugin directory class loader ([#88](https://github.com/cryptomator/integrations-api/pull/88))
* Use Maven Wrapper (bb7dafc8bd31889eeabeaa838b2630969ca11bf0)
* Updated dependencies:
  - `org.slf4j:slf4j-api` from `2.0.17` to `2.0.18`


## [1.8.0](https://github.com/cryptomator/integrations-api/releases/tag/1.8.0) - 2026-03-12

### Added
* Experimental [Update API](https://github.com/cryptomator/integrations-api/blob/a522f36cf45884127e2431dd18222391669d5992/src/main/java/org/cryptomator/integrations/update/UpdateMechanism.java) (#72)

### Fixed
* Fixed plugin loading/discovery active even if pluginDir property is not set ([#86](https://github.com/cryptomator/integrations-api/pull/86))

### Changed
* **[BREAKING]** Updated required build JDK to 25 ([#73](https://github.com/cryptomator/integrations-api/pull/73))
* Pin version of GitHub actions in CI ([#87](https://github.com/cryptomator/integrations-api/pull/87))


## [1.7.0](https://github.com/cryptomator/integrations-api/releases/tag/1.7.0) - 2025-09-17

### Changed
* **[BREAKING]** Updated required build JDK to 21 (a88fa29d9cc05a0e39ab15420517d0f25cff6f35)
