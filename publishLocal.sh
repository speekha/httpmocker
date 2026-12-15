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

./gradlew clean mocker-bom:publishToMavenLocal mocker-core:publishToMavenLocal mocker-okhttp:publishToMavenLocal mocker-ktor:publishToMavenLocal mocker-webview:publishToMavenLocal jackson-adapter:publishToMavenLocal gson-adapter:publishToMavenLocal moshi-adapter:publishToMavenLocal custom-adapter:publishToMavenLocal kotlinx-adapter:publishToMavenLocal sax-adapter:publishToMavenLocal