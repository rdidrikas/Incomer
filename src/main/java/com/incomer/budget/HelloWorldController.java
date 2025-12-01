package com.incomer.budget;

import java.util.concurrent.atomic.AtomicLong;
import com.incomer.budget.records.Hello;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class HelloWorldController {

    private static final String template = "Hello, %s!";
    private final AtomicLong counter = new AtomicLong();
    
    @GetMapping("/hello")
    public Hello hello(@RequestParam(defaultValue = "Rokas") String name) {
        return new Hello(counter.incrementAndGet(), String.format(template, name));
    }
    
}
