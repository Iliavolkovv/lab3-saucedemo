#!/bin/sh
set -eu
./mvnw -B -ntp allure:report
.allure/allure-2.34.1/bin/allure generate target/allure-results --single-file --clean -o target/html
