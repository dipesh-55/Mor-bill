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

## How to Build Using GitHub Actions

The repository includes a verified workflow at `.github/workflows/build-apk.yml`:
1. Push commits to `main` or `master`.
2. Navigate to the **Actions** tab on GitHub.
3. Select the **Build Smart Bill Pro Debug APK** workflow.
4. Once completed, download the `smart-bill-pro-debug-apk` artifact.
5. To automatically generate a GitHub Release, run the workflow manually via **Run workflow** and set `create_release: true`.

---

## How to Install the APK

1. Transfer `app-debug.apk` to your Android device via USB, WhatsApp, or Drive.
2. Tap on the file in your file manager.
3. If prompted, allow "Install from unknown sources" for your browser/file manager.
4. Tap **Install** and open **SmartBill Pro**!
