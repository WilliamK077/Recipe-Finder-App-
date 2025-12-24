# My Recipe Finder - Project Structure Documentation

## Overview
My Recipe Finder is an Android application that allows users to search for recipes using the Spoonacular API, save favorites, and manage search history. The app implements modern Android architecture patterns including MVVM, Repository pattern, and local database persistence.

---

## Project Directory Structure

```
myrecipefinder/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/williamkanyensha/myrecipefinder/
│   │   │   │   ├── MainActivity.java
│   │   │   │   │
│   │   │   │   ├── activities/                          # UI Activities
│   │   │   │   │   ├── LoginActivity.java
│   │   │   │   │   ├── RegisterActivity.java
│   │   │   │   │   ├── SearchHistoryActivity.java
│   │   │   │   │   ├── RecipeDetailActivity.java
│   │   │   │   │   └── FavoritesActivity.java
│   │   │   │   │
│   │   │   │   ├── adapters/                           # RecyclerView Adapters
│   │   │   │   │   ├── RecipeAdapter.java
│   │   │   │   │   ├── IngredientAdapter.java
│   │   │   │   │   └── SearchHistoryAdapter.java
│   │   │   │   │
│   │   │   │   ├── api/                                # Network/API Integration
│   │   │   │   │   ├── RetrofitClient.java
│   │   │   │   │   ├── SpoonacularApiService.java
│   │   │   │   │   └── RecipeSearchResponse.java
│   │   │   │   │
│   │   │   │   ├── database/                           # Local Database Layer
│   │   │   │   │   ├── AppDatabase.java
│   │   │   │   │   ├── RecipeDatabaseHelper.java
│   │   │   │   │   │
│   │   │   │   │   ├── dao/                            # Data Access Objects
│   │   │   │   │   │   ├── FavoriteDao.java
│   │   │   │   │   │   ├── RecipeDao.java
│   │   │   │   │   │   ├── SearchHistoryDao.java
│   │   │   │   │   │   ├── SearchDao.java
│   │   │   │   │   │   ├── UserDao.java
│   │   │   │   │   │   └── IngredientDao.java
│   │   │   │   │   │
│   │   │   │   │   ├── entities/                       # Room Database Entities
│   │   │   │   │   │   ├── RecipeEntity.java
│   │   │   │   │   │   ├── FavoriteEntity.java
│   │   │   │   │   │   └── SearchHistoryEntity.java
│   │   │   │   │   │
│   │   │   │   │   ├── converter/                      # Type Converters
│   │   │   │   │   └── converters/
│   │   │   │   │       └── [TypeConverters for Room]
│   │   │   │   │
│   │   │   │   ├── models/                             # Data Models
│   │   │   │   │   ├── Recipe.java
│   │   │   │   │   ├── Ingredient.java
│   │   │   │   │   ├── ExtendedIngredient.java
│   │   │   │   │   └── User.java
│   │   │   │   │
│   │   │   │   ├── repository/                         # Repository Pattern
│   │   │   │   │   ├── RecipeRepository.java
│   │   │   │   │   ├── OfflineRecipeRepository.java
│   │   │   │   │   └── PermanentOfflineRepository.java
│   │   │   │   │
│   │   │   │   ├── sync/                               # Background Sync
│   │   │   │   │   └── SyncWorker.java
│   │   │   │   │
│   │   │   │   └── utils/                              # Utility Classes
│   │   │   │       ├── Constants.java
│   │   │   │       └── NetworkUtil.java
│   │   │   │
│   │   │   ├── res/                                   # Resources
│   │   │   │   ├── layout/                            # XML Layout Files
│   │   │   │   │   └── [Activity & Fragment layouts]
│   │   │   │   │
│   │   │   │   ├── drawable/                          # Vector Drawables & Images
│   │   │   │   ├── drawable-v24/
│   │   │   │   ├── mipmap-*/                          # App Icons (multiple densities)
│   │   │   │   │   ├── mipmap-hdpi/
│   │   │   │   │   ├── mipmap-mdpi/
│   │   │   │   │   ├── mipmap-xhdpi/
│   │   │   │   │   ├── mipmap-xxhdpi/
│   │   │   │   │   └── mipmap-xxxhdpi/
│   │   │   │   │
│   │   │   │   ├── values/                            # String, Color, Dimension Resources
│   │   │   │   ├── values-night/                      # Night Mode Resources
│   │   │   │   │
│   │   │   │   ├── menu/                              # Menu Resources
│   │   │   │   │
│   │   │   │   ├── xml/                               # XML Configuration Files
│   │   │   │   └── mipmap-anydpi-v26/                # Adaptive Icons
│   │   │   │
│   │   │   └── AndroidManifest.xml                    # App Manifest
│   │   │
│   │   ├── androidTest/                               # Instrumentation Tests
│   │   └── test/                                      # Unit Tests
│   │
│   ├── build.gradle.kts                               # App-level Build Configuration
│   ├── proguard-rules.pro                             # ProGuard Rules
│   ├── google-services.json                           # Firebase Configuration
│   ├── google-services.json.template                  # Firebase Config Template
│   │
│   └── release/
│       └── app-release.aab                            # Generated Release Bundle
│
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
│
├── build.gradle.kts                                   # Project-level Build Configuration
├── settings.gradle.kts                                # Gradle Settings
├── gradle.properties                                  # Gradle Properties
├── gradlew                                            # Gradle Wrapper Script (Linux/Mac)
├── gradlew.bat                                        # Gradle Wrapper Script (Windows)
├── local.properties                                   # Local SDK Configuration
├── .gitignore                                         # Git Ignore Rules
└── .gradle/                                           # Gradle Cache Directory
    .idea/                                             # Android Studio IDE Configuration
    build/                                             # Build Outputs Directory
```

