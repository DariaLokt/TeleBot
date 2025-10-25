package pro.sky.telegrambot.mapper;

import org.springframework.stereotype.Component;
import pro.sky.telegrambot.dto.NotificationTaskRequestDto;
import pro.sky.telegrambot.dto.NotificationTaskResponseDto;
import pro.sky.telegrambot.model.NotificationTask;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Component
public class NotificationTaskMapper {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /**
     * Разделяет строку на сообщение и дату
     * Формат: "сообщение 2024-01-15T18:30:00"
     */
    public NotificationTask toEntity(NotificationTaskRequestDto dto, Long chatId) {
        if (dto == null || dto.getMessageWithDate() == null) {
            return null;
        }

        String messageWithDate = dto.getMessageWithDate().trim();
        NotificationTask task = new NotificationTask();
        task.setChatId(chatId);

        String[] parts = messageWithDate.split("(\\d{2}\\.\\d{2}\\.\\d{4}\\s\\d{2}:\\d{2})(\\s+)(.+)");

        if (parts.length == 2) {
            task.setMessage(parts[0].trim());
            try {
                LocalDateTime date = LocalDateTime.parse(parts[1].trim(), DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
                task.setDate(date);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Неверный формат даты. Используйте: ГГГГ-ММ-ДДTЧЧ:мм:сс");
            }
        } else {
            throw new IllegalArgumentException(
                    "Неверный формат. Используйте: 'сообщение 2024-01-15T18:30:00'"
            );
        }

        return task;
    }

    public NotificationTaskResponseDto toDto(NotificationTask task) {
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
