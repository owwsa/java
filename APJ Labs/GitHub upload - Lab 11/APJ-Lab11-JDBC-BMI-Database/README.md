# APJ Lab 11: BMI Database with JDBC

Application Programming in Java, INHA University in Tashkent, Fall 2026.

A menu-driven console program that manages a MySQL table of people's weight and height through **JDBC**.

## What it does

```
========== BMI DATABASE ==========
1. SELECT  - Display all records
2. INSERT  - Add a new person
3. DELETE  - Delete a person by ID
4. UPDATE  - Update a person's name, weight or height
5. EXIT
==================================
```

- **SELECT** shows every person with their weight, height and calculated BMI (weight ÷ height² in metres).
- **INSERT** adds a person; a duplicate `PersonID` is reported instead of crashing.
- **DELETE** removes a person by `PersonID`.
- **UPDATE** changes the name, weight or height of a person, chosen from a sub-menu.
- If an ID doesn't exist, DELETE and UPDATE say so, using the number of rows the database reports as changed.
- All input is validated: letters instead of numbers, empty names and non-positive weights or heights are asked for again.

## The database

`BMI_DB_setup.sql` creates the database `BMI_DB`, the table `BMI` and three sample rows.

| Column | Type | Why |
|---|---|---|
| `PersonID` | `INT PRIMARY KEY` | a whole number that is unique for each person |
| `PersonName` | `VARCHAR(50) NOT NULL` | text of up to 50 characters |
| `Weight` | `DECIMAL(5,2) NOT NULL` | kilograms with two decimals, e.g. 72.50 |
| `Height` | `DECIMAL(5,2) NOT NULL` | centimetres with two decimals, e.g. 178.00 |

## How it works

| JDBC piece | Role in the program |
|---|---|
| `DriverManager.getConnection(url, user, password)` | opens one connection to `jdbc:mysql://localhost:3306/BMI_DB` |
| `PreparedStatement` with `?` placeholders | every SQL command; values are filled in with `setInt`, `setString`, `setDouble`, which prevents SQL injection |
| `executeQuery()` → `ResultSet` | SELECT; the rows are read one by one with `rs.next()` |
| `executeUpdate()` → row count | INSERT, UPDATE and DELETE; a count of 0 means the ID was not found |
| try-with-resources | closes the connection, statements and result sets automatically |
| `SQLException` | caught for every operation; error code 1062 means a duplicate ID |

## How to run

1. Install **MySQL Server 8.4** and start it.
2. Create the database:
   ```bash
   mysql -u root -p < BMI_DB_setup.sql
   ```
3. Add **MySQL Connector/J** (`mysql-connector-j-26.10.0.jar`) to the project: in IntelliJ, *File → Project Structure → Libraries → + → Java*.
4. In `src/U2510164_Lab11.java`, replace `YOUR_PASSWORD` with your MySQL password.
5. Run `U2510164_Lab11`.
