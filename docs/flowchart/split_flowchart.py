"""Splits the rendered flow chart into two pages joined by standard "A" connector circles."""
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

HERE = Path(__file__).parent
IMAGES = HERE.parent / "images"
SCALE = 2          # Chrome rendered at device scale factor 2
CX = 470 * SCALE   # main column centre (see make_flowchart.py)

full = Image.open(IMAGES / "flowchart_main_algorithm.png").convert("RGB")
split = int(float((HERE / "flowchart_split.txt").read_text()) * SCALE)
font = ImageFont.truetype("arialbd.ttf", 30)
GREEN = (27, 77, 43)


def connector(draw, cy):
    r = 30
    draw.ellipse((CX - r, cy - r, CX + r, cy + r), fill=(255, 255, 255), outline=GREEN, width=4)
    draw.text((CX, cy), "A", fill=GREEN, font=font, anchor="mm")


top = full.crop((0, 0, full.width, split))
part1 = Image.new("RGB", (full.width, split + 90), "white")
part1.paste(top, (0, 0))
d = ImageDraw.Draw(part1)
d.line((CX, split - 2, CX, split + 18), fill=GREEN, width=4)
connector(d, split + 50)
part1.save(IMAGES / "flowchart_part1.png")

bottom = full.crop((0, split, full.width, full.height))
part2 = Image.new("RGB", (full.width, bottom.height + 90), "white")
part2.paste(bottom, (0, 90))
d = ImageDraw.Draw(part2)
connector(d, 40)
d.line((CX, 70, CX, 92), fill=GREEN, width=4)
part2.save(IMAGES / "flowchart_part2.png")
print(part1.size, part2.size)
