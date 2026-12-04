"""Draws the FreshMart main-algorithm flow chart (standard flowchart symbols) as SVG.

Run:  python make_flowchart.py  -> writes flowchart.svg / flowchart.html next to this file.
The HTML is then screenshotted with headless Chrome to images/flowchart_main_algorithm.png.
"""
from pathlib import Path

W = 1180
CX = 470          # main column centre
ERR_X = 960       # validation-error column centre
LEFT_X = 130      # "not orderable" loop column centre
FONT = "Arial, Helvetica, sans-serif"

parts = []
nodes = {}


def esc(t):
    return t.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def text_block(x, y, lines, size=15, weight="normal"):
    out = []
    n = len(lines)
    start = y - (n - 1) * (size + 3) / 2
    for i, line in enumerate(lines):
        out.append(f'<text x="{x}" y="{start + i * (size + 3) + size * 0.35:.1f}" font-family="{FONT}" '
                   f'font-size="{size}" font-weight="{weight}" text-anchor="middle" fill="#1b2b1e">{esc(line)}</text>')
    return "\n".join(out)


def add(name, kind, x, y, lines, w=300, h=56):
    nodes[name] = (kind, x, y, w, h)
    stroke = 'stroke="#1b4d2b" stroke-width="2"'
    if kind == "term":
        parts.append(f'<rect x="{x - w/2}" y="{y - h/2}" width="{w}" height="{h}" rx="{h/2}" fill="#c8e6c9" {stroke}/>')
    elif kind == "proc":
        parts.append(f'<rect x="{x - w/2}" y="{y - h/2}" width="{w}" height="{h}" fill="#ffffff" {stroke}/>')
    elif kind == "io":
        s = 22
        pts = f"{x - w/2 + s},{y - h/2} {x + w/2 + s},{y - h/2} {x + w/2 - s},{y + h/2} {x - w/2 - s},{y + h/2}"
        parts.append(f'<polygon points="{pts}" fill="#e3f2fd" {stroke}/>')
    elif kind == "dec":
        pts = f"{x},{y - h/2} {x + w/2},{y} {x},{y + h/2} {x - w/2},{y}"
        parts.append(f'<polygon points="{pts}" fill="#fff8e1" {stroke}/>')
    elif kind == "doc":
        top, bot = y - h/2, y + h/2 - 8
        d = (f"M{x - w/2},{top} H{x + w/2} V{bot} "
             f"C{x + w/4},{bot + 18} {x},{bot - 14} {x - w/4},{bot + 4} "
             f"S{x - w/2 + 10},{bot + 10} {x - w/2},{bot} Z")
        parts.append(f'<path d="{d}" fill="#ede7f6" {stroke}/>')
    elif kind == "error":
        parts.append(f'<rect x="{x - w/2}" y="{y - h/2}" width="{w}" height="{h}" fill="#fdecea" {stroke}/>')
    size = 14 if kind == "dec" else 15
    parts.append(text_block(x, y, lines, size=size, weight="bold" if kind == "term" else "normal"))


def top(n):
    k, x, y, w, h = nodes[n]
    return x, y - h / 2


def bottom(n):
    k, x, y, w, h = nodes[n]
    return x, y + h / 2


def right(n):
    k, x, y, w, h = nodes[n]
    return x + w / 2, y


def left(n):
    k, x, y, w, h = nodes[n]
    return x - w / 2, y


def arrow(points, label=None, label_at=None):
    d = "M" + " L".join(f"{px:.1f},{py:.1f}" for px, py in points)
    parts.append(f'<path d="{d}" fill="none" stroke="#1b4d2b" stroke-width="2" marker-end="url(#arrow)"/>')
    if label:
        lx, ly = label_at
        parts.append(f'<text x="{lx}" y="{ly}" font-family="{FONT}" font-size="14" font-weight="bold" '
                     f'fill="#b3261e" text-anchor="middle">{label}</text>' if label == "No" else
                     f'<text x="{lx}" y="{ly}" font-family="{FONT}" font-size="14" font-weight="bold" '
                     f'fill="#1e6b34" text-anchor="middle">{label}</text>')


