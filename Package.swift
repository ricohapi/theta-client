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
            url: "https://github.com/ricohapi/theta-client/releases/download/1.16.0-test.2/THETAClient.xcframework.zip",
            checksum: "e1d818c96c5f2097b70ace539a53c9ea71642b54d151a0739afb920e8163ac80"
        ),
    ]
)
