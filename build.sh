#!/bin/bash
mkdir -p ./byt3_out
rm ./byt3_out/*
./gradlew clean
./gradlew chiseledBuild

for dir in ./versions/*/; do
  ver=$(basename "$dir")
  path=$(ls ./versions/"$ver"/build/libs/byt3plugin-*.jar)
  filename=$(basename "$path")
  filename=${filename%.jar}
  echo "copying byt3 plugin $ver to byt3_out!"
  cp "$path" "./byt3_out/$filename-$ver.jar"
done