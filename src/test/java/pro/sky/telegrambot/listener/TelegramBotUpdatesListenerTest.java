package pro.sky.telegrambot.listener;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Chat;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.request.SendMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import pro.sky.telegrambot.model.NotificationTask;
import pro.sky.telegrambot.repository.NotificationTaskRepository;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TelegramBotUpdatesListenerTest {
    @Mock
    private NotificationTaskRepository notificationTaskRepository;

    @Mock
    private TelegramBot telegramBot;

    @InjectMocks
    private TelegramBotUpdatesListener listener;

    @Test
    @DisplayName("При получении /start должен отправляться welcome message")
    void processStartCommandTest() {
//        given
        Update mockUpdate = Mockito.mock(Update.class);
        Message mockMessage = Mockito.mock(Message.class);
        Chat mockChat = Mockito.mock(Chat.class);

        when(mockUpdate.message()).thenReturn(mockMessage);
        when(mockMessage.text()).thenReturn("/start");
        when(mockMessage.chat()).thenReturn(mockChat);
        when(mockChat.id()).thenReturn(1L);

//        when
        listener.process(List.of(mockUpdate));

//        then
        ArgumentCaptor<SendMessage> captor = ArgumentCaptor.forClass(SendMessage.class);
        verify(telegramBot).execute(captor.capture());
        SendMessage actualMessage = captor.getValue();
        assertEquals(1L, actualMessage.getParameters().get("chat_id"));
        assertEquals("Добро пожаловать!!! 🎉", actualMessage.getParameters().get("text"));
    }

    @Test
    @DisplayName("При валидной задаче должно сохраняться в репозиторий")
    void processValidNotificationCommandTest() {
//        given
        String validMessage = "01.01.2030 12:30 Позвонить маме";
        Update mockUpdate = Mockito.mock(Update.class);
        Message mockMessage = Mockito.mock(Message.class);
        Chat mockChat = Mockito.mock(Chat.class);

        when(mockUpdate.message()).thenReturn(mockMessage);
        when(mockMessage.text()).thenReturn(validMessage);
        when(mockMessage.chat()).thenReturn(mockChat);
        when(mockChat.id()).thenReturn(1L);

//        when
        listener.process(List.of(mockUpdate));

//        then
        verify(notificationTaskRepository).save(any(NotificationTask.class));

        ArgumentCaptor<SendMessage> captor = ArgumentCaptor.forClass(SendMessage.class);
        verify(telegramBot).execute(captor.capture());
        SendMessage actualMessage = captor.getValue();
        assertEquals(1L, actualMessage.getParameters().get("chat_id"));
        assertEquals("Принято", actualMessage.getParameters().get("text"));
    }

    @Test
    @DisplayName("При задаче с прошедшей датой отправляется соответствующее сообщение")
    void processLateNotificationCommandTest() {
//        given
        String validMessage = "01.01.2000 12:30 Позвонить маме";
        Update mockUpdate = Mockito.mock(Update.class);
        Message mockMessage = Mockito.mock(Message.class);
        Chat mockChat = Mockito.mock(Chat.class);

        when(mockUpdate.message()).thenReturn(mockMessage);
        when(mockMessage.text()).thenReturn(validMessage);
        when(mockMessage.chat()).thenReturn(mockChat);
        when(mockChat.id()).thenReturn(1L);

//        when
        listener.process(List.of(mockUpdate));

//        then
        verify(notificationTaskRepository,never()).save(any(NotificationTask.class));

        ArgumentCaptor<SendMessage> captor = ArgumentCaptor.forClass(SendMessage.class);
        verify(telegramBot).execute(captor.capture());
        SendMessage actualMessage = captor.getValue();
        assertEquals(1L, actualMessage.getParameters().get("chat_id"));
        assertEquals("Прошлого не вернуть", actualMessage.getParameters().get("text"));
    }

    @Test
    @DisplayName("При задаче неверным форматом записи отправляется соответствующее сообщение")
    void processInvalidNotificationCommandTest() {
//        given
        String validMessage = "Позвонить маме 01.01.2030 12:30";
        Update mockUpdate = Mockito.mock(Update.class);
        Message mockMessage = Mockito.mock(Message.class);
        Chat mockChat = Mockito.mock(Chat.class);

        when(mockUpdate.message()).thenReturn(mockMessage);
        when(mockMessage.text()).thenReturn(validMessage);
        when(mockMessage.chat()).thenReturn(mockChat);
        when(mockChat.id()).thenReturn(1L);

//        when
        listener.process(List.of(mockUpdate));

//        then
        verify(notificationTaskRepository,never()).save(any(NotificationTask.class));

        ArgumentCaptor<SendMessage> captor = ArgumentCaptor.forClass(SendMessage.class);
        verify(telegramBot).execute(captor.capture());
        SendMessage actualMessage = captor.getValue();
        assertEquals(1L, actualMessage.getParameters().get("chat_id"));
        assertEquals("Введите сообщение формата: dd.MM.yyyy HH:mm message", actualMessage.getParameters().get("text"));
    }

    @Test
    @DisplayName("Планировщик должен находить и отправлять задачи на текущее время")
    void sendNotificationsTest() {
//        given
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);

        NotificationTask task1 = new NotificationTask();
        UUID id1 = UUID.randomUUID();
        task1.setId(id1);
        task1.setChatId(123L);
        task1.setMessage("Первая задача");
        task1.setDate(now);

        NotificationTask task2 = new NotificationTask();
        UUID id2 = UUID.randomUUID();
        task1.setId(id2);
        task2.setChatId(456L);
        task2.setMessage("Вторая задача");
        task2.setDate(now);

        when(notificationTaskRepository.findByDate(now))
                .thenReturn(List.of(task1, task2));

//        when
        listener.sendNotifications();

//        then
        verify(notificationTaskRepository).findByDate(now);

        ArgumentCaptor<SendMessage> captor = ArgumentCaptor.forClass(SendMessage.class);
        verify(telegramBot,times(2)).execute(captor.capture());

        List<SendMessage> allMessages = captor.getAllValues();

        assertEquals(123L, allMessages.get(0).getParameters().get("chat_id"));
        assertEquals("Первая задача", allMessages.get(0).getParameters().get("text"));

        assertEquals(456L, allMessages.get(1).getParameters().get("chat_id"));
        assertEquals("Вторая задача", allMessages.get(1).getParameters().get("text"));
    }
}