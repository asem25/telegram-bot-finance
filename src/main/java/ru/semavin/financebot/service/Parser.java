package ru.semavin.financebot.service;

import ru.semavin.financebot.models.enums.CategoryType;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Parser {

    // <тег> <сумма> [описание]
    // Примеры: "еда 350", "#Еда 350.50 обед", "зарплата 100000 премия"
    private static final Pattern TAG_AMOUNT = Pattern.compile(
            "^\\s*#?([\\p{L}\\p{N}_\\-]{1,32})\\s+([+-]?\\d+(?:[.,]\\d{1,2})?)(?:\\s+(.+))?\\s*$"
    );
    // Команды создания
    // /cat_expense <name>
    private static final Pattern CAT_EXPENSE = Pattern
            .compile("^/cat_expense\\s+(.+)$", Pattern.CASE_INSENSITIVE);
    // /cat_income <name>
    private static final Pattern CAT_INCOME = Pattern
            .compile("^/cat_income\\s+(.+)$", Pattern.CASE_INSENSITIVE);
    // /tag <name>
    private static final Pattern TAG_CREATE = Pattern.compile(
            "^/tag(?:@[A-Za-z0-9_]+)?\\s+([\\p{L}\\p{N}_\\-]{1,32})\\s+(.+)$",
            Pattern.CASE_INSENSITIVE
    );

    public sealed interface Parsed permits TagAmount, CreateCategory, CreateTag, None {
    }

    public record TagAmount(String tagSlug, BigDecimal amount, String description) implements Parsed {
    }

    public record CreateCategory(String name, CategoryType kind) implements Parsed {

    }

    public record CreateTag(String slug, String categoryName) implements Parsed {
    }

    public record None() implements Parsed {
    }

    public static Parsed parse(String raw) {
        if (raw == null) return new None();
        String text = raw.trim();

        Matcher m;

        m = CAT_EXPENSE.matcher(text);
        if (m.matches()) {
            String name = m.group(1).trim();
            if (!name.isEmpty()) return new CreateCategory(name, CategoryType.EXPENSE);
        }

        m = CAT_INCOME.matcher(text);
        if (m.matches()) {
            String name = m.group(1).trim();
            if (!name.isEmpty()) return new CreateCategory(name, CategoryType.INCOME);
        }

        m = TAG_CREATE.matcher(text);
        if (m.matches()) {
            String slug = normalizeSlug(m.group(1));
            String categoryName = m.group(2).trim();
            if (isValidSlug(slug) && !categoryName.isEmpty()) {
                return new CreateTag(slug,
                        categoryName);
            }
            return new None();
        }

        m = TAG_AMOUNT.matcher(text);
        if (m.matches()) {
            String slug = normalizeSlug(m.group(1));
            BigDecimal amount = parseAmount(m.group(2));
            String desc = m.group(3) != null ? m.group(3).trim() : null;
            if (isValidSlug(slug) && amount != null && amount.signum() != 0) {
                return new TagAmount(slug, amount.abs(), desc);
            }
        }

        return new None();
    }

    private static BigDecimal parseAmount(String s) {
        try {
            return new BigDecimal(s.replace(',', '.')).setScale(2, java.math.RoundingMode.DOWN);
        } catch (Exception e) {
            return null;
        }
    }

    public static String normalizeSlug(String s) {
        return s.toLowerCase(Locale.ROOT);
    }

    public static boolean isValidSlug(String slug) {
        return slug != null && slug.matches("^[\\p{L}\\p{N}_-]{1,32}$");
    }

}
