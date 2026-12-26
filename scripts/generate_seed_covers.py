"""生成项目自带的初始封面图（离线、可重复）。

运行：python scripts/generate_seed_covers.py
输出：src/main/resources/seed-covers/seed_01.jpg ... seed_18.jpg
"""
from __future__ import annotations

import math
import random
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
OUT_DIR = ROOT / "src" / "main" / "resources" / "seed-covers"
W, H = 600, 800

FONT_SERIF = r"C:\Windows\Fonts\STZHONGS.TTF"
FONT_SONG = r"C:\Windows\Fonts\simsun.ttc"
FONT_SANS = r"C:\Windows\Fonts\msyh.ttc"
FONT_SANS_BOLD = r"C:\Windows\Fonts\msyhbd.ttc"
FONT_HEI = r"C:\Windows\Fonts\simhei.ttf"


def hx(value: str) -> tuple[int, int, int]:
    value = value.lstrip("#")
    return tuple(int(value[i:i + 2], 16) for i in (0, 2, 4))


def lerp(a: tuple[int, int, int], b: tuple[int, int, int], t: float) -> tuple[int, int, int]:
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))


def gradient(top: str, bottom: str) -> Image.Image:
    a, b = hx(top), hx(bottom)
    img = Image.new("RGB", (W, H), a)
    d = ImageDraw.Draw(img)
    for y in range(H):
        d.line([(0, y), (W, y)], fill=lerp(a, b, y / (H - 1)))
    return img


def overlay(img: Image.Image) -> Image.Image:
    return Image.new("RGBA", img.size, (0, 0, 0, 0))


def composited(img: Image.Image, layer: Image.Image) -> Image.Image:
    return Image.alpha_composite(img.convert("RGBA"), layer).convert("RGB")


def font(path: str, size: int) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(path, size)


def fit_font(draw: ImageDraw.ImageDraw, lines: list[str], path: str, max_w: int, max_h: int,
             start: int, minimum: int = 38, gap_ratio: float = 0.08) -> tuple[ImageFont.FreeTypeFont, int]:
    """从大到小找到能放进文本框的字体，返回字体及行间距。"""
    size = start
    while size >= minimum:
        f = font(path, size)
        widest = max(draw.textlength(line, font=f) for line in lines)
        ascent, descent = f.getmetrics()
        gap = round(size * gap_ratio)
        total = len(lines) * (ascent + descent) + (len(lines) - 1) * gap
        if widest <= max_w and total <= max_h:
            return f, gap
        size -= 2
    return font(path, minimum), round(minimum * gap_ratio)


def title_block(img: Image.Image, lines: list[str], x: int, y: int, max_w: int, max_h: int,
                color: str, path: str, start: int, minimum: int = 38, gap_ratio: float = 0.08,
                align: str = "left") -> None:
    d = ImageDraw.Draw(img)
    f, gap = fit_font(d, lines, path, max_w, max_h, start, minimum, gap_ratio)
    ascent, descent = f.getmetrics()
    cy = y
    for line in lines:
        width = d.textlength(line, font=f)
        if align == "center":
            tx = x + (max_w - width) / 2
        elif align == "right":
            tx = x + max_w - width
        else:
            tx = x
        d.text((tx, cy), line, font=f, fill=color)
        cy += ascent + descent + gap


def spaced_label(draw: ImageDraw.ImageDraw, x: int, y: int, text: str, fill: str,
                 size: int = 17, spacing: int = 3, path: str = FONT_SANS_BOLD) -> None:
    f = font(path, size)
    cx = x
    for ch in text:
        draw.text((cx, y), ch, font=f, fill=fill)
        cx += draw.textlength(ch, font=f) + spacing


def rule(draw: ImageDraw.ImageDraw, x1: int, y: int, x2: int, color: str, width: int = 2) -> None:
    draw.line([(x1, y), (x2, y)], fill=color, width=width)


def footer(img: Image.Image, author: str, color: str, y: int = 720, size: int = 22,
           rule_color: str | None = None, line_right: int = 552) -> None:
    d = ImageDraw.Draw(img)
    rule(d, 48, y - 24, line_right, rule_color or color, 2)
    f = font(FONT_SANS, size)
    # 作者名过长时自动缩小
    while d.textlength(author, font=f) > 504 and size > 15:
        size -= 1
        f = font(FONT_SANS, size)
    d.text((48, y), author, font=f, fill=color)


