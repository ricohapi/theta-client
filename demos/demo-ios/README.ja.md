# iOS demo for theta-client

A simple sample iOS application using [theta-client](https://github.com/ricohapi/theta-client).

## 目的

* Theta clientを使う開発者に、簡単な実例を示す

## Functions

* List photos in Theta.
* View sphere photo in Theta.
* Take a photo with Theta.

## 設計方針

* UIの簡潔な記述ができる[SwiftUI](https://developer.apple.com/jp/xcode/swiftui/)を使う

## 留意点

* bundle id、signature情報はご自身のものに変更ください。
* theta-clientはSwift Package Managerで参照している（以前はCocoaPodsを使用していた）。
  Xcodeで`SdkSample.xcodeproj`を開くと、パッケージが自動で解決される。
  * パッケージ: `https://github.com/ricohapi/theta-client`（1.17.0以上）
  * 解決されない場合は、Xcodeの`File` → `Packages` → `Resolve Package Versions`を実行すること。
