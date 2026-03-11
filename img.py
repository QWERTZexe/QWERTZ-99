from PIL import Image
import math
import random

symbol_map = {'-': 11}
reverse_map = {v: k for k, v in symbol_map.items()}
for i in range(11):
    symbol_map[str(i)] = i
    reverse_map[i] = str(i)

def make_image(text: str, path="rotated_obf.png"):
    numbers = [symbol_map[c] for c in text]
    side = math.ceil(math.sqrt(len(numbers)))
    img = Image.new("RGBA", (side, side))
    pixels = img.load()

    for idx, num in enumerate(numbers):
        x = idx % side
        y = idx // side

        pos = idx % 4  # which channel holds the main num+mask1

        m1 = random.randint(0, 255)
        m2 = random.randint(0, 255)

        # Calculate channels based on pos:
        channels = [0]*4
        channels[pos] = (num + m1) % 256
        channels[(pos + 1) % 4] = m1
        channels[(pos + 2) % 4] = m2
        channels[(pos + 3) % 4] = (num + m2) % 256

        pixels[x, y] = tuple(channels)

    img.save(path)
    print(f"Image saved as {path}")

def decode_image(path="rotated_obf.png") -> str:
    img = Image.open(path)
    pixels = img.load()
    width, height = img.size
    result = []

    for idx in range(width * height):
        x = idx % width
        y = idx // width

        channels = pixels[x, y]
        pos = idx % 4

        main_val = channels[pos]
        m1 = channels[(pos + 1) % 4]
        m2 = channels[(pos + 2) % 4]
        last_val = channels[(pos + 3) % 4]

        num_candidate1 = (main_val - m1) % 256
        num_candidate2 = (last_val - m2) % 256

        if num_candidate1 == num_candidate2 and 0 <= num_candidate1 <= 11:
            result.append(reverse_map[num_candidate1])
        else:
            # Could be padding pixel or error
            pass
    i = len(result)-1
    while result[i] == "0":
        result.pop(i)
        i = i -1
    return ''.join(result)