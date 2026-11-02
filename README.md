# SMART BILL PRO

### Commercial Vehicle Billing, Invoice & Driver Salary System (CSPDCL)
**Developed by D-pesh Rathore**

**SMART BILL PRO** is a commercial-grade, native Android application engineered for contractors providing hired utility vehicles (TATA 407, Mahindra 207, Bolero Pikup) to Chhattisgarh State Power Distribution Company Limited (CSPDCL). 

The application transforms the original web system into a **100% Native Jetpack Compose** experience with **Room Database** local-first persistence, **Firebase Cloud Firestore** synchronization, and an **A4 PDF Generation & Printing Engine** that guarantees exact document fidelity.

---

## Key Features

1. **Native Jetpack Compose UI/UX:**
   - Designed following Material 3 guidelines with Deep Navy (`#0F172A`) and Indigo (`#4F46E5`) branding.
   - 5 primary navigation tabs: **Home Dashboard**, **Create Bill**, **Bill History**, **Vehicle Management**, and **Settings**.
   - Edge-to-edge support with safe area insets and dark mode adaptability.

2. **Accurate Billing Calculation Engine:**
   - **Odometer calculations:** Total Run = $\max(0, \text{Closing KM} - \text{Opening KM})$.
   - **Extra KM charges:** Extra Run = $\max(0, \text{Total Run} - 1250)$, Extra Amount = $\text{Extra Run} \times \text{Extra KM Rate}$.
   - **Driver Wages (Total B):** Daily Wages (₹11,810) + EPF (13%) + ESIC (₹383.83) + Bonus (8.33%).
   - **Additional Driver Multiplier:** $\text{Total C} = \text{Total B} \times \max(0, \text{Driver Count} - 1)$.
   - **GST Application:** CGST (9%) + SGST (9%) for GST-enabled vehicles; zero tax for non-GST vehicles.
   - **Indian Currency Number-to-Words:** Automatic formatting into Crore, Lakh, Thousand, Hundred, and Rupees.

3. **Pre-Configured Vehicles:**
   - **Vehicle 1 (CG-11 AP 5970):** VIJAY RATHORE, TATA 407 (PICK-UP), Monthly ₹52,800, Extra ₹14.20/KM, GST Enabled, 0 Drivers.
   - **Vehicle 2 (CG-11 AW 7858):** VIJAY RATHORE, MAHINDRA 207, Monthly ₹43,800, Extra ₹11.40/KM, GST Enabled, 3 Drivers.
   - **Vehicle 3 (CG-11 BJ 7967):** VIJAY RATHORE, TATA 207, Monthly ₹43,800, Extra ₹11.40/KM, GST Enabled, 3 Drivers.
   - **Vehicle 4 (CG-11 AX-7408):** MONGRA BAI, Non-GST, 3 Drivers, **Main Bill Header: MISS M. RATHORE** (while owner name remains MONGRA BAI in all other official records).

4. **100% Fidelity A4 PDF & Print Engine:**
   - Generates exact A4 documents:
     1. **Hindi Covering Letter:** Official letter to Executive Engineer (सं./स.) CSPDCL Sakti.
     2. **Main Bill:** Complete itemized breakdown with logbook references and signature blocks.
     3. **Certificate:** Guarantee run compliance and logbook volume/page certification.
     4. **Tax Invoice:** SAC 9985 invoice for GST vehicles.
     5. **Driver Salary Slips:** Individual driver payment vouchers for configured drivers.
   - **Direct Printing:** Android Print Framework via system print dialog.
   - **Direct WhatsApp Sharing:** Shares formatted text summary with attached PDF file.
   - **Native File Sharing:** Secure Android `FileProvider` sharing to Gmail, Drive, etc.

5. **Offline-First & Cloud Sync:**
   - **Room Database:** Local SQLite database as the single source of truth.
   - **Cloud Firestore:** Automatic synchronization to `users/{uid}/bills/{billId}` when online.
   - **Firebase Authentication:** Secure email/password login and guest mode.

---

## Project Structure

