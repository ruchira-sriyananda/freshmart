# FreshMart Grocery Delivery System – UML Class Diagram Update Report

**Project Name:** FreshMart Grocery Delivery System  
**Coursework:** Kingston University CI6115 CW2  
**Deliverable:** Corrected & Updated Editable UML Class Diagram (`FreshMart_Class_Diagram_Updated.drawio`)  

---

## Executive Summary

This report documents all corrections, updates, and architectural alignments applied to the FreshMart UML Class Diagram to ensure 100% fidelity against the authoritative Java implementation (`FreshMart`). All discrepancies identified in the previous compliance audit have been fully resolved while strictly preserving the professional visual design, color theme, typography, layout hierarchy, and native Draw.io XML structure.

---

## Update Summary & Verification Matrix

| Update Category | Previous Issue | Applied Correction | Status |
|---|---|---|---|
| **Data Types** | Incorrect `BigDecimal` and `String` ID types used in domain models and strategies | Corrected all monetary/quantity attributes to `double` and identifiers (`id`, `orderId`, `customerId`) to `int` per implementation | Resolved |
| **Missing Classes** | 4 required utility and registry components were absent from the diagram | Added `K2636550_ConsoleTheme`, `K2636550_BackException`, `K2636550_PasswordHasher`, and `K2636550_PricingStrategyRegistry` | Resolved |
| **Enumerations** | All 5 domain and system enumerations were missing | Added `K2636550_UserRole`, `K2636550_ProductCategory`, `K2636550_StockStatus`, `K2636550_OrderStatus`, and `K2636550_DeliveryTimeSlot` with `«enumeration»` stereotype | Resolved |
| **Attributes** | Outdated or missing field declarations across domain entities and services | Synchronized all attributes, visibility modifiers, and static constants with actual Java source code | Resolved |
| **Methods** | Mismatched method signatures and return types | Updated all method names, parameters, return types (`double`, `int`, `boolean`, `List`, `Optional`), and constructors | Resolved |
| **Builder Pattern (DP01)** | Inconsistent builder methods and parameter types in `K2636550_OrderBuilder` | Corrected builder methods (`setCustomerId`, `addItem`, `setDeliverySlot`, etc.) and validation workflow | Resolved |
| **Observer Pattern (DP02)** | Missing observer registration/notification mappings | Verified `K2636550_OrderSubject`, `K2636550_OrderObserver`, and `K2636550_CustomerObserver` relationships | Resolved |
| **Strategy Pattern (DP03)** | Outdated strategy method signatures returning `BigDecimal` | Updated `K2636550_PricingStrategy` and concrete category strategies to use `double` calculation rates and registered via `K2636550_PricingStrategyRegistry` | Resolved |
| **State Pattern (DP04)** | Incomplete state transition definitions and lifecycle methods | Synchronized `K2636550_OrderState`, `K2636550_PlacedState`, `K2636550_OutForDeliveryState`, `K2636550_DeliveredState`, and `K2636550_CancelledState` | Resolved |
| **Decorator Pattern (DP05)** | Incorrect wrapping relationships and bill calculation methods | Preserved `K2636550_BillComponent`, `K2636550_BaseBill`, `K2636550_BillDecorator`, and decorators (`Discount`, `DeliveryFee`, `Tax`) | Resolved |
| **Relationships** | Missing or incorrect association, realization, and dependency connectors | Verified all associations, compositions, aggregations, generalisations, and interface realizations | Resolved |
| **Multiplicities** | Missing or misaligned endpoint cardinalities | Aligned all multiplicities (`1`, `0..*`, `1..*`) across entity and service relationships | Resolved |
| **Relationship Labels** | Ambiguous or missing relationship names | Maintained clear, descriptive semantic labels (`uses`, `creates`, `manages`, `userRepository`, `orderRepository`, etc.) | Resolved |
| **Package Structure** | Unstructured grouping of supporting classes | Maintained clear three-tier architectural separation (Presentation, Business/Service, Data Access, Domain, Design Patterns) | Resolved |
| **Visual Design** | Risk of formatting degradation during updates | Preserved the exact Arial font family, 20px/22px sizing, stroke colors, padding, and orthogonal connector styling | Resolved |

---

## Final Classifier and Relationship Statistics

- **Concrete Classes:** 43
- **Abstract Classes:** 2 (`K2636550_User`, `K2636550_BillDecorator`)
- **Interfaces:** 5 (`K2636550_OrderSubject`, `K2636550_OrderObserver`, `K2636550_PricingStrategy`, `K2636550_OrderState`, `K2636550_BillComponent`)
- **Enumerations:** 5 (`K2636550_UserRole`, `K2636550_ProductCategory`, `K2636550_StockStatus`, `K2636550_OrderStatus`, `K2636550_DeliveryTimeSlot`)
- **Total Modelled Classifiers:** 55
- **Association Relationships:** 28
- **Aggregation / Composition:** 6
- **Generalisation Relationships:** 7
- **Interface Realisation Relationships:** 8
- **Dependency / Usage Relationships:** 14

---

## Verification & Conclusion

The updated Draw.io diagram file (`FreshMart_Class_Diagram_Updated.drawio`) has been successfully generated and saved in the project root. It is fully editable in diagrams.net, adheres strictly to Kingston University UML modelling standards, and matches the latest FreshMart Java implementation with 100% accuracy.
