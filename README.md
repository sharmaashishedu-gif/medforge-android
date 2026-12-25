
name: Build MedForge APK

on:
  workflow_dispatch:
  push:
    branches:
      - main

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Set up Java
        uses: actions/setup-java@v5
        with:
          distribution: temurin
          java-version: '17'

      - name: Set up Gradle
        uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '8.9'

      - name: Create Android project
        run: |
          mkdir -p app/src/main/java/com/medforge/app

          cat > settings.gradle <<'EOF'
          pluginManagement {
              repositories {
                  google()
                  mavenCentral()
                  gradlePluginPortal()
              }
          }
          dependencyResolutionManagement {
              repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
              repositories {
                  google()
                  mavenCentral()
              }
          }
          rootProject.name = "MedForge"
          include(":app")
          EOF

          cat > build.gradle <<'EOF'
          plugins {
              id 'com.android.application' version '8.7.3' apply false
          }
          EOF

          cat > app/build.gradle <<'EOF'
          plugins {
              id 'com.android.application'
          }
          android {
              namespace 'com.medforge.app'
              compileSdk 35
              defaultConfig {
                  applicationId 'com.medforge.app'
                  minSdk 23
                  targetSdk 35
                  versionCode 1
                  versionName '1.0'
              }
          }
          EOF

          cat > app/src/main/AndroidManifest.xml <<'EOF'
          <manifest xmlns:android="http://schemas.android.com/apk/res/android">
              <application
                  android:theme="@android:style/Theme.Material.Light.NoActionBar"
                  android:label="MedForge">
                  <activity
                      android:name=".MainActivity"
                      android:exported="true">
                      <intent-filter>
                          <action android:name="android.intent.action.MAIN"/>
                          <category android:name="android.intent.category.LAUNCHER"/>
                      </intent-filter>
                  </activity>
              </application>
          </manifest>
          EOF

          cat > app/src/main/java/com/medforge/app/MainActivity.java <<'EOF'
          package com.medforge.app;

          import android.app.Activity;
          import android.os.Bundle;
          import android.graphics.Color;
          import android.view.Gravity;
          import android.widget.*;

          public class MainActivity extends Activity {
              LinearLayout list;
              EditText task;

              public void onCreate(Bundle b) {
                  super.onCreate(b);
                  LinearLayout root = new LinearLayout(this);
                  root.setOrientation(1);
                  root.setPadding(24,40,24,24);
                  root.setBackgroundColor(Color.rgb(15,23,42));

                  TextView title = new TextView(this);
                  title.setText("MedForge");
                  title.setTextSize(30);
                  title.setTextColor(Color.WHITE);
                  root.addView(title);

                  TextView subtitle = new TextView(this);
                  subtitle.setText("Your life. Your goals. Your progress.");
                  subtitle.setTextColor(Color.LTGRAY);
                  root.addView(subtitle);

                  task = new EditText(this);
                  task.setHint("Enter a task");
                  task.setSingleLine(true);
                  root.addView(task);

                  Button add = new Button(this);
                  add.setText("Add task");
                  root.addView(add);

                  list = new LinearLayout(this);
                  list.setOrientation(1);
                  root.addView(list);

                  add.setOnClickListener(v -> {
                      String value = task.getText().toString().trim();
                      if (!value.isEmpty()) {
                          CheckBox item = new CheckBox(this);
                          item.setText(value);
                          item.setTextColor(Color.WHITE);
                          list.addView(item);
                          task.setText("");
                      }
                  });

                  setContentView(root);
              }
          }
          EOF

      - name: Install Android SDK packages
        run: |
          SDKMANAGER=$(find "$ANDROID_HOME/cmdline-tools" -name sdkmanager -type f | head -n 1)
          yes | "$SDKMANAGER" --licenses || true
          "$SDKMANAGER" "platforms;android-35" "build-tools;35.0.0"

      - name: Build APK
        run: gradle assembleDebug

      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: MedForge-APK
          path: app/build/outputs/apk/debug/app-debug.apk