def grain(img: Image.Image, strength: float = 0.035) -> Image.Image:
    """叠加轻微纸感颗粒，避免纯色渐变显得过于数码。"""
    rng = random.Random(20261226)
    d = ImageDraw.Draw(img, "RGBA")
    for _ in range(3200):
        x, y = rng.randrange(W), rng.randrange(H)
        if rng.random() < 0.55:
            d.point((x, y), fill=(255, 255, 255, int(255 * strength)))
        else:
            d.point((x, y), fill=(0, 0, 0, int(255 * strength)))
    return img


def save(img: Image.Image, n: int) -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    img = grain(img)
    img.save(OUT_DIR / f"seed_{n:02d}.jpg", "JPEG", quality=91, optimize=True, progressive=True)


def draw_cover_01() -> None:
    img = gradient("#1D1B18", "#3A1E18")
    lay = overlay(img)
    ld = ImageDraw.Draw(lay)
    ld.ellipse((283, 96, 735, 548), fill=(208, 113, 59, 255))
    ld.ellipse((318, 131, 700, 513), fill=(222, 139, 77, 255))
    img = composited(img, lay)
    d = ImageDraw.Draw(img)
    spaced_label(d, 48, 42, "文学 · FICTION", "#EBD9BC")
    title_block(img, ["活着"], 50, 296, 500, 240, "#F6E8CC", FONT_SERIF, 196, 120, 0)
    d.rectangle((50, 566, 122, 572), fill="#D9824B")
    d.text((50, 590), "人是为了活着本身而活着", font=font(FONT_SONG, 22), fill="#D9BFA3")
    footer(img, "余华  著", "#F1DFC4", 715, 25, "#8D5C48", 552)
    save(img, 1)


def draw_cover_02() -> None:
    img = gradient("#0D1C2A", "#1A3B50")
    lay = overlay(img)
    ld = ImageDraw.Draw(lay)
    # 右侧代码行装饰
    for i, width in enumerate([128, 88, 156, 112, 70, 142, 96, 120]):
        y = 120 + i * 28
        color = (233, 180, 76, 105) if i % 3 == 0 else (237, 232, 216, 42)
        ld.rounded_rectangle((392, y, 392 + width, y + 9), radius=4, fill=color)
    ld.ellipse((438, 570, 590, 722), outline=(233, 180, 76, 85), width=2)
    img = composited(img, lay)
    d = ImageDraw.Draw(img)
    spaced_label(d, 48, 42, "计算机 · COMPUTER SCIENCE", "#D7C7A4")
    title_block(img, ["Java", "核心技术", "卷 I"], 48, 190, 520, 370, "#F8E9C7", FONT_SANS_BOLD, 130, 44, 0.02)
    d.rectangle((48, 570, 128, 576), fill="#E9B44C")
    d.text((48, 594), "原书第 12 版", font=font(FONT_SANS, 22), fill="#E9B44C")
    footer(img, "Cay S. Horstmann  著", "#EDE6D6", 717, 21, "#6D7F88", 552)
    save(img, 2)


def draw_cover_03() -> None:
    img = gradient("#F3EDDF", "#E8DCC4")
    d = ImageDraw.Draw(img)
    d.rectangle((392, 0, 600, 800), fill="#173F32")
    d.rectangle((0, 0, 14, 800), fill="#C9593C")
    # 绿色面板上的大型积分符号和同心曲线
    d.text((432, 150), "∫", font=font(FONT_SERIF, 290), fill="#F1E5CA")
    for r in range(40, 170, 26):
        d.arc((505 - r, 610 - r, 505 + r, 610 + r), 180, 360, fill="#3A6B58", width=2)
    spaced_label(d, 50, 42, "教材 · TEXTBOOK", "#173F32")
    d.rounded_rectangle((48, 96, 200, 132), radius=17, fill="#173F32")
    d.text((64, 101), "同济 · 第七版", font=font(FONT_SANS_BOLD, 17), fill="#F3EDDF")
    title_block(img, ["高等", "数学", "上册"], 46, 244, 320, 330, "#173F32", FONT_SANS_BOLD, 102, 56, 0.04)
    d.text((48, 622), "高等数学（第七版）上册", font=font(FONT_SANS, 20), fill="#486356")
    footer(img, "同济大学数学系  编", "#173F32", 717, 22, "#9EB6A6", 350)
    save(img, 3)


