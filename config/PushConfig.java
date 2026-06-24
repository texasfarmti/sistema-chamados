package com.bitrx.sistemachamados.config;

import nl.martijndwars.webpush.PushService;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.Security;

@Configuration
public class PushConfig {

    private static final String PUBLIC_KEY = "BPOrrQ0Zkq9GmnUhu3PBlmLKBBihykzPpa6u8Z259H1rP1sSMA2u8fWfAHTjnr6CriiycvcgwHsk6k0Fr611ZRk";
    private static final String PRIVATE_KEY = "IQZbQY4WAv3svfI7b2GNLgA2G_83NiEES4_WGVKIDkQ";

    @Bean
    public PushService pushService() throws Exception {

        Security.addProvider(new BouncyCastleProvider());

        PushService pushService = new PushService();
        pushService.setPublicKey(PUBLIC_KEY);
        pushService.setPrivateKey(PRIVATE_KEY);
        pushService.setSubject("mailto:ti@txfarm.com.br");

        return pushService;
    }
}