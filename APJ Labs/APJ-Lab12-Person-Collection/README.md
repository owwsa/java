# APJ Lab 12: Person Database with the Java Collections Framework

Application Programming in Java, INHA University in Tashkent, Fall 2026.

A menu-driven console program that stores people in memory using a **`HashMap<Integer, Person>`**.

## What it does

```
===== PERSON DATABASE MENU =====
1. Add Person
2. Delete Person
3. Search Person
4. Display All Persons
5. Exit
```

- **Add** creates a `Person` (ID, name, weight in kg, height in m). The ID must be greater than 0 and not already used.
- **Delete** removes a person by ID, or says "Person not found."
- **Search** shows one person by ID.
- **Display All** lists everyone, or says the database is empty.
- Every person is shown with their **BMI** (weight ÷ height²), the bonus task.
- Input is validated: letters instead of numbers, empty names and non-positive weights or heights are asked for again.

## Why a HashMap

| Need | HashMap method |
|---|---|
| Add a person under their ID | `put(id, person)` |
| Reject a duplicate ID | `containsKey(id)` |
| Find a person by ID | `get(id)` returns the person, or `null` |
| Delete a person by ID | `remove(id)` returns the removed person, or `null` |
| Show everyone | `values()` |
| Check for an empty database | `isEmpty()` |

The key is the person's ID, so searching and deleting take one step instead of looping through a list.

## Classes

- **`Person`**: private fields, a constructor, getters and setters, `calculateBMI()` and an overridden `toString()`.
- **`U2510164_Lab12`**: the menu loop (`do … while`) and one method per menu option.

## How to run

1. Put `src/U2510164_Lab12.java` in the `src` folder of an IntelliJ project (or any folder).
2. Run it from IntelliJ, or from a terminal:

```
javac U2510164_Lab12.java
java U2510164_Lab12
```

No libraries are needed. The data lives only in memory, so it is lost when the program exits (unlike Lab 11's MySQL database).

## Sample run

```
ID: 101 | Name: Ali | Weight: 70.0 kg | Height: 1.75 m | BMI: 22.86
ID: 102 | Name: Sara | Weight: 55.0 kg | Height: 1.63 m | BMI: 20.70
```
