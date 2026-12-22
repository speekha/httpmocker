# TODO

## Code Review — Improvement Suggestions

The items below are grouped by severity/category. None have been implemented yet.

---

### Bugs / Correctness

- [ ] **Ktor request body fallback uses `body.toString()`** (`mocker-ktor/src/commonMain/kotlin/fr/speekha/httpmocker/ktor/io/IOExtensions.kt:93`): Other `OutgoingContent` types (e.g. `WriteChannelContent`, `ReadChannelContent`, form data, multipart) produce the object's `toString()` instead of their content. Untested.

- [ ] **Two different defaults for `NetworkError.exceptionType`**: The model default is `"java.lang.IllegalStateException"` (`model/Responses.kt:74`) but `SerializationConstants.DEFAULT_EXCEPTION` is `"java.lang.RuntimeException"` (`SerializationConstants.kt:45`). They should agree; the model should reference the constant.

---

### Security

- [ ] **`createException` instantiates arbitrary classes via reflection** (`mocker-core/src/jvmMain/kotlin/fr/speekha/httpmocker/ClassloaderUtils.kt:21-28`): `Class.forName(error.exceptionType)` loads a class name coming from a scenario file. If scenario files are loaded from untrusted sources this is a deserialization gadget risk. At minimum, validate that the resolved class is a `Throwable` subtype and add error handling for `ClassNotFoundException` / `NoSuchMethodException` instead of letting them propagate unchecked.

---

### Design / API

- [ ] **`RequestCallback` cannot simulate `NetworkError`** (`mocker-core/src/commonMain/kotlin/fr/speekha/httpmocker/scenario/RequestCallback.kt`): The dynamic mock callback returns `ResponseDescriptor?`, making it impossible to mock a network error without throwing an exception directly. Consider returning `RequestResult?` (the sealed supertype that covers both `ResponseDescriptor` and `NetworkError`) to unify the API with static mocks.

- [ ] **Hardcoded protocol versions differ between integrations**: OkHttp mocked responses are always `Protocol.HTTP_1_1` (`mocker-okhttp/src/main/kotlin/fr/speekha/httpmocker/okhttp/io/ResponseBuilder.kt`), Ktor mocked responses are always `HTTP_2_0` (`mocker-ktor/src/commonMain/kotlin/fr/speekha/httpmocker/ktor/io/IOExtensions.kt:72`). Consider making this configurable or at least consistent.

- [ ] **`runBlocking` in OkHttp interceptor** (`mocker-okhttp/src/main/kotlin/fr/speekha/httpmocker/okhttp/MockResponseInterceptor.kt:71`): `runBlocking` on OkHttp's connection-pool threads can exhaust the thread pool under load. Consider using a dedicated coroutine dispatcher or making the interceptor truly synchronous where possible.

- [ ] **`KotlinxMapper` deserialization is architecturally inconsistent**: `serialize` uses `kotlinx.serialization` encode facilities with the shadow `JsonMatcher` model; `deserialize` manually walks `JsonElement` trees without using the shadow model at all. Align both paths — either use full `kotlinx.serialization` decode on the shadow model, or use the manual element approach for both.

---

### Code Quality / Clean-up

- [ ] **`NamedParameter` KDoc says "header" everywhere** (`mocker-core/src/commonMain/kotlin/fr/speekha/httpmocker/model/NamedParameter.kt`): The class is used for both headers and query parameters, but its docs and field descriptions say "Header key" / "Header value". Update the docs to reflect the dual-purpose usage.

- [ ] **`KeyValue` vs `Header` naming inconsistency across adapters**: Jackson, Moshi, and custom adapters use `KeyValue`; Gson uses `Header` for the same concept (key-value pairs used for both headers and params). Standardise the name across all adapters.

- [ ] **`kotlinx` adapter `KeyValue` uses `name`/`value` while other adapters use `key`/`value`**: Only a minor inconsistency, but the `kotlinx` variant is actually more consistent with the core `NamedParameter` model. Decide on one convention and apply it.

- [ ] **Commented-out parallel test configuration in `tests/build.gradle.kts`**: Dead commented-out code — either enable it or remove it.

---

### Build Configuration

- [ ] **`downloadDependencies` task only covers Android configurations** (`build.gradle.kts:56-68`): The task lists only `debugCompileClasspath`, `releaseCompileClasspath`, etc., which are Android-only. Pure JVM/KMP modules are skipped. Extend to include `jvmRuntimeClasspath`, `commonMainImplementationDependenciesMetadata`, etc.

---

### Tests

- [ ] **Custom `runTest` wrapper uses `runBlocking`** (`mocker-core/src/jvmTest/kotlin/fr/speekha/httpmocker/io/TestUtils.kt`): The local wrapper does not benefit from `kotlinx-coroutines-test`'s `runTest` (virtual time, timeout, structured concurrency). Replace with `kotlinx.coroutines.test.runTest`.

- [ ] **Missing unit test: `createException` with unknown class**: No test covers the behaviour when `exceptionType` refers to a class that doesn't exist on the classpath.
