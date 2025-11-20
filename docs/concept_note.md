# Concept Note – SmartRent Manager (SDG 11)

## Problem Statement
Property owners and community housing organisations across emerging cities rarely have lightweight tooling to manage tenants, utilities, maintenance, and compliance documents offline. Paper-based or spreadsheet processes make it difficult to prove SDG 11 progress on resilient, affordable housing, especially when estates are geographically dispersed. This leads to costly inefficiencies, opaque billing, and delayed maintenance responses that undermine livability.

## Alignment with SDG 11
SmartRent Manager operationalises SDG 11 targets on **inclusive housing** and **resilient urban services** by:
- Centralising unit availability, occupant data, and lease compliance for quick reporting.
- Tracking sustainable utilities (water/electricity) per property and allocating fair digital invoices.
- Providing live maintenance queues so that safety and habitability issues are addressed promptly.
- Working fully offline to serve peri-urban and low-connectivity communities.

## Purpose & Objectives
1. **Digitise rental operations** across multiple properties with zero dependency on cloud services.
2. **Highlight sustainability indicators** (occupancy, utility usage, outstanding issues) through a dashboard to inform SDG 11 reports.
3. **Empower tenants** with a portal to sign leases, upload identification documents, and receive transparent bills.
4. **Streamline billing** by combining rent, water, and electricity into instant invoices.

## Target Users
- Estate managers and property owners managing distributed assets.
- Housing cooperatives partnering with local governments on SDG housing pilots.
- Tenant liaison officers who must keep digital audit trails for compliance audits.

## Key Features
- Authentication with local admin credentials.
- CRUD modules for properties, tenants, units, payments, expenses, issues, and lease documents.
- Finance cockpit that allocates shared utilities per tenant and produces downloadable invoice summaries.
- Maintenance workflow with status tracking and tenant context.

## Expected Outcomes
- 40% faster onboarding of tenants due to digital lease/document capture.
- Single source of truth for outstanding issues, reducing average resolution time.
- Monthly sustainability dashboard exportable for SDG reporting and investor updates.

## Sustainability & Scalability
The app runs entirely on-device (SQLite + Room) and can therefore be deployed on low-cost Android hardware without connectivity. The repository pattern allows future integrations (REST sync, analytics) without rewriting the UI. The modular design also supports white-labelling for other SDG territories.

