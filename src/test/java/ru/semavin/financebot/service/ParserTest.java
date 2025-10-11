package ru.semavin.financebot.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class ParserTest {

    @Test
    void success_getTag() {
        var testString = "тег 1234 вып";

        var result = Parser.parse(testString);

        assertEquals(Parser.TagAmount.class, result.getClass());
    }

    @Test
    void success_getTag2group() {
        var testString = "тег 1234";

        var result = Parser.parse(testString);

        assertEquals(Parser.TagAmount.class, result.getClass());
    }


    @Test
    void success_getCategoryExp() {
        var testString = "/cat_expense category";

        var result = Parser.parse(testString);

        assertEquals(Parser.CreateCategory.class, result.getClass());
    }

    @Test
    void success_getCategoryIns() {
        var testString = "/cat_income category";

        var result = Parser.parse(testString);

        assertEquals(Parser.CreateCategory.class, result.getClass());
    }

    @Test
    void success_tagCreate() {
        var testString = "/tag tag category";

        var result = Parser.parse(testString);

        assertEquals(Parser.CreateTag.class, result.getClass());
    }
}
