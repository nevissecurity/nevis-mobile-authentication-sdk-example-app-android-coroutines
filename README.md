<picture>
  <source media="(prefers-color-scheme: dark)" srcset="https://www.nevis.net/hubfs/Nevis%202023%20theme/Icons/negativ.svg">
  <source media="(prefers-color-scheme: light)" srcset="https://www.nevis.net/hubfs/Nevis%202023%20theme/Icons/positiv.svg">
  <img alt="Nevis logo" src="https://www.nevis.net/hubfs/Nevis/images/logotype.svg">
</picture>

# Nevis Mobile Authentication SDK Android Example App

[![Main Branch Commit](https://github.com/nevissecurity/nevis-mobile-authentication-sdk-example-app-android-coroutines/actions/workflows/main.yml/badge.svg)](https://github.com/nevissecurity/nevis-mobile-authentication-sdk-example-app-android-coroutines/actions/workflows/main.yml)
[![Verify Pull Request](https://github.com/nevissecurity/nevis-mobile-authentication-sdk-example-app-android-coroutines/actions/workflows/pr.yml/badge.svg)](https://github.com/nevissecurity/nevis-mobile-authentication-sdk-example-app-android-coroutines/actions/workflows/pr.yml)

This repository contains the example app demonstrating how to use the Nevis Mobile Authentication SDK in an Android mobile application.
The Nevis Mobile Authentication SDK allows you to integrate passwordless authentication to your existing mobile app, backed by the FIDO UAF 1.1 Standard.

Some SDK features demonstrated in this example app are:

- Using the SDK with the Nevis Authentication Cloud
- Registering with QR code & app link URIs
- Simulating in-band authentication after registration
- Deregistering a registered account
- Changing the PIN of the PIN authenticator
- Changing the device information
- Fetch pending operations

Please note that the example app only demonstrates a subset of the available SDK features. The main purpose is to demonstrate how the SDK can be used, not to cover all supported scenarios.

## Getting Started

Before you start compiling and using the example applications please ensure you have the following ready:

### Server-side Environment

- In case you are planning to use [Authentication Cloud](https://docs.nevis.net/authcloud/) you need an _Authentication Cloud_ instance provided by Nevis and an [access key](https://docs.nevis.net/authcloud/access-app/access-key) to use it.
- In case you are planning to use an [Identity Suite](https://docs.nevis.net/nevislifetimesupport/) environment ensure that the environment is up and running, and you have all necessary URLs and permissions to access it.

### Development Setup

- Android 7 or later, with API level 24
- Android 10 or later, with API level 29, for the biometric authenticator to work
- Android 11 or later, with API level 30, for the device passcode authenticator to work
- Java version 17 or later
- Gradle 9.5.1 or later

### GitHub Account

SDK dependency used by this project are provided via [GitHub Packages](https://github.com/nevissecurity/nevis-mobile-authentication-sdk-android-package) that is used as a **Maven** repository. To access **GitHub Packages** a valid **GitHub** account and a **Personal Access Token** is needed. If you have not done it yet, please create a **Personal Access Token** with **Packages Read** permission. Once the **Personal Access Token** is created add the following properties to your global `gradle.properties` file (e.g.: `/Users/<YOUR USERNAME>/.gradle/gradle.properties`).

```properties
GH_USERNAME=<YOUR USERNAME>
GH_PERSONAL_ACCESS_TOKEN=<YOUR PERSONAL ACCESS TOKEN>
```

### Open the Project

Clone the example application GitHub repository and open it with Android Studio.

### Configuration

The example applications support two kinds of configuration: `authenticationCloud` and `identitySuite`. The following chapters describes how to change the base configuration to match your environment.
The configuration could be changed by modifying the [ApplicationModule](app/src/main/java/ch/nevis/exampleapp/coroutines/dagger/ApplicationModule.kt) file which describes the dependency injection related configuration using the [Dagger Hilt](https://dagger.dev/hilt/) library and the [AndroidManifest.xml](app/src/main/AndroidManifest.xml).

> [!NOTE]
> Only _build-time_ configuration change is supported.

#### Authentication Cloud Configuration

Before being able to use the example application with your Authentication Cloud instance, you will need to update the configuration with the right host information.

Edit the [ApplicationModule](app/src/main/java/ch/nevis/exampleapp/coroutines/dagger/ApplicationModule.kt) file and replace the host name information with your Authentication Cloud instance in method `provideAuthenticationCloudConfiguration`.

#### Identity Suite Configuration

If you want to use `identitySuite` environment modify the configuration in method `provideIdentitySuiteConfiguration` and modify this part:

```kotlin
@Provides
@Singleton
fun provideConfigurationProvider(): ConfigurationProvider =
    ConfigurationProviderImpl(
        Environment.AUTHENTICATION_CLOUD,
        provideAuthenticationCloudConfiguration()
    )
```

to

```kotlin
@Provides
@Singleton
fun provideConfigurationProvider(): ConfigurationProvider =
    ConfigurationProviderImpl(
        Environment.IDENTITY_SUITE,
        provideIdentitySuiteConfiguration()
    )
```

#### Android Manifest XML

The example applications handle deep links those contain a valid `dispatchTokenResponse` query parameter of an out-of-band operation. The related configuration located in the [AndroidManifest.xml](app/src/main/AndroidManifest.xml) for [MainActivity](app/src/main/java/ch/nevis/exampleapp/coroutines/ui/main/MainActivity.kt) with action `android.intent.action.VIEW`.

##### Deep links

Change the `myaccessapp` scheme value in the following `intent-filter` with the right scheme information of your environment.

```xml
<intent-filter>
    <action android:name="android.intent.action.VIEW" />

    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />

    <data android:scheme="myaccessapp" />
</intent-filter>
```

> [!NOTE]
> For more information about deep links, visit the official [Android guide](https://developer.android.com/training/app-links).

#### Facet ID

The FIDO server (i.e. nevisFIDO) must be configured with the facet ID(s) of your application(s). If the facet ID of your application is not referenced by the nevisFIDO configuration, the operations will fail with an **UNTRUSTED_FACET_ID** error.

By default, the SDK assumes that the facet ID to be used is the one that follows the [FIDO UAF 1.1 Specifications](https://fidoalliance.org/specs/fido-uaf-v1.1-ps-20170202/fido-appid-and-facets-v1.1-ps-20170202.html#h4_determining-the-facetid-of-a-calling-application) that is the facet ID on Android should follow the `android:apk-key-hash:HASH_VALUE` format, where the `HASH_VALUE` is Base64 encoded SHA-256 hash of the APK signing certificate.

The facet ID can be calculated using the following code snippet:

```kotlin
import android.content.pm.PackageInfo
import android.util.Base64
import java.io.ByteArrayInputStream
import java.security.MessageDigest
import java.security.cert.CertificateFactory
object FacetIdCalculator {
	fun calculateFacetId(packageInfo: PackageInfo): String {
		val byteArrayInputStream = ByteArrayInputStream(packageInfo.signingInfo.signingCertificateHistory[0].toByteArray())
		val certificate = CertificateFactory.getInstance("X509").generateCertificate(byteArrayInputStream)
		val digest = MessageDigest.getInstance("SHA-256")
		return "android:apk-key-hash" + Base64.encodeToString(digest.digest(certificate.encoded), Base64.NO_PADDING or Base64.NO_WRAP)
	}
}
```

### Build & run

Now you are ready to build and run the example app by choosing _Run > Run 'app'_ from Android Studio's menu or by clicking the Run button in your project’s toolbar.

If you want to build and install the application from the command-line from *nix systems, you can execute the following:

```bash
$ cd <example repository root>
$ ./gradlew installDebug
```

It will build the application and install it if there is an emulator running in your machine, or if a physical device with debug enabled is connected to your machine.

### Try it out

Now that the Android example app is up and running, it's time to try it out!

Check the [Using the Example Application](https://docs.nevis.net/mobilesdk/quickstart#using-the-example-application) of our quickstart guide for usage instructions.

## AI Assistant Support

This repository contains an [AGENTS.md](AGENTS.md) file with project context for AI coding assistants (e.g. Claude Code, Cursor, GitHub Copilot). `CLAUDE.md`, `.cursorrules` and `.github/copilot-instructions.md` are symlinks to it. It helps the assistant answer questions about configuring, running and adapting the example app, and about moving its SDK integration code into your own application.

## Used Components, Concepts

### Android Jetpack Navigation

The navigation between the views/fragments are handled and described using the [Android Jetpack Navigation](https://developer.android.com/guide/navigation) component. The Gradle plugin [Safe Args](https://developer.android.com/guide/navigation/navigation-pass-data#Safe-args) is also used to pass data to navigation destination fragments with type safety.

### Dagger Hilt

Dependency Injection framework [Dagger Hilt](https://dagger.dev/hilt/) is used to inject an SDK instance and logger, view model, operation and delegate instances where necessary.

### MVVM

As this is the suggested and supported application architecture, [MVVM](https://developer.android.com/jetpack/guide) is used. Each view is implemented as a `androidx.fragment.app.Fragment` and each view has a `androidx.lifecycle.ViewModel` implementation if necessary.

### Kotlin

The application is written in [Kotlin](https://developer.android.com/kotlin).

### Kotlin coroutines

SDK operations are executed in async way using Kotlin [coroutines](https://developer.android.com/kotlin/coroutines), they are wrapped by and executed in `suspend` functions.

### Wrapping SDK Calls for Kotlin Coroutines

Nevis Mobile Authentication SDK Android library is a Java library. After a successful [MobileAuthenticationClient](https://docs.nevis.net/mobilesdk/api-references/javadoc/ch/nevis/mobile/sdk/api/MobileAuthenticationClient.html) initialization (for more details see next [chapter](#initialization)) the initialized client object can be obtained from `ClientProvider` and an operation can be executed by calling the proper method of the [MobileAuthenticationClient](https://docs.nevis.net/mobilesdk/api-references/javadoc/ch/nevis/mobile/sdk/api/MobileAuthenticationClient.html) and passing them the necessary input parameters. In the example application the default implementation of `ClientProvider` interface is injected by _Dagger_ into the use-case implementations.

E.g.: the next code snippet shows how to start an in-band authentication operation where

- `username` identifies the account we want to use for in-band authentication,
- `authenticatorSelector` is an implementation of `ch.nevis.mobile.sdk.api.operation.selection.AuthenticatorSelector` interaction callback interface that will be called by the SDK when authenticator selection is required to continue the operation,
- `pinUserVerifier` is an implementation of `ch.nevis.mobile.sdk.api.operation.userverification.PinUserVerifier` interaction callback interface that will be called by the SDK when PIN verification is required to continue the operation,
- `fingerprintUserVerifier` is an implementation of `ch.nevis.mobile.sdk.api.operation.userverification.FingerprintUserVerifier` interaction callback interface that will be called by the SDK when fingerprint verification is required to continue the operation,
- `biometricUserVerifier` is an implementation of `ch.nevis.mobile.sdk.api.operation.userverification.BiometricUserVerifier` interaction callback interface that will be called by the SDK when biometric verification is required to continue the operation,
- `onSuccess` is an implementation of `ch.nevis.mobile.sdk.api.util.Consumer` interaction callback interface that will be called by the SDK when the operation successfully completed,
- `onError` is an implementation of `ch.nevis.mobile.sdk.api.util.Consumer` interaction callback interface that will be called by the SDK when the operation stopped because an error occurred.

```kotlin
val client = clientProvider.get()
client?.operations().authentication()
    .username(username)
    .authenticatorSelector(authenticatorSelector)
    .pinUserVerifier(pinUserVerifier)
    .fingerprintUserVerifier(fingerprintUserVerifier)
    .biometricUserVerifier(biometricUserVerifier)
    .onSuccess(onSuccess)
    .onError(onError)
    .execute()
```

Because the SDK uses callback concept if we ran the code above in a coroutine scope then the process cannot be suspended, the call will return immediately and later a callback instance will be called by the SDK outside the coroutine scope and suspend function.
For Kotlin coroutines, suspend functions, SDK calls have to be wrapped into a [suspend cancellable coroutine](https://kotlin.github.io/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines/suspend-cancellable-coroutine.html).

The example application wraps the SDK calls in the use-case implementations in their `suspend fun execute(...)` functions. It runs the SDK call inside a `suspendCancellableCoroutine` block and caches the received `cancellableContinuation` object. When an interaction callback is called by the SDK the `cancellableContinuation` will be retrieved from the cache, and it will be resumed to resume the suspended block/function.

As an example check the [InBandAuthenticationUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/InBandAuthenticationUseCaseImpl.kt) and the [AuthenticatorSelectorImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/interaction/AuthenticatorSelectorImpl.kt) classes.

The view models call the use cases from `viewModelScope` and pass the returned `Response` objects to the UI as one-off events through a Kotlin `Flow`: [OperationViewModel](app/src/main/java/ch/nevis/exampleapp/coroutines/ui/base/OperationViewModel.kt) sends them to an unbounded `Channel` and exposes it as `responses` (`receiveAsFlow()`), so each `Response` is delivered exactly once, and responses emitted while no one is collecting (e.g. while the app is in the background) are buffered instead of lost. [ResponseObserverFragment](app/src/main/java/ch/nevis/exampleapp/coroutines/ui/base/ResponseObserverFragment.kt) collects this flow with `repeatOnLifecycle(Lifecycle.State.STARTED)` and navigates to the screen of the next operation step.

### KDoc & Dokka

The source code is documented using [KDoc](https://kotlinlang.org/docs/kotlin-doc.html) syntax. [Dokka](https://kotlinlang.org/docs/dokka-introduction.html) is an API documentation engine for Kotlin.
Documentation can be generated by running:

```bash
$ ./gradlew :dokkaGenerate
```

The output can be found in the `build/dokka` folder.

### ktlint

[ktlint](https://github.com/ktlint/ktlint) is used to enforce a consistent Kotlin code style. The rules are configured in the [.editorconfig](.editorconfig) file, and the ktlint version is pinned in [ktlint-plugins.properties](ktlint-plugins.properties) so the Gradle plugin and the IDE plugin ([ktlint IntelliJ plugin](https://plugins.jetbrains.com/plugin/15057-ktlint)) stay in sync.

To check the code style from the command line, run:

```bash
$ ./gradlew ktlintCheck
```

Most violations can be fixed automatically by running:

```bash
$ ./gradlew ktlintFormat
```

## Integration Notes

In this section you can find hints about how the Nevis Mobile Authentication SDK is integrated into the example app.

- All SDK invocation is implemented as use-cases in the [usecase](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase) package.
- All SDK specific user interaction related protocol implementation can be found in the [handler](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/interaction) package.

### Initialization

The [InitializeClientUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/InitializeClientUseCaseImpl.kt) class is responsible for creating and initializing a [MobileAuthenticationClient](https://docs.nevis.net/mobilesdk/api-references/javadoc/ch/nevis/mobile/sdk/api/MobileAuthenticationClient.html) instance which is the entry point to the SDK. Later this instance can be used to start the different operations. The initialized [MobileAuthenticationClient](https://docs.nevis.net/mobilesdk/api-references/javadoc/ch/nevis/mobile/sdk/api/MobileAuthenticationClient.html) instance can be accessed via [ClientProviderImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/client/ClientProviderImpl.kt).

### Registration

Before being able to authenticate using the Nevis Mobile Authentication SDK, go through the registration process. Depending on the use-case, there are two types of registration: [in-app registration](#in-app-registration) and [out-of-band registration](#out-of-band-registration).

#### In-app registration

If the application is using a backend using the Nevis Authentication Cloud, the [AuthCloudApiRegistrationUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/AuthCloudApiRegistrationUseCaseImpl.kt) class will be used by passing the `enrollment` response or an `appLinkUri`.

When the backend used by the application does not use the Nevis Authentication Cloud the name of the user to be registered is passed to the [InBandRegistrationUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/InBandRegistrationUseCaseImpl.kt) class.
If authorization is required by the backend to register, provide an [AuthorizationProvider](https://docs.nevis.net/mobilesdk/api-references/javadoc/ch/nevis/mobile/sdk/api/authorization/AuthorizationProvider.html). In the example app a [CookieAuthorizationProvider](https://docs.nevis.net/mobilesdk/api-references/javadoc/ch/nevis/mobile/sdk/api/authorization/AuthorizationProvider.CookieAuthorizationProvider.html) is created from the cookies (see [LegacyLoginViewModel](app/src/main/java/ch/nevis/exampleapp/coroutines/ui/legacyLogin/LegacyLoginViewModel.kt)) obtained by the [LoginUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/LoginUseCaseImpl.kt) class.

#### Out-of-band registration

When the registration is initiated in another device or application, the information required to process the operation is transmitted through a QR code or a link. After the payload obtained from the QR code or the link is decoded by [DecodePayloadUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/DecodePayloadUseCaseImpl.kt) the [ProcessOutOfBandPayloadUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/ProcessOutOfBandPayloadUseCaseImpl.kt) class processes the [OutOfBandPayload](https://docs.nevis.net/mobilesdk/api-references/javadoc/ch/nevis/mobile/sdk/api/operation/outofband/OutOfBandPayload.html) starts the out-of-band operation.

### Authentication

Using the authentication operation, you can verify the identity of the user using an already registered authenticator. Depending on the use-case, there are two types of authentication: [in-app authentication](#in-app-authentication) and [out-of-band authentication](#out-of-band-authentication).

#### In-app authentication

For the application to trigger the authentication, the name of the user is provided to the [InBandAuthenticationUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/InBandAuthenticationUseCaseImpl.kt) class.

#### Out-of-band authentication

When the authentication is initiated in another device or application, the information required to process the operation is transmitted through a QR code or a link. After the payload obtained from the QR code or the link is decoded by [DecodePayloadUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/DecodePayloadUseCaseImpl.kt) the [ProcessOutOfBandPayloadUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/ProcessOutOfBandPayloadUseCaseImpl.kt) class starts the out-of-band operation.

#### Transaction confirmation

There are cases when specific information is to be presented to the user during the user verification process, known as transaction confirmation. The [AuthenticatorSelectionContext](https://docs.nevis.net/mobilesdk/api-references/javadoc/ch/nevis/mobile/sdk/api/operation/selection/AuthenticatorSelectionContext.html) and the [AccountSelectionContext](https://docs.nevis.net/mobilesdk/api-references/javadoc/ch/nevis/mobile/sdk/api/operation/selection/AccountSelectionContext.html) contain a byte array with the information. In the example app it is handled in the [AccountSelectorImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/interaction/AccountSelectorImpl.kt) class.

### Deregistration

The [DeregisterUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/DeregisterUseCaseImpl.kt) class is responsible for deregistering either a user or all of the registered users from the device.

### Other operations

#### Change PIN

The change PIN operation is implemented in the [StartChangePinUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/StartChangePinUseCaseImpl.kt) and [ChangePinUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/ChangePinUseCaseImpl.kt) classes with which you can modify the PIN of a registered PIN authenticator for a given user.

#### Change Password

The change Password operation is implemented in the [StartChangePasswordUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/StartChangePasswordUseCaseImpl.kt) and [ChangePasswordUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/ChangePasswordUseCaseImpl.kt) classes with which you can modify the password of a registered Password authenticator for a given user.

#### Change device information

During registration, the device information can be provided that contains the name identifying your device, and also the Firebase Cloud Messaging registration token. Updating the device name is implemented in the [ChangeDeviceInformationUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/ChangeDeviceInformationUseCaseImpl.kt) class.

> [!NOTE]
> Firebase Cloud Messaging is not supported in the example app.

#### Fetch pending operations

Fetching the pending out-of-band operations of the registered accounts is implemented in the [FetchPendingOperationsUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/FetchPendingOperationsUseCaseImpl.kt) class. The fetch operation completes with a [PendingOutOfBandOperationsResult](https://docs.nevis.net/mobilesdk/api-references/javadoc/ch/nevis/mobile/sdk/api/operation/outofband/PendingOutOfBandOperationsResult.html), containing a set of [PendingOutOfBandOperation](https://docs.nevis.net/mobilesdk/api-references/javadoc/ch/nevis/mobile/sdk/api/operation/outofband/PendingOutOfBandOperation.html) objects together with their payloads, if there are any. If pending out-of-band operations are found, the [OutOfBandPayload](https://docs.nevis.net/mobilesdk/api-references/javadoc/ch/nevis/mobile/sdk/api/operation/outofband/OutOfBandPayload.html) of the latest one is returned it in a [PendingOperationsFoundResponse](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/model/response/PendingOperationsFoundResponse.kt), which the [ProcessOutOfBandPayloadUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/ProcessOutOfBandPayloadUseCaseImpl.kt) class processes the same way as a payload obtained from a QR code or a link. If there is no pending out-of-band operation, a [NoPendingOperationsFoundResponse](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/model/response/NoPendingOperationsFoundResponse.kt) is returned.

#### Get information

The following use cases are responsible for getting information with the help of [LocalData](https://docs.nevis.net/mobilesdk/api-references/javadoc/ch/nevis/mobile/sdk/api/localdata/LocalData.html):

- The [GetAccountsUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/GetAccountsUseCaseImpl.kt) class obtains the registered accounts.
- The [GetAuthenticatorsUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/GetAuthenticatorsUseCaseImpl.kt) class obtains the authenticator information.
- The [GetDeviceInformationUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/GetDeviceInformationUseCaseImpl.kt) class obtains the device information.

#### Get MetaData

The [MetaDataUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/MetaDataUseCaseImpl.kt) class is responsible for obtaining the information of the SDK and the application with the help of [MetaData](https://docs.nevis.net/mobilesdk/api-references/javadoc/ch/nevis/mobile/sdk/api/metadata/MetaData.html), such as the SDK version, the application facet identifier and the certificate fingerprint.

#### Get device capabilities

The [GetFidoUafAttestationInformationUseCaseImpl](app/src/main/java/ch/nevis/exampleapp/coroutines/domain/usecase/GetFidoUafAttestationInformationUseCaseImpl.kt) class is responsible for obtaining the information about what the device can support. It informs about whether the device supports [full basic FIDO UAF attestations](https://docs.nevis.net/mobilesdk/concept/security-considerations#surrogate-basic-and-full-basic-attestation) or not.

### Error handling

As this is an example app, we are directly showing the technical error occurring. Be aware that this is not to be considered best practice. Your own production app should handle the errors in a more appropriate manner such as providing translations for all your supported languages as well as simplifying the error message presented to the end-user in a way non-technical adverse people can understand and act upon them.

© 2026 made with ❤ by Nevis
