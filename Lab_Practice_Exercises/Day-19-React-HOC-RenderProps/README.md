# Day 19 – Higher Order Components and Render Props

## Comparison
| Approach | Reusability | Prop Collisions | Debugging | Best Use Case |
| --- | --- | --- | --- | --- |
| Normal Component | Composition via JSX | None | Easiest | Standard UI blocks |
| Higher Order Component (`withLogger`) | Wraps components | Possible if prop names clash | Wrapper nesting in DevTools | Cross-cutting concerns (logging, auth) |
| Render Props (`DataProvider`) | Explicit function prop | None | Clear data flow | Customizable rendering with shared logic |
