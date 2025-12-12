# 💰 SplitBuddy  app

SplitBuddy is a modern and friendly **bill-splitting and expense-sharing** app designed to help friends and groups manage shared finances with ease.  
This document describes each screen of the app’s UI and its intended visual and functional design.

---

## 🎬 1. Splash Screen
A modern splash screen welcoming users to SplitBuddy.

**Design Elements:**
- Gradient background (green ➜ yellow tones)
- Centered logo with “SplitBuddy” text in elegant typography
- Floating icons (💵 money, 🧾 bills, 👬 friends)
- Smooth animation to make it feel alive and welcoming

---

## 🔐 2. Login Screen
A clean and minimal login experience for users.

**UI Features:**
- Input fields: `Email`, `Password`
- Buttons: `Login`
- Links: `Forgot Password?`, `Don’t have an account? Sign up`
- Rounded corners, soft shadows
- Bright accent color for the “Login” button

---

## ✍️ 3. Sign Up Screen
A simple and friendly registration screen for new users.

**UI Features:**
- Input fields: `Name`, `Email`, `Password`, `Confirm Password`
- Button: `Create Account`
- Link: `Already have an account? Login`
- Small icons near input fields
- Minimal and trustworthy color scheme

---

## 🏠 4. Home / Dashboard Screen
The main dashboard showing user’s expense groups and summary.

**UI Features:**
- List of **expense groups**
  - Group Name
  - Group Icon
  - Balance Status (e.g., *You owe ₹250*, *You are owed ₹500*)
- Floating Action Button ➕ for creating new groups
- Tabs/Chips: `Groups`, `Friends`, `Activity`
- Flat card design with an airy and structured layout

---

## 👥 5. Group Details Screen
Displays detailed information about a specific group.

**UI Features:**
- Top bar: Group name + icon
- Expense list:
  - Expense title
  - Amount
  - Who paid / Shared members
- Floating Action Button ➕ to add new expense
- Clean, colorful, and illustrated interface

---

## 💸 6. Add Expense Screen
For adding new expenses into a group.

**UI Features:**
- Input fields:
  - `Expense Title`
  - `Amount`
  - `Who Paid` (Dropdown)
  - `Split Among` (Multi-select chips/avatars)
- Save button at the bottom
- Friendly design with rounded fields and subtle icons

---

## 🧾 7. Activity / Recent Transactions Screen
Tracks all recent expense activities and settlements.

**UI Features:**
- Vertical timeline or list of activities:
  - Example: “You added ₹500 for Goa Trip”  
    “Ravi settled ₹200 with you”
- Small icons (✅, 💼, 🧾)
- Date labels
- Simple top bar: “Activity”
- Clean and dynamic layout

---

## 👯 8. Friends List Screen
Displays a user’s friends and their balances.

**UI Features:**
- Search bar at the top
- Friend cards with:
  - Avatar
  - Name
  - Balance (owed / owing)
- Floating “Add Friend” button ➕
- Light, friendly theme with readable typography

---

## ➕ 9. Add Friend Screen
Allows users to add new friends to their list.

**UI Features:**
- Input fields: `Friend Name`, `Email`, `Phone Number`
- Save button at the bottom
- Minimal and bright layout
- Success message or icon hint after saving

---

## 👤 10. Profile / Settings Screen
For managing personal settings and app preferences.

**UI Features:**
- Top section: Profile photo, Name, Email
- Option cards:
  - Edit Profile
  - Notifications
  - Dark Mode toggle 🌙
  - Logout
- Warm color theme with SplitBuddy’s brand palette (green & yellow)
- Rounded containers, subtle shadows

---

## 🤝 11. Settle Up Screen *(Optional)*
Allows users to record settlements with friends.

** UI Features: **
- Friend selector (dropdown or avatar chips)
- Input field for `Amount`
- Confirm button: “Mark as Settled”
- Highlight confirmations in green
- Clear and elegant layout

---

## ℹ️ 12. About / Help Screen *(Optional)*
