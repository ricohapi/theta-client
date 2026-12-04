# iOS demo for theta-client

A simple sample iOS application using [theta-client](https://github.com/ricohapi/theta-client).

## Objective

* Show developers how to use Theta client.

## Functions

* List photos in Theta.
* View sphere photo in Theta.
* Take a photo with Theta.

## Policy

* Use [SwiftUI](https://developer.apple.com/jp/xcode/swiftui/) that can describe UI simply.

## Note

* Change bundle id and signature to your own.
* theta-client is referred by Swift Package Manager (CocoaPods was used before).
  The package is resolved automatically when `SdkSample.xcodeproj` is opened in Xcode.
  * Package: `https://github.com/ricohapi/theta-client` (1.17.0 or later)
  * If the package is not resolved, execute `File` → `Packages` → `Resolve Package Versions` in Xcode.
