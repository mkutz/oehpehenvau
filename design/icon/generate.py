"""Generates the iOS app icon from one geometry.

Run from the repository root (needs Inkscape and ImageMagick):

    python3 design/icon/generate.py

Writes the source SVGs to design/icon/, the app icon and launch logo to the asset catalog and the
project icon IntelliJ shows to .idea/icon.svg. The motif is the
journey overview seen as a street from above: each lane is a vehicle in its line colour, driving
down like time does. A bus brings the rider to a transfer, the blue dot; the train below is
plan A, and two footpath dots lead to the tram in the next lane: plan B.
"""

import json
import pathlib
import subprocess

ROOT = pathlib.Path(__file__).resolve().parents[2]
DESIGN = ROOT / "design" / "icon"
IOS_ICON_SET = ROOT / "apps/ios/App/Assets.xcassets/AppIcon.appiconset"
IOS_LAUNCH_LOGO = ROOT / "apps/ios/App/Assets.xcassets/LaunchLogo.imageset"
# The launch logo's size in points.
LAUNCH_LOGO_POINTS = 192
IDE_ICON = ROOT / ".idea" / "icon.svg"

ASPHALT = "#2A2C2F"
BUS = "#7B2D8E"
REGIONAL_TRAIN = "#C8102E"
TRAM = "#FACC15"
U_BAHN = "#115D91"
WALK = "#A8A29E"
HERE = "#3B82F6"
WHITE = "#FFFFFF"
GRAY = "#8E8E93"

# The motif in a 100 × 100 box; lanes are 19 wide.
LANE = 19
HERE_CENTER = (50, 55)
HERE_RADIUS = 7
# The gap around the dot, cut out of the vehicles.
HERE_GAP_RADIUS = 10


def rect(x, y, width, height, radius):
    return (x, y, width, height, radius)


def bus(x, top, bottom):
    """A bus from above, driving down: body and wing mirrors; the windshield is a hole."""
    shapes = [
        rect(x - 1.6, bottom - 8.5, 2.6, 3.2, 1),
        rect(x + LANE - 1, bottom - 8.5, 2.6, 3.2, 1),
        rect(x, top, LANE, bottom - top, 5),
    ]
    holes = [rect(x + 2.5, bottom - 6.2, LANE - 5, 3.6, 1.8)]
    return shapes, holes


def train(x, top, cars, car_length, gap=2.5):
    """Coupled cars."""
    center = x + LANE / 2
    shapes, y = [], top
    for car in range(cars):
        if car:
            shapes.append(rect(center - 3.5, y - gap - 1, 7, gap + 2, 1))
        shapes.append(rect(x + 0.5, y, LANE - 1, car_length, 3.5))
        y += car_length + gap
    return shapes, []


def tram(x, top, segments, segment_length, gap=3):
    """Segments with joints, driving down; the windshield is a hole."""
    shapes, y = [], top
    for segment in range(segments):
        if segment:
            shapes.append(rect(x + 3, y - gap - 1, LANE - 6, gap + 2, 1))
        shapes.append(rect(x, y, LANE, segment_length, 4.5 if segment in (0, segments - 1) else 2))
        y += segment_length + gap
    holes = [rect(x + 2.5, y - gap - 6, LANE - 5, 3.4, 1.7)]
    return shapes, holes


# (vehicle, colour) per lane
VEHICLES = [
    (train(13, 8, 2, 24), U_BAHN),
    (bus(40.5, 10, 42), BUS),
    (train(40.5, 68, 2, 20), REGIONAL_TRAIN),
    (tram(70, 46, 3, 15), TRAM),
]
FOOTPATH = [(63.2, 55), (67.4, 55)]
FOOTPATH_RADIUS = 1.7


def svg_rect(shape, fill):
    x, y, width, height, radius = shape
    return f'<rect x="{x:g}" y="{y:g}" width="{width:g}" height="{height:g}" rx="{radius:g}" fill="{fill}"/>'


