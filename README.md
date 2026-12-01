# MyExpenses - Personal Budget & Expense Tracker

An Android application built with **Java**, **MVVM Architecture**, **Room Persistence Library**, and **Material Design** to manage expense categories, enforce monthly budget limits, and maintain relational database integrity.

## Key Features
- **Category & Budget Management:** Create custom spending categories with defined monthly budget limits.
- **Real-Time Expense Tracking:** Log expenses per category with instant total calculation powered by `LiveData` and `RecyclerView`.
- **Budget Limit Warning:** Automatically highlights category spending status in **red** when total expenses exceed the assigned monthly limit.
- **Relational Data Integrity (Cascade Delete):** Long-pressing a category deletes it along with all associated expenses automatically via Room `@ForeignKey(onDelete = ForeignKey.CASCADE)`.

## Tech Stack
- **Language:** Java
- **Architecture:** MVVM (Model-View-ViewModel)
- **Database:** Room (SQLite) with DAO & ForeignKey Cascade Delete
- **UI Components:** MaterialCardView, TextInputLayout, RecyclerView, LiveData

## Verification Screenshots

### 1. Budget Limit Exceeded Warning (Red State)
*(اسحب وأفلت صورة تحذير الميزانية باللون الأحمر هنا)*

### 2. Cascade Delete Verification (Database Inspector)
*(اسحب وأفلت صورة جدول expenses الفارغ من Database Inspector هنا)*
