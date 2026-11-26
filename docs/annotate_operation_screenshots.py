from pathlib import Path

from PIL import Image, ImageDraw, ImageFont


ROOT = Path(__file__).resolve().parent / "images"
FONT_REGULAR = r"C:\Windows\Fonts\msyh.ttc"
FONT_BOLD = r"C:\Windows\Fonts\msyhbd.ttc"

BLUE = (29, 78, 216, 255)
BLUE_SOFT = (219, 234, 254, 145)
ORANGE = (194, 65, 12, 255)
ORANGE_SOFT = (255, 237, 213, 170)
WHITE = (255, 255, 255, 255)
SLATE = (30, 41, 59, 255)


ANNOTATIONS = {
    "操作-预约-1选择时间和房间": [
        ("1", "确认预约房间", (178, 258, 576, 341), BLUE, BLUE_SOFT),
        ("2", "点绿色空闲时段", (598, 308, 1077, 610), BLUE, BLUE_SOFT),
        ("3", "再点下一步", (931, 617, 1079, 665), ORANGE, ORANGE_SOFT),
    ],
    "操作-预约-2选择时段": [
        ("1", "已选开始时间", (112, 266, 525, 334), BLUE, BLUE_SOFT),
        ("2", "蓝色为已选时段", (779, 583, 894, 650), BLUE, BLUE_SOFT),
        ("3", "核对时长后继续", (853, 830, 980, 882), ORANGE, ORANGE_SOFT),
    ],
    "操作-预约-3填写信息并提交": [
        ("1", "选择主预约人", (253, 397, 883, 454), BLUE, BLUE_SOFT),
        ("2", "填写用途", (253, 589, 883, 682), BLUE, BLUE_SOFT),
        ("3", "最后提交预约", (915, 748, 1030, 801), ORANGE, ORANGE_SOFT),
    ],
    "操作-设备-1查看详情": [
        ("1", "核对设备编号和名称", (269, 198, 871, 337), BLUE, BLUE_SOFT),
        ("2", "查看位置和状态", (269, 552, 871, 826), BLUE, BLUE_SOFT),
    ],
    "操作-设备-2登记使用": [
        ("1", "选择设备和使用人", (183, 288, 954, 341), BLUE, BLUE_SOFT),
        ("2", "核对开始时间", (183, 369, 569, 422), BLUE, BLUE_SOFT),
        ("3", "填写用途", (183, 452, 954, 550), BLUE, BLUE_SOFT),
        ("4", "点登记使用", (842, 589, 955, 643), ORANGE, ORANGE_SOFT),
    ],
    "操作-耗材-1填写借用信息": [
        ("1", "先看可用数量", (266, 120, 875, 238), BLUE, BLUE_SOFT),
        ("2", "选择借用人", (267, 323, 450, 370), BLUE, BLUE_SOFT),
        ("3", "填写借用数量", (267, 400, 866, 453), BLUE, BLUE_SOFT),
        ("4", "点确认借用", (760, 620, 875, 674), ORANGE, ORANGE_SOFT),
    ],
    "操作-门禁-1查看配置和同步": [
        ("1", "核对房间和部门", (309, 209, 1120, 328), BLUE, BLUE_SOFT),
        ("2", "查看同步状态", (593, 278, 952, 318), ORANGE, ORANGE_SOFT),
        ("3", "查通行人员", (596, 164, 739, 195), ORANGE, ORANGE_SOFT),
    ],
    "操作-门禁-2查看通行依据": [
        ("1", "按来源查看人员", (130, 220, 410, 258), BLUE, BLUE_SOFT),
        ("2", "无人员时的提示", (473, 322, 767, 429), ORANGE, ORANGE_SOFT),
    ],
    "操作-统一认证-1登录入口": [
        ("1", "切换到统一认证登录", (390, 470, 745, 509), BLUE, BLUE_SOFT),
        ("2", "点击跳转统一认证", (428, 560, 706, 603), ORANGE, ORANGE_SOFT),
    ],
    "操作-统一认证-2统一认证登录界面": [
        ("1", "直接点学校信息门户登录", (363, 697, 770, 741), ORANGE, ORANGE_SOFT),
    ],
}


def font(size: int, bold: bool = False):
    return ImageFont.truetype(FONT_BOLD if bold else FONT_REGULAR, size)


def rounded(draw, box, fill, outline, radius=12, width=4):
    draw.rounded_rectangle(box, radius=radius, fill=fill, outline=outline, width=width)


def badge(draw, center, text, color):
    x, y = center
    r = 18
    draw.ellipse((x - r, y - r, x + r, y + r), fill=color, outline=WHITE, width=3)
    label = font(20, bold=True)
    bbox = draw.textbbox((0, 0), text, font=label)
    draw.text(
        (x - (bbox[2] - bbox[0]) / 2, y - (bbox[3] - bbox[1]) / 2 - 2),
        text,
        font=label,
        fill=WHITE,
    )


def annotate(name: str, items) -> None:
    source = ROOT / f"{name}.png"
    target = ROOT / f"{name}-标注.png"
    image = Image.open(source).convert("RGBA")
    overlay = Image.new("RGBA", image.size, (0, 0, 0, 0))
    draw = ImageDraw.Draw(overlay)
    footer_height = 65 + 40 * len(items)
    canvas = Image.new("RGB", (image.width, image.height + footer_height), WHITE)
    canvas.paste(image.convert("RGB"), (0, 0))
    overlay = Image.new("RGBA", image.size, (0, 0, 0, 0))
    draw = ImageDraw.Draw(overlay)

    for number, label, box, color, fill in items:
        rounded(draw, box, fill, color, radius=12, width=4)
        x1, y1, _, _ = box
        badge(draw, (x1 + 2, y1 + 2), number, color)

    result = Image.alpha_composite(image, overlay)
    canvas.paste(result.convert("RGB"), (0, 0))

    footer = ImageDraw.Draw(canvas)
    footer.line((0, image.height, canvas.width, image.height), fill=(203, 213, 225), width=2)
    footer.text(
        (34, image.height + 15),
        "操作提示（对应图中编号）",
        font=font(21, bold=True),
        fill=(15, 23, 42),
    )
    text_font = font(19)
    for index, (number, label, _, color, _) in enumerate(items):
        top = image.height + 49 + index * 40
        footer.ellipse((36, top + 2, 66, top + 32), fill=color)
        bbox = footer.textbbox((0, 0), number, font=font(18, bold=True))
        footer.text(
            (51 - (bbox[2] - bbox[0]) / 2, top + 8 - bbox[1]),
            number,
            font=font(18, bold=True),
            fill=WHITE,
        )
        footer.text((78, top + 2), label, font=text_font, fill=(30, 41, 59))

    canvas.save(target)
    print(f"{target.name}: {result.width}x{result.height}")


if __name__ == "__main__":
    for screenshot_name, screenshot_items in ANNOTATIONS.items():
        annotate(screenshot_name, screenshot_items)
