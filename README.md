# HttpMocker

![Maven Central Version](https://img.shields.io/maven-central/v/fr.speekha.httpmocker/mocker-core)
[![GitHub license](https://img.shields.io/badge/license-Apache%20License%202.0-blue.svg?style=flat)](https://www.apache.org/licenses/LICENSE-2.0)
[![Kotlin](https://img.shields.io/badge/kotlin-2.5.0-blue.svg?logo=kotlin)](http://kotlinlang.org)
[![HacktoberFest](https://badgen.net/badge/hacktoberfest/friendly)](https://hacktoberfest.digitalocean.com/)

[![CI](https://github.com/speekha/httpmocker/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/speekha/httpmocker/actions/workflows/ci.yml?query=branch%3Adevelop)
[![CodeFactor](https://www.codefactor.io/repository/github/speekha/httpmocker/badge)](https://www.codefactor.io/repository/github/speekha/httpmocker)
[![Codacy Badge](https://app.codacy.com/project/badge/Grade/754e2a65060a48c9bfc580a36063d206)](https://app.codacy.com/gh/speekha/httpmocker/dashboard?utm_source=gh&utm_medium=referral&utm_content=&utm_campaign=Badge_grade)
[![Codacy Badge](https://app.codacy.com/project/badge/Coverage/754e2a65060a48c9bfc580a36063d206)](https://app.codacy.com/gh/speekha/httpmocker/dashboard?utm_source=gh&utm_medium=referral&utm_content=&utm_campaign=Badge_coverage)

**HttpMocker** is a very lightweight multiplatform Kotlin library that allows to mock HTTP calls relying on either
OkHttp or the Ktor client libraries. It supports **JVM**, **Android**, and **iOS** platforms. On Android, it also
provides a `MockWebViewClient` to intercept and mock requests made by a `WebView`.

* It can be used for unit or integration tests: by providing predefined responses and instead of actual 
calls to servers, you're avoiding the risk of unpredictable results due to network failure or server errors. 

* It can also be used to implement an offline mode in your application for debugging or demo purposes:
you can prepare complete scenarios that will let users explore your app's features without the need for an actual
connection or account.

Thanks to the MockResponseInterceptor (for OkHttp) or the mockableHttpClient (for Ktor), web service 
calls will not be dispatched to the network, but responses will be read from static configuration files
or computed dynamically instead. The mocker also allows recording scenarios that can be reused later.

### Disclaimer

My experience with iOS being quite old and somehow outdated, and due to the lack of contributor to help implement it,
the iOS implementation has been mainly vibe coded. As such, the code offers no guarantees of being bug free.
The common code is quite extensively tested through the JVM implementation, but the iOS specific parts might contain
errors that I did not notice (even some of the generated unit tests seem quite pointless and would need to be properly
completed or refactored). Any help to improve the quality of the iOS version is more than welcome.

## Current Version

```gradle
httpmocker_version = '2.1.1'
```

Current version supports JVM, Android, and iOS platforms. It is stable for production use.

## Gradle 

### Maven Central

For stable versions, check that you have the `mavenCentral` repository.

```gradle
// Add Maven Central to your repositories if needed
repositories {
	mavenCentral()
}
```

For Snapshot versions, check that you have the Maven Central snapshot repository.

```gradle
// Add the Maven Central snapshot repository if needed
repositories {
    maven { url 'https://central.sonatype.com/repository/maven-snapshots/' }
}
```

### Dependencies

#### Adding HttpMocker

This library contains several parts: 
* a core module handling the mock logic
* an engine module corresponding to the HTTP library you use (OkHttp for JVM/Android or Ktor for all platforms)
* an optional WebView module to mock requests made inside an Android `WebView` (OkHttp only)
* an additional adapter to parse the scenario files for static mocks

You can add the dependency to your `build.gradle` by adding on of the following lines:

```gradle
// Core module: you don't need to add it explicitly to your gradle (it will be included as a transitive dependency 
// of the other modules)
implementation "fr.speekha.httpmocker:mocker-core:2.1.1"

// Handles mocks for OkHttp (JVM and Android only)
implementation "fr.speekha.httpmocker:mocker-okhttp:2.1.1"

// Handles mocks for Ktor (JVM, Android, and iOS)
implementation "fr.speekha.httpmocker:mocker-ktor:2.1.1"

// Handles mocks for Android WebView (Android only, requires mocker-okhttp)
implementation "fr.speekha.httpmocker:mocker-webview:2.1.1"
```

Currently, there are six possible options that are provided for parsing, based on some of the 
most commonly used serialization libraries and on a custom implementation (no third party dependency): 
* Jackson (JVM/Android)
* Gson (JVM/Android)
* Moshi (JVM/Android)
* Kotlinx serialization (all platforms: JVM, Android, iOS)
* Custom JSON implementation (all platforms: JVM, Android, iOS)
* Custom Sax-based implementation (JVM/Android only - uses XML scenarios instead of JSON)

This should allow you to choose one matching what you already use in your application (in order to prevent 
duplicate libraries in your classpath, like Jackson and GSON). For iOS projects, the KotlinX Serialization 
or Custom JSON adapters are recommended. If you would prefer to use XML instead of JSON on JVM/Android, 
the SAX-based parser allows you to do it. If you choose one of these options, all you need to add is the 
corresponding `implementation` line in your gradle file:

```gradle
// Parses JSON scenarios using Jackson
implementation "fr.speekha.httpmocker:jackson-adapter:2.1.1"

// Parses JSON scenarios using Gson
implementation "fr.speekha.httpmocker:gson-adapter:2.1.1"

// Parses JSON scenarios using Moshi
implementation "fr.speekha.httpmocker:moshi-adapter:2.1.1"

// Parses JSON scenarios using Kotlinx Serialization
implementation "fr.speekha.httpmocker:kotlinx-adapter:2.1.1"

// Parses JSON scenarios using a custom JSON parser
implementation "fr.speekha.httpmocker:custom-adapter:2.1.1"

// Parses XML scenarios using a custom SAX parser
implementation "fr.speekha.httpmocker:sax-adapter:2.1.1"
```

If none of those options suit your needs, you can also provide your own implementation of the `Mapper` class. You can 
also bypass that dependency altogether if you don't plan on using static mocks or the recording mode.

#### External dependencies

* HttpMocker is a mocking library for third party HTTP clients. It depends on:
  * **OkHttp** (v5.5.1 for JVM/Android) when using mocker-okhttp
  * **Ktor** (v3.6.2 for all platforms) when using mocker-ktor
* It also uses **SLF4J API** for logging (JVM/Android only; iOS has its own configurable logger, see 
[Logging on iOS](#logging-on-ios)).
* JSON parsers depend on their respective external libraries: Jackson, Gson, Moshi, or KotlinX serialization (the latter works on all platforms).

### Proguard rules

Since Jackson, Gson or Kotlinx serialization use some type of introspection or annotation 
processing to parse JSON streams, it is recommended to keep the mapping classes unobfuscated. 
You can refer to those libraries recommendations and to the [proguard-rules.pro](demo/proguard-rules.pro) file included 
in the demo app for an example of required rules.

The custom and moshi parsers are immune to obfuscation because they do not use any introspection.

## Quickstart

### Setting up HttpMocker with OkHttp (JVM/Android)

Mocking HTTP calls relies on a simple Interceptor: MockResponseInterceptor. All you need to set it up
is to add it to your OkHttp client. Here's an example with minimal configuration of dynamic mocks 
(this configuration will respond to every request with a `HTTP 200 Ok` code and a body containing 
only `Fake response body`) 
* __Java-friendly builder syntax__:
```kotlin
    val interceptor = Builder()
        .useDynamicMocks {
            ResponseDescriptor(code = 200, body = "Fake response body")
        }
        .setMode(ENABLED)
        .build()
    val client = OkHttpClient.Builder()
        .addInterceptor(interceptor)
        .build()
```

* **Kotlin DSL syntax**:
```kotlin
    val interceptor = mockInterceptor {
        useDynamicMocks {
            ResponseDescriptor(code = 200, body = "Fake response body")
        }
        setMode(ENABLED)
    }
    val client = OkHttpClient.Builder()
        .addInterceptor(interceptor)
        .build()
```

### Setting up HttpMocker with Android WebView (Android only)

The `mocker-webview` module provides a `MockWebViewClient` that intercepts requests made by an Android
`WebView` and answers them with the same scenarios used by the OkHttp `MockResponseInterceptor`. Both
share the same configuration, so the same set of scenario files covers both OkHttp and WebView calls.

Create a `MockWebViewClient` from an existing interceptor using the DSL extension, then assign it to
your `WebView`:

```kotlin
val interceptor = mockInterceptor {
    decodeScenarioPathWith(MirrorPathPolicy("json"))
    loadFileWith { context.assets.open(it).asReader() }
    parseScenariosWith(JacksonMapper())
    setMode(ENABLED)
}
val client = OkHttpClient.Builder()
    .addInterceptor(interceptor)
    .build()

// Create a MockWebViewClient sharing the same interceptor configuration
val webViewClient = interceptor.mockWebViewClient(mode = ENABLED)

webView.settings.javaScriptEnabled = true
webView.webViewClient = webViewClient
webView.loadUrl("https://example.com")
```

The `MockWebViewClient` supports the same four modes as the interceptor (`DISABLED`, `ENABLED`, `MIXED`,
`RECORD`) and its mode can be changed at runtime:

```kotlin
webViewClient.mode = MIXED
```

If you already have a custom `WebViewClient`, the recommended approach is to implement the delegate
pattern yourself: keep your own client in control of all callbacks, and call
`mockWebViewClient.shouldInterceptRequest()` explicitly inside your own
`shouldInterceptRequest` override instead of calling `super`:

```kotlin
class CustomWebViewClient(
  private val delegate: WebViewClient
): WebViewClient() {

    override fun shouldInterceptRequest(
        view: WebView,
        request: WebResourceRequest
    ): WebResourceResponse? {
        // Add you own business logic
        // ...
        
        // in cases where you're calling the URL resource, use the delegate
        delegate.shouldInterceptRequest(view, request)
  }
  
}
```

This keeps your client in full control of every callback while delegating resource loading to
`MockWebViewClient`.

In order to avoid deploying the `MockWebViewClient` in your release builds, use your DI to inject either the mock version or an empty implementation (`object : WebViewClient()`) according to the build type.

> **Note:** XHR requests made from JavaScript are only intercepted when they are same-origin with
> respect to the page loaded in the `WebView`. Cross-origin XHR triggers a CORS preflight that
> Android's `WebViewClient` never sees, so the mock will not apply.

### Setting up HttpMocker with Ktor (JVM, Android, and iOS)

Mocking HTTP calls relies on a HTTP client that will include two engines: one for actual network calls and one for mocked
calls. The syntax to create this client is very similar to the one for the standard HTTP client, but uses a 
`mockableHttpClient` builder instead of the usual `httpClient`. You can keep all your usual configuration and just add 
the mock configuration inside a `mock` section. Here is an example that shows how the mock configuration is added to a 
regular Ktor client (with a CIO engine and JSON parsing with Kotlinx Serialization). This approach works identically 
on JVM, Android, and iOS platforms:
```kotlin
    val client = mockableHttpClient(CIO) {
        // This part defines the mock configuration to use
        mock {
            useDynamicMocks {
                ResponseDescriptor(code = 200, body = "Fake response body")
            }
            setMode(ENABLED)
        }

        // Here is the rest of your standard HTTP Configuration
        install(ContentNegotiation) {
            json()
        }
        expectSuccess = false
        followRedirects = false
    }
```

The first parameter of `mockableHttpClient` is the engine used for actual network calls (in `DISABLED`, `MIXED` and 
`RECORD` modes). Any Ktor engine available on your target can be used, for instance `Darwin` on iOS.

### Using HttpMocker on iOS

HttpMocker is published for iOS as Kotlin Multiplatform libraries (klibs for `iosArm64` and `iosSimulatorArm64`), not 
as a prebuilt XCFramework. The intended setup is the usual one for KMP apps: your shared Kotlin module depends on the 
HttpMocker modules it needs, and that module builds the single framework used by your Xcode project. This way, you 
choose your adapter and engine freely, and everything ends up in one framework.

*NB: The `iosX64` target (iOS Simulator on Intel Macs) is not supported, since current Xcode versions no longer run on 
Intel Macs. If your shared module still declares `iosX64()`, remove it to be able to resolve HttpMocker.*

```kotlin
kotlin {
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation("fr.speekha.httpmocker:mocker-ktor:2.1.1")
            implementation("fr.speekha.httpmocker:kotlinx-adapter:2.1.1")
        }
        iosMain.dependencies {
            implementation("io.ktor:ktor-client-darwin:<ktor version>")
        }
    }
}
```

Static scenarios can be shipped in the app bundle. In Xcode, add your scenario folder as a **folder reference** (not as a 
group) so that its directory structure is kept, then pass its path to your shared code and load the files with 
`createFileAccessor`. Since the app bundle is read-only, recorded scenarios need to go to a writable folder, such as 
the app's `Documents` directory:

```kotlin
fun buildClient(scenarioFolder: String, recordFolder: String) = mockableHttpClient(Darwin) {
    mock {
        decodeScenarioPathWith(MirrorPathPolicy("json"))
        loadFileWith { path ->
            createFileAccessor("$scenarioFolder/$path").takeIf { it.exists() }?.getReader()
        }
        parseScenariosWith(KotlinxMapper())
        recordScenariosIn(recordFolder)
        setMode(ENABLED)
    }
}
```

```swift
let scenarioFolder = Bundle.main.url(forResource: "mocks", withExtension: nil)!.path
let documents = FileManager.default.urls(for: .documentDirectory, in: .userDomainMask)[0]
let recordFolder = documents.appendingPathComponent("recorded").path
```

Note that the Kotlin builder (`mockableHttpClient` and its configuration lambdas) cannot be called directly from Swift. 
Configure the client in your shared Kotlin code and expose whatever your app needs (for instance, a method to change 
the mode) through a small Kotlin class. The `demo-ios` app shows an example of this with its `GithubDemo` class.

#### Logging on iOS

On JVM and Android, HttpMocker logs through SLF4J. On iOS, logs are handled by a `LogConfiguration` object that 
defines:
* `minLevel`: messages below this level are discarded. Levels are `DEBUG`, `INFO`, `WARN` (default), `ERROR`, and 
`NONE` to disable logs completely.
* `output`: the function receiving log messages. By default, messages are printed to the standard output (with the 
stack trace of the exception, if any). It can be replaced to forward logs to `NSLog`, `os_log` or any logging library.

It can be set in the `mockableHttpClient` builder with a `logging` section:

```kotlin
val client = mockableHttpClient(Darwin) {
    logging {
        minLevel = LogLevel.DEBUG
        output = { level, tag, message, exception ->
            NSLog("%@", "[$level] $tag: $message ${exception?.message.orEmpty()}")
        }
    }
    mock {
        // ...
    }
}
```

*NB: This configuration is global: it applies to every mockable client in the process, and the last value set wins. 
It can also be changed directly through `LogConfiguration` at any time.*

### General use

HttpMocker supports four modes:
* Disabled
* Enabled
* Mixed
* Record

You can set that mode when initializing your mocker object (if not, it is disabled by default), but you 
can also change its value dynamically later on.

```kotlin
    // For OkHttp, you can change the mode directly in your interceptor: 
    interceptor.mode = ENABLED

    // For Ktor, you will need to access the engine configuration:
    (client.engine as MockEngine).mode = ENABLED
```

If your mocker is `disabled`, it will not interfere with actual network calls. If it is `enabled`, 
it will need to find scenarios to mock the HTTP calls. Dynamic mocks imply that you have to 
provide the response for each request programmatically, which allows you to define stateful 
responses (identical calls could lead to different answers based on what the user did in between 
these calls, or on any other external parameter you want to use: time, location...). The response 
can be provided as a `ResponseDescriptor` by implementing the `RequestCallback` interface, or you 
can simply provide a lambda function to do the computation. 

*NB: If you use dynamic mocks, the `bodyFile` attribute of your `ResponseDescriptor` is not needed (it 
will be ignored). Its only use is for static scenarios that could save the response body in a separate 
file (it keeps things clearer by not including the response file mixed with the scenario).*

Another option is to use static mocks. Static mocks are scenarios stored as static files. Here is 
an example for an Android app using static mocks, with a few more options:
```kotlin
    // For OkHttp:
    val interceptor = mockInterceptor {
            parseScenariosWith(mapper)
            decodeScenarioPathWith(MirrorPathPolicy("json"))
            loadFileWith { 
                context.assets.open(it).asReader()
            }
            setMode(ENABLED)
            recordScenariosIn(rootFolder)
            addFakeNetworkDelay(50L)
        }

    // For Ktor:
    val client = mockableHttpClient(CIO) {
            mock {
                parseScenariosWith(mapper)
                decodeScenarioPathWith(MirrorPathPolicy("json"))
                loadFileWith { 
                    context.assets.open(it).asReader()
                }
                setMode(ENABLED)
                recordScenariosIn(rootFolder)
                addFakeNetworkDelay(50L)
            }
        }
```

In this example, we decided to store the scenarios in the `assets` folder of the app (but you 
could also have them as resources in your classpath and use the `Classloader` to access them or 
even store them in a certain folder and access that folder with any File API you're comfortable 
with). You also need to provide the `FilingPolicy` you want to use: that policy defines which file to 
check to find a match for a request. A few policies are provided in the library, but you can also 
define your own. 

Additionally, you need to provide a Mapper to parse the scenario files. As stated earlier, scenarios 
can be stored as JSON or XML depending on your preference, or any other format, for that matter,
as long as you provide your own `Mapper` class to serialize and deserialize the business objects. As 
far as this lib is concerned though, a few mappers are available out of the box to handle JSON or 
XML formats. The main mappers are based on Jackson, Gson, Moshi and Kotlinx serialization. They 
are provided in specific modules so you can choose one based on the library you might already use 
in your application, thus limiting the risk for duplicate libraries serving the same purpose in 
your app. Two additional implementations, based on a custom JSON or XML parsers that do not need 
any other dependencies are also available. 

Static and dynamic scenarios can be used together. Several dynamic callbacks can be added to the 
mocker, but only one static configuration is allowed. Dynamic callbacks will be used first to 
find a suitable mock, and if none is found, the static configuration will be tested next.

If you choose the `mixed` mode, requests that can not be answered by a predefined scenario will 
actually be executed. Hence the mixed mode: responses can come from a mock scenario (either static or 
dynamic) or from an actual HTTP call.

Finally, the mocker also has a `recording` mode. This mode allows you to record scenarios 
without interfering with your request. If you choose this mode to produce your static scenarios, 
you will have to provide a root folder where the scenarios should be stored. Also, you should 
realize that all request and response attributes will be recorded. Generally, you will want to 
review the resulting scenarios and clean them up a bit manually. For instance, each request will be 
recorded with its HTTP method, its path, each header or parameter, its body. But all those details 
might not be very important to you. Maybe all you care about is the URL and method, in which case, 
you can delete all the superfluous criteria manually.

## Building static scenarios

Answering a request with a static mock is done in two steps:
* First, if the mocker is enabled (or in mixed mode), it will try to compute a file name were the appropriate 
scenario should be stored. Based on the filing policy you chose, those files can be organized in a lot of different 
ways: all in a single file, or different files in the same folder, in separate folders matching the URL path,
ignoring or not the server hostname. This part allows you to decide how you want to organize your mock files for an 
easier navigation (if you have lots of scenarios to handle, the Single File policy will probably not be the best option).

* Second, once the file is found, its content will be loaded, and a more exact match will have to be found. Scenario 
files contain a list of "Matchers", that is a list of request patterns and corresponding responses. Based on the 
request it is trying to answer, the mocker is going to scan through all the request declarations and stop as soon
as it finds one that matches the situation.

When writing a request pattern, the elements included are supposed to be found in the requests to match. The more 
elements, the more precise the match has to be. The less elements, the more permissive the match. A request can even 
be omitted altogether (in this case, all requests match):
* When specifying a method, matching request have to use the same HTTP method.
* When specifying query parameters, matching requests must have at least all these parameters, but can have more.
* When specifying headers, matching requests must have all the same headers, but can have more.

*NB: A strict matching flag can be added in your scenarios that will force query parameters and headers to be exact 
matches: if your request includes additional query parameters or headers that are not included in the scenario, it 
will not match.*

Here is an example of scenario in JSON form:
 
```json
[
  {
    "request": {
      "method": "post",
      "headers": {
        "myHeader": "myHeaderValue"
      },
      "params": {
        "myParam": "myParamValue"
      },
      "body": ".*1.*"
    },
    "response": {
      "delay": 50,
      "code": 200,
      "media-type": "application/json",
      "headers": {
        "myHeader": "headerValue1"
      },
      "body-file": "body_content.txt"
    }
  }, {
       "response": {
         "delay": 50,
         "code": 200,
         "media-type": "application/json",
         "headers": {
           "myHeader": "headerValue2"
         },
         "body": "No body here"
       }
  }
]
```

Here is the same example in XML format:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<scenarios>
    <case>
        <request>
            <url method="post">
                <param name="myParam">myParamValue</param>
            </url>
            <header name="myHeader">myHeaderValue</header>
            <body>.*1.*</body>
        </request>
        <response delay="50" code="200" media-type="application/json">
            <header name="myHeader">headerValue1</header>
            <body file="body_content.txt" />
        </response>
    </case>
    <case>
        <response delay="50" code="200" media-type="application/json">
            <header name="myHeader">headerValue2</header>
            <body>No body here</body>
        </response>
    </case>
</scenarios>
```

In this example, a POST request on the corresponding URL, including a query param `myParam` with the value 
`myParamValue`, a header `myHeader` with the value `myHeaderValue` and a body containing the digit `1` (based on 
the regex used as body) will match the first case: it will be answered with an HTTP 200 response of type 
`application/json`, with a header `myHeader` of value `headerValue1`. The body for this response will be found in 
a nearby file named `body_content.txt`. In any other cases, the request will be answered with the second response:
a HTTP 200 response with `headerValue2` as header and a simple string `No body here` as body.

Finally, in some cases, network connections might fail with an exception instead of an HTTP error code. This kind
of scenario can also be mocked quite simply. All that is required is to replace the response section by an error 
one, as in the example below:

```json
[
  {
    "request": {
      "method": "get"
    },
    "error": {
      "type": "java.io.IOException",
      "message": "Connection was reset by server"
    }
  }
]
```
The corresponding XML version would go like this:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<scenarios>
    <case>
        <request>
            <url method="get" />
        </request>
        <error type="java.io.IOException">Connection was reset by server</error>
    </case>
</scenarios>
```
In that case, the mocker will try to instantiate an exception matching the type declared in your scenario.

*NB: On iOS, exception types cannot be instantiated from their name. Error scenarios are thrown as a 
`RuntimeException`, whose message contains the type and message declared in the scenario.*

## Author

[![Follow me](https://avatars.githubusercontent.com/u/17544216?s=60)](https://twitter.com/speekha)

[![Follow me](https://img.shields.io/bluesky/posts/speekha.bsky.social)](https://bsky.app/profile/speekha.bsky.social)

## Publications

[Introductory blog post on Kt. Academy](https://blog.kotlin-academy.com/httpmock-my-first-oss-library-5bae8adbccf4)

[Kotlin Weekly](https://mailchi.mp/kotlinweekly/kotlin-weekly-155) and 
[Android Weekly](https://androidweekly.net/issues/issue-371) mentioned it
