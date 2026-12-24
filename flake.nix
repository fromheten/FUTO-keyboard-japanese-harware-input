{
  description = "Build environment for this FUTO Keyboard fork";

  inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";

  outputs =
    { nixpkgs, ... }:
    let
      systems = [
        "x86_64-linux"
        "aarch64-linux"
      ];
      forEachSystem = nixpkgs.lib.genAttrs systems;

      # Google publishes the SDK and NDK binaries for x86_64 Linux only. On
      # aarch64-linux they run through binfmt emulation (boot.binfmt.
      # emulatedSystems or extra-platforms), while the JDK stays native.
      androidPackages = import nixpkgs {
        system = "x86_64-linux";
        config = {
          allowUnfree = true;
          android_sdk.accept_license = true;
        };
      };

      # Versions from build.gradle and .ci/Dockerfile.
      buildToolsVersion = "35.0.0";
      androidComposition = androidPackages.androidenv.composeAndroidPackages {
        platformVersions = [ "35" ];
        buildToolsVersions = [ buildToolsVersion ];
        includeNDK = true;
        ndkVersions = [ "28.2.13676358" ];
        cmakeVersions = [ "3.22.1" ];
        includeEmulator = false;
        includeSystemImages = false;
        includeSources = false;
      };
      androidSdk = androidComposition.androidsdk;
      androidHome = "${androidSdk}/libexec/android-sdk";
    in
    {
      devShells = forEachSystem (
        system:
        let
          pkgs = nixpkgs.legacyPackages.${system};
        in
        {
          default = pkgs.mkShell {
            packages = [
              pkgs.jdk21
              # build.gradle's updateLocales task runs a Python script before every build.
              pkgs.python3
              # The swipe models in java/assets/futo-swipe are LFS objects.
              pkgs.git-lfs
              androidSdk
            ];
            JAVA_HOME = pkgs.jdk21.home;
            ANDROID_HOME = androidHome;
            ANDROID_SDK_ROOT = androidHome;
            ANDROID_NDK_HOME = "${androidHome}/ndk/28.2.13676358";
            # The aapt2 that the Android Gradle Plugin fetches from Maven
            # expects an FHS dynamic linker; use the SDK's patched one.
            GRADLE_OPTS = "-Dorg.gradle.project.android.aapt2FromMavenOverride=${androidHome}/build-tools/${buildToolsVersion}/aapt2";
          };
        }
      );
    };
}
