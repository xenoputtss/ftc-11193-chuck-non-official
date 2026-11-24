# BIOBUZZ (2026-2027) Rules and Official Documents

Official FIRST Tech Challenge documents for the BIOBUZZ season, saved on 2026-11-24.

**Rules change every Thursday.** FIRST posts a Team Update each week, and it can change any rule. Before an event, check for anything newer than Team Update 10 at https://ftc-resources.firstinspires.org/ftc/game. If this folder and the website disagree, the latest English PDF on the FIRST website is the official version.

## Files

| File | What it is | Source |
|---|---|---|
| `competition-manual.pdf` | **The rulebook.** Game, scoring, robot rules, inspection, field. Version TU10 (includes Team Updates 00-10). | https://ftc.game/manual |
| `competition-manual.txt` | Text copy of the manual, for searching (for example `grep -n "G418" competition-manual.txt`). Figures are missing; use the PDF for those. | made with `pdftotext -layout` |
| `team-updates-combined.pdf` | All Team Updates (00-10, Sept-Nov 19 2026) in one PDF | https://ftc.game/tu-combined |
| `team-updates-combined.txt` | Text copy of the Team Updates | made with `pdftotext -layout` |
| `team-update-00.pdf` ... `team-update-10.pdf` | Each Team Update on its own | https://ftc-resources.firstinspires.org/ftc/game/tu-00 (and so on) |
| `official-qa.md` | Official Q&A rulings: 63 questions, 48 answered, saved from the Q&A board | https://ftc.game/qa |
| `game-one-page.pdf` | One-page game summary | https://ftc-resources.firstinspires.org/ftc/event/game-one-page |
| `robot-inspection-checklist.pdf` | The checklist inspectors use on the robot | https://ftc-resources.firstinspires.org/ftc/event/inspection-check |
| `robot-inspection-reference.pdf` | Inspection reference (explains each checklist item) | https://ftc-resources.firstinspires.org/ftc/event/inspection-reference |
| `field-setup-guide-initial.pdf` | How to build the field | https://ftc-resources.firstinspires.org/ftc/field/initialfieldguide |
| `field-setup-guide-event.pdf` | How events set up and anchor the field | https://ftc-resources.firstinspires.org/ftc/field/eventfieldguide |
| `field-inspection-checklist.pdf` | How events check the field is correct | https://ftc-resources.firstinspires.org/ftc/field/field-check |
| `field-mitigation-guide.pdf` | Allowed field variations and fixes | https://ftc-resources.firstinspires.org/ftc/field/field-mitigation-guide |
| `esd-mitigation-guide.pdf` | Static electricity protection for the robot | https://ftc-resources.firstinspires.org/ftc/team/esd-mitigation |

Not saved, because they aren't rules: field CAD files, AprilTag print files, event and judging guides. All of these are at https://ftc-resources.firstinspires.org/ftc/field and https://ftc-resources.firstinspires.org/ftc/event.

## Field facts the code depends on

From Competition Manual TU10, section 9 (Figures 9-2 and 9-17):

- The field is 144 x 144 in. Seen from the audience, the **red** alliance area is on the left and the **blue** alliance area is on the right.
- **The field is rotationally symmetric.** Turning it 180 degrees swaps red and blue: each alliance's GARDEN and LOADING ZONE are in opposite corners. This is why the Red autos can use the same Pedro coordinates as the Blue autos.
- The HIVE structure is in the center. It holds a red HIVE (left) and a blue HIVE (right), and each HIVE has 2 CELLS. Each CELL has a cluster of 4 AprilTags (36h11 family, 3.25 in.) on its bottom face:

| CELL | AprilTag IDs (left to right as drawn in Figure 9-17, audience at the bottom) |
|---|---|
| Red, far side ("Red Scoring Tags") | 33, 32, 31, 30 |
| Red, audience side | 34, 35, 36, 37 |
| Blue, far side ("Blue Scoring Tags") | 45, 44, 43, 42 |
| Blue, audience side | 38, 39, 40, 41 |

Because the field is rotationally symmetric, each Blue tag has a matching Red tag in the same spot from the Red side:

| Blue tag | 38 | 39 | 40 | 41 | 42 | 43 | 44 | 45 |
|---|---|---|---|---|---|---|---|---|
| Matching Red tag | 30 | 31 | 32 | 33 | 34 | 35 | 36 | 37 |
