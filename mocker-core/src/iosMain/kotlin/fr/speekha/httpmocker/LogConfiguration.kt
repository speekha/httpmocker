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

import kotlin.concurrent.Volatile

/**
 * Log levels supported on iOS, in increasing order of severity.
 * [NONE] disables all logs.
 */
enum class LogLevel { DEBUG, INFO, WARN, ERROR, NONE }

/**
 * Destination of log messages.
 * @param level the level of the message
 * @param tag the name of the class emitting the message
 * @param message the message
 * @param exception the exception attached to the message, if any
 */
typealias LogOutput = (level: LogLevel, tag: String, message: String, exception: Throwable?) -> Unit

/**
 * Logging configuration used by all HttpMocker loggers on iOS.
 * This configuration is global: it applies to every mockable client in the process.
 */
object LogConfiguration {

    /**
     * Messages below this level are discarded. Use [LogLevel.NONE] to disable logs.
     */
    @Volatile
    var minLevel: LogLevel = LogLevel.WARN

    /**
     * Where log messages are sent. Defaults to [printOutput], which writes to the standard output.
     * Can be replaced to forward logs to NSLog, os_log or any logging library.
     */
    @Volatile
    var output: LogOutput = ::printOutput

    /**
     * Default output: prints messages to the standard output.
     */
    fun printOutput(level: LogLevel, tag: String, message: String, exception: Throwable?) {
        println("[$level] $tag: $message")
        exception?.let { println(it.stackTraceToString()) }
    }
}
