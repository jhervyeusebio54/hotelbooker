# HOTEL BOOKER APPLICATION - DEPLOYMENT & USAGE GUIDE

**Last Updated:** February 25, 2026  
**Status:** ✅ Ready for Production

---

## TABLE OF CONTENTS
1. [Quick Start](#quick-start)
2. [System Requirements](#system-requirements)
3. [Compilation Instructions](#compilation-instructions)
4. [Running the Application](#running-the-application)
5. [Features Overview](#features-overview)
6. [Testing Credentials](#testing-credentials)
7. [Troubleshooting](#troubleshooting)

---

## QUICK START

### To Run Immediately:
```bash
cd "ito na po princess lianne lerios"
java -cp bin Main
```

The application should launch with a GUI window showing the hotel booking interface.

---

## SYSTEM REQUIREMENTS

### Software Requirements:
- **Java Runtime Environment (JRE):** 11 or higher
- **Java Compiler (JDK):** 11 or higher (for compilation)
- **Operating System:** Windows, macOS, or Linux

### Hardware Requirements:
- **RAM:** Minimum 512 MB (recommended 1 GB)
- **Disk Space:** 50 MB for installation and data files
- **Display:** Minimum 900x650px resolution

---

## COMPILATION INSTRUCTIONS

### Step 1: Navigate to Project Directory
```bash
cd "c:\Users\BEBANG PANGET\Downloads\ito na po princess lianne lerios-20260225T131414Z-1-001\ito na po princess lianne lerios"
```

### Step 2: Compile All Java Files
```bash
javac -d bin src/Main.java src/com/hotelbooker/HotelBookerApp.java src/com/hotelbooker/RepositoryAdapter.java ^
    src/com/hotelbooker/model/*.java src/com/hotelbooker/view/*.java src/com/hotelbooker/view/theme/Theme.java ^
    src/com/hotelbooker/service/*.java src/com/hotelbooker/controller/*.java src/com/hotelbooker/util/*.java
```

**Alternative (Single Line):**
```bash
javac -d bin src/Main.java src/com/hotelbooker/**/*.java
```

### Expected Output:
- No error messages should appear
- Compiled `.class` files appear in `bin/` directory

---

## RUNNING THE APPLICATION

### Method 1: Command Line
```bash
java -cp bin Main
```

### Method 2: Create a Batch File (Windows)
1. Create a file named `run.bat` in the project directory
2. Add the following content:
```batch
@echo off
cd /d %~dp0
java -cp bin Main
pause
```
3. Double-click `run.bat` to run the application

### Method 3: Create a Shell Script (macOS/Linux)
1. Create a file named `run.sh` in the project directory
2. Add the following content:
```bash
#!/bin/bash
cd "$(dirname "$0")"
java -cp bin Main
```
3. Make it executable: `chmod +x run.sh`
4. Run it: `./run.sh`

---

## FEATURES OVERVIEW

### CUSTOMER MODE

#### 1. Hotel Search & Selection
- **Search Panel**: Find hotels by location, price range, number of guests
- **Filter Options**:
  - Destination
  - Check-in & Check-out dates
  - Number of guests
  - Price range (min-max slider)
  - Hotel rating filter
- **Hotel Display**: All 6 hotels shown with:
  - Hotel emoji image (🏢, 🌆, 🏖️, 🏛️, ⛰️, 🏙️)
  - Name and location
  - Rating and reviews count
  - Available amenities
  - Price per night

#### 2. Hotel Details
- **Room Selection**: View all available rooms with descriptions
- **Room Features**:
  - Size, capacity, availability count
  - Amenities list
  - Price per night
- **Booking Summary**: Real-time calculation of total cost

#### 3. Booking Form
- **Guest Information** (All required):
  - First Name
  - Last Name
  - Email
  - Phone Number
- **Stay Details**: Check-in/Check-out dates
- **Special Requests**: Optional text field
- **Payment Information** (Validated):
  - Card Number (13-19 digits)
  - Cardholder Name
  - Expiry Date (MM/YY format)
  - CVV (3-4 digits)
- **Form Validation**: Comprehensive validation with specific error messages

#### 4. Booking Confirmation
- Confirmation page with all booking details
- Confirmation number generation
- Success message

### ADMIN MODE

#### 1. Dashboard Overview
- **Key Metrics**:
  - Total Revenue: ₱364,000
  - Total Bookings: 983
  - Active Guests: 156
  - Total Hotels: 6
- **Charts**:
  - Revenue & Bookings Trend (Bar Chart)
  - Room Occupancy (Pie Chart)
- **Recent Bookings Table**: Shows recent booking activity

#### 2. Hotel Management
- **Add Hotel**: Create new hotel properties
  - Name, Location, Rating, Reviews
  - Price, Amenities
  - Default image assignment (🏨)
- **Edit Hotel**: Modify existing properties
- **Delete Hotel**: Remove hotels with confirmation
- **Search**: Filter hotels by name or location

#### 3. Bookings Management
- View all bookings with current status
- Filter by status (confirmed, pending, checked-in, completed)
- Booking details and confirmation numbers

#### 4. Guests Management
- View registered guests
- Guest profile information
- Booking history for each guest
- Guest status (VIP, Active, Inactive)

#### 5. Settings
- **Application Preferences**:
  - General Settings (App name)
  - Notification Settings (Email)
  - Booking Settings (Check-in time)
  - Payment Settings (Currency)
  - Save Settings button
- **Data Management** (⚠️ CAUTION):
  - Reset all data to zero
  - Confirmation required before reset
  - Shows what will be reset

---

## TESTING CREDENTIALS

### Login Information
**Username:** `admin`  
**Password:** `password`

### Test Guest Accounts
The system comes pre-populated with 6 test guests:
1. **John Smith** - VIP Status
2. **Sarah Johnson** - Active Status
3. **Michael Brown** - VIP Status
4. **Emily Davis** - Active Status
5. **David Wilson** - Active Status
6. **Lisa Anderson** - Inactive Status

### Test Hotels (Pre-configured)
1. Grand Plaza Hotel - New York, ⭐4.8, ₱299/night
2. Urban Luxury Suites - Los Angeles, ⭐4.6, ₱249/night
3. Beachside Paradise Resort - Miami, ⭐4.9, ₱399/night
4. Boutique Heritage Inn - San Francisco, ⭐4.7, ₱189/night
5. Mountain Peak Lodge - Aspen, ⭐4.9, ₱349/night
6. City Center Comfort Hotel - Chicago, ⭐4.5, ₱159/night

---

## VALIDATION RULES

### Login & Signup Validation
- **Username**: Minimum 3 characters required
- **Password**: Minimum 6 characters required
- **Sign Up**: Password and confirmation must match

### Booking Form Validation
| Field | Rule | Error Message |
|-------|------|---------------|
| First Name | Required | "First Name is required" |
| Last Name | Required | "Last Name is required" |
| Email | Valid email format | "Please enter a valid email address" |
| Phone | 7-15 digits, optional + prefix | "Please enter a valid phone number" |
| Card Number | 13-19 digits | "Please enter a valid card number" |
| Cardholder | Required text | "Cardholder Name is required" |
| Expiry | MM/YY format (01-12 month) | "Please enter expiry in MM/YY format" |
| CVV | 3-4 digits | "Please enter a valid CVV" |

---

## USER INTERFACE IMPROVEMENTS

### Button Styling
- **Blue Buttons**: Primary actions (Login, Register, Book, Save)
- **Red Buttons**: Destructive actions (Delete, Reset)
- **Light Buttons**: Secondary actions (Cancel, Back)
- All buttons include:
  - Clear visible text
  - Proper padding and alignment
  - Hover effects (color change on mouse over)
  - Hand cursor on hover (indicates clickability)

### Form Layout
- **Two-column grid** for guest information
- **Single column** for large text areas
- **Responsive sizing** that adapts to window resizing
- **Clear labels** with required field indicators (*)
- **Consistent spacing** between form elements
- **Scrollable** on smaller screens

### Color Scheme
- **Background**: Light gray (#f9fafb)
- **Primary Blue**: #2563eb (actions, links)
- **Success Green**: #16a34a (confirmations)
- **Warning Red**: #dc2626 (deletions, required fields)
- **Text**: Dark gray (#111827) for readability

---

## DATA PERSISTENCE

### File Structure
All data is stored in text files in the `data/` directory:
- **Format**: CSV (Comma-Separated Values)
- **Location**: `bin/data/` folder (auto-created on first run)

### File Types
- **Guests.txt**: Guest profiles and information
- **Bookings.txt**: Booking records
- **Hotels.txt**: Hotel property data (if saved)
- **Payments.txt**: Payment transaction records

### Operations Supported
- ✅ Create (Add new records)
- ✅ Read (Retrieve and display data)
- ✅ Update (Modify existing records)
- ✅ Delete (Remove records)

---

## TROUBLESHOOTING

### Issue: "Exception in thread 'main' java.lang.ClassNotFoundException: Main"
**Solution:**
- Ensure you're in the correct directory
- Verify `bin/Main.class` exists
```bash
java -cp bin Main
```

### Issue: Application Won't Launch
**Solutions:**
1. Check Java version: `java -version` (should be 11+)
2. Recompile the project
3. Ensure all files are in correct directories
4. Check for file permissions

### Issue: Forms Not Accepting Input
**Solution:**
- Check that text fields are focused (click on them first)
- Ensure keyboard is functioning properly
- Try clearing field and re-entering data

### Issue: Buttons Not Responsive
**Solution:**
- Click once and wait for response
- Check if form validation is blocking action
- Look for error dialog that may have appeared

### Issue: "Access Denied" when creating data directory
**Solution:**
1. Run application as Administrator
2. Or manually create `data/` folder in project directory
3. Ensure proper folder permissions

---

## FILE STRUCTURE

```
ito na po princess lianne lerios/
├── bin/                          # Compiled Java classes
│   ├── Main.class
│   ├── com/
│   │   └── hotelbooker/
│   │       ├── model/           # Compiled model classes
│   │       ├── view/            # Compiled UI components
│   │       ├── service/         # Compiled service classes
│   │       └── util/            # Compiled utility classes
│   └── data/                    # Database files (auto-created)
│
├── src/                         # Source code
│   ├── Main.java
│   └── com/hotelbooker/
│       ├── HotelBookerApp.java  # Main application class
│       ├── RepositoryAdapter.java
│       ├── model/               # Data models
│       ├── view/                # UI components
│       ├── service/             # Business logic
│       ├── controller/          # Event handlers
│       └── util/                # Utility classes
│
├── run.bat                      # Windows launcher (optional)
├── run.sh                       # Linux/macOS launcher (optional)
└── SYSTEM_REVISION_REPORT.md   # System revision documentation
```

---

## PERFORMANCE NOTES

- **First Launch**: May take 2-3 seconds to initialize GUI
- **Data Loading**: All data loaded in memory for quick access
- **Search Performance**: Instant filtering as you type
- **Image Display**: Emoji rendering (no external image files needed)

---

## SUPPORT & CONTACT

For technical support or issues:
1. Check the troubleshooting section above
2. Review `SYSTEM_REVISION_REPORT.md` for detailed changes
3. Verify Java installation and version
4. Ensure all files are in correct directories

---

## VERSION INFORMATION

- **Application Version**: 2.0 (Post-Revision)
- **Java Version**: 11+
- **Last Updated**: February 25, 2026
- **Status**: Production Ready ✅

---

## NEXT STEPS AFTER DEPLOYMENT

1. ✅ Launch the application
2. ✅ Test login with provided credentials
3. ✅ Explore hotel search functionality
4. ✅ Complete a test booking
5. ✅ Switch to admin mode to review dashboard
6. ✅ Test admin features (hotel management, settings)
7. ✅ Verify all forms validate correctly
8. ✅ Check that data persists across sessions

---

**Enjoy using Hotel Booker Application!**

*This application is now ready for production deployment.*
