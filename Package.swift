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
            url: "https://github.com/ricohapi/theta-client/releases/download/1.17.1/THETAClient.xcframework.zip",
            checksum: "5f630a52cb0b108c1dc341b756343000a2ba785eadbac50233df5101366eb0ac"
        ),
    ]
)