def svg(background, colours, walk, here, round=False):
    """An iOS icon: full bleed and square, the system rounds the corners. Round for the launch logo.

    colours maps each line colour to the colour it is drawn in, so the tinted variant can draw
    every vehicle in one colour.
    """
    holes = [hole for (_, vehicle_holes), _ in VEHICLES for hole in vehicle_holes]
    vehicles = "\n    ".join(svg_rect(shape, colours[colour]) for (shapes, _), colour in VEHICLES for shape in shapes)
    hole_rects = "\n      ".join(svg_rect(hole, "#000000") for hole in holes)
    footpath = "\n  ".join(f'<circle cx="{x:g}" cy="{y:g}" r="{FOOTPATH_RADIUS:g}" fill="{walk}"/>' for x, y in FOOTPATH)
    if not background:
        background_rect = ""
    elif round:
        background_rect = f'<circle cx="50" cy="50" r="50" fill="{background}"/>'
    else:
        background_rect = f'<rect width="100" height="100" fill="{background}"/>'
    # The round logo clips the vehicles that run off the edge to its circle.
    clip = '<clipPath id="round"><circle cx="50" cy="50" r="50"/></clipPath>' if round else ""
    clip_attribute = ' clip-path="url(#round)"' if round else ""
    # Smaller inside the circle, so its edge does not cut the vehicles' corners.
    scale = ' transform="translate(50 50) scale(0.84) translate(-50 -50)"' if round else ""
    return f"""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100" width="1024" height="1024">
  <defs>
    {clip}
    <mask id="holes" maskUnits="userSpaceOnUse" x="0" y="0" width="100" height="100">
      <rect width="100" height="100" fill="#FFFFFF"/>
      {hole_rects}
      <circle cx="{HERE_CENTER[0]:g}" cy="{HERE_CENTER[1]:g}" r="{HERE_GAP_RADIUS:g}" fill="#000000"/>
    </mask>
  </defs>
  <g{clip_attribute}>
  {background_rect}
  <g{scale}>
  <g mask="url(#holes)">
    {vehicles}
  </g>
  {footpath}
  <circle cx="{HERE_CENTER[0]:g}" cy="{HERE_CENTER[1]:g}" r="{HERE_RADIUS:g}" fill="{here}"/>
  </g>
  </g>
</svg>
"""


def render(svg_file, png_file, opaque, size=1024):
    subprocess.run(
        ["inkscape", str(svg_file), "--export-type=png", f"--export-filename={png_file}", "-w", str(size), "-h", str(size)],
        check=True,
        capture_output=True,
    )
    if opaque:
        # The App Store rejects app icons with an alpha channel.
        subprocess.run(["magick", str(png_file), "-alpha", "off", str(png_file)], check=True)


def main():
    line_colours = {colour: colour for colour in (BUS, REGIONAL_TRAIN, TRAM, U_BAHN)}
    variants = {
        "icon": svg(ASPHALT, line_colours, WALK, HERE),
        # The system adds its own dark background and tint, so those variants are transparent.
        "icon-dark": svg(None, line_colours, WALK, HERE),
        "icon-tinted": svg(None, {colour: WHITE for colour in line_colours}, WHITE, GRAY),
    }
    IOS_ICON_SET.mkdir(parents=True, exist_ok=True)
    for name, content in variants.items():
        (DESIGN / f"{name}.svg").write_text(content)
        render(DESIGN / f"{name}.svg", IOS_ICON_SET / f"{name}.png", opaque=name == "icon")

    image = {"idiom": "universal", "platform": "ios", "size": "1024x1024"}
    images = [
        {"filename": "icon.png", **image},
        {"appearances": [{"appearance": "luminosity", "value": "dark"}], "filename": "icon-dark.png", **image},
        {"appearances": [{"appearance": "luminosity", "value": "tinted"}], "filename": "icon-tinted.png", **image},
    ]
    info = {"author": "xcode", "version": 1}
    (IOS_ICON_SET / "Contents.json").write_text(json.dumps({"images": images, "info": info}, indent=2) + "\n")

    # The launch screen shows the round icon, see apps/ios/project.yml.
    (DESIGN / "launch-logo.svg").write_text(svg(ASPHALT, line_colours, WALK, HERE, round=True))
    IOS_LAUNCH_LOGO.mkdir(parents=True, exist_ok=True)
    launch_images = []
    for scale in (1, 2, 3):
        filename = f"launch-logo@{scale}x.png"
        render(DESIGN / "launch-logo.svg", IOS_LAUNCH_LOGO / filename, opaque=False, size=LAUNCH_LOGO_POINTS * scale)
        launch_images.append({"filename": filename, "idiom": "universal", "scale": f"{scale}x"})
    (IOS_LAUNCH_LOGO / "Contents.json").write_text(json.dumps({"images": launch_images, "info": info}, indent=2) + "\n")

    IDE_ICON.parent.mkdir(exist_ok=True)
    IDE_ICON.write_text(variants["icon"])


if __name__ == "__main__":
    main()
