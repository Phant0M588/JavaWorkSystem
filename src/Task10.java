import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Task10 {

    private static final Set<String> RESERVED_WORDS = Set.of(
            "class", "static", "void", "boolean", "double", "String",
            "final", "while", "true", "false", "System", "else", "if", "try",
            "catch", "out", "println", "new", "public", "private", "import", "package",
            "break", "throw", "in", "equals", "IOException", "Process", "ProcessBuilder",
            "start", "info", "destroy", "RuntimeException"
    );

    private static final Pattern CLASS_NAME_PATTERN =
            Pattern.compile("\\bclass\\s+([A-Za-z_$][A-Za-z0-9_$]*)");

    private static final Pattern IDENTIFIER_PATTERN =
            Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*");

    private static final Pattern COMMENT_PATTERN =
            Pattern.compile("//.*|/\\*(.|[\\r\\n])*?\\*/");

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);

        String inputPath = scanner.nextLine();
        File inputDir = new File(inputPath);
        if (!inputDir.isDirectory()) {
            System.out.println("Путь указан неверно");
            return;
        }

        String outputPath = scanner.nextLine();
        File outputDir = new File(outputPath);

        obfuscate(inputDir, outputDir);
    }

    private static void obfuscate(File file, File outputDir) throws IOException {
        String source = Files.readString(file.toPath());
        String withoutComments = removeComments(source);

        StringBuilder header = new StringBuilder();
        StringBuilder body = new StringBuilder();

        for (String line : withoutComments.split("\n", -1)) {
            String trimmed = line.trim();
            if (trimmed.startsWith("package ") || trimmed.startsWith("import ")) {
                header.append(trimmed).append("\n");
            } else {
                body.append(line).append("\n");
            }
        }

        String bodyCode = body.toString();
        String className = findClassName(bodyCode);
        if (className == null) {
            return;
        }

        Set<String> identifiers = collectIdentifiers(bodyCode, className);
        Map<String, String> renameMap = generateNames(identifiers);
        String renamedBody = renameIdentifiers(bodyCode, renameMap);
        String result = header + renamedBody;

        File outputFile = new File(outputDir, renameMap.get(className) + ".java");
        Files.writeString(outputFile.toPath(), result, StandardCharsets.UTF_8);
    }

    private static String renameIdentifiers(String code, Map<String, String> renameMap) {
        StringBuilder result = new StringBuilder();
        boolean inString = false;
        boolean inChar = false;
        boolean previousWasSpace = false;
        int length = code.length();

        for (int i = 0; i < length; i++) {
            char c = code.charAt(i);

            if (inString || inChar) {
                result.append(c);
                if (c == '\\' && i + 1 < length) {
                    result.append(code.charAt(++i));
                } else if (inString && c == '"') {
                    inString = false;
                } else if (inChar && c == '\'') {
                    inChar = false;
                }
                previousWasSpace = false;
                continue;
            }

            if (c == '"' || c == '\'') {
                if (c == '"') {
                    inString = true;
                } else {
                    inChar = true;
                }
                result.append(c);
                previousWasSpace = false;
            } else if (Character.isJavaIdentifierStart(c)) {
                int start = i;
                while (i + 1 < length && Character.isJavaIdentifierPart(code.charAt(i + 1))) {
                    i++;
                }
                String identifier = code.substring(start, i + 1);
                result.append(renameMap.getOrDefault(identifier, identifier));
                previousWasSpace = false;
            } else if (Character.isWhitespace(c)) {
                if (!previousWasSpace) {
                    result.append(' ');
                    previousWasSpace = true;
                }
            } else {
                result.append(c);
                previousWasSpace = false;
            }
        }

        return result.toString().trim();
    }

    private static Map<String, String> generateNames(Set<String> identifiers) {
        Map<String, String> renameMap = new HashMap<>();
        int counter = 1;

        for (String identifier : identifiers) {
            String newName;
            do {
                newName = toShortName(counter++);
            } while (RESERVED_WORDS.contains(newName));
            renameMap.put(identifier, newName);
        }

        return renameMap;
    }

    private static String toShortName(int number) {
        StringBuilder sb = new StringBuilder();
        int n = number;
        while (n > 0) {
            sb.insert(0, (char) ('a' + (n - 1) % 26));
            n = (n - 1) / 26;
        }
        return sb.toString();
    }

    private static Set<String> collectIdentifiers(String code, String className) {
        String cleaned = maskLiterals(code);

        Set<String> identifiers = new LinkedHashSet<>();
        Matcher matcher = IDENTIFIER_PATTERN.matcher(cleaned);
        while (matcher.find()) {
            String token = matcher.group();
            if (!RESERVED_WORDS.contains(token)) {
                identifiers.add(token);
            }
        }

        identifiers.add(className);
        return identifiers;
    }

    private static String maskLiterals(String code) {
        StringBuilder masked = new StringBuilder(code);
        boolean inString = false;
        boolean inChar = false;

        for (int i = 0; i < masked.length(); i++) {
            char c = masked.charAt(i);

            if (!inString && !inChar && c == '"') {
                inString = true;
                continue;
            }
            if (!inString && !inChar && c == '\'') {
                inChar = true;
                continue;
            }

            if (inString || inChar) {
                if (c == '\\') {
                    i++;
                    continue;
                }
                if (inString && c == '"') {
                    inString = false;
                    continue;
                }
                if (inChar && c == '\'') {
                    inChar = false;
                    continue;
                }
                masked.setCharAt(i, ' ');
            }
        }

        return masked.toString();
    }

    private static String findClassName(String code) {
        Matcher matcher = CLASS_NAME_PATTERN.matcher(code);
        return matcher.find() ? matcher.group(1) : null;
    }

    private static String removeComments(String source) {
        return COMMENT_PATTERN.matcher(source).replaceAll("");
    }
}