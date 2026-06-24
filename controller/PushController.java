package com.bitrx.sistemachamados.controller;

import com.bitrx.sistemachamados.model.PushSubscription;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/push")
public class PushController {

    public static List<PushSubscription> subscriptions = new ArrayList<>();

    @PostMapping("/subscribe")
    public void subscribe(@RequestBody PushSubscription subscription) {

        subscriptions.add(subscription);

        System.out.println("Subscription salva: " + subscription.getEndpoint());

    }

}
