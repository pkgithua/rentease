# Requirements Specification – SmartRent Manager

## Functional Requirements
1. **Authentication**
   - Admin login screen with locally stored credentials.
   - Option to autofill demo credentials for pilots.

2. **Tenant Management**
   - CRUD operations for tenant profiles: name, contact info, unit, move-in date.
   - Search and filter tenants per property.
   - Lease portal to toggle signed status, capture personal document notes, and attach digital files.

3. **Rental Unit Management**
   - CRUD operations for rental units with rent, type, bedrooms/baths, occupancy state.
   - Indicator showing whether a unit is vacant or occupied and by which tenant.

4. **Rent Payment Tracking**
   - CRUD rent payment entries with amount, date, billing month, and status (Paid/Partial/Pending).
   - Include water and electricity charges per payment.

5. **Maintenance / Issue Reporting**
   - CRUD maintenance issues linked to property and optional tenant.
   - Status transitions (Pending ↔ Resolved) with timestamps.

6. **Property Administration**
   - Maintain a catalogue of properties (name, code, owner, location, notes).
   - Switch the active context globally to filter dashboard and modules.

7. **Expense Mapping**
   - Record monthly property expenses for water, electricity, or other categories.
   - Use these expenses in billing calculations.

8. **Billing / Invoice Generation**
   - Produce per-tenant invoice breakdowns (rent + utilities) for a given month.
   - Display invoice status based on lease status and payment records.

9. **Dashboard**
   - Show KPIs: total units, occupied units, number of tenants, outstanding invoices, and maintenance tickets.
   - Provide SDG 11 insight text and property-specific cards with utility spend.

10. **Documentation Deliverables**
    - Concept note, requirements spec, UI mockups, README/user guide, demo script.

## Non-Functional Requirements
- **Platform**: Works on any Android phone (min API 24). APK installable offline.
- **Performance**: Screen transitions under 2 seconds with Room-backed queries.
- **Reliability**: Uses Room + coroutines for safe threading; state survives configuration changes.
- **Usability**: Material 3 design, bottom navigation, contextual FAB/dialog actions.
- **Security**: Local-only credentials, no external network calls.
- **Offline-first**: All data stored locally (SQLite); no connectivity required.
- **Maintainability**: MVVM + repository abstraction makes modules testable.
- **Sustainability Reporting**: Surfaces indicators aligned with SDG 11 narratives.

## Data Dictionary (Key Entities)
| Entity | Fields | Purpose |
| --- | --- | --- |
| PropertyEntity | id, name, code, location, owner, contact, notes | Multi-property management |
| RentalUnitEntity | id, propertyId, name, type, rent, bedrooms, bathrooms, isOccupied, notes | Track units and occupancy |
| TenantEntity | id, propertyId, unitId, fullName, phone, email, moveInDate, leaseSigned, leaseSignedDate, personalDocsNote, leaseDocumentUri | Store tenant + lease metadata |
| RentPaymentEntity | id, tenantId, propertyId, amount, waterCharge, electricityCharge, billingMonth, paymentDate, status, notes | Rent + utilities ledger |
| PropertyExpenseEntity | id, propertyId, category, amount, billingMonth, notes | Water/electricity distribution |
| MaintenanceIssueEntity | id, propertyId, tenantId, title, description, reportedDate, status | Maintenance workflow |
| LeaseDocumentEntity | id, tenantId, propertyId, title, type, submittedDate, fileReference, status | Digital document locker |

## Acceptance Criteria
- Every CRUD module can create, edit, and delete records without app restart.
- Dashboard metrics update immediately after CRUD operations.
- Finance invoices reflect updated rent or expense data for the selected month.
- APK builds from the provided Gradle wrapper without additional setup.
- Documentation clearly explains SDG 11 context and includes a demo script.*** End Patch

