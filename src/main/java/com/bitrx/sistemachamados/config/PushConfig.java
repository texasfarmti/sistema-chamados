package com.bitrx.sistemachamados.config;

import nl.martijndwars.webpush.PushService;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

import java.security.Security;

@Configuration
public class PushConfig {

    @Value("${VAPID_PUBLIC_KEY}")
    private String publicKey;

    @Value("${VAPID_PRIVATE_KEY}")
    private String privateKey;

    @Bean
    public PushService pushService() throws Exception {

        Security.addProvider(new BouncyCastleProvider());

        PushService pushService = new PushService();
        pushService.setPublicKey(publicKey);
        pushService.setPrivateKey(privateKey);
        pushService.setSubject("mailto:ti@txfarm.com.br");

        return pushService;
    }
}