# Citizen Android Application

A comprehensive Android application for reporting and tracking civic issues with mock Aadhaar authentication and face recognition.

## Features

### Authentication
- **Login/Signup** with mock Aadhaar number validation
- **Face Recognition** (Mock implementation - ready for real integration)
- Session management using SharedPreferences

### Core Features
- **Report Civic Issues**: Submit reports with title, description, type, photo, and location
- **View All Issues**: Browse all reported civic issues in the community
- **My Reports**: Track your submitted reports
- **Issue Status Tracking**: Monitor issue status (Pending, In Progress, Resolved, Rejected)
- **Profile Management**: View user profile and statistics

### Issue Types
- Road Issues
- Water Supply
- Electricity
- Garbage Collection
- Drainage
- Street Light
- Other

## Technology Stack

### Architecture
- **Pattern**: MVVM (Model-View-ViewModel)
- **Language**: Kotlin
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)

### Database
- **Room Database** (SQLite wrapper) for local SQL storage
- Entities: User, Issue
- DAOs: UserDao, IssueDao
- Type converters for enum handling

### Networking
- **Retrofit 2** for REST API calls
- **OkHttp** logging interceptor
- **Gson** for JSON serialization
- Repository pattern for data management

### UI Components
- **Material Design 3** components
- **ViewBinding** for type-safe view access
- **Navigation Component** for fragment navigation
- **RecyclerView** with DiffUtil for efficient list updates
- **SwipeRefreshLayout** for pull-to-refresh

### Additional Libraries
- **Glide** for image loading
- **Google Maps SDK** for location selection
- **CameraX** for camera functionality
- **Coroutines** for asynchronous operations
- **LiveData** for reactive data observation
- **WorkManager** for background tasks and notifications

## Project Structure

```
app/
├── src/main/
│   ├── java/com/citizenapp/
│   │   ├── data/
│   │   │   ├── local/
│   │   │   │   ├── dao/          # Database access objects
│   │   │   │   ├── entity/       # Room entities
│   │   │   │   ├── database/     # Database class
│   │   │   │   └── preferences/  # SharedPreferences manager
│   │   │   ├── remote/
│   │   │   │   ├── api/          # Retrofit API service
│   │   │   │   └── model/        # API request/response models
│   │   │   └── repository/       # Repository layer
│   │   ├── ui/
│   │   │   ├── auth/             # Login/Signup activities
│   │   │   ├── home/             # Home fragment & ViewModel
│   │   │   ├── myreports/        # My Reports fragment & ViewModel
│   │   │   ├── profile/          # Profile fragment & ViewModel
│   │   │   ├── report/           # New Report activity
│   │   │   ├── adapter/          # RecyclerView adapters
│   │   │   └── main/             # Main activity
│   │   ├── util/                 # Utility classes
│   │   └── CitizenApplication.kt # Application class
│   ├── res/
│   │   ├── layout/               # XML layouts
│   │   ├── values/               # Strings, colors, themes
│   │   ├── menu/                 # Navigation menus
│   │   ├── navigation/           # Navigation graph
│   │   ├── drawable/             # Drawable resources
│   │   └── xml/                  # XML configurations
│   └── AndroidManifest.xml
└── build.gradle.kts
```

## Database Schema

### User Table
- userId (Primary Key)
- name
- email
- phone
- aadhaarNumber
- profileImageUrl
- address
- createdAt

### Issue Table
- issueId (Primary Key)
- userId (Foreign Key)
- title
- description
- issueType
- status (PENDING, IN_PROGRESS, RESOLVED, REJECTED)
- photoUrl
- latitude
- longitude
- address
- createdAt
- updatedAt
- resolvedAt

## API Integration

The app uses Retrofit for backend API integration. Update the base URL in `RetrofitClient.kt`:

```kotlin
private const val BASE_URL = "https://your-backend-api.com/"
```

### API Endpoints

#### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/signup` - User registration
- `POST /api/auth/logout` - User logout

#### Issues
- `POST /api/issues` - Create new issue
- `GET /api/issues` - Get all issues
- `GET /api/issues/user/{userId}` - Get user's issues
- `GET /api/issues/{issueId}` - Get issue by ID
- `PUT /api/issues/{issueId}/status` - Update issue status
- `DELETE /api/issues/{issueId}` - Delete issue

## Setup Instructions

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd CitizenApp
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an existing project"
   - Navigate to the project directory

3. **Configure Google Maps API**
   - Get a Google Maps API key from [Google Cloud Console](https://console.cloud.google.com/)
   - Add the API key in `AndroidManifest.xml`:
     ```xml
     <meta-data
         android:name="com.google.android.geo.API_KEY"
         android:value="YOUR_GOOGLE_MAPS_API_KEY" />
     ```

4. **Update Backend URL**
   - Open `app/src/main/java/com/citizenapp/data/remote/api/RetrofitClient.kt`
   - Update `BASE_URL` with your backend API URL

5. **Build the project**
   ```bash
   ./gradlew build
   ```

6. **Run on device/emulator**
   - Connect an Android device or start an emulator
   - Click "Run" in Android Studio

## Permissions

The app requires the following permissions:
- `INTERNET` - For API calls
- `ACCESS_FINE_LOCATION` - For location selection
- `ACCESS_COARSE_LOCATION` - For approximate location
- `CAMERA` - For taking photos
- `READ_EXTERNAL_STORAGE` - For selecting photos from gallery
- `WRITE_EXTERNAL_STORAGE` - For saving photos (API < 29)
- `POST_NOTIFICATIONS` - For push notifications (API >= 33)

## Mock Features

The following features are currently mocked for demonstration:
- **Face Recognition**: Returns mock face data
- **Camera Capture**: Simulates photo capture
- **Location Selection**: Returns mock coordinates
- **API Calls**: Will fail until backend is configured

## Future Enhancements

- Real face recognition using ML Kit or similar
- Real-time notifications using Firebase Cloud Messaging
- Image compression before upload
- Offline mode with sync capability
- Issue comments and updates
- Admin panel for issue management
- Analytics and reporting
- Multi-language support

## Building for Production

1. Update `build.gradle.kts` with proper signing configuration
2. Configure ProGuard rules for release builds
3. Test thoroughly on multiple devices
4. Generate signed APK/AAB for Play Store

## License

This project is created for educational purposes.

## Support

For issues and questions, please create an issue in the repository.
