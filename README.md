# OfflinePe

> **India's Offline UPI App**
> > *UPI chalta hai. Internet ho ya na ho.*
> >
> > [![Platform](https://img.shields.io/badge/Platform-Android-green.svg)](https://android.com)
> > [![Language](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org)
> > [![Min SDK](https://img.shields.io/badge/Min%20SDK-21%20(Android%205.0)-orange.svg)](https://developer.android.com)
> > [![License](https://img.shields.io/badge/License-MIT-white.svg)](LICENSE)
> >
> > ---
> >
> > ## What is OfflinePe?
> >
> > **OfflinePe** is a native Android app (Kotlin + Jetpack Compose) that lets users make UPI payments **without internet** by automating India's USSD `*99#` system in the background.
> >
> > The UX feels like a normal UPI app — scan QR → enter amount → enter MPIN → done — but under the hood it dials `*99#` and navigates the bank menu automatically using Android's AccessibilityService.
> >
> > **One-Line Pitch:**
> > > *"OfflinePe lets you scan and pay using UPI even without internet, using India's *99# system, with a simple app interface."*
> > >
> > > ---
> > >
> > > ## Brand Positioning
> > >
> > > | | |
> > > |---|---|
> > > | **What you are NOT** | Another UPI app |
> > > | **What you ARE** | UPI that works without internet |
> > > | **Positioning Line** | *"India's Offline UPI App"* |
> > >
> > > This single line appears everywhere — Play Store, website, pitch decks, logo subtitle.
> > >
> > > ---
> > >
> > > ## Tagline Options
> > >
> > > | Tagline | Feel |
> > > |---|---|
> > > | **UPI chalta hai. Internet ho ya na ho.** ✅ | Mass market |
> > > | Pay anywhere. Even without internet. | Clean |
> > > | No Internet. No Problem. | Bold |
> > > | 1 Bar is Enough. | USP focused |
> > > | Bharat ka Offline UPI. | India-focused |
> > > | Works where network doesn't. | Rural focus |
> > >
> > > **Best pick for India:** `UPI chalta hai. Internet ho ya na ho.`
> > >
> > > ---
> > >
> > > ## Logo Concept
> > >
> > > Logo must be **very simple** — rural and elderly users trust simple brands.
> > >
> > > **Logo concept ideas:**
> > > - Signal bar icon + Rupee symbol (₹)
> > > - - UPI scan QR + small signal icon
> > >   - - Bridge icon (Setu concept) + ₹
> > >     - - Cloud with slash + ₹ (No internet symbol)
> > >       - - 1 signal bar + Pay arrow
> > >        
> > >         - **Color Palette (Trust Colors):**
> > >        
> > >         - | Color | Hex | Meaning |
> > >         - |---|---|---|
> > >         - | Dark Blue | `#003580` | Trust (like banks) |
> > > | Saffron | `#FF9933` | India |
> > > | Green | `#138808` | Money |
> > > | White | `#FFFFFF` | Simplicity |
> > >
> > > **Best combo:** Dark Blue + Saffron + White — makes it feel NPCI / Government-grade.
> > >
> > > ---
> > >
> > > ## Target Users
> > >
> > > - Rural India — works on 2G voice signal only
> > > - - Low-end Android phones (₹5,000–₹12,000)
> > >   - - First-time smartphone users
> > >     - - Small merchants
> > >       - - Anyone facing network outages
> > >        
> > >         - ---
> > >
> > > ## Why This Idea Has Real Potential
> > >
> > > - ✅ Works in rural India
> > > - - ✅ Works during network outages
> > >   - - ✅ Helps elderly users
> > >     - - ✅ Helps small merchants
> > >       - - ✅ Government already supports `*99#`
> > >         - - ✅ Very few good apps built on top of it
> > >           - - ✅ Clear USP (rare)
> > >            
> > >             - If executed properly → Startup India / NPCI / Bank partnership level idea.
> > >            
> > >             - ---
> > >
> > > ## Play Store Description
> > >
> > > **OfflinePe – UPI Payments Without Internet**
> > >
> > > - Scan & Pay using UPI without internet
> > > - - Works on low network / 1 signal bar
> > >   - - Supports Hindi & regional languages
> > >     - - Simple UI for everyone
> > >       - - Works using `*99#` secure banking
> > >         - - Made for Bharat 🇮🇳
> > >          
> > >           - **Categories:** Primary: Finance | Secondary: Tools
> > >          
> > >           - ---
> > >
> > > ## Feature Roadmap
> > >
> > > | Phase | Feature |
> > > |---|---|
> > > | V1 | Scan & Pay via USSD |
> > > | V2 | Check balance |
> > > | V3 | Send to mobile number |
> > > | V4 | Request money |
> > > | V5 | Merchant mode (speaker: "Payment received") |
> > > | V6 | Offline transaction history |
> > > | V7 | Aadhaar-based payments |
> > > | V8 | Feature phone version |
> > >
> > > ---
> > >
> > > ## Tech Stack
> > >
> > > | Layer | Technology |
> > > |---|---|
> > > | Language | Kotlin only |
> > > | UI | Jetpack Compose |
> > > | Architecture | MVVM + Repository pattern |
> > > | DI | Hilt |
> > > | Async | Coroutines + StateFlow |
> > > | Local DB | Room |
> > > | Preferences | DataStore |
> > > | QR Scanning | ML Kit (offline) |
> > > | USSD Dialing | TelephonyManager |
> > > | USSD Reading | AccessibilityService |
> > > | Navigation | Navigation Component (Compose) |
> > > | Min SDK | 21 (Android 5.0) |
> > > | Target SDK | 34 |
> > >
> > > APK target size: **under 12MB**
> > >
> > > ---
> > >
> > > ## Project Structure
> > >
> > > ```
> > > app/src/main/java/com/offlinepay/
> > > ├── MainActivity.kt
> > > ├── OfflinePayApp.kt
> > > ├── di/
> > > │   └── AppModule.kt
> > > ├── ui/
> > > │   ├── theme/
> > > │   ├── navigation/
> > > │   ├── screens/
> > > │   │   ├── language/
> > > │   │   ├── simsetup/
> > > │   │   ├── home/
> > > │   │   ├── scan/
> > > │   │   ├── amount/
> > > │   │   ├── mpin/
> > > │   │   ├── processing/
> > > │   │   ├── result/
> > > │   │   └── history/
> > > │   └── components/
> > > ├── data/
> > > │   ├── local/
> > > │   ├── preferences/
> > > │   └── repository/
> > > ├── ussd/
> > > │   ├── UssdService.kt
> > > │   ├── UssdMenuNavigator.kt
> > > │   ├── UssdAccessibilityService.kt
> > > │   └── BankFlowMap.kt
> > > ├── qr/
> > > │   └── QRParser.kt
> > > └── model/
> > > ```
> > >
> > > ---
> > >
> > > ## Screens
> > >
> > > 1. **Language Selection** — Hindi / English / Bengali
> > > 2. 2. **SIM Setup** — Choose which SIM has your bank account
> > >    3. 3. **Home** — UPI card + Scan & Pay CTA + Recent transactions
> > >       4. 4. **QR Scanner** — CameraX + ML Kit offline QR scan
> > >          5. 5. **Enter Amount** — NumPad with ₹0–₹5000 limit
> > >             6. 6. **MPIN Entry** — 6-digit secure input, never stored
> > >                7. 7. **Processing** — Step-by-step USSD automation status
> > >                   8. 8. **Success** — Payment receipt + Share button
> > >                      9. 9. **Failure** — Reason + "No money deducted" trust message
> > >                         10. 10. **Transaction History** — Local Room DB, 90-day auto-delete
> > >                            
> > >                             11. ---
> > >                            
> > >                             12. ## Design System — Uber Black
> > >                            
> > >                             13. - Background: `#000000` everywhere
> > > - Font: Inter (Google Fonts)
> > > - - Primary action: `#FFFFFF`
> > >   - - Active/Trust states: `#276EF1` (Uber Blue)
> > >     - - Success: `#05A357`
> > >       - - Error: `#C0392B`
> > >         - - Zero decoration. Every pixel earns its place.
> > >          
> > >           - ---
> > >
> > > ## USSD Flow
> > >
> > > ```
> > > Scan QR → Enter Amount → Enter MPIN
> > >     ↓
> > > Dial *99# (TelephonyManager)
> > >     ↓
> > > AccessibilityService intercepts USSD dialog
> > >     ↓
> > > UssdMenuNavigator state machine auto-navigates:
> > >   MAIN_MENU → BANK_SUBMENU → ENTER_UPI_ID
> > >   → ENTER_AMOUNT → ENTER_MPIN → SUCCESS/FAILED
> > >     ↓
> > > Result shown to user (Success / Failure screen)
> > > USSD dialog never shown to user
> > > ```
> > >
> > > **Supported Banks:** SBI, HDFC, ICICI, Axis, PNB, BOB, Canara + Generic fallback
> > >
> > > ---
> > >
> > > ## Security & Privacy
> > >
> > > - MPIN is **never stored** on device — cleared from memory immediately after USSD use
> > > - - No analytics SDKs
> > >   - - No internet required for payments
> > >     - - Transactions stored locally only (Room DB)
> > >       - - Auto-deleted after 90 days
> > >        
> > >         - ---
> > >
> > > ## Build & Contribute
> > >
> > > See [MASTER_PROMPT.md](MASTER_PROMPT.md) for the full app build specification.
> > >
> > > ```bash
> > > git clone https://github.com/iamujjwalsinha/OfflinePe.git
> > > cd OfflinePe
> > > # Open in Android Studio Hedgehog or later
> > > ```
> > >
> > > ---
> > >
> > > ## License
> > >
> > > MIT License — see [LICENSE](LICENSE) for details.
> > >
> > > ---
> > >
> > > *Made for Bharat 🇮🇳 — Built with ❤️ using Kotlin + Jetpack Compose*