```
app/src/main/
├── AndroidManifest.xml
├── java/com/example/
│   ├── MainActivity.kt
│   ├── data/
│   │   ├── database/
│   │   │   ├── AppDatabase.kt
│   │   │   ├── BillDao.kt
│   │   │   ├── BillEntity.kt
│   │   │   ├── VehicleDao.kt
│   │   │   └── VehicleEntity.kt
│   │   ├── firebase/
│   │   │   └── FirebaseSyncManager.kt
│   │   ├── model/
│   │   │   ├── Bill.kt
│   │   │   ├── PrintDocumentType.kt
│   │   │   └── Vehicle.kt
│   │   └── repository/
│   │       └── BillingRepository.kt
│   ├── domain/
│   │   ├── BillingCalculationEngine.kt
│   │   └── CloneBillUseCase.kt
│   ├── pdf/
│   │   ├── AndroidPrintUtils.kt
│   │   └── HtmlTemplateEngine.kt
│   └── ui/
│       ├── components/
│       │   ├── AppTopBar.kt
│       │   ├── AuthDialog.kt
│       │   ├── MetricCard.kt
│       │   └── PdfOptionsDialog.kt
│       ├── navigation/
│       │   └── Screen.kt
│       ├── screens/
│       │   ├── form/CreateBillScreen.kt
│       │   ├── history/HistoryScreen.kt
│       │   ├── home/HomeScreen.kt
│       │   ├── preview/PdfPreviewScreen.kt
│       │   ├── reports/ReportsScreen.kt
│       │   └── vehicles/VehicleManagementScreen.kt
│       ├── theme/
│       │   ├── Color.kt
│       │   ├── Theme.kt
│       │   └── Type.kt
│       └── viewmodel/
│           └── BillingViewModel.kt
└── res/
    ├── drawable/
    ├── mipmap-*/
    ├── values/
    └── xml/
```

---

## How to Open the Project in Android Studio

1. Clone or download the repository.
2. Launch **Android Studio Ladybug (2024.2.1+)** or higher.
3. Select **File > Open** and choose the root directory of the project.
4. Let Gradle sync automatically with JDK 17.

---

## How to Configure Firebase

1. Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
2. Enable **Authentication** (Email/Password sign-in method).
3. Enable **Cloud Firestore** in production or test mode.
4. Add an Android app with Package Name `com.aistudio.smartbillpro.qzvlk`.
5. Download `google-services.json` and place it in the `/app` folder.
6. The app supports full offline operation even without Firebase!

---

## How to Build the APK Locally

Run the following command in the terminal:

```bash
gradle assembleDebug
```

The compiled Debug APK will be located at:
`app/build/outputs/apk/debug/app-debug.apk`

To run unit tests:
```bash
gradle testDebugUnitTest
```

---

---

## How to Build APK on GitHub (Zero-Error Automated CI/CD)

The repository includes a production-ready, fail-proof workflow at `.github/workflows/build-apk.yml`:

### Automated Triggers:
1. **Any Push / Commit:** Whenever you push code to any branch (`main`, `master`, etc.), GitHub Actions automatically builds the APK.
2. **Pull Requests:** Verified on all incoming PRs.
3. **Manual Trigger (`workflow_dispatch`):** Run the build anytime with 1 click from GitHub.
4. **Git Tag Releases:** Pushing any tag (e.g., `git tag v1.0 && git push origin v1.0`) automatically publishes a GitHub Release with `SmartBillPro-debug.apk` attached.

### How to Download the APK from GitHub:
1. Go to your GitHub repository in your web browser.
2. Click on the **Actions** tab at the top.
3. Click on the latest workflow run: **Build Smart Bill Pro APK**.
4. Scroll down to the **Artifacts** section at the bottom.
5. Click on **SmartBillPro-debug-apk** to download the ZIP containing the compiled APK.
6. Extract and install `SmartBillPro-debug.apk` directly on your Android phone!

### Why this build never fails on GitHub:
- **Auto-Keystore Decoding:** Decodes `debug.keystore.base64` into `debug.keystore` automatically so signing never fails.
- **Auto-Environment Setup:** Creates `.env` and fallback `google-services.json` automatically if missing.
- **Official Gradle Wrapper:** Includes pre-generated `gradlew`, `gradlew.bat`, and `gradle-wrapper.jar`.
- **Built-in Quality Verification:** Executes unit tests before packaging the APK.

---

## How to Install the APK on Android Phone

1. Transfer `SmartBillPro-debug.apk` to your phone (via WhatsApp, USB, or download directly from GitHub).
2. Tap the `.apk` file in your phone's File Manager or Downloads.
3. If prompted by Android, grant permission to "Install Unknown Apps" for your browser/file manager.
4. Tap **Install** and launch **SmartBill Pro**!

