# Organ Donation Network - Core Model

Core model for the INFO 5100 final project. Requires JDK 11 or newer.

## Add to NetBeans
1. New Project > Java with Ant > Java Application (uncheck "Create Main Class").
2. Copy `src/` into the project's `src/` folder and `test/` into its `test/` folder.
3. Right-click `test/Business/CoreModelSmokeTest.java` > Run File. Expect "24 passed, 0 failed".

## Packages
| Package | What lives there | Owner |
|---|---|---|
| Business | EcoSystem (singleton + username index), ConfigureASystem | Member 1 / Member 3 |
| Business.Network | Network | Member 1 |
| Business.Enterprise | Enterprise, EnterpriseType, the 3 enterprises, EnterpriseDirectory | one each |
| Business.Organization | Organization, OrganizationType, the 6 departments, OrganizationDirectory | one each |
| Business.Role | Role + 8 roles + 2 admin roles | one each |
| Business.UserAccount, Business.Employee | Accounts (hashed passwords), employees | Member 1 |
| Business.WorkQueue | WorkRequest, RequestStatus, WorkQueue, 6 request types | Member 2 (framework) |
| Business.Medical | BloodType, OrganType, Organ, Donor, Recipient | shared |
| Business.Util | IdGenerator, Validator, PasswordUtil | Member 1 |
| UserInterface | PlaceholderWorkAreaJPanel (temporary) | everyone |

## Demo logins (password for all: Organ#2026)
sysadmin, donoradmin, recipadmin, logadmin, dcoord, psurgeon, labtech, tsurgeon, rcoord, tnurse, courier, customs

## Rules for changing shared classes
EcoSystem, Organization, Enterprise, Role, WorkRequest and RequestStatus are shared.
Tell the team before changing them.
