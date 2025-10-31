package pro.sky.telegrambot.mapper;

import org.springframework.stereotype.Component;
import pro.sky.telegrambot.dto.NotificationTaskRequestDto;
import pro.sky.telegrambot.dto.NotificationTaskResponseDto;
import pro.sky.telegrambot.model.NotificationTask;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class NotificationTaskMapper {
    public static NotificationTask toEntity(NotificationTaskRequestDto dto, Long chatId) {
        if (dto == null || dto.getMessageWithDate() == null) {
            return null;
        }

        String messageWithDate = dto.getMessageWithDate().trim();

        Pattern pattern = Pattern.compile("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");
        Matcher matcher = pattern.matcher(messageWithDate);

        if (matcher.matches()) {
            String dateString = matcher.group(1);
            String message = matcher.group(3);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
            LocalDateTime date = LocalDateTime.parse(dateString, formatter);
            NotificationTask task = new NotificationTask();
            task.setChatId(chatId);
            task.setDate(date);
            task.setMessage(message);
            return task;
        } else {
            System.out.println("Неверный формат!");
            return null;
        }
    }

    public static NotificationTaskResponseDto toDto(NotificationTask task) {
        if (task == null) {
            return null;
        }

        return new NotificationTaskResponseDto(
                task.getChatId(),
                task.getMessage(),
                task.getDate()
        );
    }
}
