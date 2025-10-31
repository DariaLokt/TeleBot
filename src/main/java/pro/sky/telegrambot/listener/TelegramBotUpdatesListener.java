package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import pro.sky.telegrambot.dto.NotificationTaskRequestDto;
import pro.sky.telegrambot.mapper.NotificationTaskMapper;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TelegramBotUpdatesListener implements UpdatesListener {

    private final Logger logger = LoggerFactory.getLogger(TelegramBotUpdatesListener.class);

    private TelegramBot telegramBot;
    private NotificationTaskRepository notificationTaskRepository;

    public TelegramBotUpdatesListener(TelegramBot telegramBot, NotificationTaskRepository notificationTaskRepository) {
        this.telegramBot = telegramBot;
        this.notificationTaskRepository = notificationTaskRepository;
    }

    @PostConstruct
    public void init() {
        telegramBot.setUpdatesListener(this);
    }

    @Override
    public int process(List<Update> updates) {
        updates.forEach(update -> {
            logger.info("Processing update: {}", update);

            if (update.message() != null && update.message().text() != null) {
                String messageText = update.message().text();
                Long chatId = update.message().chat().id();

                if (Objects.equals(messageText,"/start")) {
                    sendMessage(chatId,"Добро пожаловать!!! 🎉");
                } else

                if (checkPattern(messageText)) {
                    NotificationTaskRequestDto requestDto = new NotificationTaskRequestDto(messageText);
                    NotificationTask task = NotificationTaskMapper.toEntity(requestDto, chatId);
                    if (task.getDate().isBefore(LocalDateTime.now())) {
                        sendMessage(chatId, "Прошлого не вернуть");
                    } else {
                        notificationTaskRepository.save(task);
                        sendMessage(chatId, "Принято");
                    }
                } else {
                    sendMessage(chatId,"Введите сообщение формата: dd.MM.yyyy HH:mm message");
                }
            }
        });
        return UpdatesListener.CONFIRMED_UPDATES_ALL;
    }

    private boolean checkPattern(String messageText) {
        if (messageText == null || messageText.trim().isEmpty()) return false;
        Pattern pattern = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");
        Matcher matcher = pattern.matcher(messageText);
        return matcher.matches();
    }

    private void sendMessage(Long chatId, String message) {
        SendMessage response = new SendMessage(chatId, message);
        telegramBot.execute(response);
        logger.info("Message {} sent to chat: {}", message,chatId);
    }

    @Scheduled(cron = "0 0/1 * * * *")
    public void sendNotifications() {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
        Collection<NotificationTask> notificationTasks = notificationTaskRepository.findByDate(now);
        notificationTasks.stream()
                .map(NotificationTaskMapper::toDto)
                .forEach(t -> sendMessage(t.getChatId(),t.getMessage()));
    }
}
