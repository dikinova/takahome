

  sudo rm -rf out*.tmp || true

  sudo rm -rf tmp/tmp* || true

  sudo rm -rf ./installer/build/* || true

  sudo rm -rf ./build/* || true

  ./gradlew clean

