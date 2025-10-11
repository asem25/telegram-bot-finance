package ru.semavin.financebot.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageSender {
    private final OkHttpTelegramClient client;

    public void sendText(long chatId, String html) throws Exception {
        client.execute(SendMessage.builder()
                .chatId(chatId)
                .parseMode("HTML").text(html).build());
    }

    public void sendInlineBoard(long chatId, String text,  InlineKeyboardMarkup board) throws Exception {
        client.execute(SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .replyMarkup(board)
                .build());
    }
}
