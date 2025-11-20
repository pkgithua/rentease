# Demo Script (8 minutes)

**Audience**: Property owners, housing cooperative leads, municipal SDG team  
**Goal**: Show how SmartRent Manager digitises the rental lifecycle and supports SDG 11 reporting.

---

## Slide 1 – Opening (0:00 – 0:45)
- Title: *SmartRent Manager – Sustainable Cities in Your Pocket*
- Talking points:
  - SDG 11 requires transparent housing data even in offline contexts.
  - SmartRent consolidates tenants, utilities, maintenance, and leases on any Android phone.

## Slide 2 – Architecture Overview (0:45 – 1:30)
- Diagram: Kotlin + Room + Compose stack.
- Highlight offline-first design, repository pattern, and multi-property scope.

## Slide 3 – Live Demo: Login & Dashboard (1:30 – 2:30)
1. Launch the app, show login (`admin / SmartRent#11`). Mention autofill shortcut.
2. Walk through SDG dashboard cards (units, occupancy, outstanding invoices, insight card).
3. Demonstrate switching properties from the top selector; note how metrics refresh.
4. Add a quick demo property via the “Add property” button.

## Slide 4 – Tenants & Lease Portal (2:30 – 4:00)
1. Navigate to **Tenants** tab via bottom nav.
2. Use the search field to filter, open a tenant card to show contact + lease info.
3. Tap **Lease & Docs**:
   - Toggle lease signed.
   - Attach a “National ID” document and show it appears on the card.
   - Explain offline digital filing and SDG compliance evidence.
4. Add a new tenant (basic fields) to illustrate CRUD flow.

## Slide 5 – Rental Units & Maintenance (4:00 – 5:00)
1. Visit **Units**: show occupied vs vacant states, highlight bedrooms/baths metadata.
2. Add a sample unit to a different property.
3. Move to **Issues** tab:
   - Show pending/resolved badges.
   - Toggle status to demonstrate rapid response tracking.

## Slide 6 – Finance & Invoices (5:00 – 6:30)
1. Open **Finance** tab.
2. Tab through Payments → Expenses → Invoices.
3. Record a new rent payment including water/electricity charges.
4. Switch to Expenses, log a water bill for the active property.
5. Go to Invoices, set billing month, and highlight how totals combine rent + utilities for each tenant, producing a digital invoice.

## Slide 7 – Documentation & Deployment (6:30 – 7:30)
- Point to README instructions for APK generation (`./gradlew assembleRelease`).
- Mention included concept note, requirements, mockups, and this demo script.
- Highlight how the tool can be handed to housing officers quickly.

## Slide 8 – Closing & Next Steps (7:30 – 8:00)
- Emphasise SDG 11 impact metrics and offline resilience.
- Invite questions on integrations (e.g., syncing to city dashboards) or branding.
- Call-to-action: pilot in one property cluster within two weeks.*** End Patch

