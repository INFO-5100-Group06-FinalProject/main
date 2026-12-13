## International Organ Donation Network

## INFO 5100 Final Project · Group 6 · Northeastern University

A system that connects donor hospitals, recipient hospitals and a cross-border logistics carrier in one network. Each organ moves through the system as a chain of work requests, from recovery at the donor hospital, through transport and customs, to transplant at the recipient hospital.

## The Problem

Every transplant depends on three organizations that don't share a system. The donor hospital, the courier and the recipient hospital each track the same organ separately. Hand-offs happen by phone and email while the organ's viability clock keeps running, and nobody can see the whole journey.

This project puts all three in one network. Work moves through shared, role-based work queues, and every step can be traced.

## Features
Ecosystem → Network → Enterprise → Organization → Role model, with 3 enterprise types, 6 organizations and 10 roles.
Cross-enterprise work requests. Six request types move one organ from donor to transplant:
Tissue Typing
Organ Offer
Transport
Customs Clearance
Patient Prep
Delivery Confirmation
Guardrails enforced in code:
No organ recovery before tissue typing.
No delivery before customs approval.
No transplant for a late organ or an unready patient.
Fair matching. Only blood-type and organ-type compatible patients are shown, ranked by urgency (5 = critical). A patient who is already waiting on an accepted organ isn't double-booked.
Organ Journey (advanced feature). A live timeline that follows one organ through 8 stages (Recovered → Typed → Offered → Accepted → In Transit → Cleared → Delivered → Transplanted) across every enterprise it touched.
Reporting. Network-wide and per-enterprise reports.
Security and validation:
Salted SHA-256 password hashing.
Usernames are unique across the whole network.
Names, emails and password strength are validated.
Realistic demo data. Patients and donors are generated with JavaFaker.

## Network Structure
North American Organ Exchange (Network)  ← System Admin
├── Toronto Donor Hospital (Donor Hospital)            ← Enterprise Admin
│   ├── Donor Management      Donor Coordinator, Procurement Surgeon
│   └── Donor Lab             Lab Technician
├── Boston Transplant Hospital (Recipient Hospital)    ← Enterprise Admin
│   ├── Transplant Unit       Recipient Coordinator, Transplant Surgeon
│   └── Patient Care          Transplant Nurse
└── BorderLink Medical Courier (Logistics Carrier)     ← Enterprise Admin
    ├── Transport             Courier
    └── Customs Clearance     Customs Officer


## Demo Accounts
All accounts use the password Organ#2026.

Enterprise	Role	Username
—	System Admin	sysadmin
Donor Hospital	Enterprise Admin	donoradmin
Donor Hospital	Donor Coordinator	dcoord
Donor Hospital	Lab Technician	labtech
Donor Hospital	Procurement Surgeon	psurgeon
Recipient Hospital	Enterprise Admin	recipadmin
Recipient Hospital	Recipient Coordinator	rcoord
Recipient Hospital	Transplant Surgeon	tsurgeon
Recipient Hospital	Transplant Nurse	tnurse
Logistics Carrier	Enterprise Admin	logadmin
Logistics Carrier	Courier	courier, courier2, courier3
Logistics Carrier	Customs Officer	customs, customs2, customs3

## Team
Member	Ownership
Member 1: [name]	Donor Hospital, , admin screens
Member 2: Connor	Recipient Hospital, Organ Journey, Core model,
Member 3: Asmita	Logistics Carrier,  validation, demo data

## Data Source
Waitlist statistics cited in the project materials come from HRSA, organdonor.gov.
