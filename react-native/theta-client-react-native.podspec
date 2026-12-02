require "json"

package = JSON.parse(File.read(File.join(__dir__, "package.json")))

Pod::Spec.new do |s|
  s.name         = "theta-client-react-native"
  s.version      = package["version"]
  s.summary      = package["description"]
  s.homepage     = package["homepage"]
  s.license      = package["license"]
  s.authors      = package["author"]

  s.platforms    = { :ios => "15.1" }
  s.source       = { :git => "git@github.com:ricohapi/theta-client.git", :tag => "#{s.version}" }

  s.source_files = "ios/**/*.{h,m,mm,swift,cpp}"

  # THETAClient.xcframework is the released file referred by Package.swift (Swift Package Manager).
  # It is bundled in the npm package and embedded into the app by CocoaPods,
  # so that apps need no additional setup for THETAClient.
  # In this repository, run `yarn download-thetaclient` to get it.
  theta_client_framework = "frameworks/THETAClient.xcframework"
  unless File.exist?(File.join(__dir__, theta_client_framework))
    raise "#{theta_client_framework} is not found. Run `yarn download-thetaclient` in react-native."
  end
  s.vendored_frameworks = theta_client_framework

  install_modules_dependencies(s)
end