def draw_cover_04() -> None:
    img = gradient("#0C3531", "#145246")
    lay = overlay(img)
    ld = ImageDraw.Draw(lay)
    cx, cy = 438, 238
    for r in (130, 96, 62):
        ld.ellipse((cx - r, cy - r, cx + r, cy + r), outline=(232, 176, 74, 200), width=3)
    ld.ellipse((cx - 24, cy - 24, cx + 24, cy + 24), fill=(232, 176, 74, 255))
    for angle in range(0, 360, 30):
        rad = math.radians(angle)
        x1, y1 = cx + math.cos(rad) * 140, cy + math.sin(rad) * 140
        x2, y2 = cx + math.cos(rad) * 160, cy + math.sin(rad) * 160
        ld.line([(x1, y1), (x2, y2)], fill=(232, 176, 74, 120), width=2)
    img = composited(img, lay)
    d = ImageDraw.Draw(img)
    spaced_label(d, 48, 42, "文学 · FICTION", "#DCCBA5")
    title_block(img, ["百年", "孤独"], 48, 300, 410, 290, "#F3E6C9", FONT_SERIF, 158, 100, 0.0)
    d.rectangle((48, 610, 120, 616), fill="#E8B04A")
    footer(img, "加西亚·马尔克斯  著", "#EADABB", 717, 23, "#648B7D", 552)
    save(img, 4)


def draw_cover_05() -> None:
    img = gradient("#242424", "#0D0D0E")
    lay = overlay(img)
    ld = ImageDraw.Draw(lay)
    # 让分治/树结构成为视觉主角
    nodes = [(448, 118), (340, 236), (510, 250), (280, 370), (395, 388), (470, 404), (558, 392)]
    edges = [(0, 1), (0, 2), (1, 3), (1, 4), (2, 5), (2, 6)]
    for a, b in edges:
        ld.line([nodes[a], nodes[b]], fill=(228, 100, 55, 140), width=3)
    for i, (x, y) in enumerate(nodes):
        r = 17 if i == 0 else 12
        ld.ellipse((x - r, y - r, x + r, y + r), fill=(228, 100, 55, 255) if i == 0 else (242, 230, 208, 255))
    # 大号 0/1 背景
    ld.text((430, 530), "01", font=font(FONT_HEI, 150), fill=(255, 255, 255, 14))
    img = composited(img, lay)
    d = ImageDraw.Draw(img)
    spaced_label(d, 48, 42, "计算机 · COMPUTER SCIENCE", "#D3C6AD")
    title_block(img, ["算法", "导论"], 46, 300, 430, 280, "#F5E8CC", FONT_SANS_BOLD, 144, 88, 0.02)
    d.rectangle((48, 612, 120, 618), fill="#E4572E")
    d.text((48, 632), "原书第 3 版", font=font(FONT_SANS, 21), fill="#E4572E")
    footer(img, "Thomas H. Cormen 等著", "#ECE1CD", 717, 21, "#5A5048", 552)
    save(img, 5)


def draw_cover_06() -> None:
    img = gradient("#F5EAD4", "#EDE0C6")
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, 600, 255), fill="#D95732")
    d.rectangle((0, 255, 600, 266), fill="#F2B84B")
    spaced_label(d, 48, 42, "教辅 · EXAM", "#FFF0D5")
    d.text((42, 76), "CET-4", font=font(FONT_HEI, 148), fill="#FFF0D5")
    # 小标签
    d.rounded_rectangle((48, 286, 258, 328), radius=21, fill="#173F32")
    d.text((68, 293), "真题 · 解析 · 笔记", font=font(FONT_SANS_BOLD, 18), fill="#F8E9C9")
    title_block(img, ["大学英语", "四级真题"], 46, 366, 510, 220, "#252E2C", FONT_SANS_BOLD, 106, 62, 0.04)
    d.text((48, 607), "历年真题汇编  /  听力原文  /  写作范文", font=font(FONT_SANS, 20), fill="#63584B")
    # 右下角大圆
    l = overlay(img)
    ld = ImageDraw.Draw(l)
    ld.ellipse((410, 560, 680, 830), fill=(217, 87, 50, 215))
    ld.ellipse((466, 616, 624, 774), outline=(255, 240, 213, 190), width=3)
    img = composited(img, l)
    footer(img, "大学英语四级考试研究中心  编", "#252E2C", 717, 21, "#BBAE96", 350)
    save(img, 6)


