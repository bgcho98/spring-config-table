#!/usr/bin/env python3
"""Add professional header banners to screenshots for JetBrains Marketplace."""

from PIL import Image, ImageDraw, ImageFont
import os

DOCS_DIR = os.path.dirname(os.path.abspath(__file__))
IMG_DIR = os.path.join(DOCS_DIR, "images")

# Banner config
BANNER_HEIGHT = 56
BANNER_COLOR = (22, 42, 72)  # Dark navy blue
BANNER_ACCENT = (64, 140, 255)  # Accent blue for subtitle
TEXT_COLOR = (255, 255, 255)
SUBTITLE_COLOR = (180, 200, 230)
BORDER_RADIUS = 12
BORDER_COLOR = (50, 50, 55)
BORDER_WIDTH = 2
PADDING = 8  # padding around the screenshot inside the border

# Try to find a good font
def get_font(size, bold=False):
    font_paths = [
        "/System/Library/Fonts/SFPro-Bold.otf" if bold else "/System/Library/Fonts/SFPro-Regular.otf",
        "/System/Library/Fonts/Helvetica.ttc",
        "/System/Library/Fonts/SFNSText-Bold.otf" if bold else "/System/Library/Fonts/SFNSText.otf",
        "/Library/Fonts/SF-Pro-Display-Bold.otf" if bold else "/Library/Fonts/SF-Pro-Display-Regular.otf",
    ]
    for path in font_paths:
        if os.path.exists(path):
            try:
                return ImageFont.truetype(path, size)
            except:
                continue
    return ImageFont.load_default()


def annotate(input_name, output_name, title, subtitle=None):
    img = Image.open(os.path.join(IMG_DIR, input_name)).convert("RGBA")
    iw, ih = img.size

    # Canvas: border + padding + banner + image
    total_w = iw + (BORDER_WIDTH + PADDING) * 2
    total_h = ih + BANNER_HEIGHT + (BORDER_WIDTH + PADDING) * 2
    canvas = Image.new("RGBA", (total_w, total_h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(canvas)

    # Rounded rect background
    draw.rounded_rectangle(
        [0, 0, total_w - 1, total_h - 1],
        radius=BORDER_RADIUS,
        fill=(30, 30, 34),
        outline=BORDER_COLOR,
        width=BORDER_WIDTH,
    )

    # Banner area
    bx = BORDER_WIDTH
    by = BORDER_WIDTH
    bw = total_w - BORDER_WIDTH * 2
    draw.rounded_rectangle(
        [bx, by, bx + bw - 1, by + BANNER_HEIGHT],
        radius=BORDER_RADIUS,
        fill=BANNER_COLOR,
    )
    # Fill the bottom corners of the banner (they should be square where it meets the image)
    draw.rectangle(
        [bx, by + BANNER_HEIGHT - BORDER_RADIUS, bx + bw - 1, by + BANNER_HEIGHT],
        fill=BANNER_COLOR,
    )

    # Title text
    title_font = get_font(22, bold=True)
    subtitle_font = get_font(15)

    # Center title vertically in banner
    if subtitle:
        # Title + subtitle layout
        title_bbox = draw.textbbox((0, 0), title, font=title_font)
        sub_bbox = draw.textbbox((0, 0), subtitle, font=subtitle_font)
        title_h = title_bbox[3] - title_bbox[1]
        sub_h = sub_bbox[3] - sub_bbox[1]
        total_text_h = title_h + sub_h + 4
        title_y = by + (BANNER_HEIGHT - total_text_h) // 2
        sub_y = title_y + title_h + 4
        draw.text((bx + 20, title_y), title, fill=TEXT_COLOR, font=title_font)
        draw.text((bx + 20, sub_y), subtitle, fill=SUBTITLE_COLOR, font=subtitle_font)
    else:
        title_bbox = draw.textbbox((0, 0), title, font=title_font)
        title_h = title_bbox[3] - title_bbox[1]
        title_y = by + (BANNER_HEIGHT - title_h) // 2
        draw.text((bx + 20, title_y), title, fill=TEXT_COLOR, font=title_font)

    # Paste original screenshot
    img_x = BORDER_WIDTH + PADDING
    img_y = BORDER_WIDTH + BANNER_HEIGHT + PADDING
    canvas.paste(img, (img_x, img_y))

    # Save
    output_path = os.path.join(IMG_DIR, output_name)
    canvas.save(output_path, "PNG")
    print(f"  Created: {output_path} ({total_w}x{total_h})")


if __name__ == "__main__":
    screenshots = [
        {
            "input": "context-menu.png",
            "output": "01-context-menu.png",
            "title": "Right-Click Context Menu",
            "subtitle": "YAML Lens viewer & Migrate YAML to Master Markdown",
        },
        {
            "input": "yaml-lens.png",
            "output": "02-yaml-lens.png",
            "title": "YAML Lens — Multi-Profile Property Viewer",
            "subtitle": "Search, filter by profile, and export to CSV",
        },
        {
            "input": "table-editor.png",
            "output": "03-table-editor.png",
            "title": "Visual Table Editor — Master-Detail Layout",
            "subtitle": "Browse properties by group, edit values per environment",
        },
        {
            "input": "settings.png",
            "output": "04-settings.png",
            "title": "Settings — Environment Sort Order",
            "subtitle": "Configure lifecycle order, region order, master file & output paths",
        },
    ]

    for s in screenshots:
        print(f"Processing {s['input']}...")
        annotate(s["input"], s["output"], s["title"], s.get("subtitle"))

    print("\nDone! Annotated images saved to docs/images/")
