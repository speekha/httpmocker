#!/bin/sh
#
# Copyright 2019-2026 David Blanc
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#

export ORG_GRADLE_PROJECT_mavenCentralUsername=$1
export ORG_GRADLE_PROJECT_mavenCentralPassword=$2
export ORG_GRADLE_PROJECT_signingInMemoryKeyId=$3
export ORG_GRADLE_PROJECT_signingInMemoryKeyPassword=$4
export ORG_GRADLE_PROJECT_signingInMemoryKey=$5

./gradlew --no-daemon --no-parallel mocker-bom:publish mocker-core:publish mocker-okhttp:publish mocker-ktor:publish mocker-webview:publish jackson-adapter:publish gson-adapter:publish moshi-adapter:publish custom-adapter:publish kotlinx-adapter:publish sax-adapter:publish -Dsnapshot=true -Pkotlin.commonizer.jvmArgs=-Xmx1g -DmavenCentralUsername=$1 -DmavenCentralPassword=$2 -DSIGNING_KEY_ID=$3 -DSIGNING_PASSWORD=$4 -DSIGNING_SECRET_KEY_RING_FILE=$5 --stacktrace