from html import escape
from pathlib import Path

from PIL import Image

from annotate_operation_screenshots import ANNOTATIONS, BLUE, BLUE_SOFT, ORANGE, ORANGE_SOFT, ROOT


def rgba(color):
    return f"rgba({color[0]}, {color[1]}, {color[2]}, {color[3] / 255:.3f})"


def render_item(index, name, items):
    source = ROOT / f"{name}.png"
    with Image.open(source) as image:
        width, height = image.size

    boxes = []
    rows = []
    for number, label, (x1, y1, x2, y2), color, fill in items:
        boxes.append(
            f'<div class="box" style="left:{x1 / width * 100:.4f}%;'
            f'top:{y1 / height * 100:.4f}%;'
            f'width:{(x2 - x1) / width * 100:.4f}%;'
            f'height:{(y2 - y1) / height * 100:.4f}%;'
            f'background:{rgba(fill)};border-color:{rgba(color)}">'
            f'<span class="badge" style="background:{rgba(color)}">{number}</span></div>'
        )
        rows.append(
            f'<div class="row"><span class="dot" style="background:{rgba(color)}">{number}</span>'
            f"<span>{escape(label)}</span></div>"
        )

    return f"""
    <section class="item" data-index="{index}">
      <div class="shot">
        <img src="{escape(name)}.png" alt="{escape(name)}">
        {''.join(boxes)}
      </div>
      <footer>
        <div class="heading">操作提示（对应图中编号）</div>
        {''.join(rows)}
      </footer>
    </section>
    """


def main():
    items = [
        render_item(index, name, annotations)
        for index, (name, annotations) in enumerate(ANNOTATIONS.items())
    ]
    html = f"""<!doctype html>
<html lang="zh-CN">
<head>
  <meta charset="utf-8">
  <title>操作截图标注</title>
  <style>
    * {{ box-sizing: border-box; }}
    html, body {{ margin: 0; padding: 0; background: #fff; }}
    body {{ font-family: "Microsoft YaHei", "微软雅黑", "SimHei", sans-serif; }}
    .item {{ display: none; width: 1135px; background: #fff; }}
    .shot {{ position: relative; width: 1135px; line-height: 0; }}
    .shot img {{ display: block; width: 1135px; height: auto; }}
    .box {{ position: absolute; border: 4px solid; border-radius: 12px; }}
    .badge {{ position: absolute; left: -22px; top: -22px; width: 36px; height: 36px;
              border: 3px solid #fff; border-radius: 50%; color: #fff;
              font: 700 20px/30px "Microsoft YaHei", "微软雅黑", sans-serif;
              text-align: center; }}
    footer {{ padding: 15px 34px 20px; border-top: 2px solid #cbd5e1; }}
    .heading {{ margin-bottom: 13px; color: #0f172a; font-size: 21px; font-weight: 700; }}
    .row {{ display: flex; align-items: center; min-height: 40px; color: #1e293b; font-size: 19px; }}
    .dot {{ display: inline-flex; flex: 0 0 30px; align-items: center; justify-content: center;
            width: 30px; height: 30px; margin-right: 12px; border-radius: 50%;
            color: #fff; font-size: 18px; font-weight: 700; }}
  </style>
</head>
<body>
  {''.join(items)}
  <script>
    const index = Number(new URLSearchParams(location.search).get('item') || 0);
    const section = document.querySelector(`.item[data-index="${{index}}"]`);
    if (section) section.style.display = 'block';
  </script>
</body>
</html>
"""
    target = ROOT / "annotate.html"
    target.write_text(html, encoding="utf-8")
    print(target)


if __name__ == "__main__":
    main()
