#!/usr/bin/env bash
set -euo pipefail
gradle :app:assembleDebug :app:assembleDebugAndroidTest --stacktrace
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w br.com.agendaatividades.test/br.com.agendaatividades.AgendaTests | tee /tmp/agenda-tests.txt
grep -q AGENDA_TESTS_OK /tmp/agenda-tests.txt
! grep -q AGENDA_TESTS_FAILED /tmp/agenda-tests.txt