def down(a, b, label=None):
    x1, y1 = bottom(a)
    x2, y2 = top(b)
    arrow([(x1, y1), (x2, y2)], label, (x1 + 22, y1 + 20) if label else None)


# ------------------------------------------------------------------ nodes (top to bottom)
y = 85
step = 92
D = 150  # extra space for decisions

add("start", "term", CX, y, ["START"], w=200, h=50); y += 85
add("signin", "proc", CX, y, ["Customer signs in", "(NIC + password)"]); y += step
add("cart", "proc", CX, y, ["Create empty order builder (cart)", "newOrderBuilder(customer)"], w=340); y += step
add("select", "io", CX, y, ["Browse / search products;", "select product and quantity"], w=320); y += step + 10
add("instock", "dec", CX, y, ["Product status", "= In Stock and", "qty <= stock?"], w=240, h=120); y += D + 10
add("add", "proc", CX, y, ["builder.addProduct(product, qty)", "(same product: quantities added)"], w=340); y += step + 10
add("more", "dec", CX, y, ["Add more", "products?"], w=220, h=100); y += D
add("date", "io", CX, y, ["Enter delivery date and", "delivery time slot"], w=320); y += step
add("place", "proc", CX, y, ["Customer presses \"Place order\"", "builder.build() runs validate()"], w=340); y += step + 20
add("v1", "dec", CX, y, ["At least one", "product?"], w=220, h=100); y += D
add("v2", "dec", CX, y, ["All products", "In Stock, enough", "units?"], w=240, h=120); y += D + 10
add("v3", "dec", CX, y, ["Date chosen and", "today < date <=", "today + 14 days?"], w=250, h=120); y += D + 10
add("v4", "dec", CX, y, ["Time slot", "chosen?"], w=220, h=100); y += D
add("v5", "dec", CX, y, ["Product total >=", "highest category", "minimum order?"], w=250, h=120); y += D + 20
add("build", "proc", CX, y, ["Create Order, initial state = Placed", "(new order ID ORD00001...)"], w=360); y += step
add("save", "proc", CX, y, ["Save order and lines (one transaction);", "reduce stock, update stock status"], w=380); y += step
add("notify", "proc", CX, y, ["Observers notified: in-app", "notification + e-mail \"Placed\""], w=340); y += step
add("total", "proc", CX, y, ["Step 1: product total =", "sum of (Unit Price x Quantity)"], w=340); y += step + 20
add("disc", "dec", CX, y, ["Product total", "> LKR 10,000?"], w=240, h=110); y += D + 10
add("apply", "proc", CX - 210, y, ["Step 2: subtract each category's", "discount rate x its subtotal"], w=330)
add("nodisc", "proc", CX + 210, y, ["Step 2: discount = 0"], w=250); y += step + 10
add("fee", "proc", CX, y, ["Step 3: add delivery fee", "(highest fee of categories in order)"], w=360); y += step
add("tax", "proc", CX, y, ["Step 4: add tax per category on", "(subtotal - that category's discount)"], w=370); y += step
add("final", "proc", CX, y, ["Step 5: final payable amount", "= amount of outer bill layer"], w=340); y += step + 6
add("invoice", "doc", CX, y, ["Generate and display detailed invoice"], w=360, h=64); y += 90
add("end", "term", CX, y, ["END"], w=200, h=50); y += 50

# side boxes
k, _, vy1, _, _ = nodes["v1"]
k, _, vy5, _, _ = nodes["v5"]
add("errors", "error", ERR_X, (vy1 + vy5) / 2, ["Show every broken rule", "(OrderValidationException);", "order is NOT created,", "nothing is saved"], w=260, h=110)
k, _, iy, _, _ = nodes["instock"]
add("blocked", "error", LEFT_X, iy, ["Show \"cannot be", "ordered\"; Add to", "cart disabled"], w=190, h=84)

# ------------------------------------------------------------------ arrows
down("start", "signin")
down("signin", "cart")
down("cart", "select")
down("select", "instock")
down("instock", "add", "Yes")
down("add", "more")
down("more", "date", "No")
down("date", "place")
down("place", "v1")
for a, b in [("v1", "v2"), ("v2", "v3"), ("v3", "v4"), ("v4", "v5")]:
    down(a, b, "Yes")
