package pro.sky.telegrambot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pro.sky.telegrambot.model.NotificationTask;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.UUID;

@Repository
public interface NotificationTaskRepository extends JpaRepository<NotificationTask, UUID> {

    Collection<NotificationTask> findByDate(LocalDateTime date);
}
