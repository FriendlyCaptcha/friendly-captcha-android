# Changelog

## 1.1.5
**Date**: 2026-12-30

* Fix `start()` and `reset()` doing nothing when the SDK's `Context` is not directly an `Activity` (#16).
* Fix `start()` being lost when called before the widget is ready.
* Fix `state` and `response` on the widget handle not updating.
* Update embedded `@friendlycaptcha/sdk` to latest version ([v1.1.6](https://www.npmjs.com/package/@friendlycaptcha/sdk/v/1.1.6)), which fixes connection errors ignoring the dark theme (#24).
* Fix a light edge around the widget in the dark theme (#22).

## 1.1.4
**Date**: 2026-12-23

* Update embedded `@friendlycaptcha/sdk` to latest version ([v1.1.5](https://www.npmjs.com/package/@friendlycaptcha/sdk/v/1.1.5)).

## 1.1.2
**Date**: 2026-01-20

* Update embedded `@friendlycaptcha/sdk` to latest version ([v0.1.37](https://www.npmjs.com/package/@friendlycaptcha/sdk/v/0.1.37)).


## 1.1.1
**Date**: 2025-12-22

* Add a guard against starting an Activity from a non-Activity context.
* Update embedded `@friendlycaptcha/sdk` to latest version ([v0.1.36](https://www.npmjs.com/package/@friendlycaptcha/sdk/v/0.1.36)).

## 1.1.0
**Date**: 2025-08-27

* Fix custom languages not working (#7).
* Fix icons being overwritten by Friendly Captcha SDK in some cases (#9).
* Fix name clashes with other libraries for assets such as `index.html (#11).
* Update embedded `@friendly-captcha/sdk` to latest version ([v0.1.32](https://www.npmjs.com/package/@friendlycaptcha/sdk/v/0.1.32)).

## 1.0.2
**Date**: 2024-11-19

* Make the constants on `FriendlyCaptchaWidgetState` easier to use from Java.

## 1.0.1
**Date**: 2024-11-19

* No changes to SDK, only to the release process.

## 1.0.0
**Date**: 2024-11-19

* Initial published release of the SDK.