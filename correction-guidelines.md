# UI Correction Guidelines for Portfolio Projects

Whenever building or editing forms, tables, or user management pages, always follow these rules to ensure text visibility and color consistency:

## 1. Input Fields
- Never use `text-white` on light backgrounds (e.g., glass-light). Use `color: var(--c-primary)` or a dark green shade for text.
- Set input font-weight to 500 for readability.
- Ensure placeholder text is visible: use a slightly transparent dark color.

## 2. Headings
- Use a large font size (e.g., `text-3xl` for main headings).
- Use a dark olive green (`#2F5233`) for heading text.
- Use a medium green (`#4A7C4E`) for icons next to headings.

## 3. Table Headers
- Use a bold font and a dark green (`#4A7C4E`) for all table headers.
- Avoid blue or accent colors for table headings unless the theme is blue.

## 4. Form Labels
- All form labels should use a dark green (`#2F5233`) and be `font-semibold`.

## 5. General
- Always check text contrast against backgrounds.
- Use the color palette variables or the above green shades for consistency.
- Test in both light and dark modes if supported.

---

**Process for Correction:**
1. Review all input fields, headings, table headers, and labels for color and size.
2. Remove any `text-white` or light text on light backgrounds.
3. Apply the correct green shades and font weights as above.
4. Save and refresh the browser to verify visibility.

---

**Use this file as a checklist for every new form or user management UI you build!**
