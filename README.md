# ⚡ WattBill MY

## Project Overview

WattBill MY is an Android mobile application developed for ICT602 – Mobile Technology and Development. The application helps users estimate their monthly electricity bills based on electricity consumption in kilowatt-hours (kWh) and the selected rebate percentage.

The application provides a simple, user-friendly interface and allows users to manage their electricity bill records through an offline SQLite database.

## Application Features

- Monthly billing period selection
- Electricity bill calculation based on tariff blocks
- Electricity usage input validation (1–1000 kWh)
- Adjustable rebate from 0% to 5%
- Automatic calculation of total charges and final cost after rebate
- Save electricity bill records
- View previous electricity bills
- View detailed billing information
- Edit and update existing records
- Delete unwanted records
- Offline SQLite database storage
- Custom application launcher icon
- About page with developer information and GitHub repository link

## Calculation Method

The electricity bill is calculated using progressive tariff blocks based on electricity consumption.

**Final Cost = Total Charges − (Total Charges × Rebate / 100)**

Example:

| Description | Value |
|---|---|
| Billing Month | January |
| Electricity Usage | 467 kWh |
| Total Charges | RM 163.17 |
| Rebate | 5% |
| Final Cost | RM 155.01 |

## Technologies Used

- Java – Application logic
- XML – User interface design
- SQLite – Local database management
- Android Studio – Development environment
- Gradle – Build management
- Git and GitHub – Version control and source code management

## Application Screens

| Screen | Description |
|---|---|
| Main Calculator | Calculate electricity bills and save records |
| Bill History | Display previously saved electricity bills |
| Bill Details | View complete billing information |
| Edit Bill | Modify and update saved records |
| About | Display application and developer information |

## Database Operations

The application implements CRUD operations using SQLite:

- Create – Save new electricity bill records
- Read – Retrieve and display saved records
- Update – Modify existing electricity bill records
- Delete – Remove unwanted records

## Installation Instructions

### Using APK

1. Obtain the WattBillMY.apk release file.
2. Transfer the APK file to an Android device.
3. Open the APK file.
4. Allow installation from the selected source if required.
5. Install and launch WattBill MY.

### Using Android Studio

1. Clone or download this repository.
2. Open the project in Android Studio.
3. Allow Gradle synchronization to complete.
4. Connect an Android device or launch an emulator.
5. Build and run the application.

## Developer Information

- Developer: Wan Muhammad Syahmi Firdaus Bin Wan Mohd Zahidi
- Course Code: ICT602
- Course Name: Mobile Technology and Development
- Application Version: 1.0

## Project Status

Completed and tested on a physical Android device.

## Disclaimer

This application was developed for academic purposes. Electricity bill calculations are estimates based on the implemented tariff structure and may differ from actual electricity provider charges.

## Download Application

Download the latest official release of WattBill MY:

[Download WattBill MY v1.0.0 APK](https://github.com/syahmi63/WattBillMY/releases/download/v1.0.0/WattBillMY.apk)

### Installation Instructions

1. Download the APK file.
2. Open the APK on your Android device.
3. Allow installation from the selected source if required.
4. Install and launch WattBill MY.