def draw_cover_07() -> None:
    img = gradient("#ECCB88", "#D8AF62")
    lay = overlay(img)
    ld = ImageDraw.Draw(lay)
    ld.ellipse((260, 74, 640, 454), fill=(248, 223, 164, 200))
    ld.ellipse((320, 130, 598, 408), fill=(180, 74, 50, 220))
    # 大地层叠
    ld.ellipse((-180, 470, 470, 920), fill=(94, 62, 38, 235))
    ld.ellipse((140, 545, 820, 1020), fill=(134, 88, 46, 230))
    ld.rectangle((0, 690, 600, 800), fill=(134, 88, 46, 230))
    img = composited(img, lay)
    d = ImageDraw.Draw(img)
    spaced_label(d, 48, 42, "文学 · FICTION", "#3A2A1B")
    title_block(img, ["平凡的", "世界"], 48, 250, 470, 250, "#2D2218", FONT_SANS_BOLD, 132, 84, 0.03)
    d.text((50, 535), "茅盾文学奖获奖作品 · 全三册", font=font(FONT_SANS, 22), fill="#3A2A1B")
    d.rectangle((50, 590, 122, 596), fill="#B44A32")
    footer(img, "路遥  著", "#2D2218", 717, 26, "#F0D9A7", 552)
    save(img, 7)


