# Firebase Setup Instructions

## 🔥 Setting up Firebase for Daily Task Manager

The app currently uses placeholder Firebase configuration. To enable Google Sign-In, you need to set up a real Firebase project.

### Step 1: Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click **"Create a project"**
3. Enter project name: `daily-task-manager` (or any name you prefer)
4. Enable Google Analytics (optional)
5. Click **"Create project"**

### Step 2: Add Android App

1. In your Firebase project, click **"Add app"** → **Android**
2. Enter your Android package name: `com.mohsin.dailytaskmanager`
3. Enter app nickname: `Daily Task Manager`
4. Add SHA-1 fingerprint (see instructions below)
5. Click **"Register app"**

### Step 3: Get SHA-1 Fingerprint

Run this command in your project directory:

```bash
# For debug keystore (development)
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android

# For release keystore (production)
keytool -list -v -keystore /path/to/your/release-keystore.jks -alias your-alias-name
```

Copy the SHA-1 fingerprint and add it to your Firebase project.

### Step 4: Download google-services.json

1. Download the `google-services.json` file from Firebase Console
2. Replace the placeholder file at: `app/google-services.json`
3. **IMPORTANT**: The real file should NOT be committed to Git for security

### Step 5: Enable Authentication

1. In Firebase Console, go to **Authentication** → **Sign-in method**
2. Enable **Google** provider
3. Set support email
4. Save configuration

### Step 6: Setup Firestore Database

1. Go to **Firestore Database** in Firebase Console
2. Click **"Create database"**
3. Start in **production mode** (we'll adjust rules later)
4. Choose your preferred location
5. Update security rules:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Allow users to read/write their own tasks
    match /users/{userId}/tasks/{taskId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Allow users to create their user document
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

### Step 7: Update App Configuration

The `default_web_client_id` in `app/src/main/res/values/strings.xml` will be automatically updated when you add the real `google-services.json` file.

### Step 8: Test the App

1. Build and run the app
2. Try signing in with your Google account
3. Verify tasks are saved to your Firebase project

## 🛡️ Security Notes

- Never commit real `google-services.json` to version control
- Add `google-services.json` to your `.gitignore` file
- Use environment-specific configurations for production

## 🔧 Troubleshooting

### Common Issues:

1. **"Sign-in failed" error**
   - Check SHA-1 fingerprint is correct
   - Verify `google-services.json` is in the right location
   - Ensure Google Sign-In is enabled in Firebase Console

2. **"Network error" when saving tasks**
   - Check Firestore rules allow authenticated users
   - Verify internet connection
   - Check Firebase project billing (Firestore requires billing for production use)

3. **"Package name mismatch" error**
   - Ensure package name in Firebase matches `com.mohsin.dailytaskmanager`
   - Clean and rebuild the project

### Debug Steps:

1. Check Firebase Console logs
2. Enable debug logging in the app
3. Verify network connectivity
4. Test with different Google accounts

## 📱 Production Deployment

Before deploying to Google Play Store:

1. Generate release SHA-1 fingerprint
2. Add release keystore SHA-1 to Firebase
3. Test with release build
4. Update Firestore security rules
5. Set up proper backup and monitoring

## 🆘 Need Help?

If you encounter issues:
1. Check [Firebase Documentation](https://firebase.google.com/docs)
2. Review [Google Sign-In Guide](https://developers.google.com/identity/sign-in/android)
3. Check Firebase Console for error logs
4. Ensure all prerequisites are met

The app is designed to work seamlessly once Firebase is properly configured!
