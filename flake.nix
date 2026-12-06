{
  description = "Company Z Employee Management System";

  inputs = {
    nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
  };

  outputs = {nixpkgs, ...}: let
    systems = [
      "x86_64-linux"
      "aarch64-linux"
      "x86_64-darwin"
      "aarch64-darwin"
    ];

    forAllSystems = nixpkgs.lib.genAttrs systems;
  in {
    devShells = forAllSystems (
      system: let
        pkgs = nixpkgs.legacyPackages.${system};
        jdk = pkgs.jdk21.override {
          enableJavaFX = true;
        };
      in {
        default = pkgs.mkShell {
          packages = [
            jdk
            (pkgs.maven.override {
              jdk_headless = pkgs.jdk21_headless;
            })
            pkgs.git
            pkgs.just
            pkgs.jdt-language-server
            pkgs.google-java-format
          ];

          JAVA_HOME = "${jdk}/lib/openjdk";
        };
      }
    );
  };
}