def draw_cover_08() -> None:
    img = gradient("#103C6B", "#0B2B50")
    lay = overlay(img)
    ld = ImageDraw.Draw(lay)
    # 数据库圆柱
    cx, top, rx, ry, hgt = 472, 150, 96, 30, 200
    ld.ellipse((cx - rx, top - ry, cx + rx, top + ry), fill=(242, 145, 61, 230))
    ld.rectangle((cx - rx, top, cx + rx, top + hgt), fill=(242, 145, 61, 230))
    ld.ellipse((cx - rx, top + hgt - ry, cx + rx, top + hgt + ry), fill=(242, 145, 61, 255))
    for i in range(1, 4):
        y = top + i * (hgt // 4)
        ld.arc((cx - rx, y - ry, cx + rx, y + ry), 0, 180, fill=(16, 60, 107, 170), width=3)
    ld.ellipse((cx - rx, top - ry, cx + rx, top + ry), outline=(255, 225, 184, 130), width=2)
    img = composited(img, lay)
    d = ImageDraw.Draw(img)
    spaced_label(d, 48, 42, "计算机 · DATABASE", "#D7C7A4")
    title_block(img, ["MySQL", "必知必会"], 46, 274, 500, 270, "#F7EAD0", FONT_SANS_BOLD, 124, 64, 0.04)
    d.rectangle((48, 592, 120, 598), fill="#F2913D")
    d.text((48, 615), "第 4 版 · 从入门到熟练", font=font(FONT_SANS, 22), fill="#F2913D")
    footer(img, "Ben Forta  著", "#E6E1D4", 717, 23, "#5C7C99", 552)
    save(img, 8)


def draw_cover_09() -> None:
    img = gradient("#EDF2EE", "#D8E5E1")
    d = ImageDraw.Draw(img)
    d.rectangle((420, 0, 600, 800), fill="#174952")
    d.rectangle((0, 0, 13, 800), fill="#E3684A")
    spaced_label(d, 50, 42, "教材 · TEXTBOOK", "#174952")
    d.rounded_rectangle((48, 96, 176, 132), radius=18, fill="#E3684A")
    d.text((65, 101), "第六版", font=font(FONT_SANS_BOLD, 18), fill="#FFF7EA")
    # 右侧矩阵竖线
    for x in (464, 558):
        d.line([(x, 170), (x, 392)], fill="#E4D7B8", width=4)
    d.line([(464, 170), (486, 170)], fill="#E4D7B8", width=4)
    d.line([(464, 392), (486, 392)], fill="#E4D7B8", width=4)
    d.line([(558, 170), (536, 170)], fill="#E4D7B8", width=4)
    d.line([(558, 392), (536, 392)], fill="#E4D7B8", width=4)
    for row, y in enumerate((188, 236, 284, 332, 372)):
        for col, x in enumerate((476, 494, 512, 530, 546)):
            if row == 4 and col >= 3:
                continue
            if (row + col) % 4 == 0:
                mark = "×"
            else:
                mark = str((row * 2 + col + 1) % 5)
            d.text((x, y), mark, font=font(FONT_SANS, 17), fill="#F4E8C9")
    # 右下空间的小点阵
    for i in range(5):
        for j in range(5):
            if i + j < 6:
                d.ellipse((446 + i * 26, 562 + j * 26, 454 + i * 26, 570 + j * 26), fill="#E3684A")
    title_block(img, ["线性", "代数"], 44, 270, 350, 270, "#174952", FONT_SANS_BOLD, 124, 80, 0.02)
    d.text((48, 594), "同济大学  数学系  编", font=font(FONT_SANS, 22), fill="#3F656B")
    footer(img, "线性代数（第六版）", "#174952", 717, 22, "#9FB9B5", 355)
    save(img, 9)


def draw_cover_10() -> None:
    img = gradient("#7E302B", "#4B1D1B")
    lay = overlay(img)
    ld = ImageDraw.Draw(lay)
    ld.ellipse((330, 70, 690, 430), fill=(242, 198, 109, 240))
    ld.ellipse((380, 120, 640, 380), outline=(126, 48, 43, 170), width=4)
    ld.ellipse((430, 170, 590, 330), fill=(126, 48, 43, 170))
    for i in range(3):
        ld.rectangle((0, 608 + i * 30, 600, 612 + i * 30), fill=(242, 198, 109, 65 - i * 16))
    img = composited(img, lay)
    d = ImageDraw.Draw(img)
    spaced_label(d, 48, 42, "教辅 · EXAM", "#F0D9AA")
    title_block(img, ["考研英语", "真题超精读"], 46, 318, 500, 250, "#FBEFD6", FONT_SANS_BOLD, 116, 70, 0.03)
    d.rectangle((48, 618, 120, 624), fill="#F2C66D")
    d.text((48, 638), "历年真题 · 逐题精解 · 长难句分析", font=font(FONT_SANS, 20), fill="#F2C66D")
    footer(img, "考研英语命题研究中心  编", "#F3DFBD", 717, 22, "#AA7862", 552)
    save(img, 10)


def draw_cover_11() -> None:
    img = gradient("#1B2339", "#0E1321")
    lay = overlay(img)
    ld = ImageDraw.Draw(lay)
    # 芯片
    x, y, s = 394, 136, 128
    ld.rounded_rectangle((x, y, x + s, y + s), radius=10, fill=(232, 184, 75, 230))
    ld.rectangle((x + 28, y + 28, x + s - 28, y + s - 28), fill=(15, 21, 39, 255))
    ld.rectangle((x + 50, y + 50, x + s - 50, y + s - 50), fill=(232, 184, 75, 210))
    for i in range(5):
        off = 20 + i * 22
        ld.line([(x + off, y - 18), (x + off, y)], fill=(232, 184, 75, 180), width=4)
        ld.line([(x + off, y + s), (x + off, y + s + 18)], fill=(232, 184, 75, 180), width=4)
        ld.line([(x - 18, y + off), (x, y + off)], fill=(232, 184, 75, 180), width=4)
        ld.line([(x + s, y + off), (x + s + 18, y + off)], fill=(232, 184, 75, 180), width=4)
    for i in range(3):
        ld.ellipse((48 + i * 18, 635, 56 + i * 18, 643), fill=(232, 184, 75, 230))
    img = composited(img, lay)
    d = ImageDraw.Draw(img)
    spaced_label(d, 48, 42, "计算机 · COMPUTER SCIENCE", "#D8C7A1")
    d.rounded_rectangle((48, 98, 202, 134), radius=18, fill="#2A3859")
    d.text((65, 103), "原书第 3 版", font=font(FONT_SANS_BOLD, 18), fill="#F0DDAE")
    title_block(img, ["深入理解", "计算机系统"], 44, 272, 512, 280, "#F4E7CA", FONT_SANS_BOLD, 116, 70, 0.04)
    d.text((50, 586), "A Programmer's Perspective", font=font(FONT_SONG, 23), fill="#E8B84B")
    footer(img, "Bryant  ·  O'Hallaron  著", "#E7DFCC", 717, 22, "#68738B", 552)
    save(img, 11)


def draw_cover_12() -> None:
    img = gradient("#EFE5CF", "#DCCEB1")
    d = ImageDraw.Draw(img)
    # 围城：层层城砖
    for i in range(5):
        off = i * 13
        d.rectangle((360 + off, 84 + off, 552 - off, 270 - off), outline="#748066", width=3)
    d.rectangle((404, 142, 508, 206), fill="#8C3D2E")
    d.text((425, 155), "城", font=font(FONT_SERIF, 38), fill="#F1E3C9")
    d.rectangle((0, 0, 13, 800), fill="#2D3427")
    spaced_label(d, 50, 42, "文学 · FICTION", "#3D4535")
    d.text((50, 88), "现代文学经典", font=font(FONT_SONG, 21), fill="#7C7059")
    title_block(img, ["围城"], 58, 300, 450, 230, "#2D3427", FONT_SERIF, 182, 120, 0)
    d.rectangle((350, 344, 436, 536), fill="#8C3D2E")
    for idx, ch in enumerate("钱钟书"):
        d.text((371, 360 + idx * 51), ch, font=font(FONT_SERIF, 36), fill="#F3E3C8")
    d.rectangle((58, 610, 130, 616), fill="#8C3D2E")
    d.text((58, 630), "城外的人想冲进去，城里的人想逃出来。", font=font(FONT_SONG, 20), fill="#625844")
    footer(img, "钱钟书  著", "#2D3427", 717, 25, "#A79C85", 552)
    save(img, 12)


def draw_cover_13() -> None:
    img = gradient("#212A4D", "#121831")
    lay = overlay(img)
    ld = ImageDraw.Draw(lay)
    cx, cy = 442, 220
    for r, angle in ((122, 24), (162, -22), (82, 58)):
        layer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
        ld2 = ImageDraw.Draw(layer)
        ld2.ellipse((cx - r, cy - r * 0.42, cx + r, cy + r * 0.42), outline=(241, 178, 75, 210), width=3)
        layer = layer.rotate(angle, resample=Image.Resampling.BICUBIC, center=(cx, cy))
        img = composited(img, Image.alpha_composite(lay, layer))
    l2 = overlay(img)
    d2 = ImageDraw.Draw(l2)
    d2.ellipse((cx - 28, cy - 28, cx + 28, cy + 28), fill=(241, 178, 75, 255))
    d2.ellipse((cx - 8, cy - 8, cx + 8, cy + 8), fill=(249, 234, 204, 255))
    for i in range(9):
        x = 50 + i * 22
        d2.line([(x, 585), (x + 10, 612)], fill=(107, 131, 185, 130), width=2)
    img = composited(img, l2)
    d = ImageDraw.Draw(img)
    spaced_label(d, 48, 42, "教材 · TEXTBOOK", "#EDD6A4")
    d.rounded_rectangle((48, 98, 210, 134), radius=18, fill="#F1B24B")
    d.text((66, 103), "大学物理实验", font=font(FONT_SANS_BOLD, 17), fill="#1B2342")
    title_block(img, ["大学物理", "实验教程"], 44, 286, 510, 244, "#F4E8CA", FONT_SANS_BOLD, 110, 68, 0.04)
    d.rectangle((48, 602, 120, 608), fill="#F1B24B")
    d.text((48, 622), "实验原理 · 数据处理 · 误差分析", font=font(FONT_SANS, 20), fill="#B8C2E0")
    footer(img, "大学物理实验中心  编", "#EEE4CE", 717, 22, "#556486", 552)
    save(img, 13)


def draw_cover_14() -> None:
    img = gradient("#F5F1E7", "#E7E0D1")
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, 34, 800), fill="#1E2A25")
    for i in range(11):
        d.text((5, 148 + i * 30), f"{i * 2 + 1:02d}", font=font(FONT_SANS, 12), fill="#829285")
    d.rectangle((0, 0, 600, 12), fill="#D8623F")
    spaced_label(d, 60, 42, "计算机 · SOFTWARE", "#2A4439")
    # 代码花括号
    d.text((300, 92), "{", font=font(FONT_SANS_BOLD, 190), fill="#C8D3C3")
    d.text((390, 92), "}", font=font(FONT_SANS_BOLD, 190), fill="#C8D3C3")
    title_block(img, ["代码", "整洁之道"], 58, 300, 490, 248, "#1E2A25", FONT_SANS_BOLD, 118, 72, 0.03)
    d.rectangle((58, 600, 130, 606), fill="#D8623F")
    d.text((58, 622), "A Handbook of Agile Software Craftsmanship", font=font(FONT_SANS, 18), fill="#596C5E")
    footer(img, "Robert C. Martin  著", "#1E2A25", 717, 23, "#B2B9AC", 552)
    save(img, 14)


