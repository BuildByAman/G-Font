---
name: gfont-typography-engine
description: 'Core guidelines, variable axes specifications, and iPhone 17 UI patterns for G-Font Android Application.'
---

# G-Font Typography Engine & Architecture Guidelines

## 1. Zero-Cloud Local-First Pattern
- Never introduce recurring backend dependencies.
- Use Room Database with SQLite FTS5 for all searching and filtering.
- Direct-stream .ttf from fonts.gstatic.com directly into internal LRU cache.

## 2. iPhone 17 UI & HIG Aesthetic Patterns
- Dynamic Island: Fluid top capsule that expands when searching or testing sample text.
- Liquid Glassmorphism: Subtle dark/light blur overlays with translucent borders (Color(0x33FFFFFF)).
- Spring Physics: Use spring(dampingRatio = 0.75f, stiffness = 380f) for press effects and card scale transitions.
- Squircle Geometry: Use RoundedCornerShape(24.dp) to RoundedCornerShape(32.dp).

## 3. Variable Font Axis Mapping
- wght: Weight (100 - 900)
- wdth: Width (75% - 125%)
- slnt: Slant (-10 to 0)
- ital: Italic (0.0 to 1.0)
- opsz: Optical Size (6 to 72)
- GRAD: Grade (-25 to 200)
