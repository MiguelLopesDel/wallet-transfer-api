package com.miguellopesdel.picpay.domain.notification;

import com.miguellopesdel.picpay.domain.transaction.Transaction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class NotificationService {

    private final RestClient restClient;
    private final String notificationUrl;

    public NotificationService(
            RestClient.Builder restClient,
            @Value("${picpay.notification.url:https://util.devi.tools/api/v1/notify}") String notificationUrl
    ) {
        this.restClient = restClient.build();
        this.notificationUrl = notificationUrl;
    }

    public void notify(Transaction transaction) {
        NotificationDTO notification = new NotificationDTO(
                transaction.getReceiver().getEmail(),
                "Transfer received successfully"
        );

        try {
            restClient.post()
                    .uri(notificationUrl)
                    .body(notification)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            throw new NotificationSendingException("Unable to send notification. Try later");
        }
    }
}
