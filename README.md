# Student Companion App

An Android-based application designed to help students manage their academic activities through a centralized platform.




## Project Overview

The Student Companion App is developed as part of an MCA academic project. Its main purpose is to provide students with convenient access to important academic information, including class timetables, attendance records, assignments, and college notifications.

The application is developed using Java and XML in Android Studio, with Firebase services used for authentication and cloud database management.




## Key Features

- **Student Registration and Login:** Secure user authentication using Firebase Authentication.

- **Dashboard:** Personalized dashboard with navigation to the available modules.

- **Timetable Management:** View weekly class schedules, including subjects, timings, classrooms, and faculty details.

- **Attendance Management:** View subject-wise attendance and automatically calculate the overall attendance percentage.

- **Assignment Management:** View assignment details, due dates, and individual submission statuses.

- **Notifications:** Access academic announcements, reminders, and important notices.

- **Cloud Database:** Store and retrieve academic information using Firebase Cloud Firestore.




## Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application logic and functionality |
| XML | User interface design |
| Android Studio | Development environment |
| Firebase Authentication | Student registration and login |
| Cloud Firestore | Cloud database and data management |
| Gradle | Project build and dependency management |




## Application Modules

1. Login and Registration

2. Student Dashboard

3. Timetable

4. Attendance

5. Assignments

6. Notifications




## Project Structure

    STUDENT_COMPANION_CAPSTONE/
    ├── app/
    │   ├── src/
    │   │   └── main/
    │   │       ├── java/
    │   │       │   └── com/example/student_companion/
    │   │       │       ├── MainActivity.java
    │   │       │       ├── RegisterActivity.java
    │   │       │       ├── DashboardActivity.java
    │   │       │       ├── TimetableActivity.java
    │   │       │       ├── AttendanceActivity.java
    │   │       │       ├── AssignmentsActivity.java
    │   │       │       └── NotificationsActivity.java
    │   │       ├── res/
    │   │       └── AndroidManifest.xml
    │   └── build.gradle.kts
    ├── gradle/
    ├── build.gradle.kts
    ├── settings.gradle.kts
    └── README.md




## Firebase Configuration

This project uses Firebase Authentication and Cloud Firestore.

To configure Firebase for your local installation:

1. Create a Firebase project through the \[Firebase Console](https://console.firebase.google.com/).

2. Register an Android application using the package name: &#x20;  `com.example.student\_companion`

3. Download the `google-services.json` configuration file.

4. Place the file inside the `app/` directory.

5. Enable Email/Password authentication in Firebase Authentication.

6. Create a Cloud Firestore database and configure the required security rules.

7. Open the project in Android Studio and allow Gradle to sync.



### *Note: The Firebase configuration file is intentionally excluded from this repository.*




## Installation and Setup

1. Clone or download this repository.

2. Open the project in Android Studio.

3. Complete the Firebase configuration described above.

4. Allow Gradle to sync the project dependencies.

5. Connect an Android device or start an Android emulator.

6. Build and run the application.




## Project Limitations

The current version focuses on the core academic management features. Study Materials and My Profile options are displayed on the dashboard but are not fully implemented. Automated push notifications and online assignment submission are also outside the current implementation.




## Future Enhancements

- Implement a complete student profile management module.

- Add study material upload and download functionality.

- Introduce automated push notifications.

- Enable online assignment submission.

- Improve the application with additional academic management features.




## Author

**Developed as an MCA Academic Project**


**Project Name:** Student Companion App  

**Specialization:** Artificial Intelligence and Machine Learning





## License

This project is developed for academic and learning purposes.




## Application Screenshots

<p align="center">
    <img src="Screenshots/login_screen.png" width="250">
    <img src="Screenshots/reg_screen.png" width="250">
    <img src="Screenshots/dash_screen.png" width="250">
</p>
<p aligh="center">
    <img src="Screenshots/timetable_screen.png" width="240">
    <img src="Screenshots/attendance_screen.png" width="240">
    <img src="Screenshots/assign_screen.png" width="240">
    <img src="Screenshots/notifi_screen.png" width="240">
</p>
