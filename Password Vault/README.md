# Password Vault

A secure password manager written in Java. It stores logins behind a single
master password, encrypts them with industry-standard cryptography, and offers
both a console and a graphical interface — plus two security extras: an online
breach check and image steganography.

## Features

- **Master password** unlocks the whole vault; it is never stored anywhere.
- **Strong encryption** — the master password is stretched into a key with
  PBKDF2 (100,000 iterations) and the vault is encrypted with AES-GCM, which
  also detects a wrong password or a tampered file.
- **Password generator** — creates strong random passwords with `SecureRandom`.
- **Strength meter** — rates each password as weak / medium / strong.
- **Breach check** — tells you if a password has appeared in a known data
  breach, using the Have I Been Pwned API with **k-anonymity** (only the first
  5 characters of the password's SHA-1 hash are ever sent).
- **Steganography** — can hide the entire encrypted vault inside an ordinary
  PNG image (least-significant-bit encoding). The picture looks unchanged.
- **Two front ends** — a console menu (`Main`) and a Swing GUI (`VaultGUI`),
  both driving the same backend.

## How it protects your data

```
master password + salt  --PBKDF2-->  256-bit key
vault text  --AES-GCM(key, iv)-->  encrypted bytes  -->  vault.dat (or hidden in a PNG)
```

The salt and IV are random and stored with the data (they are not secret);
only the master password is secret, and it is never written down. A wrong
password fails the AES-GCM authentication check, which is how the program
knows the password was wrong without ever storing it.

## Project structure (src/)

| Class | Responsibility |
|-------|----------------|
| `Credential` | One login (site, username, password) with validation |
| `Vault` | Stores credentials in a `Map`; add / find / remove / contains |
| `Encryptor` / `AesEncryptor` | The encryption contract and its AES-GCM implementation |
| `VaultStorage` | Saves / loads the encrypted file (and to/from images) |
| `PasswordGenerator` | Random strong passwords |
| `StrengthChecker` / `PasswordStrength` | Rates a password |
| `BreachChecker` | k-anonymity breach check against Have I Been Pwned |
| `Steganography` | Hides / extracts bytes in a PNG's pixels |
| `ConsoleUI` / `Main` | The console front end |
| `VaultGUI` / `SurpriseAnimation` | The graphical front end |
| `EntryNotFoundException`, `WrongMasterPasswordException` | Custom exceptions |

## How to run

Compile the `src` folder and run either entry point:

- Console: run `Main`
- GUI: run `VaultGUI`

On first run you set the master password; it is used to encrypt `vault.dat`.

## Honest limitations

- The typed master password is visible on screen in the console / input dialog.
- Decrypted passwords live in memory while the vault is unlocked.
- The breach check needs an internet connection and briefly blocks the GUI.
- This is a learning project, not a replacement for an audited password manager.

---
Built as a Java course midterm project by Pulatov Amir (INHA University Tashkent).
