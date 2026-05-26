package app.qwertz.qwertz99;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * Encodes QWERTZ-99 strings into PNG images and decodes them back (steganography-style channel packing).
 */
public final class QWERTZ99Image {

    private static final Map<Character, Integer> SYMBOL_MAP = buildSymbolMap();
    private static final Map<Integer, Character> REVERSE_MAP = buildReverseMap();

    private QWERTZ99Image() {
    }

    public static void encodeToImage(String encodedText, Path outputPath) {
        encodeToImage(encodedText, outputPath, new Random());
    }

    public static void encodeToImage(String encodedText, Path outputPath, Random random) {
        List<Integer> numbers = new ArrayList<>(encodedText.length());
        for (int i = 0; i < encodedText.length(); i++) {
            char symbol = encodedText.charAt(i);
            Integer value = SYMBOL_MAP.get(symbol);
            if (value == null) {
                throw new QWERTZ99Exception("Unsupported symbol for image encoding: " + symbol);
            }
            numbers.add(value);
        }

        int side = (int) Math.ceil(Math.sqrt(numbers.size()));
        BufferedImage image = new BufferedImage(side, side, BufferedImage.TYPE_INT_ARGB);

        for (int index = 0; index < numbers.size(); index++) {
            int x = index % side;
            int y = index / side;
            int position = index % 4;
            int number = numbers.get(index);

            int mask1 = random.nextInt(256);
            int mask2 = random.nextInt(256);

            int[] channels = new int[4];
            channels[position] = (number + mask1) % 256;
            channels[(position + 1) % 4] = mask1;
            channels[(position + 2) % 4] = mask2;
            channels[(position + 3) % 4] = (number + mask2) % 256;

            int r = channels[0];
            int g = channels[1];
            int b = channels[2];
            int a = channels[3];
            image.setRGB(x, y, (a << 24) | (r << 16) | (g << 8) | b);
        }

        try {
            ImageIO.write(image, "png", outputPath.toFile());
        } catch (IOException exception) {
            throw new QWERTZ99Exception("Failed to write image: " + exception.getMessage());
        }
    }

    public static String decodeFromImage(Path imagePath) {
        BufferedImage image;
        try {
            image = ImageIO.read(imagePath.toFile());
        } catch (IOException exception) {
            throw new QWERTZ99Exception("Failed to read image: " + exception.getMessage());
        }
        if (image == null) {
            throw new QWERTZ99Exception("Unsupported or invalid image file");
        }

        int width = image.getWidth();
        int height = image.getHeight();
        List<Character> result = new ArrayList<>();

        for (int index = 0; index < width * height; index++) {
            int x = index % width;
            int y = index / width;
            int argb = image.getRGB(x, y);
            int a = (argb >> 24) & 0xff;
            int r = (argb >> 16) & 0xff;
            int g = (argb >> 8) & 0xff;
            int b = argb & 0xff;
            int[] channels = {r, g, b, a};

            int position = index % 4;
            int mainVal = channels[position];
            int mask1 = channels[(position + 1) % 4];
            int mask2 = channels[(position + 2) % 4];
            int lastVal = channels[(position + 3) % 4];

            int candidate1 = (mainVal - mask1) % 256;
            if (candidate1 < 0) {
                candidate1 += 256;
            }
            int candidate2 = (lastVal - mask2) % 256;
            if (candidate2 < 0) {
                candidate2 += 256;
            }

            if (candidate1 == candidate2 && candidate1 >= 0 && candidate1 <= 11) {
                Character symbol = REVERSE_MAP.get(candidate1);
                if (symbol != null) {
                    result.add(symbol);
                }
            }
        }

        int lastIndex = result.size() - 1;
        while (lastIndex >= 0 && result.get(lastIndex) == '0') {
            result.remove(lastIndex);
            lastIndex--;
        }

        StringBuilder decoded = new StringBuilder(result.size());
        for (char symbol : result) {
            decoded.append(symbol);
        }
        return decoded.toString();
    }

    private static Map<Character, Integer> buildSymbolMap() {
        Map<Character, Integer> map = new HashMap<>();
        map.put('-', 11);
        for (int digit = 0; digit <= 10; digit++) {
            map.put(String.valueOf(digit).charAt(0), digit);
        }
        return Map.copyOf(map);
    }

    private static Map<Integer, Character> buildReverseMap() {
        Map<Integer, Character> map = new HashMap<>();
        for (Map.Entry<Character, Integer> entry : SYMBOL_MAP.entrySet()) {
            map.put(entry.getValue(), entry.getKey());
        }
        return Map.copyOf(map);
    }
}
