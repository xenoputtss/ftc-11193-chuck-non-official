# Auto paths for the Pedro Pathing Visualizer

Project files for https://visualizer.pedropathing.com/ showing each auto's route. Open one with **File → Open from computer**.

| File | Auto |
|---|---|
| `ultra_greed_detect_tag_seen.json` | ULTRA_GREED_DETECT when the last tag check passes (shoot near start, park) |
| `ultra_greed_detect_no_tag.json` | ULTRA_GREED_DETECT when it doesn't (shoot on the far side, park) |
| `shoot_garden_detect.json` | SHOOT_GARDEN_DETECT |
| `detect_flower_park.json` | DETECT_FLOWER_PARK |
| `park.json` | PARK |

Things to know:

- **Copied by hand.** The numbers come from the `Autos/*.java` files and are not generated from them. If you change an auto, update the file too.
- **Red and Blue share these files.** The field is rotationally symmetric (see `docs/biobuzz-rules/README.md`). The Visualizer draws everything on the red half: the Blue robot drives the same route turned 180 degrees.
- **Headings are approximate on some paths.** Paths marked "piecewise heading, approx." use `Interpolator.piecewise` or `tangent` in the code. Here they turn in a straight line from the start heading to the end heading instead.
- **Start points are simplified.** The Visualizer starts each path where the last one ended. Where the code starts from a slightly different spot (#16), the Visualizer doesn't show the gap.
