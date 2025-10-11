package ru.semavin.financebot.bot;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;
import ru.semavin.financebot.models.entities.Group;
import ru.semavin.financebot.models.entities.UserAccount;
import ru.semavin.financebot.models.enums.CALLBACK;
import ru.semavin.financebot.service.*;
import ru.semavin.financebot.util.KeyBoardCreaterService;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class FinanceBot implements LongPollingSingleThreadUpdateConsumer {
    @Value("${user1}")
    private String user1;

    @Value("${user2}")
    private String user2;

    private final KeyBoardCreaterService keyBoardCreaterService;
    private final TagPostingService tagPostingService;
    private final CategoryService categoryService;
    private final MessageSender messageSender;
    private final GroupService groupService;
    private final UserService userService;
    private final TagService tagService;


    @Override
    public void consume(Update update) {
        log.info("Update with message {}", update.getMessage());
        if (update.hasMessage() && update.getMessage().hasText()) {
            try {
                handleText(update);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        }
        if (update.hasCallbackQuery()) {
            try {
                handleCallBack(update);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        }
    }

    private void handleCallBack(Update update) throws Exception {
        var chatId = update.getCallbackQuery().getMessage().getChatId();
        var text = update.getCallbackQuery().getData();
        var group = groupService.getByName("ААСВВ");

        if (text.contains(CALLBACK.CATEGORY.getValue())) {
            handleOneCategories(chatId, text, group);
            return;
        }

        if (text.contains(CALLBACK.BACK_TO_CATEGORY.getValue())) {
            handleFindAllCategories(chatId, group.id());
            return;
        }

    }

    private void handleText(Update update) throws Exception {
        var chatId = update.getMessage().getChatId();
        var text = update.getMessage().getText();
        var username = update.getMessage().getFrom().getUserName();
        var group = groupService.getByName("ААСВВ");

        if (text.equalsIgnoreCase("/start")) {
            if (startCall(username, chatId)) return;
        }

        if (text.equalsIgnoreCase("Категории")) {
            handleFindAllCategories(chatId, group.id());
            return;
        }

        var user = userService.getById(chatId);

        var parse = Parser.parse(text);
        switch (parse) {
            case Parser.CreateCategory cc -> createCategory(cc, group, chatId);
            case Parser.CreateTag ct -> createTag(ct, group, chatId);
            case Parser.TagAmount ta -> addByTag(ta, group, user, chatId);
            default -> messageSender.sendText(chatId, "Сообщение не обработано!");

        }
    }

    private void handleOneCategories(Long chatId, String text, Group group) throws Exception {
        var uuidFromText = UUID.fromString(text.replace(CALLBACK.CATEGORY.getValue(), ""));

        try {
            messageSender.sendInlineBoard(chatId,
                    categoryService
                            .findByNameWithTagWithoutRubles(group.id(), uuidFromText)
                            .toString(),
                    keyBoardCreaterService
                            .backToCategories());
        } catch (Exception e) {
            log.error("Ошибка! {}", e.getMessage());
            messageSender.sendText(chatId,
                    e.getMessage()
            );
        }
    }

    private void handleFindAllCategories(Long chatId, UUID groupId) throws Exception {
        try {
            messageSender.sendInlineBoard(chatId, "Выберите категорию: ",
                    keyBoardCreaterService.createWithCategories(groupId));
        } catch (Exception e) {
            log.error("Ошибка! {}", e.getMessage());
            messageSender.sendText(chatId,
                    e.getMessage()
            );
        }
    }

    private void addByTag(Parser.TagAmount ta, Group group, UserAccount user, Long chatId) throws Exception {
        var added = tagPostingService.addByTag(group.id(),
                user.id(),
                ta.tagSlug(),
                ta.amount(),
                ta.description());
        messageSender.sendText(chatId, "В категорию " +
                added.getType().name() + " зачислено " +
                added.getAmount());
    }

    private void createTag(Parser.CreateTag ct, Group group, Long chatId) throws Exception {
        var tag = tagService.create(group.id(),
                ct.slug(), ct.categoryName());
        if (tag != null) {
            messageSender.
                    sendText(chatId, "Тэг успешно добавлен!");
        } else {
            messageSender.sendText(chatId, "Тэг не добавлен!");
        }
    }

    private void createCategory(Parser.CreateCategory cc, Group group, Long chatId) throws Exception {
        var category = categoryService
                .createOrGet(group.id(),
                        cc.name(), cc.kind());
        if (category != null) {
            messageSender.sendText(chatId, "Категория успешно добавлена!");
        } else {
            messageSender.sendText(chatId, "Ошибка при создании категории!");
        }
    }

    private boolean startCall(String username, Long chatId) throws Exception {
        if (username.equalsIgnoreCase(user1)
                || username.equalsIgnoreCase(user2)) {
            var user = userService.create(chatId, username);
            messageSender.sendText(chatId, "Успешно зарегистрированы!");
            if (groupService.getByName("ААСВВ") == null)
                groupService.createGroup("ААСВВ", user.id());
            return true;
        } else {
            log.warn("Пользователь с ником {} попытался пользоваться ботом",
                    username);
            messageSender.sendText(chatId, "Недоступно для Вас." +
                    " Создатель уже в курсе, что вы попытались пользоваться.");
        }
        return false;
    }

}
