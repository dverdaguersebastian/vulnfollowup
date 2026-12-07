# VulnFollowUp - Vulnerability Management & Prioritization Platform

> **Final Capstone Project (Proyecto Intermodular)**  
> **Course:** 2nd Year, Higher Technician in Multiplatform Application Development (DAM)  
> **Academic Year:** 2026-2027  
> **Institution:** Instituto Nebrija de Formación Profesional  

---

## 📖 Overview
**VulnFollowUp** is a centralized defensive security and vulnerability tracking platform designed in compliance with the **EU Regulation 2022/2554 (DORA - Digital Operational Resilience Act)** for financial entities and ICT third-party service providers.

It enables organizations to register IT assets (linked in the relational database to their ICT third-party providers), ingest and manage known vulnerabilities (CVEs and internal identifiers), evaluate technical severity using **CVSS v3.1 / v4.0 Base scores**, prioritize mitigation workflows, and generate audit-ready evidence reports.

---

## 🗂️ Repository Structure

The repository follows the modular structure specified in Section 12.3 of the project guidelines:

```text
vulnfollowup/
├── backend/                  # REST API, Persistence & Business Logic (PSP, AD, SGE in DB)
├── desktop-client/           # Desktop / Web SPA Client (DI)
├── android-app/              # Android Mobile Application (PMDM)
├── database/                 # SQL Schemas, E/R Diagram & Seed Scripts (AD + SGE)
├── data/                     # Synthetic & Public Seed Datasets (AD, SGE)
├── docs/                     # Documentation & Transversal Modules
│   ├── api/                  # REST API Documentation (OpenAPI/HTTP contract)
│   ├── english/              # Technical Glossary, Executive Summary, Demo Script
│   ├── ipe/                  # Lean Canvas, Budget, Meeting Minutes & Portfolios
│   ├── digitalizacion/       # Digital Transformation Report & Data Flow Maps
│   └── sostenibilidad/       # Sustainability Report, ODS Analysis & Green Practices
├── .gitignore                # Multiplatform ignore definitions
├── BITACORA.md               # Activity Log & Development History (Spanish)
└── README.md                 # Main English documentation
```

---

## 🎨 UI/UX Design & Prototypes

The navigable **Figma** wireframes (Android Mobile App + Web SPA), basic **WCAG 2.1 AA** style guide, and static PNG backups are available for review:

- **Figma File (Read-only prototype & UI Kit):** [VulnFollowUp — Wireframes Móvil y Web (WCAG 2.1 AA)](https://www.figma.com/design/bPdtTW6Iyqj5imsm0QEHXn)
- **Static Backups (`docs/ui/`):**
  - Style Guide & WCAG 2.1 AA Tokens: [00_guia_estilo_wcag.png](./docs/ui/00_guia_estilo_wcag.png)
  - Android Mobile Wireframes (`M1`–`M5`): [`docs/ui/mobile/`](./docs/ui/mobile/)
  - Web SPA Wireframes (`W1`–`W4`): [`docs/ui/web/`](./docs/ui/web/)
- **Screen ↔ REST Endpoint Mapping:** [MAPEO_PANTALLAS_ENDPOINTS.md](./docs/ui/MAPEO_PANTALLAS_ENDPOINTS.md)

---

## 📓 Development Activity Log
For a step-by-step audit log of all technical decisions, implemented features, and changes made during development, refer to [BITACORA.md](./BITACORA.md).

