# SmartRent Manager (SDG 11)

SmartRent Manager is an offline-first Android application that helps property owners and community housing cooperatives manage multi-property rental portfolios while advancing Sustainable Cities & Communities (SDG 11). It centralises tenants, rental units, payments, utilities, maintenance issues, lease agreements, and digital billing in one cohesive experience.

## Highlights
- **Complete CRUD suite** for tenants, rental units, rent payments, utilities/expenses, maintenance issues, and lease documents.
- **Multi-property intelligence** so owners can monitor buildings across the country, filter dashboards, and map utility spend per estate.
- **Tenant self-service portal** to manage digital lease signatures and submit documents for compliance checks.
- **Finance cockpit** that merges rent, water, and electricity into monthly invoices for each household with Kenyan Shilling (KES) formatting.
- **Dual-role experience** with an owner/admin workspace plus a tenant self-service portal (digital invoices + document uploads).
- **Material You interface** with bottom navigation, contextual search, dialogs, and SDG-aligned storytelling.
- **Offline SQLite persistence** via Room + coroutines (no network dependency).  

## Tech Stack
- **Language**: Kotlin (Android 17 / minSdk 24, targetSdk 34)
- **Architecture**: Single-activity Jetpack Compose UI, MVVM, Repository pattern
- **Storage**: SQLite via Room (entities for properties, units, tenants, payments, expenses, maintenance, lease documents)
- **State**: Kotlin coroutines + Flow + StateFlow
- **UI**: Material 3, Compose, bottom navigation, dialogs, cards
- **Build**: Gradle 8.7 wrapper, AGP 8.5.1, Kotlin 1.9.24

## Core Modules
| Module | Capabilities |
| --- | --- |
| Authentication | Local admin login (`admin / SmartRent#11`) plus tenant portal PIN login |
| Dashboard | KPIs for total units, occupancy, tenants, outstanding invoices, SDG insight card, per-property summaries |
| Tenant Management | CRUD tenants, property/unit assignment, search, lease signing, personal document submissions, digital file vault |
| Rental Units | CRUD units, track bedrooms/baths, occupancy, notes |
| Finance & Billing | Rent payment ledger, water/electricity expense mapping, automatic invoice generator (rent + utilities) per tenant |
| Maintenance Issues | CRUD issue tickets, toggle pending/resolved, capture sustainability notes |
| Multi-Property Support | Create unlimited properties, switch filters via top app bar selector, maintain location-aware context |

## Data Model Overview
- `PropertyEntity`: id, name, code, owner, contact, notes
- `RentalUnitEntity`: belongs to property, stores type, rent, occupancy
- `TenantEntity`: links to property + unit, contact info, move-in, lease metadata, document references
- `RentPaymentEntity`: rent + utilities + billing status for each month
- `PropertyExpenseEntity`: property-level expenses (water, electricity, other) per month for equitable cost sharing
- `MaintenanceIssueEntity`: lifecycle of sustainability/maintenance work orders
- `LeaseDocumentEntity`: uploaded docs + e-signature trail for each tenant

## UX Flow
1. Admin logs in using local credentials.
2. Dashboard displays SDG impact metrics and property cards; owners can add properties here.
3. Top-right property selector filters all other screens (tenants, units, finance, issues).
4. Bottom navigation drives modules:
   - **Dashboard**: SDG metrics, property cards, quick tenant overview.
   - **Tenants/Units/Finance/Issues** (Owner only): full CRUD + reporting workflows.
   - **Docs**: shared digital vault; owners can add documents for any tenant, while tenants can upload their own leases/IDs.
5. Tenants logging in via email + portal PIN see a trimmed navigation (Dashboard, Finance snapshots, Docs) and can upload paperwork or check invoices.

## Getting Started
1. **Install prerequisites**
   - Android Studio Ladybug+ (JDK 17) or command-line JDK 17 + Android SDK 34.
   - Ensure `JAVA_HOME` points to JDK 17.
2. **Open in Android Studio**
   - `File > Open` → select the `rentease` folder.
   - Let Gradle sync automatically (wrapper included).
3. **Run on device/emulator**
   - Select a device (API 26+ recommended) and click **Run**.
4. **Generate APK**
   ```bash
   # Windows
   .\gradlew.bat assembleRelease
   # macOS/Linux
   ./gradlew assembleRelease
   ```
   The signed (debug keystore) APK lives at `app/build/outputs/apk/release/app-release-unsigned.apk`. Use Android Studio's **Build > Generate Signed Bundle/APK** wizard for production-ready signing.

## Demo Credentials
| Role | Username | Password / PIN |
| --- | --- | --- |
| Admin | `admin` | `SmartRent#11` |
| Tenant (demo) | `amahle@civicmail.org` | `4321` |

## Testing Checklist
- Add/edit/delete tenants, units, expenses, payments, issues.
- Switch properties with the top selector; ensure dashboard + modules filter correctly.
- Use Finance screen to create new water/electricity expenses and verify invoices update for the selected billing month.
- Attach a lease document to a tenant and mark lease signed to validate the digital file flow.
- Toggle maintenance issues from Pending to Resolved and confirm dashboard stats refresh.
- Sign in as the demo tenant (`amahle@civicmail.org` / `4321`), confirm the trimmed tenant portal navigation, upload a document, and review the KES invoices.

## Documentation Map
- `docs/concept_note.md` – SDG 11 framing, problem statement, intended impact.
- `docs/requirements.md` – Functional & non-functional requirements, data dictionary.
- `docs/mockups.md` – ASCII sketches of the 6 primary screens.
- `docs/demo_script.md` – 8-minute walkthrough script with slide outline.
- `README.md` (this file) – User guide + build instructions.

## Sustainability Alignment
SmartRent Manager ensures property developers and civic landlords can **measure, govern, and report** inclusive housing services (affordable rent, reliable utilities, responsive maintenance) – key indicators for SDG 11. By keeping all logic offline with transparent billing and digital documentation, the app empowers communities with constrained connectivity to stay accountable and resilient.

