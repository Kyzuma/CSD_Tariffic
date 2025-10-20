package com.restservice.controller;

import com.restservice.model.Greeting;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GreetingController {

    private static final String HELLO_TEMPLATE = "Hello, %s!";

    private static final String GOODBYE_TEMPLATE = "Goodbye, %s!";

    private final AtomicLong counter = new AtomicLong();

    @GetMapping("/greeting")
    public Greeting greeting(@RequestParam(value = "name", defaultValue = "World") String name) {
        return new Greeting(counter.incrementAndGet(), String.format(HELLO_TEMPLATE, name));
    }

    @GetMapping("/goodbye")
    public String getMethodName(@RequestParam(value = "name", defaultValue = "Bye") String name) {
        return new Greeting(counter.incrementAndGet(), String.format(GOODBYE_TEMPLATE, name)).content();
    }
}
