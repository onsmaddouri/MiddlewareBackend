package com.bezkoder.springjwt.service;

import com.bezkoder.springjwt.models.Notification;
import com.bezkoder.springjwt.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NotificationServiceImpl implements INotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Override
    public Notification saveNotification(Notification notification) {
        return notificationRepository.save(notification);
    }

    @Override
    public List<Notification> getAllNotifications() {
        return notificationRepository.findAll();
    }

    @Override
    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id).orElse(null);
    }

    @Override
    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }

    @Override
    public Notification updateNotification(Long id, Notification notificationDetails) {
        Notification notification = getNotificationById(id);
        if (notification != null) {
            notification.setTitre(notificationDetails.getTitre());
            notification.setMessage(notificationDetails.getMessage());
            notification.setType(notificationDetails.getType());
            notification.setDateEnvoi(notificationDetails.getDateEnvoi());
            notification.setStatut(notificationDetails.getStatut());
            notification.setSource(notificationDetails.getSource());
            return saveNotification(notification);
        } else {
            throw new RuntimeException("Notification not found with id " + id);
        }
    }

    @Override
    public long countAllNotifications() {
        return notificationRepository.count();
    }
}
