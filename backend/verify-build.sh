#!/bin/sh
# BE05: comparar dois builds limpos do mesmo código e ambiente.
set -eu
cd "$(dirname "$0")"
artifact=target/dvm-os-0.1.0.jar
./mvnw -B -ntp clean verify
first=$(sha256sum "$artifact")
./mvnw -B -ntp -o clean verify
second=$(sha256sum "$artifact")
printf '%s\n' "$first" "$second"
test "$first" = "$second"