down("v5", "build", "Yes")
down("build", "save")
down("save", "notify")
down("notify", "total")
down("total", "disc")

# instock No -> blocked, blocked back up to select
x1, y1 = left("instock")
x2, y2 = right("blocked")
arrow([(x1, y1), (x2, y2)], "No", ((x1 + x2) / 2, y1 - 8))
bx, by = top("blocked")
sx, sy = left("select")
arrow([(bx, by), (bx, sy), (sx - 22, sy)])

# more Yes -> back to select (loop on the left of main column, inside)
mx, my = left("more")
loop_x = CX - 230
arrow([(mx, my), (loop_x, my), (loop_x, nodes["select"][2] + 40), (CX - 120, nodes["select"][2] + 40),
       (CX - 120, nodes["select"][2] + 28)], "Yes", (mx - 30, my - 8))

# validation No -> errors
ex, ey = left("errors")
for v in ["v1", "v2", "v3", "v4", "v5"]:
    rx, ry = right(v)
    jx = ERR_X - 200
    arrow([(rx, ry), (jx, ry), (jx, ey), (ex, ey)] if abs(ry - ey) > 2 else [(rx, ry), (ex, ey)],
          "No", (rx + 22, ry - 8))
# errors -> back to cart (customer fixes the problems)
etx, ety = top("errors")
ctx, cty = right("place")
arrow([(etx, ety), (etx, nodes["date"][2]), (right("date")[0] + 22, nodes["date"][2])])
parts.append(f'<text x="{etx + 8}" y="{(ety + nodes["date"][2]) / 2}" font-family="{FONT}" font-size="13" '
             f'fill="#5d6b5f">customer fixes cart</text>')

# discount decision
dx, dy = left("disc")
ax, ay = top("apply")
arrow([(dx, dy), (ax, dy), (ax, ay)], "Yes", (dx - 30, dy - 8))
rx, ry = right("disc")
nx, ny = top("nodisc")
arrow([(rx, ry), (nx, ry), (nx, ny)], "No", (rx + 30, ry - 8))
fx, fy = top("fee")
for n in ["apply", "nodisc"]:
    bx, by = bottom(n)
    arrow([(bx, by), (bx, fy - 22), (fx + (-60 if n == "apply" else 60), fy - 22), (fx + (-60 if n == "apply" else 60), fy)])
down("fee", "tax")
down("tax", "final")
down("final", "invoice")
down("invoice", "end")

# legend
lg_y = 70
legend = [("term", "Start / End"), ("proc", "Process"), ("io", "Input / Output"), ("dec", "Decision"),
          ("doc", "Document (output)"), ("error", "Error / rejection")]
parts.append(f'<text x="{ERR_X - 120}" y="{lg_y - 30}" font-family="{FONT}" font-size="15" font-weight="bold">Symbols</text>')
for i, (kind, label) in enumerate(legend):
    yy = lg_y + i * 46
    add(f"lg{i}", kind, ERR_X - 80, yy, [""], w=70, h=30)
    parts.append(f'<text x="{ERR_X - 30}" y="{yy + 5}" font-family="{FONT}" font-size="14">{label}</text>')

H = int(y + 30)
svg = (f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">'
       '<defs><marker id="arrow" markerWidth="10" markerHeight="10" refX="9" refY="5" orient="auto">'
       '<path d="M0,0 L10,5 L0,10 z" fill="#1b4d2b"/></marker></defs>'
       f'<rect width="{W}" height="{H}" fill="white"/>'
       f'<text x="{W/2}" y="22" font-family="{FONT}" font-size="18" font-weight="bold" text-anchor="middle">'
       'FreshMart - main algorithm: place order, validate, calculate bill, generate invoice</text>'
       + "\n".join(parts) + "</svg>")
here = Path(__file__).parent
(here / "flowchart.svg").write_text(svg, encoding="utf-8")
(here / "flowchart.html").write_text(
    f'<html><body style="margin:0">{svg}</body></html>', encoding="utf-8")
split = (bottom("save")[1] + top("notify")[1]) / 2
(here / "flowchart_split.txt").write_text(str(split))
print(W, H)