def draw_cover_15() -> None:
    img = gradient("#152442", "#0A1328")
    lay = overlay(img)
    ld = ImageDraw.Draw(lay)
    # 月牙
    ld.ellipse((340, 88, 596, 344), fill=(242, 193, 78, 255))
    ld.ellipse((380, 70, 636, 326), fill=(18, 32, 60, 255))
    # 六便士
    ld.ellipse((506, 552, 552, 598), fill=(242, 193, 78, 235))
    ld.ellipse((518, 564, 540, 586), outline=(18, 32, 60, 225), width=3)
    for i, (x, y, r) in enumerate(((72, 92, 2), (116, 146, 1.6), (270, 64, 1.4), (508, 380, 2), (95, 500, 1.4), (190, 172, 1.5), (560, 120, 1.4))):
        ld.ellipse((x - r, y - r, x + r, y + r), fill=(247, 231, 191, 180))
    # 一条很轻的底部地平线
    ld.line([(0, 664), (600, 664)], fill=(84, 107, 139, 80), width=1)
    img = composited(img, lay)
    d = ImageDraw.Draw(img)
    spaced_label(d, 48, 42, "文学 · FICTION", "#E6D4AD")
    title_block(img, ["月亮与", "六便士"], 46, 350, 480, 248, "#F5E8CB", FONT_SERIF, 132, 82, 0.01)
    d.text((48, 606), "在满地六便士的街上，他抬头看见了月亮。", font=font(FONT_SONG, 19), fill="#BFC8D9")
    footer(img, "W. Somerset Maugham  著", "#E6D9BF", 717, 21, "#526382", 552)
    save(img, 15)


