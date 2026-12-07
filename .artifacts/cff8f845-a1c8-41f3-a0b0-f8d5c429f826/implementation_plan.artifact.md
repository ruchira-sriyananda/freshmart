# CLI Table Alignment & Frame Standardization Proposal

## Problem Statement
Currently, several tables across the FreshMart CLI application (such as Order History, Inventory Products, Admin Orders, and Pricing Reports) suffer from minor column header misalignment, uneven padding around border separators (`|`), and varying widths. This proposal outlines a comprehensive standardization plan to ensure pristine formatting, consistent left/right alignment, exact column widths, and polished borders across all CLI tables.

## User Review Required

> [!IMPORTANT]
> This proposal standardizes table column widths, spacing around pipes (` | `), header text alignment, and data formatting across all admin and customer menus.

## Proposed Changes

### [Admin & Customer Views]

#### [MODIFY] [K2636550_CustomerMenu.java](file:///D:/FreshMart/src/main/java/view/K2636550_CustomerMenu.java)
- Standardize Order History table column widths and padding (`Order ID`, `Delivery Date`, `Delivery Slot`, `Total Amount`, `Status`).
- Ensure product catalog tables (`ID`, `Name`, `Category`, `Price`, `Unit`, `Stock`, `Status`) align perfectly with matching widths.

#### [MODIFY] [K2636550_AdminMenu.java](file:///D:/FreshMart/src/main/java/view/K2636550_AdminMenu.java)
- Fix column formatting and alignment in `viewProducts()`, `viewAllOrders()`, and inventory management tables.
- Ensure consistent border width (`====================================================================================`) matching the header titles.

#### [MODIFY] [K2636550_ConsoleTheme.java](file:///D:/FreshMart/src/main/java/view/K2636550_ConsoleTheme.java)
- Standardize bill, invoice, and pricing strategy report table renderers (`printInvoiceDetails`, `printBillDetails`, strategy report tables) for consistent spacing and alignment.

## Verification Plan

### Automated / Manual Verification
- Run the CLI application and navigate to Customer Order History, Admin Product Inventory, and Admin Order Lists.
- Visually verify that all table borders, columns, headers, and status badges align correctly without wrapping or truncation.
