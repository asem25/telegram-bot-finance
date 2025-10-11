package ru.semavin.financebot.bot;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import ru.semavin.financebot.models.entities.Group;
import ru.semavin.financebot.models.entities.UserAccount;
import ru.semavin.financebot.service.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class FinanceBot implements LongPollingSingleThreadUpdateConsumer {
    @Value("${user1}")
    private String user1;

    @Value("${user2}")
    private String user2;

    private final CategoryService categoryService;
    private final TagService tagService;
    private final TagPostingService tagPostingService;
    private final UserService userService;
    private final OkHttpTelegramClient client;
    private final GroupService groupService;

    @Override
    public void consume(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            try {
                handleText(update);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        }
    }

    private void handleText(Update update) throws Exception {
        var chatId = update.getMessage().getChatId();
        var text = update.getMessage().getText();
        var username = update.getMessage().getFrom().getUserName();

        if (text.equalsIgnoreCase("/start")) {
            if (startCall(username, chatId)) return;
        }

        var user = userService.getById(chatId);
        var group = groupService.getByName("ААСВВ");

        var parse = Parser.parse(text);
        switch (parse) {
            case Parser.CreateCategory cc -> createCategory(cc, group, chatId);
            case Parser.CreateTag ct -> createTag(ct, group, chatId);
            case Parser.TagAmount ta -> addByTag(ta, group, user, chatId);
            default -> reply(chatId, "Сообщение не обработано!");

        }
    }

    private void addByTag(Parser.TagAmount ta, Group group, UserAccount user, Long chatId) throws Exception {
        var added = tagPostingService.addByTag(group.id(),
                user.id(),
                ta.tagSlug(),
                ta.amount(),
                ta.description());
        reply(chatId, "В категорию " + added.getType().name() + " зачислено " + added.getAmount());
    }

    private void createTag(Parser.CreateTag ct, Group group, Long chatId) throws Exception {
        var tag = tagService.create(group.id(),
                ct.slug(), ct.categoryName());
        if (tag != null) {
            reply(chatId, "Тэг успешно добавлен!");
        } else {
            reply(chatId, "Тэг не добавлен!");
        }
    }

    private void createCategory(Parser.CreateCategory cc, Group group, Long chatId) throws Exception {
        var category = categoryService
                .createOrGet(group.id(),
                        cc.name(), cc.kind());
        if (category != null) {
            reply(chatId, "Категория успешно добавлена!");
        } else {
            reply(chatId, "Ошибка при создании категории!");
        }
    }

    private boolean startCall(String username, Long chatId) throws Exception {
        if (username.equalsIgnoreCase(user1)
                || username.equalsIgnoreCase(user2)) {
            var user = userService.create(chatId, username);
            reply(chatId, "Успешно зарегистрированы!");
            if (groupService.getByName("ААСВВ") == null)
                groupService.createGroup("ААСВВ", user.id());
            return true;
        } else {
            reply(chatId, "Недоступно для Вас");
        }
        return false;
    }

    private void reply(long chatId, String html) throws Exception {
        client.execute(SendMessage.builder().chatId(chatId).parseMode("HTML").text(html).build());
    }
}
