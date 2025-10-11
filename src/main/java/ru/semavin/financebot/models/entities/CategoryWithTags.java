package ru.semavin.financebot.models.entities;

import lombok.Builder;
import ru.semavin.financebot.models.enums.CategoryType;

import java.util.List;
import java.util.StringJoiner;

@Builder
public class CategoryWithTags {
    private Category category;
    private List<Tag> tags;

    @Override
    public String toString() {
        var stringJoiner = new StringJoiner(", ");
        tags.forEach(tag -> stringJoiner.add(tag.slug()));

        var howType = category.categoryType() == CategoryType.EXPENSE ?
                "трат" : "доход"
                ;

        return "Категория " + howType + ":\n" +
                "Имя: " + category.name()
                +"  \n" +
                "Теги: " + stringJoiner;
    }
}
