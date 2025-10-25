package pro.sky.telegrambot.dto;


import java.time.LocalDateTime;
import java.util.Objects;

public class NotificationTaskResponseDto {
    private Long chatId;
    private String message;
    private LocalDateTime date;

    public NotificationTaskResponseDto() {
    }

    public NotificationTaskResponseDto(Long chatId, String message, LocalDateTime date) {
        this.chatId = chatId;
        this.message = message;
        this.date = date;
    }

    public Long getChatId() {
        return chatId;
    }

    public void setChatId(Long chatId) {
        this.chatId = chatId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        NotificationTaskResponseDto that = (NotificationTaskResponseDto) o;
        return Objects.equals(chatId, that.chatId) && Objects.equals(message, that.message) && Objects.equals(date, that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(chatId, message, date);
    }

    @Override
    public String toString() {
        return "NotificationTaskResponseDto{" +
                "chatId=" + chatId +
                ", message='" + message + '\'' +
                ", date=" + date +
                '}';
    }
}
