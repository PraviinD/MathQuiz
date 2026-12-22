# MathQuiz - Testing and Verification

## 1. Build Verification

| Check | Result |
|---|---|
| Android debug build | Passed |
| Gradle JVM unit tests | Passed |
| Debug APK generation | Passed |
| Firebase dependency integration | Passed |
| Installation on Pixel 9a emulator | Passed |

## 2. Functional Testing

Manual testing was performed using an Android Pixel 9a emulator.

| Test | Result |
|---|---|
| User registration | Passed |
| Email/password authentication | Passed |
| Firebase user profile creation | Passed |
| Quiz gameplay | Passed |
| Final score calculation | Passed |
| Percentage calculation | Passed |
| Cloud score storage | Passed |
| Personal best score retention | Passed |
| High scores menu | Passed |
| Game history retrieval | Passed |
| Account isolation | Passed |
| Remember Me enabled | Passed |
| Remember Me disabled | Passed |
| User sign-out | Passed |
| Gameplay after security rules update | Passed |

## 3. Firebase Security Testing

Security rules were tested using the Firebase Firestore Rules Playground.

| Test | Expected Result | Actual Result |
|---|---|---|
| Unauthenticated profile read | Denied | Denied |
| Cross-account profile read | Denied | Denied |
| Authorized profile read | Allowed | Allowed |
| Cross-account score read | Denied | Denied |
| Existing score deletion | Denied | Denied |
| Existing score modification | Denied | Denied |
| Malformed score creation | Denied | Denied |
| Valid score submission through the application | Allowed | Allowed |

All planned security simulations passed.

The malformed score test included an impossible score of 15/10, a percentage of 150%, and a missing required timestamp.

## 4. Automated Unit Testing

The project includes JVM unit tests for the quiz engine and legacy password hashing utility.

Run the unit tests using:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Build the debug APK using:

```powershell
.\gradlew.bat :app:assembleDebug
```

Run both together:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

## 5. Testing Environment

| Component | Configuration |
|---|---|
| Operating system | Windows |
| Development environment | Visual Studio Code |
| Emulator | Google Pixel 9a |
| Programming language | Java |
| Build system | Gradle |
| Authentication | Firebase Authentication |
| Database | Cloud Firestore |
| Compile SDK | Android API 35 |
| Minimum SDK | Android API 23 |

## 6. Testing Limitations

- Firebase integration was verified through manual emulator testing and security rule simulations.
- Automated Firebase integration and end-to-end instrumentation tests have not been completed.
- The security rules validate score structure and consistency but do not provide complete server-side anti-cheat protection.
- The malformed score test does not independently verify every individual validation condition.
- Testing across additional physical devices and Android versions remains future work.
- The generated debug APK is intended for testing and portfolio demonstrations.

## 7. Final Verification

The application successfully completed the planned functional tests, Firestore security simulations, automated JVM unit tests and final debug build.

Final build status: **BUILD SUCCESSFUL**

Verification date: December 22, 2026.