def draw_cover_16() -> None:
    img = gradient("#0D4A50", "#062E33")
    lay = overlay(img)
    ld = ImageDraw.Draw(lay)
    nodes = [(452, 122), (346, 196), (540, 206), (398, 310), (512, 330), (300, 350), (548, 398)]
    edges = [(0, 1), (0, 2), (1, 3), (2, 4), (3, 4), (1, 5), (4, 6), (2, 6)]
    for a, b in edges:
        ld.line([nodes[a], nodes[b]], fill=(240, 180, 76, 140), width=2)
    for i, (x, y) in enumerate(nodes):
        r = 17 if i in (0, 1, 2) else 12
        ld.ellipse((x - r, y - r, x + r, y + r), fill=(240, 180, 76, 235))
        ld.ellipse((x - r + 6, y - r + 6, x + r - 6, y + r - 6), fill=(13, 74, 80, 255))
    # 数据波纹
    for i in range(8):
        w = 40 + i * 22
        ld.arc((80, 500, 80 + w, 500 + w), 300, 360, fill=(106, 179, 177, 55), width=2)
    img = composited(img, lay)
    d = ImageDraw.Draw(img)
    spaced_label(d, 48, 42, "教材 · TEXTBOOK", "#E4D7B8")
    d.rounded_rectangle((48, 98, 176, 134), radius=18, fill="#F0B44C")
    d.text((65, 103), "第 8 版", font=font(FONT_SANS_BOLD, 18), fill="#07363B")
    title_block(img, ["计算机", "网络"], 44, 330, 500, 250, "#F3E7CA", FONT_SANS_BOLD, 136, 84, 0.02)
    d.rectangle((48, 612, 120, 618), fill="#F0B44C")
    d.text((48, 629), "计算机网络（第 8 版）", font=font(FONT_SANS, 21), fill="#DDD5BD")
    footer(img, "谢希仁  编著", "#E8DFC8", 717, 23, "#5C8D8C", 552)
    save(img, 16)


