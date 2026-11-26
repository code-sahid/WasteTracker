# Neighborhood Waste Collection Tracker

A console-based Java application that helps a community track household recycling (plastic, paper, metal), supporting **UN SDG 13: Climate Action**. Built as a group project for an Object-Oriented Programming module.

## Features
- **Role-based login:** Household and Admin accounts
- **Household:** register, log recyclables collected, view own entries, update own entries, generate a personal report
- **Admin:** view all entries, totals per household, most active contributor, update or delete any entry, generate a system report
- Input validation and exception handling (empty fields, invalid categories, non-numeric amounts, invalid menu choices)

## OOP Concepts Used
| Concept | Where |
|---|---|
| Encapsulation | Private fields with getters/setters in `User`, `Household`, `WasteEntry` |
| Inheritance | `Admin` and `Household` extend abstract class `User` |
| Polymorphism | `getRole()` and `generateReport()` overridden per subclass |
| Abstraction | Abstract class `User` and interface `Reportable` |

## How to Run
```
javac *.java
java Main
```
Default admin login: `admin` / `admin123`. Households register from the main menu.

## Screenshots
[Add 2-3 console screenshots here] 

## Limitations
- Data is stored in memory using fixed-size arrays, so it is lost when the program closes
- Fixed limits of 20 users and 100 entries

## Team
- Sahid Ansari
- Symon Shrestha
- Aahana Khadka
- Pujan Kutu
