International Organ Donation Network

INFO 5100 Final Project — Group 6, Northeastern University

A Java Swing desktop application that connects donor hospitals, recipient hospitals, and a cross-border logistics carrier in one shared network. Each organ is tracked end-to-end through a chain of role-based work requests—from recovery at the donor hospital, through medical courier transport and customs clearance, to transplant at the recipient hospital.   

Key Features
Multi-Enterprise Architecture: Built on an EcoSystem -> Network -> Enterprise -> Organization -> Role hierarchy spanning 3 enterprise types, 6 organizations, and 10 distinct user roles.
State-Machine Work Queue: Enforces strict request lifecycle transitions (SENT -> ASSIGNED -> PROCESSING -> COMPLETED / REJECTED / CANCELLED) across intra- and cross-enterprise workflows.
Cross-Border Logistics & Customs: Medical couriers manage pickups, customs clearance requests, and hospital delivery confirmations, while customs officers handle inspection, permit issuance, and approval/rejection.
Organ Journey Tracking & Reporting: Provides end-to-end traceability for every organ along with Network-level (sysadmin) and Enterprise-level (entadmin) operational reports.
Deterministic Seeding & Persistence: Uses Java Faker with seed 5100L for consistent demo data and db4o for local object persistence.   

My Role & Contributions (Asmita Paudel — Member 3)
Enterprise 3 (Cross-Border Logistics): Designed and implemented CourierWorkAreaFormJPanel and CustomsOfficerWorkAreaFormJPanel in NetBeans GUI Builder, and wired them to CourierRole and CustomsOfficerRole.
Logistics & Customs Workflow: Built the end-to-end transport and customs clearance flow—covering status filtering, courier assignment, pickup tracking, customs request submission, officer inspection, permit number validation, approval/rejection, and hospital delivery confirmation.
Data Seeding & Reporting: Configured deterministic Java Faker seeding (5100L) for consistent testing and demo runs, and contributed to the Network and Enterprise reporting modules.
System Documentation: Created the UML class diagram and high-level component diagram for the project architecture.   

Tech Stack
Language & UI: Java (Swing / NetBeans GUI Builder)
Database: db4o
Data Seeding: Java Faker (5100L)
