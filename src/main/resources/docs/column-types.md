# Workbook column types

Each column object requires a `header` and a `type`. The generator creates the
header row first, then generates one value for each column in each data row.

| Type | Additional fields | Generated values |
| --- | --- | --- |
| `text` | Optional `words`: non-empty array of strings | Two randomly selected words. If omitted, built-in words are used. |
| `integer` | `min`, `max` | Whole number in the inclusive range. |
| `decimal` | `min`, `max` | Decimal number in the range, formatted to two places. |
| `date` | `start`, `end` | ISO-8601 date in the inclusive range, such as `2025-03-14`. |
| `choice` | `options`: non-empty array of strings | One randomly selected option. |

Any type may include `blankProbability`, a number from `0` to `1` representing
the chance that a cell in that column is left blank. For example, `0.25` gives
each generated cell a 25% chance of being blank.

Example:

```json
[
  {"header": "Name", "type": "text", "words": ["Avery", "Jordan"]},
  {"header": "Age", "type": "integer", "min": 18, "max": 65},
  {"header": "Start Date", "type": "date", "start": "2023-01-01", "end": "2025-12-31"},
  {"header": "Department", "type": "choice", "options": ["Sales", "Engineering"]}
]
```