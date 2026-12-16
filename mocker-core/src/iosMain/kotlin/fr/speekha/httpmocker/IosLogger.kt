/*
 * Copyright 2019-2026 David Blanc
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package fr.speekha.httpmocker

import kotlin.reflect.KClass

actual fun buildLogger(clazz: KClass<*>): Logger = IosLogger(clazz)

/**
 * iOS logger. Level filtering and output are defined by [LogConfiguration].
 * The configuration is read for each message, so changes apply to loggers that already exist.
 */
class IosLogger(clazz: KClass<*>) : Logger {

    private val className = clazz.simpleName ?: "Unknown"

    override fun debug(message: String) = log(LogLevel.DEBUG, message, null)

    override fun info(message: String) = log(LogLevel.INFO, message, null)

    override fun warn(message: String) = log(LogLevel.WARN, message, null)

    override fun error(message: String, exception: Throwable?) = log(LogLevel.ERROR, message, exception)

    private fun log(level: LogLevel, message: String, exception: Throwable?) {
        if (level >= LogConfiguration.minLevel && level != LogLevel.NONE) {
            LogConfiguration.output(level, className, message, exception)
        }
    }
}
