package com.bitrx.sistemachamados.service;

import com.bitrx.sistemachamados.model.PushSubscription;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.PushService;
import org.springframework.stereotype.Service;

@Service
public class PushNotificationService {

    private final PushService pushService;

    public PushNotificationService(PushService pushService) {
        this.pushService = pushService;
    }

    public void enviarNotificacao(PushSubscription sub, String titulo, String mensagem) {

        try {

            String payload = """
            {
              "title":"%s",
              "body":"%s"
            }
            """.formatted(titulo, mensagem);

            Notification notification = new Notification(
                    sub.getEndpoint(),
                    sub.getKeys().getP256dh(),
                    sub.getKeys().getAuth(),
                    payload.getBytes()
            );

            pushService.send(notification);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
