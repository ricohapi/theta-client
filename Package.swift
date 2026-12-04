// swift-tools-version:5.9
import PackageDescription

let package = Package(
    name: "THETAClient",
    platforms: [
        .iOS(.v15),
    ],
    products: [
        .library(name: "THETAClient", targets: ["THETAClient"]),
    ],
    targets: [
        // url and checksum are updated by .github/workflows/publish-release.yaml on each release
        // (checksum: swift package compute-checksum THETAClient.xcframework.zip)
        .binaryTarget(
            name: "THETAClient",
            url: "https://github.com/ricohapi/theta-client/releases/download/1.17.0/THETAClient.xcframework.zip",
            checksum: "e0009c729a879a2dcf9e523f76379360ec922c9356b145551cb8b98ecac45f42"
        ),
    ]
)
