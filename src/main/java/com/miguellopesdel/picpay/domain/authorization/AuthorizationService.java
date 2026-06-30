package com.miguellopesdel.picpay.domain.authorization;

import com.miguellopesdel.picpay.domain.transaction.TransactionNotAuthorizeException;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class AuthorizationService {

    private final RestClient restClient;
    private final String authorizationUrl;

    public AuthorizationService(
            RestClient.Builder restClient,
            @Value("${picpay.authorization.url:https://util.devi.tools/api/v2/authorize}") String authorizationUrl
    ) {
        this.restClient = restClient.build();
        this.authorizationUrl = authorizationUrl;
    }

    public void authorizeTransaction() {
        ResponseEntity<AuthorizationResponse> entity;
        try {
            entity = restClient.get().uri(authorizationUrl).retrieve().toEntity(AuthorizationResponse.class);
        } catch (RestClientException e) {
            throw new TransactionNotAuthorizeException("Transaction not authorized");
        }
        if (!(entity.getStatusCode().is2xxSuccessful()
                && entity.getBody() != null
                && entity.getBody().data() != null
                && entity.getBody().data().authorization())) {
            throw new TransactionNotAuthorizeException("Transaction not authorized");
        }
    }

    private record AuthorizationResponse(String status, AuthorizationData data) {
    }

    private record AuthorizationData(boolean authorization) {
    }
}