---

## Module Breakdown

### 1. **Activities** (`activities/`)
- **LoginActivity.java** - User login screen and authentication
- **RegisterActivity.java** - User registration and account creation
- **SearchHistoryActivity.java** - Display user's search history
- **RecipeDetailActivity.java** - Display detailed recipe information
- **FavoritesActivity.java** - Display saved favorite recipes

### 2. **Adapters** (`adapters/`)
- **RecipeAdapter.java** - RecyclerView adapter for displaying recipe lists
- **IngredientAdapter.java** - RecyclerView adapter for displaying recipe ingredients
- **SearchHistoryAdapter.java** - RecyclerView adapter for displaying search history

### 3. **API Layer** (`api/`)
- **RetrofitClient.java** - Singleton Retrofit HTTP client configuration
- **SpoonacularApiService.java** - Retrofit interface defining API endpoints
- **RecipeSearchResponse.java** - Model for API response deserialization

### 4. **Database Layer** (`database/`)

#### DAOs (`database/dao/`)
- **FavoriteDao.java** - CRUD operations for favorites
- **RecipeDao.java** - CRUD operations for recipes
- **SearchHistoryDao.java** - CRUD operations for search history
- **SearchDao.java** - Search-related database queries
- **UserDao.java** - CRUD operations for user data
- **IngredientDao.java** - CRUD operations for ingredients

#### Entities (`database/entities/`)
- **RecipeEntity.java** - Room database entity for recipes
- **FavoriteEntity.java** - Room database entity for favorites
- **SearchHistoryEntity.java** - Room database entity for search history

#### Core Classes
- **AppDatabase.java** - Room database singleton
- **RecipeDatabaseHelper.java** - Database initialization and migration helper

### 5. **Models** (`models/`)
- **Recipe.java** - Recipe data model
- **Ingredient.java** - Ingredient data model
- **ExtendedIngredient.java** - Extended ingredient details
- **User.java** - User authentication model

### 6. **Repository Pattern** (`repository/`)
- **RecipeRepository.java** - Main repository for recipe data with online/offline support
- **OfflineRecipeRepository.java** - Offline-only recipe repository implementation
- **PermanentOfflineRepository.java** - Permanent offline data storage repository

### 7. **Synchronization** (`sync/`)
- **SyncWorker.java** - WorkManager background task for syncing data

### 8. **Utilities** (`utils/`)
- **Constants.java** - Application-wide constants
- **NetworkUtil.java** - Network connectivity checking utilities

### 9. **Resources** (`res/`)
- **layout/** - XML files for Activities and Fragments
- **drawable/** - Vector graphics and image assets
- **mipmap-*/** - App icons for different screen densities
- **values/** - Strings, colors, dimensions, styles
- **values-night/** - Dark mode specific resources
- **menu/** - Menu definitions
- **xml/** - Configuration files (notification channels, widget configs)

---

## Key Technologies & Dependencies

### Architecture Pattern
- **MVVM (Model-View-ViewModel)** - Separation of concerns
- **Repository Pattern** - Abstraction of data sources
- **Offline-First Approach** - Local caching with Room database

### Libraries & Frameworks
- **Retrofit** - HTTP client for API calls
- **Room Database** - Local SQLite database ORM
- **WorkManager** - Background task scheduling
- **Firebase** - Backend services (optional)
- **RecyclerView** - List display
- **LiveData & ViewModel** - Lifecycle-aware data binding

### Android Components
- **Activities** - UI screens
- **RecyclerView Adapters** - Dynamic list rendering
- **SharedPreferences** - Key-value data storage
- **Notification Channels** - System notifications

---

## Data Flow

1. **Search Recipe**
   - User enters search query in MainActivity
   - Query sent to Spoonacular API via RetrofitClient
   - Results displayed via RecipeAdapter
   - Search stored in SearchHistoryEntity

2. **View Recipe Details**
   - User clicks recipe from list
   - RecipeDetailActivity loads full recipe data
   - Ingredients displayed via IngredientAdapter
   - Option to save to favorites

3. **Save Favorite**
   - User taps favorite button
   - Recipe saved to FavoriteEntity via FavoriteDao
   - Persisted in AppDatabase

4. **Offline Support**
   - RecipeRepository checks network status via NetworkUtil
   - Falls back to cached data from OfflineRecipeRepository
   - SyncWorker syncs data when connection restored

---

## File Organization Rationale

- **Separation of Concerns**: Each package has a single responsibility (UI, API, Database, Models)
- **Scalability**: Easy to add new features without modifying existing code
- **Testability**: Clear interfaces and dependencies for unit testing
- **Maintainability**: Organized structure makes code navigation intuitive
- **Offline-First**: Multiple repository implementations handle different data scenarios

---

## Build Configuration Files

- **build.gradle.kts** - Gradle build script with dependencies and plugins
- **settings.gradle.kts** - Multi-module project configuration
- **gradle.properties** - Gradle system properties
- **local.properties** - SDK locations (not version controlled)
- **proguard-rules.pro** - Code obfuscation rules for release builds

---

## Version Control

- **.gitignore** - Excludes generated files, build outputs, and local configurations
- **google-services.json.template** - Template for Firebase config (actual file excluded from git)

