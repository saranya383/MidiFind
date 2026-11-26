MediFind - Medicine Availability Finder (Java Swing)

REQUIREMENTS
- JDK 8 or later
- VS Code with Java Extension Pack, or any Java IDE

RUN
1. Extract the ZIP.
2. Open the MediFind_Java_Project folder in VS Code.
3. Open Terminal > New Terminal.
4. Run: javac MediFind.java
5. Run: java MediFind

ADMIN LOGIN
Username: admin
Password: admin123

FEATURES
- User registration and login
- Search medicine by name and category
- Display pharmacy, address, contact, price, stock and availability
- Admin can add, update and delete medicine records
- File handling stores records locally

DATA
A folder named medifind_data is created beside the program when it runs.
It contains medicines.txt and users.txt.
Keep this folder to retain saved records.

NOTE
The initial pharmacy records are sample/demo data. This prototype does not connect
to live pharmacy inventories. Passwords are stored in plain text for classroom
demonstration only; a real deployment should use secure password hashing.
