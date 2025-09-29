package com.restservice.controller;

import static org.junit.jupiter.api.Assertions.*;

import com.restservice.model.Greeting;
import org.junit.jupiter.api.Test;

public class GreetingControllerTest {

    @Test
    void noParamGreetingShouldReturnDefaultMessage() {
        GreetingController controller = new GreetingController();
        Greeting greeting = controller.greeting("World");
        assertEquals("Hello, World!", greeting.content());
        assertTrue(greeting.id() > 0);
    }

    @Test
    void paramGreetingShouldReturnTailoredMessage() {
        GreetingController controller = new GreetingController();
        Greeting greeting = controller.greeting("Spring Community");
        assertEquals("Hello, Spring Community!", greeting.content());
        assertTrue(greeting.id() > 0);
    }

    @Test
    void goodbyeShouldReturnTailoredMessage() {
        GreetingController controller = new GreetingController();
        String goodbye = controller.getMethodName("Kayong");
        assertEquals("Goodbye, Kayong!", goodbye);
    }
}
