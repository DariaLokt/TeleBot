package pro.sky.telegrambot.dto;


import java.util.Objects;

public class NotificationTaskRequestDto {
    private String messageWithDate;

    public NotificationTaskRequestDto() {
    }

    public NotificationTaskRequestDto(String messageWithDate) {
        this.messageWithDate = messageWithDate;
    }

    public String getMessageWithDate() {
        return messageWithDate;
    }

    public void setMessageWithDate(String messageWithDate) {
        this.messageWithDate = messageWithDate;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        NotificationTaskRequestDto that = (NotificationTaskRequestDto) o;
        return Objects.equals(messageWithDate, that.messageWithDate);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(messageWithDate);
    }

    @Override
    public String toString() {
        return "NotificationTaskRequestDto{" +
                "messageWithDate='" + messageWithDate + '\'' +
                '}';
    }
}
