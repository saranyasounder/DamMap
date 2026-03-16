# DamMap – OSU Food Finder

DamMap is an Android mobile application designed to help **Oregon State University students discover food spots across campus**. The app provides an interactive map interface where users can locate dining options, view nearby food locations, and save their favorite places for quick access.

To ensure the platform is used only by OSU students, DamMap requires users to authenticate using their **@oregonstate.edu email address**.

---

## App Functionality

### 1. Secure User Authentication

DamMap requires users to sign in using their **Oregon State University email address**.

Authentication features include:

- Login with an existing account
- Register a new account
- Password reset via email
- Password validation with security requirements
- Persistent login session

Authentication is handled through **Firebase Authentication**.

---

### 2. Account Registration

Users who do not yet have an account can create one directly from the login screen.

Registration includes:

- Email validation to ensure the user has an **OSU email address**
- Password confirmation
- Strong password requirements

Password rules:

- Minimum **8 characters**
- At least **1 uppercase letter**
- At least **1 lowercase letter**
- At least **1 number**
- At least **1 special character**
- **No spaces allowed**

Clear validation messages guide users during account creation.

---

### 3. Password Reset

If users forget their password, they can request a password reset using the **Forgot Password** option.

This feature:

- Sends a password reset link via Firebase
- Provides confirmation feedback to the user
- Handles invalid or unregistered emails

---

### 4. Interactive Food Map

The core feature of DamMap is the **interactive map of food locations on campus**.

The map allows users to:

- View food spots located around OSU
- See locations plotted directly on the campus map
- Tap map markers to explore different dining options
- Quickly identify nearby food locations
- Navigate visually to different food spots

This feature helps students find places to eat without needing to search through multiple websites or apps.

---

### 5. Food Spot Information

Each food location in the app provides useful information, such as:

- Name of the food location
- Position on the campus map
- Basic details about the dining spot

This allows students to quickly understand what food options are available nearby.

---

### 6. Favorite Food Spots

Users can save preferred food locations as **favorites**.

Favorite functionality includes:

- Marking food spots as favorites
- Viewing saved favorite locations
- Quickly returning to commonly visited dining spots

This helps students keep track of their go-to places on campus.

---

### 7. Session Persistence

Once a user logs in, the app stores their session locally using **SharedPreferences**.

This allows:

- Users to stay logged in between sessions
- Faster access to the app
- Automatic navigation to the main screen if the user has already logged in

Stored data includes:

- User ID
- Email address
- Login state

