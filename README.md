# MathQuiz - Android Mathematics Learning Game

MathQuiz is a native Android mathematics learning application originally developed as an academic project, later restored and modernized for my software development portfolio.

The application provides interactive arithmetic challenges with multiple difficulty levels, countdown timers, real-time scoring, Firebase authentication, and cloud-based personal scores and game history while preserving the original visual design.

## Features

- User registration and email/password authentication
- Remember Me and secure sign-out
- Randomly generated arithmetic questions
- Addition, subtraction, multiplication and division
- Three difficulty levels
- Per-question countdown timer
- Immediate answer feedback
- Automatic score and percentage calculation
- Personal best scores by difficulty
- Cloud-based game history
- Account-specific score storage
- Background music controls
- Quiz state restoration during activity recreation

## Screenshots

### Authentication

| Welcome | Login | Registration |
|---|---|---|
| <img src="screenshots/01-welcome.png" width="220"> | <img src="screenshots/02-login.png" width="220"> | <img src="screenshots/03-register.png" width="220"> |

### Gameplay

| Main Menu | Difficulty Selection | Active Quiz |
|---|---|---|
| <img src="screenshots/04-main-menu.png" width="220"> | <img src="screenshots/05-difficulty.png" width="220"> | <img src="screenshots/06-gameplay.png" width="220"> |

### Results and History

| Final Score | High Scores | Game History |
|---|---|---|
| <img src="screenshots/07-final-score.png" width="220"> | <img src="screenshots/09-high-scores.png" width="220"> | <img src="screenshots/10-game-history.png" width="220"> |

## Technologies

| Technology | Purpose |
|---|---|
| Java | Application logic |
| XML | Native Android user interface |
| Android SDK | Mobile application development |
| Firebase Authentication | User registration and authentication |
| Cloud Firestore | Cloud-based profiles and quiz results |
| Firestore Security Rules | Access control and data validation |
| SharedPreferences | Session preferences |
| Gradle | Build and dependency management |
| JUnit | Automated unit testing |
| Git and GitHub | Version control |

## Game Mechanics

Each round consists of 10 randomly generated arithmetic questions with four unique answer choices.

| Difficulty | Time per Question |
|---|---|
| Low | 20 seconds |
| Medium | 15 seconds |
| High | 10 seconds |

Each correct answer earns one point. Incorrect answers and timeouts earn zero points.

At the end of each round, the application displays the final score, percentage, correct answers, incorrect answers, timeouts and personal best.

## Application Architecture

| Component | Responsibility |
|---|---|
| QuizSession | Question generation, quiz state and scoring |
| Difficulty | Difficulty configuration and time limits |
| AccountStore | Firebase session management |
| ScoreStore | Firestore score storage and retrieval |
| SessionActivity | Authentication-aware activity navigation |
| MathQuizApp | Music playback and application lifecycle |
| Android Activities | Screen navigation and user interaction |
| XML Layouts | Original application interface |

## Firebase Integration

Firebase Authentication provides email/password registration and login. Cloud Firestore stores user profiles and completed quiz results.

Database structure:

```text
users/
    {userId}/
        uid
        username
        email
        createdAt
        lastLogin
        scores/
            {scoreId}/
                id
                difficulty
                correct
                wrong
                timeout
                total
                percentage
                date
```

Each authenticated user can access only their own profile and quiz history.

## Security

The application implements Firebase security rules to enforce:

- Authenticated access to user data
- Account-level data isolation
- Score document validation
- Valid difficulty levels and score totals
- Consistent score percentages
- Server-generated score timestamps
- Protection against modification and deletion of existing scores
- Rejection of unexpected score fields

Authentication is managed by Firebase rather than storing raw passwords locally.

## Getting Started

### Prerequisites

- Java JDK 17 or compatible version
- Android SDK Platform 35
- Android SDK Build Tools 35.0.0
- Android device or emulator running API 23 or higher
- Firebase project
- Internet connection

### Firebase Configuration

1. Create a Firebase project.
2. Register an Android application using the package name:

   `com.example.mathquizapplication`

3. Download the `google-services.json` configuration file.
4. Place it inside the `app/` directory.
5. Enable Email/Password authentication.
6. Create a Cloud Firestore database.
7. Configure the Firestore security rules provided in this repository.

The Firebase configuration file is excluded from version control so developers can connect the application to their own Firebase projects.

### Build the Application

On Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

On macOS or Linux:

```bash
./gradlew assembleDebug
```

The generated APK is available at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Install the Application

Connect an Android device or start an emulator.

```powershell
.\gradlew.bat :app:installDebug
```

## Testing

The application has undergone automated unit testing, manual Android emulator testing and Firebase security rule simulations.

Verified functionality includes:

- User registration and authentication
- Quiz gameplay and scoring
- Cloud score storage and retrieval
- Personal best scores
- Game history
- Account isolation
- Remember Me functionality
- Sign-out
- Authorized and unauthorized database access
- Score modification and deletion protection
- Rejection of malformed score submissions

Run the automated unit tests:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

## Project Modernization

The original application was restored and enhanced with:

- Updated Android build configuration
- A reusable arithmetic quiz engine
- Functional authentication and session management
- Firebase cloud integration
- Persistent personal scores and game history
- Database security rules
- Improved application state management
- Automated and manual testing

The original artwork, screen designs, colors and button styles were retained, with minor layout adjustments for functionality and readability.

## Limitations

- Authentication and cloud score saving require an internet connection.
- Email verification is not currently enforced.
- Scores are calculated on the client. Database validation does not provide complete server-side anti-cheat protection.
- The debug APK is intended for demonstration and testing rather than production distribution.

## Developer

**Praveen Dhanaraj**

Software Development Portfolio Project