def draw_cover_17() -> None:
    img = gradient("#202124", "#2C2D31")
    lay = overlay(img)
    ld = ImageDraw.Draw(lay)
    accent = (242, 107, 78, 230)
    # 取景框四角
    corners = [(350, 96, 1, 1), (552, 96, -1, 1), (350, 380, 1, -1), (552, 380, -1, -1)]
    for x, y, sx, sy in corners:
        ld.line([(x, y), (x + sx * 48, y)], fill=accent, width=5)
        ld.line([(x, y), (x, y + sy * 48)], fill=accent, width=5)
    # 镜头与光圈
    cx, cy = 452, 238
    for r in (84, 64, 42):
        ld.ellipse((cx - r, cy - r, cx + r, cy + r), outline=(242, 107, 78, 180), width=3)
    for angle in range(0, 360, 60):
        rad = math.radians(angle)
        ld.line([(cx + math.cos(rad) * 28, cy + math.sin(rad) * 28),
                 (cx + math.cos(rad) * 64, cy + math.sin(rad) * 64)], fill=(242, 107, 78, 190), width=3)
    # 构图三分线
    for x in (128, 232, 336):
        ld.line([(x, 485), (x, 625)], fill=(255, 255, 255, 24), width=1)
    for y in (520, 555):
        ld.line([(74, y), (498, y)], fill=(255, 255, 255, 24), width=1)
    for x in (128, 232, 336):
        for y in (520, 555):
            ld.ellipse((x - 4, y - 4, x + 4, y + 4), fill=(242, 107, 78, 220))
    img = composited(img, lay)
    d = ImageDraw.Draw(img)
    spaced_label(d, 48, 42, "其他 · PHOTOGRAPHY", "#DED5C3")
    title_block(img, ["摄影构图"], 48, 424, 500, 112, "#F5EFE3", FONT_SANS_BOLD, 96, 64, 0.01)
    d.text((50, 560), "从入门到精通", font=font(FONT_SANS, 27), fill="#F26B4E")
    footer(img, "视觉影像工作室  编著", "#EDE6D9", 717, 22, "#71737A", 552)
    save(img, 17)


def draw_cover_18() -> None:
    img = gradient("#DDD8C8", "#CBC5B2")
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, 600, 14), fill="#7C857C")
    d.rectangle((0, 0, 13, 800), fill="#7C857C")
    spaced_label(d, 50, 42, "其他 · 公考", "#4B514B")
    d.text((50, 90), "公务员考试  /  行政职业能力测验", font=font(FONT_SANS, 19), fill="#6F7065")
    title_block(img, ["行测", "真题"], 48, 262, 480, 270, "#29312E", FONT_SANS_BOLD, 142, 88, 0.03)
    # 老试卷的圆圈与题号
    for i in range(4):
        y = 590 + i * 0
        d.ellipse((50 + i * 46, 588, 78 + i * 46, 616), outline="#7C857C", width=2)
        d.text((58 + i * 46, 589), "ABCD"[i], font=font(FONT_SANS, 16), fill="#555C55")
    d.line([(268, 602), (552, 602)], fill="#90958A", width=2)
    d.line([(48, 648), (552, 648)], fill="#90958A", width=2)
    # 旧版印章
    stamp = Image.new("RGBA", (150, 78), (0, 0, 0, 0))
    sd = ImageDraw.Draw(stamp)
    sd.rounded_rectangle((2, 2, 147, 75), radius=8, outline=(165, 76, 55, 190), width=4)
    sd.text((30, 19), "旧 版", font=font(FONT_SERIF, 30), fill=(165, 76, 55, 190))
    stamp = stamp.rotate(-9, resample=Image.Resampling.BICUBIC, expand=False)
    img = img.convert("RGBA")
    img.alpha_composite(stamp, (402, 486))
    img = img.convert("RGB")
    footer(img, "公务员考试研究中心  编", "#29312E", 717, 21, "#8C9184", 552)
    save(img, 18)


DRAWERS = [
    draw_cover_01, draw_cover_02, draw_cover_03, draw_cover_04, draw_cover_05, draw_cover_06,
    draw_cover_07, draw_cover_08, draw_cover_09, draw_cover_10, draw_cover_11, draw_cover_12,
    draw_cover_13, draw_cover_14, draw_cover_15, draw_cover_16, draw_cover_17, draw_cover_18,
]


def contact_sheet() -> None:
    cols, thumb_w, thumb_h = 6, 240, 320
    rows = math.ceil(len(DRAWERS) / cols)
    sheet = Image.new("RGB", (cols * thumb_w, rows * thumb_h), "#e9e0cf")
    for i in range(len(DRAWERS)):
        img = Image.open(OUT_DIR / f"seed_{i + 1:02d}.jpg").resize((thumb_w, thumb_h), Image.Resampling.LANCZOS)
        sheet.paste(img, ((i % cols) * thumb_w, (i // cols) * thumb_h))
    preview = ROOT / ".tmp"
    preview.mkdir(exist_ok=True)
    sheet.save(preview / "seed-covers-preview.jpg", quality=88)


if __name__ == "__main__":
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    for fn in DRAWERS:
        fn()
    contact_sheet()
    print(f"generated {len(DRAWERS)} covers -> {OUT_DIR}")
