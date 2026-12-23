---
name: Google Labs Dark (labs.google)
colors:
  canvas: "#000000"
  surface: "#161718"
  surface-elevated: "#303030"
  ink: "#FFFFFF"
  ink-muted: "#E8EAED"
  ink-dim: "#DADCE0"
  ink-subtle: "#9AA0A6"
  border: "#5F6368"
  border-subtle: "#303030"
typography:
  display: Plus Jakarta Sans
  body: Plus Jakarta Sans
  mono: JetBrains Mono
rounded:
  sm: 12dp
  md: 16dp
  lg: 20dp
  xl: 24dp
  pill: 50%
---

# Vektor — Google Labs (`labs.google`) Design System

## Philosophy
Dark-mode-first creative and telemetry platform. A pure black canvas (`#000000`) and restrained cool-gray chrome (`#161718`, `#303030`, `#FFFFFF`, `#E8EAED`, `#DADCE0`) eliminate interface distractions so real photography, maps, 3D elevation terrain, 3D muscle intensity maps, and workout data carry the visual focus.

## Token Usage
- **Canvas (`#000000`)**: Base background, empty states, 3D viewports, and system bars.
- **Surface (`#161718`)**: Cards, navigation rail/bar, bottom sheets, dialogs, and grouped panels.
- **Surface Elevated (`#303030`)**: Active pills, secondary buttons, chip fills, active navigation indicators, and hairline card dividers.
- **Ink (`#FFFFFF`)**: Primary headings, icons, and solid primary pill button fills (`#000000` label).
- **Ink Muted (`#E8EAED`)**: Secondary copy, descriptions, and active metadata.
- **Ink Dim (`#DADCE0`)**: Tertiary labels, placeholder text, and outlined control borders.
- **Ink Subtle (`#9AA0A6`)**: Quiet helper labels and unselected navigation states.
- **Content Highlight (`#8AB4F8`)**: Reserved exclusively inside data visualizations, 3D terrain elevation peaks, and 3D muscle intensity readouts — never used as loud chrome.

## Layout & Components
- Persistent left `NavigationRail` (`#161718`, `#303030` active pill) on medium/expanded screens; bottom `NavigationBar` on compact phones.
- Full-pill primary (`#FFFFFF` / `#000000`) and secondary (`#303030` / `#FFFFFF`) action buttons.
- Rounded `16.dp`–`24.dp` cards with subtle `1.dp` `#303030` borders and zero drop shadows.
- Generous `8.dp` spacing grid and `48.dp` minimum touch targets on every interactive control.
