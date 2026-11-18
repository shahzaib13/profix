# ProFix Design System

Status: draft, 2026-11-18. Waiting for the user's approval on 3 screens (`screens/`).

## References (screenshots in `references/`)
Urban Company, Thumbtack, TaskRabbit, Angi. What they share and what ProFix takes:
- **Clean light screens**, one strong brand colour, photos only where they help (ProFix has no photos, so it uses initials avatars and icons).
- **Category tiles** with one icon each (Urban Company, Angi).
- **Pro rows** (TaskRabbit "Select a Tasker", Thumbtack): avatar, name, ★ rating with review count, **price on the right in bold**, one or two meta lines (jobs done, experience).
- **Sort/filter pills** at the top of the list (TaskRabbit).
- **Label/value rows** for booking details and **one full-width rounded button** at the bottom (TaskRabbit "Review and confirm").
- **Date chips** with the selected one outlined in the brand colour (Urban Company).

## Colour (light only)
| Token | Hex | Use | Contrast |
|---|---|---|---|
| `brand` | `#0369A1` | Buttons, links, selected chips, the booking banner | 5.9 on white; white on it 5.9 |
| `brand_pressed` | `#075985` | Pressed buttons | white on it 7.6 |
| `brand_soft` / `brand_ink` | `#E0F2FE` / `#075985` | Icon tiles, avatars, selected chip fill | 6.6 |
| `canvas` | `#F5F7FA` | Screen background | |
| `surface` | `#FFFFFF` | Cards, bottom bars, inputs | |
| `line` / `line_strong` | `#E3E8EE` / `#8A94A3` | Card borders / input borders | – / 3.1 |
| `ink`, `ink_2`, `ink_3` | `#111827`, `#4B5563`, `#6B7280` | Headings, body, meta | 17.7, 7.6, 4.8 |
| `star` | `#D97706` | Star icon only | 3.2 (icon) |
| Status pairs | see `colors.xml` | Pending amber, Accepted blue, In progress violet, Completed green, Rejected grey | 6.4-7.6 |

## Type: Plus Jakarta Sans (the slides' font)
`Text.Title` 28 bold · `Text.Heading` 20 bold · `Text.CardTitle` 16 semibold · `Text.Body` 15 regular · `Text.Meta` 13 medium · `Text.Button` 15 semibold · `Text.Overline` 12 bold caps.

## Shape and spacing
Screen padding 20 dp; gaps 8/16/24 dp. Buttons and inputs 12 dp radius, 52 dp high. Cards 16 dp radius, 1 dp `line` border, no shadow. Chips and status pills fully round. Touch targets at least 48 dp.

## Components
- **Buttons:** filled brand (main action), outlined (second action, e.g. Reject), text (links). Ripple on press, 50 % when disabled, label swaps to "Please wait…" while saving.
- **Cards:** white, 1 dp border, ripple when tappable.
- **Chips:** sort chips choose one; the "4★ & up" chip toggles. Selected = `brand_soft` fill + brand border.
- **Status pill:** coloured text on its soft colour, always with the word.
- **Status tracker:** 4 vertical steps. Done = filled brand circle with a tick, current = brand ring, next = grey ring.
- **Avatar:** 48 dp circle, `brand_soft`, initials in `brand_ink`.
- **Empty state:** icon, one bold line, one helper line.

## Icons
Material Symbols Rounded (`python3 tools/icon.py <name> [filled]`), 20-24 dp, tinted `ink_2` or `brand`.

## Signature
The **current booking banner** on Customer Home: the only brand-filled block, so the customer always sees where their job stands.
