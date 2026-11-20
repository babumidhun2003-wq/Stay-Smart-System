================================================================================
STAY SMART SYSTEM – HOTEL MANAGEMENT SYSTEM
MCA PROJECT DOCUMENTATION GUIDE & REGENERATION MANUAL
================================================================================

1. PROJECT OVERVIEW
--------------------------------------------------------------------------------
Project Title      : Stay Smart System – Hotel Management System
Academic Level     : Master of Computer Applications (MCA) Final Year Submission
Project Location   : C:\stay_smart_system
Source Folder      : C:\stay_smart_system\src\web
Documentation Path : C:\stay_smart_system\docs
Technology Stack   : Java (JDK 26), Jakarta Servlets 6.0, JSP 3.1, JDBC API,
                     MySQL Community Server 8.0, Apache Tomcat 10.1.59,
                     HTML5, Vanilla CSS3 (luxury.css, style.css), JavaScript.
Database Name      : stay_smart (Port 3306)
Application Server : Apache Tomcat 10.1.59 (HTTP NIO Port 8080)
Context Path       : /stay_smart_system


2. DELIVERABLES SUMMARY
--------------------------------------------------------------------------------
The C:\stay_smart_system\docs\ folder contains all college-submission-ready assets:

1. Stay_Smart_System_Project_Report.docx
   - The complete, editable Microsoft Word report adhering strictly to university
     formatting guidelines (A4 page size, 1-inch margins, Times New Roman font,
     12 pt body, 1.15 line spacing, hierarchical headings, shaded custom tables,
     callout boxes, and full academic chapters).
   - Contains all 10 diagrams, 17 screenshots, 12 tables, and verified test cases.

2. Stay_Smart_System_Project_Report.pdf
   - 100% native Word-exported PDF version ready for printing, digital submission,
     and college evaluation. High-resolution vector diagrams and crisp screenshots.

3. docs/images/
   - 17 genuine, high-resolution application screenshots captured directly from
     the live application running on Apache Tomcat 10.1.59 and MySQL 8.0.
   - Fig 11 to Fig 27 covering authentication, dashboards, room bookings, payment
     ledgers, multipart inventory uploads, and session protections.

4. docs/diagrams/
   - 10 high-resolution technical diagrams (PNG format, 1200+ px width):
     * diagram_01_dfd_level_0.png         : DFD Level 0 Context Diagram
     * diagram_02_dfd_level_1.png         : DFD Level 1 System Processes Decomposition
     * diagram_03_dfd_level_2_booking.png : DFD Level 2 Room Booking & Conflict Flow
     * diagram_04_system_architecture.png : Multi-Tiered System Architecture
     * diagram_05_use_case.png            : UML Use-Case Diagram
     * diagram_06_activity_login.png      : UML Activity Diagram - User Authentication
     * diagram_07_activity_booking.png    : UML Activity Diagram - Room Reservation
     * diagram_08_sequence_login.png      : UML Sequence Diagram - Login & Session
     * diagram_09_sequence_booking.png    : UML Sequence Diagram - Room Booking
     * diagram_10_er_diagram.png          : Entity-Relationship (ER) Schema Diagram

5. build_complete_project_report.py
   - Standalone Python automation script that programmatically reconstructs the
     entire Word report from source assets.

6. README_Documentation.txt
   - This instruction and maintenance document.


3. RUNNING THE LOCAL ENVIRONMENT
--------------------------------------------------------------------------------
To start Apache Tomcat 10.1.59 and MySQL 8.0 for demonstrations or testing:

Step 1: Ensure MySQL Server 8.0 is running
   Command (PowerShell as Administrator):
   > Get-Service -Name MySQL80 | Start-Service

Step 2: Start Apache Tomcat 10.1.59
   In PowerShell:
   > $env:CATALINA_HOME = "C:\Users\ASUS\Downloads\apache-tomcat-10.1.59-windows-x64\apache-tomcat-10.1.59"
   > & "$env:CATALINA_HOME\bin\catalina.bat" start

Step 3: Open the application in your browser
   Customer Portal : http://localhost:8080/stay_smart_system/login.html
   Admin Portal    : http://localhost:8080/stay_smart_system/admin_login.html


4. REGENERATING THE DOCUMENTATION AND PDF
--------------------------------------------------------------------------------
If you make code or database schema updates and wish to regenerate the documentation:

Prerequisites:
   Ensure Python 3.14+ is installed with `python-docx`, `selenium`, and `Pillow`:
   > python -m pip install python-docx selenium Pillow

Step 1: Regenerate Technical Diagrams (Optional, if flows change)
   > python "C:\Users\ASUS\.gemini\antigravity-ide\brain\3bee3f49-f85c-4e2f-8c64-8877a1b3edb6\scratch\generate_diagrams.py"

Step 2: Re-run Verified Functional Tests
   > python "C:\Users\ASUS\.gemini\antigravity-ide\brain\3bee3f49-f85c-4e2f-8c64-8877a1b3edb6\scratch\run_test_cases.py"

Step 3: Rebuild the Word (.docx) Report
   > python "C:\stay_smart_system\docs\build_complete_project_report.py"

Step 4: Re-export the PDF (.pdf) Report via Word COM
   > powershell -Command "$w = New-Object -ComObject Word.Application; $w.Visible = $false; $d = $w.Documents.Open('C:\stay_smart_system\docs\Stay_Smart_System_Project_Report.docx'); $d.SaveAs([ref]'C:\stay_smart_system\docs\Stay_Smart_System_Project_Report.pdf', [ref]17); $d.Close(); $w.Quit()"


5. PLACEHOLDERS TO CUSTOMIZE BEFORE COLLEGE SUBMISSION
--------------------------------------------------------------------------------
In `Stay_Smart_System_Project_Report.docx`, the following editable placeholders
are highlighted for you to personalize with your official college details:

- [STUDENT NAME PLACEHOLDER]        -> Enter your full legal name
- [REGISTER NUMBER PLACEHOLDER]     -> Enter your university register number / roll no.
- [COLLEGE / INSTITUTION NAME]      -> Enter your institution's official title
- [AFFILIATING UNIVERSITY]          -> Enter your university name
- [GUIDE NAME PLACEHOLDER]          -> Enter your internal guide's name and title
- [DESIGNATION PLACEHOLDER]         -> e.g., Assistant Professor / Associate Professor
- [HOD NAME PLACEHOLDER]            -> Enter the Head of Department's name
- [PRINCIPAL / DIRECTOR NAME]       -> Enter the Principal's name
- [CITY, STATE, PIN CODE]           -> Enter the campus geographical location


6. SUMMARY OF VERIFIED FEATURES
--------------------------------------------------------------------------------
- Customer Registration with 10-digit phone and email syntax checks
- Dual-table atomic user provisioning with rollback protection
- Session-protected guest catalog and inventory browsing (/hotels)
- Room booking with interval intersection conflict prevention
- Unified "My Bookings" ledger with real-time settlement badges
- Multi-instrument transactional payment recording (UPI, Card, Cash)
- Historical customer payment transaction auditing (/payments)
- Dedicated Administrator authentication and dashboard metrics
- Multipart hotel and room image streaming to /images/hotels and /images/rooms
- Global customer reservations audit table for administrative oversight (/adminBookings)
- Safe session invalidation and anti-caching response headers on logout
================================================================================
